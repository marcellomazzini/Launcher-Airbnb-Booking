package br.signage.welcome

import android.content.Context
import android.content.Intent
import android.provider.Settings

object Actions {
    private fun go(ctx: Context, i: Intent) {
        try { ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (e: Exception) { }
    }

    /** Abre a escolha de tela inicial do Android para tornar este launcher o padrão. */
    fun setDefault(ctx: Context) {
        try {
            ctx.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            go(ctx, Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME))
        }
    }

    /** Tira este launcher como padrão e abre o launcher original da TV. */
    @Suppress("DEPRECATION")
    fun factory(ctx: Context) {
        val pm = ctx.packageManager
        try { pm.clearPackagePreferredActivities(ctx.packageName) } catch (e: Exception) { }
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val other = pm.queryIntentActivities(home, 0).map { it.activityInfo }
            .firstOrNull { it.packageName != ctx.packageName }
        if (other != null) {
            go(ctx, Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                .setClassName(other.packageName, other.name))
        } else {
            setDefault(ctx)
        }
    }

    fun wifi(ctx: Context) = go(ctx, Intent(Settings.ACTION_WIFI_SETTINGS))
    fun bluetooth(ctx: Context) = go(ctx, Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    fun android(ctx: Context) = go(ctx, Intent(Settings.ACTION_SETTINGS))
}
