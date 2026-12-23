package br.signage.welcome

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.provider.Settings
import java.net.HttpURLConnection
import java.net.URL

// Atualização do próprio app: baixa o APK da release "Atualizado" do GitHub e abre o instalador do Android.
// Só funciona porque o APK novo é assinado com a mesma chave. O Android sempre pede a confirmação na TV.
object Updater {
    const val APK_URL = "https://github.com/marcellomazzini/Launcher-Airbnb-Booking/releases/download/Atualizado/tela-de-boas-vindas.apk"
    private const val ACTION = "br.signage.welcome.UPDATE_RESULT"

    @Volatile var state = "idle"   // idle | baixando | permissao | confirmar | erro
    @Volatile var pct = 0
    @Volatile var msg = ""
    @Volatile private var running = false
    private var receiver: BroadcastReceiver? = null

    fun start(ctx: Context): Boolean {
        if (running) return false
        if (Build.VERSION.SDK_INT >= 26 && !ctx.packageManager.canRequestPackageInstalls()) {
            state = "permissao"
            msg = "Na TV, permita instalar apps desta tela e toque em Atualizar de novo."
            try {
                ctx.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + ctx.packageName))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (e: Exception) { }
            return true
        }
        running = true; state = "baixando"; pct = 0; msg = ""
        Thread { try { run(ctx.applicationContext) } catch (e: Exception) {
            state = "erro"; msg = "Falhou: " + (e.message ?: e.javaClass.simpleName)
        } finally { running = false } }.start()
        return true
    }

    private fun run(ctx: Context) {
        val c = URL(APK_URL).openConnection() as HttpURLConnection
        c.connectTimeout = 15000; c.readTimeout = 30000
        c.instanceFollowRedirects = true
        if (c.responseCode != 200) throw Exception("GitHub respondeu " + c.responseCode)
        val total = c.contentLength.toLong()
        val inst = ctx.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
        params.setAppPackageName(ctx.packageName)
        val id = inst.createSession(params)
        val ses = inst.openSession(id)
        try {
            ses.openWrite("tela-de-boas-vindas.apk", 0, if (total > 0) total else -1).use { out ->
                c.inputStream.use { inp ->
                    val buf = ByteArray(64 * 1024)
                    var done = 0L
                    while (true) {
                        val n = inp.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n); done += n
                        if (total > 0) pct = (done * 100 / total).toInt()
                    }
                }
                ses.fsync(out)
            }
            register(ctx)
            var flags = PendingIntent.FLAG_UPDATE_CURRENT
            if (Build.VERSION.SDK_INT >= 31) flags = flags or PendingIntent.FLAG_MUTABLE
            val pi = PendingIntent.getBroadcast(ctx, id, Intent(ACTION).setPackage(ctx.packageName), flags)
            pct = 100; state = "confirmar"; msg = "Confirme a instalação na tela da TV."
            ses.commit(pi.intentSender)
        } catch (e: Exception) {
            try { ses.abandon() } catch (x: Exception) { }
            throw e
        } finally { try { ses.close() } catch (x: Exception) { } }
    }

    private fun register(ctx: Context) {
        if (receiver != null) return
        val r = object : BroadcastReceiver() {
            override fun onReceive(c: Context, i: Intent) {
                val st = i.getIntExtra(PackageInstaller.EXTRA_STATUS, -1)
                when (st) {
                    PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                        @Suppress("DEPRECATION")
                        val conf = i.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
                        if (conf != null) {
                            conf.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            try { c.startActivity(conf) } catch (e: Exception) {
                                state = "erro"; msg = "Não consegui abrir o instalador."
                            }
                        }
                    }
                    PackageInstaller.STATUS_SUCCESS -> { state = "idle"; msg = "" }
                    else -> {
                        state = "erro"
                        msg = i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE) ?: "Instalação cancelada."
                    }
                }
            }
        }
        val f = IntentFilter(ACTION)
        if (Build.VERSION.SDK_INT >= 33) ctx.registerReceiver(r, f, Context.RECEIVER_NOT_EXPORTED)
        else ctx.registerReceiver(r, f)
        receiver = r
    }
}
