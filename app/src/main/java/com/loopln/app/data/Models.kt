package com.loopln.app.data

import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class Hangout(
    val id: String = "",
    val groupId: String = "grup1",
    val authorUid: String = "",
    val title: String = "",
    val dateMillis: Long = 0L,
    val time: String = "",
    val location: String = "",
    val participantIds: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

data class Place(
    val id: String = "",
    val groupId: String = "grup1",
    val name: String = "",
    val location: String = "",
    val note: String = "",
    val visited: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class WishItem(
    val id: String = "",
    val groupId: String = "grup1",
    val authorUid: String = "",
    val title: String = "",
    val note: String = "",
    val done: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class SpinWheelState(
    val id: String = "state",
    val groupId: String = "grup1",
    val updatedByUid: String = "",
    val optionsText: String = "Kafe\nBioskop\nTaman\nKaraoke",
    val results: List<String> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class DiaryPhoto(
    val id: String = "",
    val groupId: String = "grup1",
    val authorUid: String = "",
    val authorName: String = "",
    val imageUrl: String = "",
    val storagePath: String = "",
    val caption: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val dateKey: String = ""
) {
    fun localDate(): LocalDate = runCatching {
        if (dateKey.isNotBlank()) LocalDate.parse(dateKey)
        else Instant.ofEpochMilli(createdAt).atZone(ZoneId.systemDefault()).toLocalDate()
    }.getOrElse {
        Instant.ofEpochMilli(createdAt).atZone(ZoneId.systemDefault()).toLocalDate()
    }
}

// SEMENTARA: ganti dari Firebase
val sampleMembers = listOf("Farhan", "Rina", "Dimas", "Salsa")

fun todayUtcMillis(): Long {
    val local = Calendar.getInstance()
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    utc.clear()
    utc.set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
    return utc.timeInMillis
}

fun formatDate(millis: Long): String {
    val f = SimpleDateFormat("d MMM yyyy", Locale("id", "ID"))
    f.timeZone = TimeZone.getTimeZone("UTC")
    return f.format(Date(millis))
}