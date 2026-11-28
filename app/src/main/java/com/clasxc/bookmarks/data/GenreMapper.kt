package com.clasxc.bookmarks.data

object GenreMapper {
    val GENRES = listOf(
        "Literary Fiction",
        "Sci-Fi & Fantasy",
        "Mystery & Thriller",
        "Non-Fiction",
        "History & Biography",
        "Philosophy & Essays",
        "Science & Tech",
        "Classics"
    )

    fun map(subjects: List<String>): String {
        val j = subjects.joinToString(" ").lowercase()
        return when {
            j.contains("fantasy") || j.contains("science fiction") || j.contains("sci-fi") -> "Sci-Fi & Fantasy"
            j.contains("mystery") || j.contains("thriller") || j.contains("detective") || j.contains("crime") -> "Mystery & Thriller"
            j.contains("philosophy") || j.contains("stoicism") || j.contains("essay") -> "Philosophy & Essays"
            j.contains("history") || j.contains("biography") || j.contains("memoir") -> "History & Biography"
            j.contains("science") || j.contains("technology") || j.contains("programming") || j.contains("systems") -> "Science & Tech"
            j.contains("classic") || j.contains("19th century") || j.contains("russian") -> "Classics"
            j.contains("nonfiction") || j.contains("non-fiction") || j.contains("psychology") -> "Non-Fiction"
            else -> "Literary Fiction"
        }
    }
}