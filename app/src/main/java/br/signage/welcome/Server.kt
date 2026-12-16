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

    private fun page(name: String): Response = newFixedLengthResponse(
        Response.Status.OK, "text/html; charset=utf-8",
        ctx.assets.open(name).bufferedReader().readText()
    ).apply { addHeader("Cache-Control", "no-store") }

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
                uri == "/" || uri == "/panel" -> page("panel.html")
                uri == "/api/config" && session.method == Method.GET ->
                    json(if (cfgFile.exists()) cfgFile.readText() else "{}")
                uri == "/api/config" && session.method == Method.POST -> saveConfig(session)
                uri == "/api/upload" && session.method == Method.POST -> upload(session)
                uri == "/api/apps" -> json(apps().toString())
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
            val fis = FileInputStream(f)
            fis.skip(start)
            return newFixedLengthResponse(Response.Status.PARTIAL_CONTENT, mime, fis, end - start + 1)
                .apply {
                    addHeader("Content-Range", "bytes $start-$end/$len")
                    addHeader("Accept-Ranges", "bytes")
                }
        }
        return newFixedLengthResponse(Response.Status.OK, mime, FileInputStream(f), len)
            .apply { addHeader("Accept-Ranges", "bytes") }
    }
}
