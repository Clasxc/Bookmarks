package com.clasxc.bookmarks.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val isbn: String? = null,
    val title: String,
    val author: String? = null,
    val coverPath: String? = null,
    val totalPages: Int? = null,
    val genre: String = "Other",
    val rawSubjects: String = "",
    val description: String? = null,
    val source: String = "MANUAL",

)
