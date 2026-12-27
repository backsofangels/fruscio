package com.fruscio.reader.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** New releases on GitHub. Only for a Fruscio on its own: with the launcher installed, updates are its job. */
object Releases {
    private const val LAUNCHER_PACKAGE = "com.fruscio.launcher"
    private const val LATEST = "https://api.github.com/repos/backsofangels/fruscio/releases/latest"
    private const val PAGE = "https://github.com/backsofangels/fruscio/releases/latest"
    private const val NIGHTLY = "https://api.github.com/repos/backsofangels/fruscio/releases/tags/nightly"
    private const val NIGHTLY_PAGE = "https://github.com/backsofangels/fruscio/releases/tag/nightly"

    fun hasLauncher(context: Context): Boolean =
        runCatching { context.packageManager.getPackageInfo(LAUNCHER_PACKAGE, 0) }.isSuccess

    fun pageIntent(page: String = PAGE) = Intent(Intent.ACTION_VIEW, Uri.parse(page)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    /** A build worth announcing: what to call it and where to download it. */
    data class Update(val version: String, val page: String)

    /**
     * The latest release if it is newer than the installed one; else, with [nightly], the nightly build if its
     * versionCode is higher. A newer stable comes first. Blocking; throws offline.
     */
    @Suppress("DEPRECATION") // longVersionCode needs API 28
    fun newVersion(context: Context, nightly: Boolean): Update? {
        val installed = context.packageManager.getPackageInfo(context.packageName, 0)
        val tag = get(LATEST)!!.getString("tag_name")
        if (isNewer(tag, installed.versionName ?: return null)) return Update(tag.removePrefix("v"), PAGE)
        if (!nightly) return null
        val release = get(NIGHTLY) ?: return null // none published, or being replaced right now
        val assets = release.getJSONArray("assets")
        val code = (0 until assets.length()).firstNotNullOfOrNull { nightlyCode(assets.getJSONObject(it).getString("name")) }
        if (code == null || code <= installed.versionCode) return null
        // The release is called "Nightly <versionName>".
        return Update(release.getString("name").removePrefix("Nightly "), NIGHTLY_PAGE)
    }

    /** versionCode of a nightly APK, from its name ("Fruscio-nightly-100034.apk"); null for any other file. */
    fun nightlyCode(name: String): Int? =
        Regex("""Fruscio-nightly-(\d{1,9})\.apk""").matchEntire(name)?.groupValues?.get(1)?.toInt()

    /** The JSON of a release; null when GitHub has none there (404). */
    private fun get(url: String): JSONObject? {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 10_000
        connection.readTimeout = 30_000
        connection.setRequestProperty("User-Agent", "fruscio")
        return try {
            if (connection.responseCode == HttpURLConnection.HTTP_NOT_FOUND && url == NIGHTLY) null
            else JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        } finally {
            connection.disconnect()
        }
    }

    /** Compares the numeric part of two versions ("v1.2.0-alpha-3" counts as 1.2.0). Unreadable is not newer. */
    fun isNewer(remote: String, installed: String): Boolean {
        fun numbers(v: String) = v.removePrefix("v").substringBefore('-').split('.').map { it.toIntOrNull() }
        val a = numbers(remote)
        val b = numbers(installed)
        if (null in a || null in b) return false
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrNull(i) ?: 0
            val y = b.getOrNull(i) ?: 0
            if (x != y) return x > y
        }
        return false
    }
}
