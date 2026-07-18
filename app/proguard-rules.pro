# Keep the JavaScript bridge methods (accessed reflectively by the WebView).
-keepclassmembers class com.xinchao.app.** {
    @android.webkit.JavascriptInterface <methods>;
}
