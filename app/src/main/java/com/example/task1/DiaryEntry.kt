package com.example.task1

data class DiaryEntry(
    val fileName: String,
    val title: String,
    val preview: String,
    val fullText: String,
    val timestamp: Long
)