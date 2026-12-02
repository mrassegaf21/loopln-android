package com.loopln.app.ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.loopln.app.data.PlaceRepository
import com.loopln.app.data.WishlistRepository
import com.loopln.app.navigation.Route
import com.loopln.app.ui.components.LooplnCard
import com.loopln.app.ui.components.OutlinedActionButton
import com.loopln.app.ui.components.PrimaryButton
import com.loopln.app.ui.components.ScreenHeader
import com.loopln.app.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RandomPickerScreen(navController: NavController) {
    val places by PlaceRepository.items.collectAsState()
    val wishes by WishlistRepository.items.collectAsState()

    var source by remember { mutableStateOf(0) }
    var result by remember { mutableStateOf<String?>(null) }
    var spinning by remember { mutableStateOf(false) }
    var trigger by remember { mutableStateOf(0) }

    val names = if (source == 0) {
        places.filter { !it.visited }.map { it.name }
    } else {
        wishes.filter { !it.done }.map { it.title }
    }

    LaunchedEffect(trigger) {
        if (trigger > 0 && names.isNotEmpty()) {
            spinning = true
            repeat(12) {
                result = names.random()
                delay(80)
            }
            result = names.random()
            spinning = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenHeader(title = "Random Picker", subtitle = "Bingung mau ke mana? Acak aja")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Places", "Wishlist").forEachIndexed { i, label ->
                FilterChip(
                    selected = source == i,
                    onClick = { source = i; result = null },
                    label = { Text(label) }
                )
            }
        }

        LooplnCard(modifier = Modifier.fillMaxWidth()) {
            if (names.isEmpty()) {
                Text(
                    if (source == 0) "Tambahkan tempat dulu" else "Tambahkan wishlist dulu",
                    color = TextSecondary
                )
            } else {
                Text(result ?: "Tekan Acak", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }

        PrimaryButton(
            text = if (result == null) "Acak" else "Acak lagi",
            enabled = names.isNotEmpty() && !spinning,
            onClick = { trigger++ }
        )

        if (result != null && !spinning) {
            OutlinedActionButton(
                text = "Jadikan Hangout",
                onClick = {
                    navController.navigate(Route.HangoutPlanner.path + "?title=" + Uri.encode(result ?: ""))
                }
            )
        }

        if (names.isNotEmpty()) {
            Text("Daftar yang diacak", style = MaterialTheme.typography.titleMedium)
            LooplnCard(modifier = Modifier.fillMaxWidth()) {
                names.forEach { Text("• $it", color = TextSecondary) }
            }
        }
    }
}