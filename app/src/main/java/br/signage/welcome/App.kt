package br.signage.welcome

import android.app.Application
import fi.iki.elonen.NanoHTTPD

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        try { Ligou.vigia(this); Casa.acerta(this) } catch (e: Exception) { }
        try {
            Server(this).start(NanoHTTPD.SOCKET_READ_TIMEOUT, false)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
