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
    val coverUrl: String? = null
)

object OpenLibrary {
    private const val USER_AGENT = "BookmarksApp/0.1 (personal project; contact: your-email@example.com)"

    suspend fun search(query: String): Result<List<SearchResult>> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = URL(
                "https://openlibrary.org/search.json?q=$encoded&limit=20" +
                        "&fields=key,title,author_name,number_of_pages_median,subject,isbn,cover_i"
            )
            val conn = url.openConnection() as HttpURLConnection
            conn.setRequestProperty("User-Agent", USER_AGENT)
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000
            try {
                if (conn.responseCode != 200) error("HTTP ${conn.responseCode}")
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                parse(body)
            } finally {
                conn.disconnect()
            }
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
                } else null
            )
        }
    }
}