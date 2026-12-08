package com.loopln.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.loopln.app.data.ActivityRepository
import com.loopln.app.data.BillState
import com.loopln.app.data.SplitBillStore
import com.loopln.app.data.formatDate
import com.loopln.app.data.todayUtcMillis
import com.loopln.app.navigation.Route
import com.loopln.app.ui.components.CameraCapture
import com.loopln.app.ui.components.ScreenHeader
import com.loopln.app.ui.components.StatusChip
import com.loopln.app.ui.components.rememberCameraController
import com.loopln.app.ui.theme.Mint
import com.loopln.app.ui.theme.NavyDeep
import com.loopln.app.ui.theme.Orange
import kotlinx.coroutines.delay

// Warna biru untuk tombol kamera, ikon, dan teks Agenda
private val DarkInk = NavyDeep

private fun rupiah(v: Long): String =
    "Rp " + v.toString().reversed().chunked(3).joinToString(".").reversed()

/** Jumlah tagihan yang belum dibayar dan banyak peserta yang belum bayar. */
private fun unpaidOf(bill: BillState): Pair<Long, Int> {
    if (bill.total <= 0L) return 0L to 0
    // payers kosong = hanya pengguna sendiri, belum dibayar
    if (bill.payers.isEmpty()) return bill.total to 1
    val count = bill.payers.size
    val per = bill.total / count
    val rem = bill.total % count
    var sum = 0L
    var people = 0
    bill.payers.forEachIndexed { i, p ->
        if (!p.paid) {
            sum += if (bill.manual) p.amount else per + if (i == 0) rem else 0L
            people++
        }
    }
    return sum to people
}

private fun reminderText(daysLeft: Long): String = when {
    daysLeft <= 0L -> "Hari ini"
    daysLeft == 1L -> "Besok"
    else -> "$daysLeft hari lagi"
}

/** Kartu biru navy untuk bagian Agenda, sudut tumpul. */
@Composable
private fun AgendaCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(NavyDeep)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

/** Kartu kecil lebar berisi ikon plus untuk menambah rencana baru. */
@Composable
private fun AddPlanCard(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(NavyDeep)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Default.Add,
            contentDescription = "Tambah rencana",
            tint = Orange,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
fun HomeScreen(navController: NavController, name: String = "Teman") {
    val ctx = LocalContext.current
    val camera = rememberCameraController()

    val hangouts by ActivityRepository.items.collectAsState()
    val today = todayUtcMillis()
    val next = hangouts
        .filter { it.dateMillis >= today }
        .minByOrNull { it.dateMillis }

    // tagihan: hanya tampil kalau ada yang belum lunas
    val bill = remember { SplitBillStore(ctx.applicationContext).load() }
    val (unpaidTotal, unpaidPeople) = unpaidOf(bill)

    val scroll = rememberScrollState()
    var showAgenda by rememberSaveable { mutableStateOf(false) }

    // saat Agenda dibuka, otomatis scroll ke bawah sampai kartu terakhir terlihat
    LaunchedEffect(showAgenda) {
        if (showAgenda) {
            delay(300)
            scroll.animateScrollTo(scroll.maxValue)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(scroll)
            .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader(title = "Halo, $name", subtitle = "Rencana dan kenangan bareng teman")

        CameraCapture(
            controller = camera,
            modifier = Modifier
                .fillMaxWidth()
                .height(440.dp)
                .clip(RoundedCornerShape(48.dp))
        )

        // Kontrol di bawah kamera: koleksi foto, shutter, putar kamera
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.PhotoLibrary, contentDescription = "Koleksi foto",
                tint = DarkInk,
                modifier = Modifier
                    .size(32.dp)
                    .clickable { navController.navigate(Route.Photos.path) }
            )
            Box(
                Modifier
                    .size(78.dp)
                    .border(4.dp, Orange, CircleShape)
                    .padding(7.dp)
                    .background(DarkInk, CircleShape)
                    .clickable { camera.takePhoto() }
            )
            Icon(
                Icons.Default.Cameraswitch, contentDescription = "Putar kamera",
                tint = DarkInk,
                modifier = Modifier
                    .size(32.dp)
                    .clickable { camera.flip() }
            )
        }

        // Tombol Agenda
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { showAgenda = !showAgenda },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Agenda", color = DarkInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Icon(
                if (showAgenda) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null, tint = DarkInk
            )
        }

        if (showAgenda) {
            // Hangout Planner: pengingat rencana terdekat
            AgendaCard(
                modifier = Modifier.clickable { navController.navigate(Route.HangoutPlanner.path) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Hangout Planner", color = Color.White,
                        fontSize = 20.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (next != null) {
                        val days = (next.dateMillis - today) / 86_400_000L
                        Text(reminderText(days), color = Orange, fontWeight = FontWeight.Bold)
                    }
                }
                if (next == null) {
                    Text(
                        "Belum ada rencana hangout.",
                        color = Mint, fontSize = 14.sp, fontWeight = FontWeight.Normal
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = { navController.navigate(Route.HangoutPlanner.path) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Orange,
                            contentColor = NavyDeep
                        )
                    ) {
                        Text("Buat Rencana", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text(
                        next.title, color = Color.White,
                        fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        listOf(formatDate(next.dateMillis), next.time, next.location)
                            .filter { it.isNotBlank() }
                            .joinToString(" • "),
                        color = Mint, fontSize = 14.sp
                    )
                }
            }

            // Tambah rencana baru: muncul di bawah rencana yang sudah ada
            if (next != null) {
                AddPlanCard(onClick = { navController.navigate(Route.HangoutPlanner.path) })
            }

            // Tagihan belum lunas: disembunyikan kalau tidak ada
            if (unpaidTotal > 0L) {
                AgendaCard(
                    modifier = Modifier.clickable { navController.navigate(Route.Split.path) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Tagihan belum lunas", color = Color.White,
                                fontSize = 20.sp, fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${rupiah(unpaidTotal)} dari $unpaidPeople peserta",
                                color = Mint, fontSize = 14.sp
                            )
                        }
                        StatusChip(text = "Belum", isSuccess = false)
                    }
                }
            }

            // ruang besar di akhir supaya kartu terakhir tidak tertutup navbar bawah
            Spacer(Modifier.height(120.dp))
        }
    }
}