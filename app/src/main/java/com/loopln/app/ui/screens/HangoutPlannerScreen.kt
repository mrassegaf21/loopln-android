package com.loopln.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.loopln.app.data.ActivityRepository
import com.loopln.app.data.Hangout
import com.loopln.app.data.formatDate
import com.loopln.app.data.sampleMembers
import com.loopln.app.data.todayUtcMillis
import com.loopln.app.ui.components.LooplnCard
import com.loopln.app.ui.components.LooplnTextField
import com.loopln.app.ui.components.OutlinedActionButton
import com.loopln.app.ui.components.PrimaryButton
import com.loopln.app.ui.components.ScreenHeader
import com.loopln.app.ui.theme.TextSecondary
import com.loopln.app.ui.theme.WarnText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HangoutPlannerScreen(prefillTitle: String = "") {
    val hangouts by ActivityRepository.items.collectAsState()

    var editingId by remember { mutableStateOf("") }
    var title by remember { mutableStateOf(prefillTitle) }
    var dateMillis by remember { mutableStateOf<Long?>(null) }
    var time by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var participants by remember { mutableStateOf(setOf<String>()) }
    var error by remember { mutableStateOf<String?>(null) }
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }

    fun resetForm() {
        editingId = ""
        title = ""
        dateMillis = null
        time = ""
        location = ""
        participants = emptySet()
        error = null
    }

    if (showDate) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = { dateMillis = state.selectedDateMillis; showDate = false }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("Batal") } }
        ) { DatePicker(state = state) }
    }

    if (showTime) {
        val state = rememberTimePickerState(is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTime = false },
            confirmButton = {
                TextButton(onClick = {
                    time = "%02d:%02d".format(state.hour, state.minute)
                    showTime = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showTime = false }) { Text("Batal") } },
            text = { TimePicker(state = state) }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { ScreenHeader(title = "Hangout Planner", subtitle = "Rencanakan kegiatan bareng teman") }

        item { LooplnTextField(label = "Nama kegiatan", value = title, onValueChange = { title = it }) }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedActionButton(
                    text = dateMillis?.let { formatDate(it) } ?: "Pilih tanggal",
                    onClick = { showDate = true },
                    modifier = Modifier.weight(1f)
                )
                OutlinedActionButton(
                    text = time.ifBlank { "Pilih waktu" },
                    onClick = { showTime = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item { LooplnTextField(label = "Lokasi", value = location, onValueChange = { location = it }) }

        item {
            Text("Teman yang ikut", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sampleMembers.forEach { m ->
                    FilterChip(
                        selected = m in participants,
                        onClick = { participants = if (m in participants) participants - m else participants + m },
                        label = { Text(m) }
                    )
                }
            }
        }

        error?.let { msg -> item { Text(msg, color = WarnText) } }

        item {
            PrimaryButton(
                text = if (editingId.isBlank()) "Simpan rencana" else "Simpan perubahan",
                onClick = {
                    val d = dateMillis
                    val msg = when {
                        title.isBlank() -> "Nama kegiatan wajib diisi"
                        d == null -> "Tanggal wajib diisi"
                        d < todayUtcMillis() -> "Tanggal tidak boleh sudah lewat"
                        else -> null
                    }
                    error = msg
                    if (msg == null && d != null) {
                        ActivityRepository.save(
                            Hangout(
                                id = editingId,
                                title = title.trim(),
                                dateMillis = d,
                                time = time,
                                location = location.trim(),
                                participantIds = participants.toList()
                            )
                        )
                        resetForm()
                    }
                }
            )
        }

        item { Text("Rencana mendatang", style = MaterialTheme.typography.titleMedium) }

        if (hangouts.isEmpty()) {
            item { Text("Belum ada rencana.", color = TextSecondary) }
        }

        items(hangouts.sortedBy { it.dateMillis }, key = { it.id }) { h ->
            LooplnCard(modifier = Modifier.fillMaxWidth()) {
                Text(h.title, fontWeight = FontWeight.Bold)
                Text("${formatDate(h.dateMillis)} • ${h.time}", color = TextSecondary)
                if (h.location.isNotBlank()) Text(h.location, color = TextSecondary)
                if (h.participantIds.isNotEmpty()) {
                    Text("Ikut: ${h.participantIds.joinToString(", ")}", color = TextSecondary)
                }
                Row {
                    TextButton(onClick = {
                        editingId = h.id
                        title = h.title
                        dateMillis = h.dateMillis
                        time = h.time
                        location = h.location
                        participants = h.participantIds.toSet()
                        error = null
                    }) { Text("Edit") }
                    TextButton(onClick = { ActivityRepository.delete(h.id) }) { Text("Hapus") }
                }
            }
        }
    }
}