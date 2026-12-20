package com.example.model

data class Bookmark(
    val id: String = "",
    val userId: String = "",
    val surahId: Int = 0,
    val surahName: String = "",
    val ayahNumber: Int = 0,
    val ayahText: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val pageNumber: Int = 0,
    val note: String = "",
    val isPageBookmark: Boolean = false
)
