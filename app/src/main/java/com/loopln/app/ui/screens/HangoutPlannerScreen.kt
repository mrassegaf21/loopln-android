package com.loopln.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.loopln.app.data.ActivityRepository
import com.loopln.app.data.Hangout
import com.loopln.app.data.ProfileStore
import com.loopln.app.data.formatDate
import com.loopln.app.data.todayUtcMillis
import kotlinx.coroutines.launch

private val RayoBaseCream = Color(0xFFF6EFE2)
private val RayoCardIvory = Color(0xFFFCF7EE)
private val RayoFieldBg = Color(0xFFF2E9DA)
private val RayoTerracotta = Color(0xFFC84635)
private val RayoMustard = Color(0xFFF5B73E)
private val RayoBlushPink = Color(0xFFF7B7C4)
private val RayoEspresso = Color(0xFF231F1E)
private val RayoTaupe = Color(0xFF6E615A)

private fun Modifier.raisedCardSurface(
    baseColor: Color,
    highlightColor: Color = Color.White,
    shape: Shape = RoundedCornerShape(28.dp),
    elevation: Dp = 10.dp
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        clip = false,
        ambientColor = RayoEspresso.copy(alpha = 0.12f),
        spotColor = RayoEspresso.copy(alpha = 0.20f)
    )
    .clip(shape)
    .background(
        brush = Brush.verticalGradient(
            0.0f to highlightColor.copy(alpha = 0.72f),
            0.16f to baseColor,
            1.0f to baseColor
        )
    )

@Composable
private fun PlannerField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily? = LocalTextStyle.current.fontFamily,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            color = RayoTerracotta,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = fontFamily
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(RayoFieldBg),
            placeholder = {
                Text(
                    text = placeholder,
                    color = RayoTaupe.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    fontFamily = fontFamily
                )
            },
            trailingIcon = trailingIcon,
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = RayoFieldBg,
                disabledContainerColor = RayoFieldBg,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                disabledBorderColor = Color.Transparent,
                focusedTextColor = RayoEspresso,
                unfocusedTextColor = RayoEspresso,
                cursorColor = RayoTerracotta
            )
        )
    }
}

@Composable
private fun HangoutBanner(fontFamily: FontFamily?) {
    val bannerShape = RoundedCornerShape(28.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .raisedCardSurface(
                baseColor = RayoTerracotta,
                highlightColor = Color(0xFFE56A58),
                shape = bannerShape,
                elevation = 12.dp
            )
    ) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 30.dp, y = (-30).dp)
                .size(120.dp)
                .background(RayoMustard.copy(alpha = 0.9f), CircleShape)
        )
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-48).dp, y = 28.dp)
                .size(72.dp)
                .background(RayoBlushPink.copy(alpha = 0.55f), CircleShape)
        )
        Column(
            Modifier.padding(start = 24.dp, end = 64.dp, top = 28.dp, bottom = 28.dp)
        ) {
            Text(
                "Hangout Planner",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = fontFamily
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Rencanakan kegiatan bareng teman",
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 14.sp,
                fontFamily = fontFamily
            )
        }
    }
}

@Composable
private fun DateTimeChip(date: String, time: String, fontFamily: FontFamily?) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(RayoMustard.copy(alpha = 0.24f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.CalendarMonth,
            contentDescription = null,
            tint = RayoTerracotta,
            modifier = Modifier.size(12.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            date,
            color = RayoEspresso,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = fontFamily
        )
        if (time.isNotBlank()) {
            Text(
                "  •  ",
                color = RayoTerracotta,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = fontFamily
            )
            Icon(
                Icons.Default.Schedule,
                contentDescription = null,
                tint = RayoTerracotta,
                modifier = Modifier.size(12.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                time,
                color = RayoEspresso,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = fontFamily
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HangoutItemCard(
    h: Hangout,
    fontFamily: FontFamily?,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(RayoCardIvory)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(RayoBaseCream)
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    h.title,
                    color = RayoEspresso,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = fontFamily
                )
                if (h.location.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = RayoTerracotta,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            h.location,
                            color = RayoTaupe,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = fontFamily
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable { onEditClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit rencana",
                        tint = RayoTerracotta,
                        modifier = Modifier.size(17.dp)
                    )
                }
                DateTimeChip(
                    date = formatDate(h.dateMillis),
                    time = h.time,
                    fontFamily = fontFamily
                )
            }
        }

        if (h.participantIds.isNotEmpty()) {
            Row(
                Modifier.padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Group,
                    contentDescription = null,
                    tint = RayoTerracotta,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Teman yang ikut",
                    color = RayoEspresso,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily
                )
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
                        Text(
                            n,
                            color = RayoEspresso,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = fontFamily
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(RayoBlushPink.copy(alpha = 0.35f))
                    .clickable { onDeleteClick() }
                    .padding(horizontal = 16.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Hapus",
                    color = RayoTerracotta,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = fontFamily
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EditHangoutDialog(
    initialPlan: Hangout,
    userName: String,
    fontFamily: FontFamily?,
    onDismiss: () -> Unit,
    onSave: (Hangout) -> Unit,
    onDelete: (String) -> Unit
) {
    var title by remember(initialPlan.id) { mutableStateOf(initialPlan.title) }
    var dateMillis by remember(initialPlan.id) { mutableStateOf<Long?>(initialPlan.dateMillis) }
    var time by remember(initialPlan.id) { mutableStateOf(initialPlan.time) }
    var location by remember(initialPlan.id) { mutableStateOf(initialPlan.location) }
    var friendInput by remember(initialPlan.id) { mutableStateOf("") }
    var friends by remember(initialPlan.id) {
        mutableStateOf(initialPlan.participantIds.filter { !it.equals(userName, ignoreCase = true) })
    }
    var error by remember(initialPlan.id) { mutableStateOf<String?>(null) }
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }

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
        val state = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = { dateMillis = state.selectedDateMillis; showDate = false }) {
                    Text("OK", fontFamily = fontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDate = false }) {
                    Text("Batal", fontFamily = fontFamily)
                }
            }
        ) { DatePicker(state = state) }
    }

    if (showTime) {
        val parts = time.split(":")
        val state = rememberTimePickerState(
            initialHour = parts.getOrNull(0)?.toIntOrNull() ?: 19,
            initialMinute = parts.getOrNull(1)?.toIntOrNull() ?: 0,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTime = false },
            confirmButton = {
                TextButton(onClick = {
                    time = "%02d:%02d".format(state.hour, state.minute)
                    showTime = false
                }) { Text("OK", fontFamily = fontFamily) }
            },
            dismissButton = {
                TextButton(onClick = { showTime = false }) {
                    Text("Batal", fontFamily = fontFamily)
                }
            },
            text = { TimePicker(state = state) }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(RayoCardIvory)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Edit Rencana",
                    color = RayoEspresso,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = fontFamily
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(RayoFieldBg)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Tutup",
                        tint = RayoTaupe,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PlannerField(
                    label = "Nama kegiatan",
                    value = title,
                    onValueChange = { title = it.take(60) },
                    placeholder = "Masukkan nama kegiatan",
                    modifier = Modifier.fillMaxWidth(),
                    fontFamily = fontFamily,
                    trailingIcon = {
                        Row(modifier = Modifier.padding(end = 4.dp)) {
                            IconButton(onClick = { showDate = true }) {
                                Icon(
                                    Icons.Default.CalendarMonth,
                                    contentDescription = "Pilih tanggal",
                                    tint = RayoTerracotta
                                )
                            }
                            IconButton(onClick = { showTime = true }) {
                                Icon(
                                    Icons.Default.Schedule,
                                    contentDescription = "Pilih waktu",
                                    tint = RayoTerracotta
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
                    color = RayoTaupe,
                    fontSize = 12.sp,
                    fontFamily = fontFamily
                )
            }

            PlannerField(
                label = "Lokasi",
                value = location,
                onValueChange = { location = it.take(60) },
                placeholder = "Masukkan lokasi",
                modifier = Modifier.fillMaxWidth(),
                fontFamily = fontFamily
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PlannerField(
                    label = "Teman yang ikut",
                    value = friendInput,
                    onValueChange = { friendInput = it.take(40) },
                    placeholder = "Masukkan nama teman",
                    modifier = Modifier.fillMaxWidth(),
                    fontFamily = fontFamily,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { addFriends() }),
                    trailingIcon = {
                        IconButton(
                            onClick = { addFriends() },
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Tambah teman", tint = RayoTerracotta)
                        }
                    }
                )
                if (friends.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        friends.forEach { n ->
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White)
                                    .clickable { friends = friends - n }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    n,
                                    color = RayoEspresso,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = fontFamily
                                )
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Hapus $n",
                                    tint = RayoTerracotta,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            error?.let { msg ->
                Text(
                    msg,
                    color = RayoTerracotta,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily
                )
            }

            Button(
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
                        onSave(
                            Hangout(
                                id = initialPlan.id,
                                groupId = initialPlan.groupId,
                                title = title.trim(),
                                dateMillis = d,
                                time = time,
                                location = location.trim(),
                                participantIds = everyone
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(50),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    focusedElevation = 0.dp,
                    hoveredElevation = 0.dp
                ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RayoTerracotta,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Simpan",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = fontFamily
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                TextButton(onClick = { onDelete(initialPlan.id) }) {
                    Text(
                        text = "Hapus rencana",
                        color = RayoTerracotta,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = fontFamily
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HangoutPlannerScreen(prefillTitle: String = "") {
    val ctx = LocalContext.current
    val profile = remember { ProfileStore(ctx.applicationContext) }
    val userName by profile.name.collectAsState()
    val fontFamily = LocalTextStyle.current.fontFamily

    val hangouts by ActivityRepository.items.collectAsState()
    val isLoading by ActivityRepository.isLoading.collectAsState()
    val errorMessage by ActivityRepository.errorMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        ActivityRepository.startObserving()
    }

    var editingPlan by remember { mutableStateOf<Hangout?>(null) }

    var title by remember { mutableStateOf(prefillTitle) }
    var dateMillis by remember { mutableStateOf<Long?>(null) }
    var time by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var friendInput by remember { mutableStateOf("") }
    var friends by remember { mutableStateOf(listOf<String>()) }
    var error by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }

    fun resetForm() {
        title = ""
        dateMillis = null
        time = ""
        location = ""
        friendInput = ""
        friends = emptyList()
        error = null
    }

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
                TextButton(onClick = { dateMillis = state.selectedDateMillis; showDate = false }) {
                    Text("OK", fontFamily = fontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDate = false }) {
                    Text("Batal", fontFamily = fontFamily)
                }
            }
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
                }) { Text("OK", fontFamily = fontFamily) }
            },
            dismissButton = {
                TextButton(onClick = { showTime = false }) {
                    Text("Batal", fontFamily = fontFamily)
                }
            },
            text = { TimePicker(state = state) }
        )
    }

    editingPlan?.let { target ->
        EditHangoutDialog(
            initialPlan = target,
            userName = userName,
            fontFamily = fontFamily,
            onDismiss = { editingPlan = null },
            onSave = { updated ->
                scope.launch {
                    ActivityRepository.save(updated)
                        .onSuccess {
                            editingPlan = null
                            snackbarHostState.showSnackbar("Perubahan rencana disimpan")
                        }
                        .onFailure { err ->
                            snackbarHostState.showSnackbar(
                                err.localizedMessage ?: "Gagal menyimpan perubahan rencana"
                            )
                        }
                }
            },
            onDelete = { id ->
                scope.launch {
                    ActivityRepository.delete(id)
                        .onSuccess {
                            editingPlan = null
                            snackbarHostState.showSnackbar("Rencana dihapus")
                        }
                        .onFailure { err ->
                            snackbarHostState.showSnackbar(
                                err.localizedMessage ?: "Gagal menghapus rencana"
                            )
                        }
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(RayoBaseCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        containerColor = RayoBaseCream,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { HangoutBanner(fontFamily = fontFamily) }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(RayoCardIvory)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Buat Rencana Baru",
                        color = RayoEspresso,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = fontFamily
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PlannerField(
                            label = "Nama kegiatan",
                            value = title,
                            onValueChange = { title = it.take(60) },
                            placeholder = "Masukkan nama kegiatan",
                            modifier = Modifier.fillMaxWidth(),
                            fontFamily = fontFamily,
                            trailingIcon = {
                                Row(modifier = Modifier.padding(end = 4.dp)) {
                                    IconButton(onClick = { showDate = true }) {
                                        Icon(
                                            Icons.Default.CalendarMonth,
                                            contentDescription = "Pilih tanggal",
                                            tint = RayoTerracotta
                                        )
                                    }
                                    IconButton(onClick = { showTime = true }) {
                                        Icon(
                                            Icons.Default.Schedule,
                                            contentDescription = "Pilih waktu",
                                            tint = RayoTerracotta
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
                            color = RayoTaupe,
                            fontSize = 12.sp,
                            fontFamily = fontFamily
                        )
                    }

                    PlannerField(
                        label = "Lokasi",
                        value = location,
                        onValueChange = { location = it.take(60) },
                        placeholder = "Masukkan lokasi",
                        modifier = Modifier.fillMaxWidth(),
                        fontFamily = fontFamily
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PlannerField(
                            label = "Teman yang ikut",
                            value = friendInput,
                            onValueChange = { friendInput = it.take(40) },
                            placeholder = "Masukkan nama teman",
                            modifier = Modifier.fillMaxWidth(),
                            fontFamily = fontFamily,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { addFriends() }),
                            trailingIcon = {
                                IconButton(
                                    onClick = { addFriends() },
                                    modifier = Modifier.padding(end = 4.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Tambah teman", tint = RayoTerracotta)
                                }
                            }
                        )
                        if (friends.isNotEmpty()) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                friends.forEach { n ->
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(Color.White)
                                            .clickable { friends = friends - n }
                                            .padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            n,
                                            color = RayoEspresso,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            fontFamily = fontFamily
                                        )
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Hapus $n",
                                            tint = RayoTerracotta,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    error?.let { msg ->
                        Text(
                            msg,
                            color = RayoTerracotta,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = fontFamily
                        )
                    }

                    Button(
                        enabled = !isSaving,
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
                                isSaving = true
                                scope.launch {
                                    val res = ActivityRepository.save(
                                        Hangout(
                                            id = "",
                                            title = title.trim(),
                                            dateMillis = d,
                                            time = time,
                                            location = location.trim(),
                                            participantIds = everyone
                                        )
                                    )
                                    isSaving = false
                                    res.onSuccess {
                                        resetForm()
                                        snackbarHostState.showSnackbar("Rencana hangout ditambahkan")
                                    }.onFailure { err ->
                                        error = err.localizedMessage ?: "Gagal menyimpan rencana"
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(50),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp,
                            focusedElevation = 0.dp,
                            hoveredElevation = 0.dp
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RayoTerracotta,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = if (isSaving) "Menyimpan..." else "Simpan rencana",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = fontFamily
                        )
                    }
                }
            }

            errorMessage?.let { err ->
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(RayoBlushPink.copy(alpha = 0.35f))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = err,
                            color = RayoEspresso,
                            fontSize = 13.sp,
                            fontFamily = fontFamily,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                ActivityRepository.startObserving(forceRestart = true)
                            }
                        ) {
                            Text(
                                text = "Coba lagi",
                                color = RayoTerracotta,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = fontFamily
                            )
                        }
                    }
                }
            }

            if (isLoading && hangouts.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(28.dp))
                            .background(RayoCardIvory)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = RayoTerracotta,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 2.5.dp
                        )
                        Text(
                            text = "Memuat rencana hangout...",
                            color = RayoTaupe,
                            fontSize = 14.sp,
                            fontFamily = fontFamily
                        )
                    }
                }
            } else {
                items(hangouts.sortedBy { it.dateMillis }, key = { it.id }) { h ->
                    HangoutItemCard(
                        h = h,
                        fontFamily = fontFamily,
                        onEditClick = { editingPlan = h },
                        onDeleteClick = {
                            scope.launch {
                                ActivityRepository.delete(h.id)
                                    .onSuccess {
                                        snackbarHostState.showSnackbar("Rencana dihapus")
                                    }
                                    .onFailure { err ->
                                        snackbarHostState.showSnackbar(
                                            err.localizedMessage ?: "Gagal menghapus rencana"
                                        )
                                    }
                            }
                        }
                    )
                }
            }
        }
    }
}