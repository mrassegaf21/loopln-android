package com.loopln.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.loopln.app.ui.components.LooplnTextField
import com.loopln.app.ui.components.PrimaryButton
import com.loopln.app.ui.theme.Mint
import com.loopln.app.ui.theme.NavyDeep
import com.loopln.app.ui.theme.Orange
import com.loopln.app.ui.theme.TextSecondary
import com.loopln.app.ui.theme.WarnText

/** Judul di dalam kartu biru dengan lingkaran dekoratif. */
@Composable
private fun HangoutBanner() {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(NavyDeep)
    ) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 30.dp, y = (-30).dp)
                .size(120.dp)
                .background(Orange, CircleShape)
        )
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-48).dp, y = 28.dp)
                .size(72.dp)
                .background(Mint.copy(alpha = 0.35f), CircleShape)
        )
        // padding kanan besar supaya teks tidak tertutup lingkaran
        Column(
            Modifier.padding(start = 24.dp, end = 72.dp, top = 28.dp, bottom = 28.dp)
        ) {
            Text(
                "Hangout Planner",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Rencanakan kegiatan bareng teman",
                color = Mint,
                fontSize = 14.sp
            )
        }
    }
}

/** Pil kecil: tanggal dan jam berdampingan, tulisan kuning. Latar transparan tipis karena di atas kartu navy. */
@Composable
private fun DateTimeChip(date: String, time: String) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.CalendarMonth, contentDescription = null,
            tint = Orange, modifier = Modifier.size(11.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(date, color = Orange, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        if (time.isNotBlank()) {
            Text(
                "  •  ", color = Orange, fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
            Icon(
                Icons.Default.Schedule, contentDescription = null,
                tint = Orange, modifier = Modifier.size(11.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(time, color = Orange, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Tombol aksi kuning dengan tulisan dan ikon biru. */
@Composable
private fun ActionPill(icon: ImageVector, text: String, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(Orange)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = NavyDeep, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

/** Kartu rencana yang sudah disimpan: kartu navy di dalam kartu mint. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HangoutItemCard(
    h: Hangout,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Mint)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Kartu dalam (biru): nama kegiatan, lokasi, tanggal dan jam
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(NavyDeep)
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    h.title,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                if (h.location.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.LocationOn, contentDescription = null,
                            tint = Color.White, modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(h.location, color = Color.White, fontSize = 15.sp)
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            DateTimeChip(date = formatDate(h.dateMillis), time = h.time)
        }

        // Peserta
        if (h.participantIds.isNotEmpty()) {
            Row(
                Modifier.padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Group, contentDescription = null,
                    tint = NavyDeep, modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Teman yang ikut", color = NavyDeep, fontSize = 15.sp)
            }
            FlowRow(
                Modifier.padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                h.participantIds.forEach { n ->
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(n, color = NavyDeep, fontSize = 13.sp)
                    }
                }
            }
        }

        // Tombol aksi di kanan bawah
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ActionPill(Icons.Default.Edit, "Edit", onEdit)
            ActionPill(Icons.Default.Delete, "Hapus", onDelete)
        }
    }
}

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
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()   // halaman naik saat keyboard muncul
            .padding(horizontal = 16.dp),
        // ruang bawah besar supaya kartu terakhir terlihat utuh
        contentPadding = PaddingValues(top = 24.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { HangoutBanner() }

        item { Spacer(Modifier.height(4.dp)) }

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
                                    tint = NavyDeep
                                )
                            }
                            IconButton(onClick = { showTime = true }) {
                                Icon(
                                    Icons.Default.Schedule, contentDescription = "Pilih waktu",
                                    tint = NavyDeep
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
                            Icon(Icons.Default.Add, contentDescription = "Tambah teman", tint = NavyDeep)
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
                                label = { Text(n, color = NavyDeep) },
                                shape = RoundedCornerShape(50),
                                trailingIcon = {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Hapus $n",
                                        tint = NavyDeep,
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

        items(hangouts.sortedBy { it.dateMillis }, key = { it.id }) { h ->
            HangoutItemCard(
                h = h,
                onEdit = {
                    editingId = h.id
                    title = h.title
                    dateMillis = h.dateMillis
                    time = h.time
                    location = h.location
                    friends = h.participantIds.filter { !it.equals(userName, ignoreCase = true) }
                    friendInput = ""
                    error = null
                },
                onDelete = { ActivityRepository.delete(h.id) }
            )
        }
    }
}