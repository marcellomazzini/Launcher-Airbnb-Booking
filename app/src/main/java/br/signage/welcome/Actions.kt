package br.signage.welcome

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast

object Actions {
    private fun first(ctx: Context, vararg list: Intent): Boolean {
        for (i in list) {
            try {
                ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return true
            } catch (e: Exception) { }
        }
        return false
    }

    private fun tv(cls: String) = Intent().setComponent(ComponentName("com.android.tv.settings", cls))
    private fun amz(cls: String) = Intent().setComponent(ComponentName("com.amazon.tv.launcher", cls))
    private fun amzSettings(cls: String) = Intent().setComponent(ComponentName("com.amazon.tv.settings.v2", cls))
    private fun amzOld(cls: String) = Intent().setComponent(ComponentName("com.amazon.tv.settings", cls))

    /** Abre a escolha da tela inicial do Android (Apps padrão). */
    fun homeSettings(ctx: Context) {
        val ok = first(
            ctx,
            Intent(Settings.ACTION_HOME_SETTINGS),
            Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        )
        if (!ok) toast(ctx, "Abra Configurações, Apps, Apps padrão e Tela inicial")
    }

    /** Pede ao Android para tornar este launcher o padrão. */
    fun setDefault(ctx: Context) {
        val a = MainActivity.inst
        if (a != null) a.runOnUiThread { a.requestHome() } else homeSettings(ctx)
    }

    /** Abre a tela de Acessibilidade para ligar o serviço que mantém este launcher na frente (Fire TV). */
    fun accessibility(ctx: Context) {
        if (!first(ctx, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS),
                amzSettings("com.amazon.tv.settings.v2.accessibility.AccessibilitySettingsActivity"),
                Intent(Settings.ACTION_SETTINGS)))
            toast(ctx, "Abra Configurações, Acessibilidade e ative Tela de Boas-Vindas")
    }

    fun a11yEnabled(ctx: Context): Boolean = try {
        val v = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: ""
        v.split(':').any { it.startsWith(ctx.packageName + "/") && it.contains("HomeKeeper") }
    } catch (e: Exception) { false }

    /** Volta ao launcher de fábrica: libera a escolha e abre a tela de seleção do Android. */
    @Suppress("DEPRECATION")
    fun factory(ctx: Context) {
        try { ctx.packageManager.clearPackagePreferredActivities(ctx.packageName) } catch (e: Exception) { }
        homeSettings(ctx)
        toast(ctx, "Escolha o launcher original da TV na lista. Se não abrir: Configurações, Apps, Apps padrão e Tela inicial")
    }

    fun toast(ctx: Context, msg: String) {
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            Toast.makeText(ctx.applicationContext, msg, Toast.LENGTH_LONG).show()
        }
    }

    fun wifi(ctx: Context) {
        if (!first(ctx, Intent(Settings.ACTION_WIFI_SETTINGS),
                tv("com.android.tv.settings.connectivity.NetworkActivity"),
                amzSettings("com.amazon.tv.settings.v2.tv.network.NetworkActivity"),
                amzOld("com.amazon.tv.settings.tv.network.NetworkActivity"),
                Intent(Settings.ACTION_SETTINGS)))
            toast(ctx, "Não foi possível abrir o Wi-Fi")
    }

    fun android(ctx: Context) {
        if (!first(ctx, Intent(Settings.ACTION_SETTINGS), tv("com.android.tv.settings.MainSettings"),
                amzSettings("com.amazon.tv.settings.v2.tv.MainSettingsActivity"),
                amzOld("com.amazon.tv.settings.tv.TvSettingsActivity"),
                Intent("android.settings.SETTINGS")))
            toast(ctx, "Não foi possível abrir as configurações")
    }
}
