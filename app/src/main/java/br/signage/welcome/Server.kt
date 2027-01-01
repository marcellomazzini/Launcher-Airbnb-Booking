package br.signage.welcome

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.webkit.MimeTypeMap
import fi.iki.elonen.NanoHTTPD
import fi.iki.elonen.NanoHTTPD.IHTTPSession
import fi.iki.elonen.NanoHTTPD.Method
import fi.iki.elonen.NanoHTTPD.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream

class Server(private val ctx: Context) : NanoHTTPD(8080) {
    private val media = File(ctx.filesDir, "media").also { it.mkdirs() }
    private val cfgFile = File(ctx.filesDir, "config.json")
    private val pinFile = File(ctx.filesDir, "pin.txt")
    private val tgFile = File(ctx.filesDir, "tg.json")
    @Volatile var musica = "{}"
    companion object { @Volatile var inst: Server? = null }
    init { inst = this }
    private var lastForgot = 0L
    @Volatile private var seen = 0
    private val tokens = HashSet<String>()
    private var fails = 0
    private var lockUntil = 0L

    private fun hash(p: String): String = java.security.MessageDigest.getInstance("SHA-256")
        .digest(("ws:$p").toByteArray()).joinToString("") { "%02x".format(it) }

    private fun pinSet() = pinFile.exists() && pinFile.readText().isNotBlank()

    // A própria TV (127.0.0.1) não precisa de PIN aqui; o PIN dela é pedido na tela.
    private fun authed(s: IHTTPSession): Boolean {
        if (!pinSet()) return true
        val ip = s.remoteIpAddress ?: ""
        if (ip == "127.0.0.1" || ip == "::1" || ip == "0:0:0:0:0:0:0:1") return true
        val t = s.headers["x-token"] ?: return false
        return synchronized(tokens) { tokens.contains(t) }
    }

    private fun brandJson(): JSONObject {
        val o = JSONObject()
        o.put("wall", "/lib/wallpaper.jpg")
        try {
            if (cfgFile.exists()) {
                val c = JSONObject(cfgFile.readText())
                o.put("logo", c.optString("logo"))
                o.put("brand", c.optString("brand"))
                val w = c.optJSONArray("wall")
                var u = if (w != null && w.length() > 0) w.optString(0) else ""
                if (Regex("\\.(mp4|webm|mkv|mov|m4v)(\\?.*)?$", RegexOption.IGNORE_CASE).containsMatchIn(u)) u = c.optString("wallThumb")
                if (u.isNotBlank()) o.put("wall", u)
            }
        } catch (e: Exception) {}
        return o
    }

    private fun denied(): Response = newFixedLengthResponse(
        Response.Status.UNAUTHORIZED, "application/json; charset=utf-8", "{\"error\":\"pin\"}")

    private fun body(s: IHTTPSession): JSONObject {
        val f = HashMap<String, String>()
        s.parseBody(f)
        return JSONObject(f["postData"] ?: "{}")
    }

    private fun login(s: IHTTPSession): Response {
        val now = System.currentTimeMillis()
        if (now < lockUntil) return newFixedLengthResponse(
            Response.Status.FORBIDDEN, "application/json; charset=utf-8", "{\"error\":\"lock\"}")
        val pin = body(s).optString("pin")
        if (!pinSet() || hash(pin) == pinFile.readText().trim()) {
            fails = 0
            val t = java.util.UUID.randomUUID().toString()
            synchronized(tokens) { tokens.add(t) }
            return json(JSONObject().put("token", t).toString())
        }
        fails++
        if (fails >= 5) { fails = 0; lockUntil = now + 30_000 }
        return denied()
    }

    private fun tgJson(): JSONObject = try { JSONObject(tgFile.readText()) } catch (e: Exception) { JSONObject() }
    private fun tgCfg(): Boolean { val j = tgJson(); return j.optString("token").isNotEmpty() && j.optString("chat").isNotEmpty() }
    private fun tgSet() = tgCfg()

    private fun saveTg(s: IHTTPSession): Response {
        val b = body(s)
        val cur = tgJson()
        for (k in listOf("token", "chat")) {
            val v = b.optString(k).trim()
            if (b.has(k) && v.isNotEmpty()) cur.put(k, v)
        }
        tgFile.writeText(cur.toString())
        return json("{\"ok\":true}")
    }

    private fun sendTg(text: String): String? {
        if (!tgCfg()) return "Telegram não configurado."
        return try {
            val j = tgJson()
            val u = java.net.URL("https://api.telegram.org/bot" + j.getString("token") + "/sendMessage")
            val c = u.openConnection() as java.net.HttpURLConnection
            c.connectTimeout = 8000; c.readTimeout = 8000; c.requestMethod = "POST"; c.doOutput = true
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            c.outputStream.use { it.write(JSONObject().put("chat_id", j.getString("chat")).put("text", text).toString().toByteArray(Charsets.UTF_8)) }
            if (c.responseCode in 200..299) null else "O Telegram recusou (confira token e chat ID)."
        } catch (e: Exception) { "Sem internet ou Telegram inacessível." }
    }

    private fun tgResult(err: String?): Response =
        if (err == null) json("{\"ok\":true}")
        else newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json; charset=utf-8",
            JSONObject().put("error", err).toString())

    // Esqueci o PIN: gera um PIN novo e manda só pelo Telegram (o antigo nunca fica legível).
    private fun forgot(): Response {
        val now = System.currentTimeMillis()
        if (!pinSet() || !tgSet()) return tgResult("Telegram não configurado.")
        if (now - lastForgot < 60_000) return tgResult("Aguarde 1 minuto para pedir de novo.")
        lastForgot = now
        val pin = "%04d".format(java.security.SecureRandom().nextInt(10000))
        val err = sendTg("Lembrete da senha da Tela de Boas Vindas da TV é: " + pin)
        if (err == null) { pinFile.writeText(hash(pin)); synchronized(tokens) { tokens.clear() } }
        return tgResult(err)
    }

    private fun setPin(s: IHTTPSession): Response {
        val pin = body(s).optString("pin")
        if (pin.isEmpty()) { pinFile.delete(); synchronized(tokens) { tokens.clear() } }
        else if (Regex("\\d{4}").matches(pin)) pinFile.writeText(hash(pin))
        else return newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json", "{\"error\":\"4 numeros\"}")
        return json("{\"ok\":true}")
    }

    private fun page(name: String): Response = newFixedLengthResponse(
        Response.Status.OK, "text/html; charset=utf-8",
        ctx.assets.open(name).bufferedReader().readText()
    ).apply { addHeader("Cache-Control", "no-store") }

    private fun script(name: String): Response = newFixedLengthResponse(
        Response.Status.OK, "application/javascript; charset=utf-8",
        ctx.assets.open(name).bufferedReader().readText()
    ).apply { addHeader("Cache-Control", "max-age=86400") }

    // Tradução da tela da TV via Google Tradutor (endpoint público, sem chave). Só texto curto.
    private fun translate(session: IHTTPSession): Response {
        val tl = (session.parms["tl"] ?: "").lowercase()
        val q = session.parms["q"] ?: ""
        if (!Regex("[a-z]{2}(-[a-z]{2,4})?").matches(tl) || q.isBlank() || q.length > 600)
            return newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json; charset=utf-8", "{\"error\":\"parametros\"}")
        return try {
            val u = java.net.URL("https://translate.googleapis.com/translate_a/single?client=gtx&sl=pt&dt=t&tl=" +
                java.net.URLEncoder.encode(tl, "UTF-8") + "&q=" + java.net.URLEncoder.encode(q, "UTF-8"))
            val c = u.openConnection() as java.net.HttpURLConnection
            c.connectTimeout = 8000; c.readTimeout = 8000
            c.setRequestProperty("User-Agent", "Mozilla/5.0")
            val body = c.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val arr = JSONArray(body).getJSONArray(0)
            val sb = StringBuilder()
            for (i in 0 until arr.length()) sb.append(arr.getJSONArray(i).optString(0, ""))
            json(JSONObject().put("t", sb.toString()).toString())
        } catch (e: Exception) {
            newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json; charset=utf-8", "{\"error\":\"sem internet\"}")
        }
    }

    private fun appVersion(): String = try {
        ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: "1.0"
    } catch (e: Exception) { "1.0" }

    private fun libAsset(name: String): Response {
        if (name.contains("..") || name.contains("\\") || name.isEmpty()) return notFound()
        return try {
            val mime = when (name.substringAfterLast('.', "").lowercase()) {
                "svg" -> "image/svg+xml"
                "png" -> "image/png"
                "webp" -> "image/webp"
                "json" -> "application/json; charset=utf-8"
                else -> "application/octet-stream"
            }
            newChunkedResponse(Response.Status.OK, mime, ctx.assets.open("lib/$name"))
                .apply { addHeader("Cache-Control", "max-age=3600") }
        } catch (e: Exception) { notFound() }
    }

    private fun mandaMusica(c: String): Response {
        val abre = Regex("(tocar|abrir):\\d{1,16}").matches(c)
        if (!abre && c !in listOf("play", "pause", "proxima", "anterior")) return notFound()
        val m = MainActivity.inst
        if (m == null || !m.naFrente) return newFixedLengthResponse(Response.Status.BAD_REQUEST, "application/json; charset=utf-8",
            "{\"error\":\"Deixe a tela inicial aberta na TV e toque de novo.\"}")
        m.js("if(window.musicaCmd)musicaCmd('$c')")
        return json("{\"ok\":true}")
    }

    private fun json(s: String): Response = newFixedLengthResponse(
        Response.Status.OK, "application/json; charset=utf-8", s
    ).apply { addHeader("Cache-Control", "no-store") }

    private fun notFound(): Response =
        newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "404")

    override fun serve(session: IHTTPSession): Response {
        val uri = session.uri
        return try {
            when {
                uri == "/tv" -> page("tv.html")
                uri == "/" || uri == "/panel" -> {
                    val ip = session.remoteIpAddress ?: ""
                    if (ip != "127.0.0.1" && ip != "::1" && ip != "0:0:0:0:0:0:0:1") seen++
                    page("panel.html")
                }
                uri == "/api/status" -> { Casa.acerta(ctx);
                    json(JSONObject().put("pinSet", pinSet()).put("tgSet", tgSet()).put("tgCfg", tgCfg()).put("seen", seen).put("auth", authed(session)).put("a11y", Actions.a11yEnabled(ctx)).put("fire", Musica.fire).put("pode", Casa.pode(ctx)).put("redir", if (Musica.fire) Casa.redirect(ctx) else 0).put("brand", brandJson()).toString()) }
                uri == "/api/login" && session.method == Method.POST -> login(session)
                uri == "/api/forgot" && session.method == Method.POST -> forgot()
                uri == "/api/tg" && session.method == Method.POST ->
                    if (authed(session)) saveTg(session) else denied()
                uri == "/api/tgtest" && session.method == Method.POST ->
                    if (authed(session)) tgResult(sendTg("Teste da Tela de Boas-Vindas: O Telegram está funcionando.")) else denied()
                uri == "/api/pin" && session.method == Method.POST ->
                    if (authed(session)) setPin(session) else denied()
                uri == "/api/config" && session.method == Method.GET ->
                    if (authed(session)) json(if (cfgFile.exists()) cfgFile.readText() else "{}") else denied()
                uri == "/api/config" && session.method == Method.POST ->
                    if (authed(session)) saveConfig(session) else denied()
                uri == "/api/upload" && session.method == Method.POST ->
                    if (authed(session)) upload(session) else denied()
                uri == "/qrcode.js" -> script("qrcode.js")
                uri.startsWith("/lib/") -> libAsset(uri.removePrefix("/lib/"))
                uri == "/api/tr" -> translate(session)
                uri == "/api/update" && session.method == Method.POST ->
                    if (authed(session)) { Updater.start(ctx); json("{\"ok\":true}") } else denied()
                uri == "/api/updatestatus" ->
                    if (authed(session)) json(JSONObject().put("state", Updater.state).put("pct", Updater.pct).put("msg", Updater.msg).toString()) else denied()
                uri == "/api/version" -> json(JSONObject().put("v", appVersion()).toString())
                uri == "/api/default" && session.method == Method.POST && !authed(session) -> denied()
                uri == "/api/default" && session.method == Method.POST -> {
                    session.parseBody(HashMap())
                    when (session.parms["do"]) {
                        "set" -> Actions.setDefault(ctx)
                        "factory" -> Actions.factory(ctx)
                        "a11y" -> Actions.accessibility(ctx)
                        "redirect" -> ctx.packageManager.let { it.getLeanbackLaunchIntentForPackage(Casa.REDIRECT) ?: it.getLaunchIntentForPackage(Casa.REDIRECT) }
                            ?.let { ctx.startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                        "cobrir" -> Musica.permite(MainActivity.inst ?: ctx)
                    }
                    json("{\"ok\":true}")
                }
                uri == "/api/radio" -> Links.radio(session.parms["l"] ?: "").let { som ->
                    if (som.isEmpty()) notFound() else newFixedLengthResponse(Response.Status.TEMPORARY_REDIRECT, "text/plain", "")
                        .apply { addHeader("Location", som); addHeader("Cache-Control", "no-store") } }
                uri == "/api/musica" && session.method == Method.GET -> json(Musica.estado(ctx, musica))
                uri == "/api/musica" && !authed(session) -> denied()
                uri == "/api/musica" -> mandaMusica(body(session).optString("cmd"))
                uri == "/api/musica/link" && session.method == Method.POST && !authed(session) -> denied()
                uri == "/api/musica/link" && session.method == Method.POST ->
                    json(JSONObject().put("link", Musica.linkInteiro(body(session).optString("link"))).toString())
                uri == "/api/apps" -> if (authed(session)) json(apps().toString()) else denied()
                uri == "/api/appicon" -> appIcon(session.parms["pkg"] ?: "")
                uri.startsWith("/media/") -> file(uri.removePrefix("/media/"), session.headers["range"])
                else -> notFound()
            }
        } catch (e: Exception) {
            newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "text/plain", e.toString())
        }
    }

    private fun saveConfig(s: IHTTPSession): Response {
        val f = HashMap<String, String>()
        s.parseBody(f)
        val text = f["postData"] ?: "{}"
        JSONObject(text) // valida
        cfgFile.writeText(text)
        Casa.acerta(ctx)
        // limpa arquivos que não são mais usados (ignora os enviados há menos de 10 min)
        media.listFiles()?.forEach {
            if (!text.contains(it.name) && System.currentTimeMillis() - it.lastModified() > 600_000) it.delete()
        }
        return json("{\"ok\":true}")
    }

    private fun upload(s: IHTTPSession): Response {
        val f = HashMap<String, String>()
        s.parseBody(f)
        val tmp = f["file"] ?: return json("{\"error\":\"sem arquivo\"}")
        val slot = (s.parms["slot"] ?: "file").replace(Regex("[^a-z0-9]"), "")
        val ext = File(s.parms["file"] ?: "").extension.lowercase().ifEmpty { "bin" }.take(5)
        val name = "$slot-${System.currentTimeMillis()}.$ext"
        File(tmp).copyTo(File(media, name), true)
        return json(JSONObject().put("url", "/media/$name").toString())
    }

    private fun apps(): JSONArray {
        val pm = ctx.packageManager
        val seen = HashSet<String>()
        val out = JSONArray()
        for (cat in listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)) {
            val i = Intent(Intent.ACTION_MAIN).addCategory(cat)
            for (r in pm.queryIntentActivities(i, 0)) {
                val p = r.activityInfo.packageName
                if (p != ctx.packageName && seen.add(p)) {
                    out.put(JSONObject().put("pkg", p).put("name", r.loadLabel(pm).toString()))
                }
            }
        }
        return out
    }

    private fun appIcon(pkg: String): Response {
        val d = ctx.packageManager.getApplicationIcon(pkg)
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        d.setBounds(0, 0, size, size)
        d.draw(Canvas(bmp))
        val o = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, o)
        val bytes = o.toByteArray()
        return newFixedLengthResponse(Response.Status.OK, "image/png", bytes.inputStream(), bytes.size.toLong())
            .apply { addHeader("Cache-Control", "max-age=3600") }
    }

    private fun file(n: String, range: String?): Response {
        val f = File(media, File(n).name)
        if (!f.exists()) return notFound()
        val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(f.extension.lowercase())
            ?: "application/octet-stream"
        val len = f.length()
        if (range != null && range.startsWith("bytes=")) {
            val p = range.removePrefix("bytes=").split("-")
            val start = p[0].toLongOrNull() ?: 0L
            val end = (p.getOrNull(1)?.toLongOrNull() ?: (len - 1)).coerceAtMost(len - 1)
            if (start > end) return newFixedLengthResponse(
                Response.Status.RANGE_NOT_SATISFIABLE, "text/plain", ""
            ).apply { addHeader("Content-Range", "bytes */$len") }
            val fis = java.io.BufferedInputStream(FileInputStream(f), 262144)
            fis.skip(start)
            return newFixedLengthResponse(Response.Status.PARTIAL_CONTENT, mime, fis, end - start + 1)
                .apply {
                    addHeader("Content-Range", "bytes $start-$end/$len")
                    addHeader("Accept-Ranges", "bytes")
                }
        }
        return newFixedLengthResponse(Response.Status.OK, mime, java.io.BufferedInputStream(FileInputStream(f), 262144), len)
            .apply { addHeader("Accept-Ranges", "bytes") }
    }
}
