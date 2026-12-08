package com.loopln.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.loopln.app.data.ActivityRepository
import com.loopln.app.data.Hangout
import com.loopln.app.data.ProfileStore
import com.loopln.app.data.formatDate
import com.loopln.app.data.todayUtcMillis
import com.loopln.app.ui.components.LooplnCard
import com.loopln.app.ui.components.LooplnTextField
import com.loopln.app.ui.components.PrimaryButton
import com.loopln.app.ui.components.ScreenHeader
import com.loopln.app.ui.theme.Primary
import com.loopln.app.ui.theme.TextSecondary
import com.loopln.app.ui.theme.WarnText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HangoutPlannerScreen(prefillTitle: String = "") {
    val ctx = LocalContext.current
    val profile = remember { ProfileStore(ctx.applicationContext) }
    val userName by profile.name.collectAsState()

    val hangouts by ActivityRepository.items.collectAsState()

    var editingId by remember { mutableStateOf("") }
    var title by remember { mutableStateOf(prefillTitle) }
    var dateMillis by remember { mutableStateOf<Long?>(null) }
    var time by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var friendInput by remember { mutableStateOf("") }
    var friends by remember { mutableStateOf(listOf<String>()) }
    var error by remember { mutableStateOf<String?>(null) }
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }

    fun resetForm() {
        editingId = ""
        title = ""
        dateMillis = null
        time = ""
        location = ""
        friendInput = ""
        friends = emptyList()
        error = null
    }

    // tambah teman dari kolom isian, boleh beberapa nama dipisah koma
    fun addFriends() {
        val names = friendInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        var result = friends
        names.forEach { n ->
            val dup = n.equals(userName, ignoreCase = true) ||
                    result.any { it.equals(n, ignoreCase = true) }
            if (!dup && result.size < 20) result = result + n
        }
        friends = result
        friendInput = ""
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
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()               // judul tidak menempel ke status bar
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { ScreenHeader(title = "Hangout Planner", subtitle = "Rencanakan kegiatan bareng teman") }

        // jarak antara judul dan form
        item { Spacer(Modifier.height(8.dp)) }

        // Nama kegiatan + ikon tanggal dan waktu di dalam kolom
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LooplnTextField(
                    label = "Nama kegiatan",
                    value = title,
                    onValueChange = { title = it.take(60) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Masukkan nama kegiatan",
                    singleLine = true,
                    trailingIcon = {
                        Row {
                            IconButton(onClick = { showDate = true }) {
                                Icon(
                                    Icons.Default.CalendarMonth, contentDescription = "Pilih tanggal",
                                    tint = if (dateMillis != null) Primary else TextSecondary
                                )
                            }
                            IconButton(onClick = { showTime = true }) {
                                Icon(
                                    Icons.Default.Schedule, contentDescription = "Pilih waktu",
                                    tint = if (time.isNotBlank()) Primary else TextSecondary
                                )
                            }
                        }
                    }
                )
                val dm = dateMillis
                Text(
                    text = if (dm == null && time.isBlank()) {
                        "Pilih tanggal dan waktu lewat ikon di kolom"
                    } else {
                        "Tanggal: ${dm?.let { formatDate(it) } ?: "belum dipilih"}  •  Waktu: ${time.ifBlank { "belum dipilih" }}"
                    },
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        item {
            LooplnTextField(
                label = "Lokasi",
                value = location,
                onValueChange = { location = it.take(60) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = "Masukkan lokasi",
                singleLine = true
            )
        }

        // Teman yang ikut: kolom isian sendiri
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LooplnTextField(
                    label = "Teman yang ikut",
                    value = friendInput,
                    onValueChange = { friendInput = it.take(40) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Masukkan nama teman",
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { addFriends() }),
                    trailingIcon = {
                        IconButton(onClick = { addFriends() }) {
                            Icon(Icons.Default.Add, contentDescription = "Tambah teman", tint = Primary)
                        }
                    }
                )
                if (friends.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        friends.forEach { n ->
                            InputChip(
                                selected = false,
                                onClick = { friends = friends - n },
                                label = { Text(n) },
                                trailingIcon = {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Hapus $n",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                        }
                    }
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
                        d == null -> "Tanggal wajib diisi (ikon kalender di kolom nama)"
                        d < todayUtcMillis() -> "Tanggal tidak boleh sudah lewat"
                        else -> null
                    }
                    error = msg
                    if (msg == null && d != null) {
                        val everyone = (listOf(userName).filter { it.isNotBlank() } + friends).distinct()
                        ActivityRepository.save(
                            Hangout(
                                id = editingId,
                                title = title.trim(),
                                dateMillis = d,
                                time = time,
                                location = location.trim(),
                                participantIds = everyone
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
                        friends = h.participantIds.filter { !it.equals(userName, ignoreCase = true) }
                        friendInput = ""
                        error = null
                    }) { Text("Edit") }
                    TextButton(onClick = { ActivityRepository.delete(h.id) }) { Text("Hapus") }
                }
            }
        }
    }
}