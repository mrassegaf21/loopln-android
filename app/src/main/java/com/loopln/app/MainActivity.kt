package com.loopln.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.loopln.app.ui.components.*
import com.loopln.app.ui.theme.LooplnTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LooplnTheme {
                var nama by remember { mutableStateOf("") }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .statusBarsPadding()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ScreenHeader(title = "Loopln", subtitle = "Tes komponen dasar")

                    LooplnCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Avatar(name = "Farhan")
                            Spacer(Modifier.width(12.dp))
                            Text("Patungan makan", modifier = Modifier.weight(1f))
                            StatusChip(text = "Lunas", isSuccess = true)
                        }
                        Spacer(Modifier.height(8.dp))
                        StatusChip(text = "Belum", isSuccess = false)
                    }

                    LooplnTextField(
                        label = "Nama kegiatan",
                        value = nama,
                        onValueChange = { nama = it },
                        placeholder = "Contoh: Nonton bareng"
                    )

                    PrimaryButton(text = "Simpan", onClick = {})
                    OutlinedActionButton(text = "Batal", onClick = {})
                }
            }
        }
    }
}