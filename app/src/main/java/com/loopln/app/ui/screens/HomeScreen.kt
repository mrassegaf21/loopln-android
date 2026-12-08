package com.loopln.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PhotoLibrary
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.draw.clip
import androidx.navigation.NavController
import com.loopln.app.data.ActivityRepository
import com.loopln.app.data.BillState
import com.loopln.app.data.SplitBillStore
import com.loopln.app.data.formatDate
import com.loopln.app.data.todayUtcMillis
import com.loopln.app.navigation.Route
import com.loopln.app.ui.components.LiButton
import com.loopln.app.ui.components.LiCard
import com.loopln.app.ui.components.StatusChip
import com.loopln.app.ui.components.rememberCameraController
import com.loopln.app.ui.theme.LiTheme
import com.loopln.app.ui.theme.Lime
import com.loopln.app.ui.components.CameraCapture
import kotlinx.coroutines.delay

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

@Composable
fun HomeScreen(navController: NavController, name: String = "Teman") {
    val c = LiTheme.colors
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

    // saat Agenda dibuka, otomatis scroll ke bawah
    LaunchedEffect(showAgenda) {
        if (showAgenda) {
            delay(150)
            scroll.animateScrollTo(Int.MAX_VALUE)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(28.dp))   // geser semuanya ke bawah, besarkan angka kalau mau lebih turun

        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Halo, $name",
                color = c.text,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }   // <- penutup Column sapaan "Halo, $name"

        // Kamera
        CameraCapture(
            controller = camera,
            modifier = Modifier
                .fillMaxWidth()
                .height(440.dp)
                .clip(RoundedCornerShape(48.dp))
        )

        // Kontrol di bawah kamera: galeri, shutter, putar kamera
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.PhotoLibrary, contentDescription = "Koleksi foto",
                tint = Color.White,
                modifier = Modifier.size(32.dp).clickable { navController.navigate(Route.Photos.path) }
            )
            Box(
                Modifier
                    .size(78.dp)
                    .border(4.dp, Lime, CircleShape)
                    .padding(7.dp)
                    .background(Color.White, CircleShape)
                    .clickable { camera.takePhoto() }
            )
            Icon(
                Icons.Default.Cameraswitch, contentDescription = "Putar kamera",
                tint = Color.White,
                modifier = Modifier.size(32.dp).clickable { camera.flip() }
            )
        }

        // Tombol Agenda (pengganti "Riwayat")
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { showAgenda = !showAgenda },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Agenda", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Icon(
                if (showAgenda) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null, tint = Color.White
            )
        }

        if (showAgenda) {
            // Hangout Planner: pengingat rencana terdekat
            LiCard(
                modifier = Modifier.clickable { navController.navigate(Route.HangoutPlanner.path) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Hangout Planner", color = c.text,
                        fontSize = 16.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (next != null) {
                        val days = (next.dateMillis - today) / 86_400_000L
                        Text(reminderText(days), color = Lime, fontWeight = FontWeight.Bold)
                    }
                }
                if (next == null) {
                    Text("Belum ada rencana hangout.", color = c.textSecondary)
                    Spacer(Modifier.height(2.dp))
                    LiButton(
                        "Buat Rencana",
                        { navController.navigate(Route.HangoutPlanner.path) },
                        Modifier.fillMaxWidth()
                    )
                } else {
                    Text(next.title, color = c.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(
                        listOf(formatDate(next.dateMillis), next.time, next.location)
                            .filter { it.isNotBlank() }
                            .joinToString(" • "),
                        color = c.textSecondary
                    )
                }
            }

            // Tagihan belum lunas: disembunyikan kalau tidak ada
            if (unpaidTotal > 0L) {
                LiCard(
                    modifier = Modifier.clickable { navController.navigate(Route.Split.path) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Tagihan belum lunas", color = c.text, fontWeight = FontWeight.Bold)
                            Text(
                                "${rupiah(unpaidTotal)} dari $unpaidPeople peserta",
                                color = c.textSecondary
                            )
                        }
                        StatusChip(text = "Belum", isSuccess = false)
                    }
                }
            }
        }
    }
}