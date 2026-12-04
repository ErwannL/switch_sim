package com.test.simswitch.update

import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** Dernière version publiée sur GitHub. */
data class ReleaseInfo(val version: String, val apkUrl: String?, val pageUrl: String)

/**
 * Vérifie la dernière release GitHub et télécharge l'APK.
 * Les appels réseau sont bloquants : à lancer hors du thread principal.
 */
object UpdateChecker {
    const val REPO = "ErwannL/switch_sim"
    private const val API = "https://api.github.com/repos/$REPO/releases/latest"

    fun fetchLatest(): ReleaseInfo {
        val conn = (URL(API).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000; readTimeout = 10_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "SimSwitch-Updater")
        }
        try {
            if (conn.responseCode != 200) throw IllegalStateException("GitHub a répondu ${conn.responseCode}")
            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val assets = json.optJSONArray("assets")
            var apk: String? = null
            if (assets != null) for (i in 0 until assets.length()) {
                val a = assets.getJSONObject(i)
                if (a.optString("name").endsWith(".apk", ignoreCase = true)) {
                    apk = a.optString("browser_download_url"); break
                }
            }
            return ReleaseInfo(
                version = json.getString("tag_name").trim().removePrefix("v").removePrefix("V"),
                apkUrl = apk,
                pageUrl = json.optString("html_url", "https://github.com/$REPO/releases/latest")
            )
        } finally { conn.disconnect() }
    }

    /** Télécharge l'APK (en suivant les redirections) ; onProgress reçoit 0..100 ou -1 si inconnu. */
    fun download(url: String, dest: File, onProgress: (Int) -> Unit) {
        var current = url
        var redirects = 0
        val conn: HttpURLConnection
        while (true) {
            val c = (URL(current).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000; readTimeout = 30_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "SimSwitch-Updater")
            }
            val code = c.responseCode
            if (code in 300..399) {
                val loc = c.getHeaderField("Location")
                c.disconnect()
                if (loc == null || ++redirects > 5) throw IllegalStateException("Redirection invalide")
                current = URL(URL(current), loc).toString()
                if (!current.startsWith("https://")) throw IllegalStateException("Redirection non sécurisée")
                continue
            }
            if (code != 200) { c.disconnect(); throw IllegalStateException("erreur HTTP $code") }
            conn = c
            break
        }
        try {
            val total = conn.contentLengthLong
            dest.parentFile?.mkdirs()
            conn.inputStream.use { input ->
                dest.outputStream().use { out ->
                    val buf = ByteArray(16 * 1024); var done = 0L; var last = -2
                    while (true) {
                        val n = input.read(buf); if (n < 0) break
                        out.write(buf, 0, n); done += n
                        val p = if (total > 0) (done * 100 / total).toInt() else -1
                        if (p != last) { last = p; onProgress(p) }
                    }
                }
            }
        } finally { conn.disconnect() }
    }

    /** Compare "3.10.0" et "3.9" : >0 si a est plus récent que b. */
    fun compareVersions(a: String, b: String): Int {
        fun parts(v: String) = v.trim().removePrefix("v").removePrefix("V")
            .split('.', '-', '+').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val pa = parts(a); val pb = parts(b)
        for (i in 0 until maxOf(pa.size, pb.size)) {
            val c = (pa.getOrElse(i) { 0 }).compareTo(pb.getOrElse(i) { 0 })
            if (c != 0) return c
        }
        return 0
    }
}
