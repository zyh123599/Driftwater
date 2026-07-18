package com.xinchao.app

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.webkit.WebViewAssetLoader

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    // Local assets are served from a virtual https origin. A stable, secure
    // origin gives the web app a persistent home for its localStorage
    // ("回响" saved echoes) and avoids file:// scheme restrictions.
    private val appHost = "appassets.androidplatform.net"
    private val startUrl = "https://$appHost/assets/index.html"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val assetLoader = WebViewAssetLoader.Builder()
            .setDomain(appHost)
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        webView = WebView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true          // localStorage
                databaseEnabled = true
                cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                // The layout is already sized for a phone viewport; don't let
                // the WebView second-guess it.
                useWideViewPort = false
                loadWithOverviewMode = false
                setSupportZoom(false)
                builtInZoomControls = false
                displayZoomControls = false
                textZoom = 100
            }
            overScrollMode = WebView.OVER_SCROLL_NEVER
            isVerticalScrollBarEnabled = false

            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView,
                    request: WebResourceRequest
                ): WebResourceResponse? = assetLoader.shouldInterceptRequest(request.url)

                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest
                ): Boolean {
                    val url = request.url
                    // Keep our own virtual origin inside the WebView; open any
                    // real external link (should there ever be one) in the
                    // system browser.
                    if (url.host == appHost) return false
                    if (url.scheme == "http" || url.scheme == "https") {
                        try {
                            startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, url))
                        } catch (_: Exception) { }
                        return true
                    }
                    return false
                }
            }
        }

        setContentView(webView)

        if (savedInstanceState == null) {
            webView.loadUrl(startUrl)
        } else {
            webView.restoreState(savedInstanceState)
        }

        onBackPressedDispatcher.addCallback(this, backCallback)
    }

    // Route the hardware back button through the web app's own navigation:
    // close the safety sheet, step back through the flow, or return to Today
    // before finally exiting the activity.
    private val backCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            webView.evaluateJavascript(BACK_NAV_JS) { result ->
                val handled = result != null && result.contains("handled")
                if (!handled) {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                    isEnabled = true
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        webView.saveState(outState)
    }

    override fun onPause() {
        super.onPause()
        webView.onPause()
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onDestroy() {
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.destroy()
        super.onDestroy()
    }

    companion object {
        private const val BACK_NAV_JS = """
            (function () {
              var modal = document.getElementById('safety-modal');
              if (modal && !modal.hidden) {
                var close = document.getElementById('close-safety');
                if (close) { close.click(); return 'handled'; }
              }
              var screen = document.querySelector('.screen:not([hidden])');
              if (!screen) return 'exit';
              var id = screen.id;
              if (id === 'today-screen') return 'exit';
              if (id === 'echoes-screen' || id === 'settings-screen' || id === 'complete-screen') {
                if (typeof showScreen === 'function') { showScreen('today-screen'); return 'handled'; }
                return 'exit';
              }
              var back = screen.querySelector('.back-button');
              if (back) { back.click(); return 'handled'; }
              if (typeof showScreen === 'function') { showScreen('today-screen'); return 'handled'; }
              return 'exit';
            })();
        """
    }
}
