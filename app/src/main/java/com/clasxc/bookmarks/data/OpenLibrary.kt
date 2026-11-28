package com.clasxc.bookmarks.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class SearchResult(
    val key: String,
    val title: String,
    val author: String?,
    val totalPages: Int?,
    val subjects: List<String>,
    val isbn: String?,
    val coverUrl: String? = null,
    val workKey: String? = null
)

object OpenLibrary {
    // Replace the email with your own, as Open Library asks clients to identify themselves.
    private const val USER_AGENT = "BookmarksApp/0.1 (personal project; contact: your-email@example.com)"
    private const val FIELDS = "key,title,author_name,number_of_pages_median,subject,isbn,cover_i"

    suspend fun search(query: String): Result<List<SearchResult>> =
        runSearch("https://openlibrary.org/search.json?q=${enc(query)}&limit=20&fields=$FIELDS")

    suspend fun searchBySubject(subject: String): Result<List<SearchResult>> =
        runSearch("https://openlibrary.org/search.json?subject=${enc(subject)}&limit=20&fields=$FIELDS")

    private fun enc(s: String): String = URLEncoder.encode(s, "UTF-8")

    private suspend fun runSearch(url: String): Result<List<SearchResult>> = withContext(Dispatchers.IO) {
        val result = runCatching {
            val conn = URL(url).openConnection() as HttpURLConnection
            conn.setRequestProperty("User-Agent", USER_AGENT)
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000
            try {
                if (conn.responseCode != 200) error("HTTP ${conn.responseCode}")
                parse(conn.inputStream.bufferedReader().use { it.readText() })
            } finally {
                conn.disconnect()
            }
        }
        ConnectionMonitor.reportApi(result.isSuccess)
        result
    }

    suspend fun fetchDescription(workKey: String): String? = withContext(Dispatchers.IO) {
        try {
            val conn = URL("https://openlibrary.org$workKey.json").openConnection() as HttpURLConnection
            conn.setRequestProperty("User-Agent", USER_AGENT)
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000
            try {
                if (conn.responseCode != 200) {
                    ConnectionMonitor.reportApi(false)
                    return@withContext null
                }
                val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                ConnectionMonitor.reportApi(true)
                val text = when (val d = json.opt("description")) {
                    is String -> d
                    is JSONObject -> d.optString("value", null)
                    else -> null
                }
                text?.trim()?.ifBlank { null }
            } finally {
                conn.disconnect()
            }
        } catch (e: Exception) {
            ConnectionMonitor.reportApi(false)
            null
        }
    }

    private fun parse(body: String): List<SearchResult> {
        val docs = JSONObject(body).getJSONArray("docs")
        return List(docs.length()) { i ->
            val d = docs.getJSONObject(i)
            SearchResult(
                key = d.optString("key"),
                title = d.optString("title", "Untitled"),
                author = d.optJSONArray("author_name")?.optString(0)?.takeIf { it.isNotBlank() },
                totalPages = if (d.has("number_of_pages_median")) d.getInt("number_of_pages_median") else null,
                subjects = d.optJSONArray("subject")?.let { arr ->
                    List(minOf(arr.length(), 30)) { arr.getString(it) }
                } ?: emptyList(),
                isbn = d.optJSONArray("isbn")?.optString(0)?.takeIf { it.isNotBlank() },
                coverUrl = if (d.has("cover_i")) {
                    "https://covers.openlibrary.org/b/id/${d.getInt("cover_i")}-M.jpg"
                } else null,
                workKey = d.optString("key").ifBlank { null }
            )
        }
    }
}