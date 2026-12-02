package com.loopln.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.loopln.app.data.WishItem
import com.loopln.app.data.WishlistRepository
import com.loopln.app.ui.components.LooplnCard
import com.loopln.app.ui.components.LooplnTextField
import com.loopln.app.ui.components.PrimaryButton
import com.loopln.app.ui.components.ScreenHeader
import com.loopln.app.ui.components.StatusChip
import com.loopln.app.ui.theme.TextSecondary

@Composable
fun WishlistScreen() {
    val all by WishlistRepository.items.collectAsState()
    var editing by remember { mutableStateOf<WishItem?>(null) }
    var showForm by remember { mutableStateOf(false) }
    val list = all.sortedBy { it.done }

    if (showForm) {
        val w = editing
        var title by remember(w) { mutableStateOf(w?.title ?: "") }
        var note by remember(w) { mutableStateOf(w?.note ?: "") }
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (w == null) "Tambah keinginan" else "Edit keinginan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LooplnTextField(label = "Judul", value = title, onValueChange = { title = it })
                    LooplnTextField(label = "Catatan / rekomendasi tempat", value = note, onValueChange = { note = it })
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank(),
                    onClick = {
                        WishlistRepository.save(
                            (w ?: WishItem(title = "")).copy(title = title.trim(), note = note.trim())
                        )
                        showForm = false
                    }
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        ScreenHeader(title = "Wishlist", subtitle = "Daftar keinginan bareng teman")
        Spacer(Modifier.height(12.dp))
        PrimaryButton(text = "Tambah keinginan", onClick = { editing = null; showForm = true })
        Spacer(Modifier.height(12.dp))

        if (list.isEmpty()) Text("Belum ada keinginan.", color = TextSecondary)

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(list, key = { it.id }) { w ->
                LooplnCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(w.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        if (w.done) StatusChip(text = "Selesai", isSuccess = true)
                    }
                    if (w.note.isNotBlank()) Text(w.note, color = TextSecondary)
                    Row {
                        TextButton(onClick = { WishlistRepository.save(w.copy(done = !w.done)) }) {
                            Text(if (w.done) "Batalkan selesai" else "Tandai selesai")
                        }
                        TextButton(onClick = { editing = w; showForm = true }) { Text("Edit") }
                        TextButton(onClick = { WishlistRepository.delete(w.id) }) { Text("Hapus") }
                    }
                }
            }
        }
    }
}