package com.loopln.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.loopln.app.data.ActivityRepository
import com.loopln.app.data.formatDate
import com.loopln.app.data.todayUtcMillis
import com.loopln.app.navigation.Route
import com.loopln.app.ui.components.LooplnCard
import com.loopln.app.ui.components.ScreenHeader
import com.loopln.app.ui.components.StatusChip
import com.loopln.app.ui.theme.Lime
import com.loopln.app.ui.theme.Navy
import com.loopln.app.ui.theme.TextSecondary
import com.loopln.app.ui.components.CameraCapture

@Composable
fun HomeScreen(navController: NavController, name: String = "Teman") {
    val hangouts by ActivityRepository.items.collectAsState()
    val next = hangouts
        .filter { it.dateMillis >= todayUtcMillis() }
        .minByOrNull { it.dateMillis }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenHeader(title = "Halo, $name", subtitle = "Rencana dan kenangan bareng teman")
        CameraCapture(
            modifier = Modifier
                .fillMaxWidth()
                .height(440.dp)
        )


        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController.navigate(Route.HangoutPlanner.path) },
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Navy)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Hangout berikutnya",
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer(Modifier.height(6.dp))
                if (next == null) {
                    Text("Belum ada rencana", color = Lime, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Ketuk untuk membuat rencana", color = Color.White.copy(alpha = 0.8f))
                } else {
                    Text(next.title, color = Lime, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${formatDate(next.dateMillis)} • ${next.time} • ${next.location}",
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // SEMENTARA: data tagihan contoh, nanti dari repository Anggota 1
        LooplnCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Tagihan belum lunas", fontWeight = FontWeight.Bold)
                    Text("Rp 150.000 dari 2 tagihan", color = TextSecondary)
                }
                StatusChip(text = "Belum", isSuccess = false)
            }
        }

        // Grid 4 pintasan
        val shortcuts = listOf(
            "Random Picker" to Route.RandomPicker,
            "Mini Polling" to Route.MiniPolling,
            "Wishlist" to Route.Wishlist,
            "Memory Recap" to Route.MemoryRecap
        )
        shortcuts.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { (label, route) ->
                    LooplnCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { navController.navigate(route.path) }
                    ) {
                        Text(label, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Teaser Memory Recap
        LooplnCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController.navigate(Route.MemoryRecap.path) }
        ) {
            Text("Memory Recap bulan ini", fontWeight = FontWeight.Bold)
            Text("Lihat kenangan seru bareng teman", color = TextSecondary)
        }
    }
}