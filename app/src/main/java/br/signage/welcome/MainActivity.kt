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
    companion object { @Volatile var inst: MainActivity? = null }

    fun requestHome() {
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            val rm = getSystemService(android.app.role.RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(android.app.role.RoleManager.ROLE_HOME)) {
                if (rm.isRoleHeld(android.app.role.RoleManager.ROLE_HOME)) {
                    Actions.toast(this, "Este launcher já é o padrão"); return
                }
                try {
                    startActivityForResult(rm.createRequestRoleIntent(android.app.role.RoleManager.ROLE_HOME), 77)
                    return
                } catch (e: Exception) { }
            }
        }
        Actions.homeSettings(this)
    }
    private lateinit var web: WebView
    @Volatile var naFrente = false
    @Volatile private var spotify = false
    fun js(s: String) { runOnUiThread { web.evaluateJavascript(s, null) } }
    private val home = "http://127.0.0.1:8080/tv"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        inst = this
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
            // O motor da página caiu (pouca memória): refaz a tela em vez de fechar o app.
            override fun onRenderProcessGone(v: WebView, d: android.webkit.RenderProcessGoneDetail): Boolean {
                runOnUiThread { try { (v.parent as? android.view.ViewGroup)?.removeView(v); v.destroy() } catch (e: Exception) { }; recreate() }
                return true
            }
        }
        web.isFocusable = true
        web.isFocusableInTouchMode = true
        setContentView(web)
        web.requestFocus()
        web.loadUrl(home)
    }

    @Suppress("DEPRECATION")
    private fun immersive() {
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
    }

    override fun onResume() {
        super.onResume()
        naFrente = true; Musica.abrindo = false
        web.onResume(); immersive(); web.requestFocus()
        web.evaluateJavascript("if(window.aoVoltar)aoVoltar()", null)
    }
    override fun onDestroy() { if (inst === this) inst = null; super.onDestroy() }
    override fun onPause() {
        naFrente = false
        // Outro app vai abrir: a música ambiente sai para não tocar por cima dele.
        if (spotify && !Musica.abrindo) {
            Musica.tecla(this, "pause")
            val app = applicationContext
            android.os.Handler(mainLooper).postDelayed({ if (!naFrente && !Musica.abrindo) Musica.tecla(app, "cala") }, 600)
        }
        web.evaluateJavascript("if(window.aoSair)aoSair()", null)
        // Um instante para a página parar o rádio antes de dormir.
        web.postDelayed({ if (!naFrente) web.onPause() }, 300)
        super.onPause()
    }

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
                if (i != null) {
                    if (Musica.eh(pkg)) Musica.abrindo = true
                    try { startActivity(i) } catch (e: Exception) { Musica.abrindo = false }
                }
            }
        }

        @JavascriptInterface
        fun ip(): String = try {
            NetworkInterface.getNetworkInterfaces().toList()
                .flatMap { it.inetAddresses.toList() }
                .firstOrNull { !it.isLoopbackAddress && it is Inet4Address }
                ?.hostAddress ?: ""
        } catch (e: Exception) { "" }

        @JavascriptInterface fun spotify(sim: Boolean) { spotify = sim }
        @JavascriptInterface fun musicaAbre(link: String) { runOnUiThread { Musica.abre(this@MainActivity, "spotify", link) } }
        @JavascriptInterface fun musicaTroca(link: String) { runOnUiThread { Musica.troca(this@MainActivity, "spotify", link) } }
        @JavascriptInterface fun musicaMostra(link: String) { runOnUiThread { Musica.mostraApp(this@MainActivity, "spotify", link) } }
        @JavascriptInterface fun musicaTecla(cmd: String) { runOnUiThread { Musica.tecla(this@MainActivity, cmd) } }
        @JavascriptInterface fun musicaAtiva(): Boolean = Musica.ativa(this@MainActivity)
        @JavascriptInterface fun musicaEstado(s: String) { Server.inst?.musica = s }
        @JavascriptInterface fun settings() { runOnUiThread { Actions.android(this@MainActivity) } }
        @JavascriptInterface fun wifi() { runOnUiThread { Actions.wifi(this@MainActivity) } }
        @JavascriptInterface fun setDefault() { runOnUiThread { Actions.setDefault(this@MainActivity) } }
        @JavascriptInterface fun factory() { runOnUiThread { Actions.factory(this@MainActivity) } }
    }
}
