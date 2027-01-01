package br.signage.welcome

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import org.json.JSONObject
import java.io.File

/**
 * Botão Home e abrir ao ligar na Fire TV. A Fire OS não aceita outro launcher como padrão.
 * Com a permissão WRITE_SECURE_SETTINGS (dada uma vez por ADB), o painel liga e desliga sozinho
 * o serviço de acessibilidade HomeKeeper, sem mexer nos outros serviços.
 */
object Casa {
    private const val PERMISSAO = "android.permission.WRITE_SECURE_SETTINGS"

    /** Opção do painel, ligada quando ainda não foi escolhida. */
    fun opcao(c: Context, k: String): Boolean = try {
        JSONObject(File(c.filesDir, "config.json").readText()).optBoolean(k, true)
    } catch (e: Exception) { true }

    private fun nome(c: Context) = ComponentName(c, HomeKeeper::class.java)
    private fun lista(c: Context): List<String> =
        (Settings.Secure.getString(c.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: "").split(':').filter { it.isNotBlank() }
    private fun ehNosso(c: Context, s: String) = ComponentName.unflattenFromString(s) == nome(c)

    const val REDIRECT = "app.homeredirect.tv"
    /** 0: o Home Redirect não está instalado. 1: instalado, mas desligado. 2: ligado. */
    fun redirect(c: Context): Int = try {
        c.packageManager.getPackageInfo(REDIRECT, 0)
        if (lista(c).any { it.startsWith("$REDIRECT/") }) 2 else 1
    } catch (e: Exception) { 0 }

    fun pode(c: Context) = c.checkSelfPermission(PERMISSAO) == PackageManager.PERMISSION_GRANTED
    fun ligado(c: Context): Boolean = try { lista(c).any { ehNosso(c, it) } } catch (e: Exception) { false }

    @Synchronized fun acerta(c: Context) {
        if (!Musica.fire || !pode(c)) return
        try {
            val quer = opcao(c, "casa") && redirect(c) == 0; val l = lista(c)
            if (quer == l.any { ehNosso(c, it) }) return
            val nova = l.filter { !ehNosso(c, it) } + (if (quer) listOf(nome(c).flattenToString()) else emptyList())
            Settings.Secure.putString(c.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, nova.joinToString(":"))
            if (nova.isNotEmpty()) Settings.Secure.putInt(c.contentResolver, Settings.Secure.ACCESSIBILITY_ENABLED, 1)
        } catch (e: Exception) { }
    }
}

/** Abre o launcher quando a Fire TV liga ou acorda. */
object Ligou {
    private fun quer(c: Context) = Musica.fire && Casa.opcao(c, "ligar")

    /** Tenta de novo depois, porque a tela da Amazon pode aparecer por cima na primeira vez. */
    fun abre(c: Context) {
        val app = c.applicationContext
        if (!quer(app)) return
        val h = Handler(Looper.getMainLooper())
        for (t in longArrayOf(2000, 12000)) h.postDelayed({ traz(app) }, t)
    }

    fun traz(c: Context) {
        if (MainActivity.inst?.naFrente != true) try {
            c.applicationContext.startActivity(Intent(c, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT))
        } catch (e: Exception) { }
    }

    fun vigia(c: Context) {
        if (!Musica.fire) return
        c.registerReceiver(object : BroadcastReceiver() {
            override fun onReceive(x: Context, i: Intent) { abre(x) }
        }, IntentFilter(Intent.ACTION_SCREEN_ON))
    }
}

class LigouReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) { Casa.acerta(c); Ligou.abre(c) }
}
