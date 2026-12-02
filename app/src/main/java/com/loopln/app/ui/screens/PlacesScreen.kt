package com.loopln.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.loopln.app.data.Place
import com.loopln.app.data.PlaceRepository
import com.loopln.app.ui.components.LooplnCard
import com.loopln.app.ui.components.LooplnTextField
import com.loopln.app.ui.components.PrimaryButton
import com.loopln.app.ui.components.ScreenHeader
import com.loopln.app.ui.theme.Lime
import com.loopln.app.ui.theme.TextSecondary

@Composable
fun PlacesScreen() {
    val all by PlaceRepository.items.collectAsState()
    var tab by remember { mutableStateOf(0) }
    var editing by remember { mutableStateOf<Place?>(null) }
    var showForm by remember { mutableStateOf(false) }

    val list = all.filter { it.visited == (tab == 1) }.sortedByDescending { it.createdAt }

    if (showForm) {
        val p = editing
        var name by remember(p) { mutableStateOf(p?.name ?: "") }
        var location by remember(p) { mutableStateOf(p?.location ?: "") }
        var note by remember(p) { mutableStateOf(p?.note ?: "") }
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (p == null) "Tambah tempat" else "Edit tempat") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LooplnTextField(label = "Nama tempat", value = name, onValueChange = { name = it })
                    LooplnTextField(label = "Lokasi", value = location, onValueChange = { location = it })
                    LooplnTextField(label = "Catatan", value = note, onValueChange = { note = it })
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        PlaceRepository.save(
                            (p ?: Place(name = "")).copy(
                                name = name.trim(),
                                location = location.trim(),
                                note = note.trim()
                            )
                        )
                        showForm = false
                    }
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        ScreenHeader(title = "Places", subtitle = "Bucket list tempat bareng teman")
        Spacer(Modifier.height(12.dp))
        PrimaryButton(text = "Tambah tempat", onClick = { editing = null; showForm = true })
        Spacer(Modifier.height(12.dp))

        TabRow(selectedTabIndex = tab, containerColor = Color.Transparent, contentColor = Lime) {
            listOf("Want to Visit", "Visited").forEachIndexed { i, label ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(label) })
            }
        }
        Spacer(Modifier.height(12.dp))

        if (list.isEmpty()) {
            Text(
                if (tab == 0) "Belum ada tempat. Tambahkan dulu." else "Belum ada tempat yang dikunjungi.",
                color = TextSecondary
            )
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(list, key = { it.id }) { p ->
                LooplnCard(modifier = Modifier.fillMaxWidth()) {
                    Text(p.name, fontWeight = FontWeight.Bold)
                    if (p.location.isNotBlank()) Text(p.location, color = TextSecondary)
                    if (p.note.isNotBlank()) Text(p.note, color = TextSecondary)
                    Row {
                        if (!p.visited) {
                            TextButton(onClick = { PlaceRepository.save(p.copy(visited = true)) }) {
                                Text("Sudah dikunjungi")
                            }
                        }
                        TextButton(onClick = { editing = p; showForm = true }) { Text("Edit") }
                        TextButton(onClick = { PlaceRepository.delete(p.id) }) { Text("Hapus") }
                    }
                }
            }
        }
    }
}