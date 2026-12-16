package br.signage.welcome

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import java.net.Inet4Address
import java.net.NetworkInterface

class MainActivity : Activity() {
    private lateinit var web: WebView
    private val home = "http://127.0.0.1:8080/tv"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        web = WebView(this)
        web.setBackgroundColor(Color.BLACK)
        web.setLayerType(View.LAYER_TYPE_HARDWARE, null)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.mediaPlaybackRequiresUserGesture = false
        web.addJavascriptInterface(Bridge(), "Android")
        web.webViewClient = object : WebViewClient() {
            override fun onReceivedError(v: WebView, r: WebResourceRequest, e: WebResourceError) {
                if (r.isForMainFrame) v.postDelayed({ v.loadUrl(home) }, 1500)
            }
        }
        setContentView(web)
        web.loadUrl(home)
    }

    @Suppress("DEPRECATION")
    private fun immersive() {
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
    }

    override fun onResume() { super.onResume(); web.onResume(); immersive() }
    override fun onPause() { web.onPause(); super.onPause() }

    @Deprecated("Launcher: voltar fecha só o menu de configuração")
    override fun onBackPressed() {
        web.evaluateJavascript("if(window.closeAll)closeAll()", null)
    }

    inner class Bridge {
        @JavascriptInterface
        fun launch(pkg: String) {
            runOnUiThread {
                val i = packageManager.getLeanbackLaunchIntentForPackage(pkg)
                    ?: packageManager.getLaunchIntentForPackage(pkg)
                if (i != null) startActivity(i)
            }
        }

        @JavascriptInterface
        fun ip(): String = try {
            NetworkInterface.getNetworkInterfaces().toList()
                .flatMap { it.inetAddresses.toList() }
                .firstOrNull { !it.isLoopbackAddress && it is Inet4Address }
                ?.hostAddress ?: ""
        } catch (e: Exception) { "" }

        @JavascriptInterface fun settings() { runOnUiThread { Actions.android(this@MainActivity) } }
        @JavascriptInterface fun wifi() { runOnUiThread { Actions.wifi(this@MainActivity) } }
        @JavascriptInterface fun bluetooth() { runOnUiThread { Actions.bluetooth(this@MainActivity) } }
        @JavascriptInterface fun setDefault() { runOnUiThread { Actions.setDefault(this@MainActivity) } }
        @JavascriptInterface fun factory() { runOnUiThread { Actions.factory(this@MainActivity) } }
    }
}
