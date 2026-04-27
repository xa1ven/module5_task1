package com.example.zad5_1

import android.content.Context
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DiaryViewModel : ViewModel() {

    private val _entries = MutableStateFlow<List<DiaryEntry>>(emptyList())
    val entries: StateFlow<List<DiaryEntry>> = _entries

    fun loadEntries(context: Context) {
        val files = context.filesDir.listFiles { f -> f.extension == "txt" } ?: return
        val loaded = files
            .sortedByDescending { it.nameWithoutExtension.substringBefore("_").toLongOrNull() ?: 0L }
            .map { file ->
                val text = file.readText()
                val lines = text.lines()
                val title = if (lines.size > 1 && lines[0].startsWith("TITLE:")) {
                    lines[0].removePrefix("TITLE:").trim()
                } else ""
                val body = if (title.isNotEmpty()) lines.drop(1).joinToString("\n") else text
                DiaryEntry(
                    fileName = file.name,
                    title = title,
                    preview = body.take(40),
                    fullText = body,
                    timestamp = file.nameWithoutExtension.substringBefore("_").toLongOrNull() ?: 0L
                )
            }
        _entries.value = loaded
    }

    fun saveEntry(context: Context, title: String, text: String) {
        val timestamp = System.currentTimeMillis()
        val safeName = title.take(30).replace(Regex("[^a-zA-Zа-яА-Я0-9]"), "_")
        val fileName = if (title.isNotBlank()) "${timestamp}_${safeName}.txt" else "${timestamp}.txt"
        val file = File(context.filesDir, fileName)
        val content = if (title.isNotBlank()) "TITLE:$title\n$text" else text
        file.writeText(content)

        val newEntry = DiaryEntry(
            fileName = fileName,
            title = title,
            preview = text.take(40),
            fullText = text,
            timestamp = timestamp
        )
        _entries.value = listOf(newEntry) + _entries.value
    }

    fun updateEntry(context: Context, fileName: String, title: String, text: String) {
        val file = File(context.filesDir, fileName)
        val content = if (title.isNotBlank()) "TITLE:$title\n$text" else text
        file.writeText(content)

        _entries.value = _entries.value.map { entry ->
            if (entry.fileName == fileName) entry.copy(title = title, preview = text.take(40), fullText = text)
            else entry
        }
    }

    fun deleteEntry(context: Context, fileName: String) {
        File(context.filesDir, fileName).delete()
        _entries.value = _entries.value.filter { it.fileName != fileName }
    }

    fun formatDate(timestamp: Long): String {
        return SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(timestamp))
    }
}