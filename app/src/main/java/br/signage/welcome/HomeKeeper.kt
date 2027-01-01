package br.signage.welcome

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

/**
 * Fire OS não deixa escolher outro launcher como padrão. Este serviço percebe quando a
 * tela inicial da Amazon aparece e abre este launcher por cima. Quando o usuário vem das
 * Configurações, espera um pouco para não bloquear o acesso a elas.
 */
class HomeKeeper : AccessibilityService() {
    private val h = Handler(Looper.getMainLooper())
    private var lastSettingsAt = 0L
    private var lastOpenAt = 0L

    private val amazon = setOf("com.amazon.tv.launcher", "com.amazon.firelauncher")
    private val settings = setOf(
        "com.amazon.tv.settings.v2", "com.amazon.tv.settings",
        "com.android.tv.settings", "com.android.settings"
    )

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        if (e == null || e.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        // Com o Home Redirect instalado, ele cuida do botão Home: este serviço fica quieto para não disputar.
        if (!Casa.opcao(this, "casa") || Casa.redirect(this) != 0) return
        val pkg = e.packageName?.toString() ?: return
        val now = System.currentTimeMillis()
        if (pkg in settings) { lastSettingsAt = now; return }
        if (pkg !in amazon) return
        if (now - lastOpenAt < 1500) return
        val delay = if (now - lastSettingsAt < 4000) 600L else 0L
        h.postDelayed({ openHome() }, delay)
    }

    private fun openHome() {
        try {
            val top = rootInActiveWindow?.packageName?.toString()
            if (top != null && top !in amazon) return
            lastOpenAt = System.currentTimeMillis()
            startActivity(
                Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            )
        } catch (e: Exception) { }
    }

    override fun onInterrupt() { }
}
