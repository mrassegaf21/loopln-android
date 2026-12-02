package com.loopln.app.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class Hangout(
    val id: String = "",
    val groupId: String = "grup1",
    val title: String,
    val dateMillis: Long,
    val time: String = "",
    val location: String = "",
    val participantIds: List<String> = emptyList()
)

data class Place(
    val id: String = "",
    val groupId: String = "grup1",
    val name: String,
    val location: String = "",
    val note: String = "",
    val visited: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class WishItem(
    val id: String = "",
    val groupId: String = "grup1",
    val title: String,
    val note: String = "",
    val done: Boolean = false
)

// SEMENTARA: contoh anggota grup, nanti diganti dari Firebase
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