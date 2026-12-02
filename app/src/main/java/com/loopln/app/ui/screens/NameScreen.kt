package com.loopln.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.loopln.app.ui.components.LooplnTextField
import com.loopln.app.ui.components.PrimaryButton
import com.loopln.app.ui.components.ScreenHeader

@Composable
fun NameScreen(onDone: (String) -> Unit) {
    var name by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(24.dp)
    ) {
        Spacer(Modifier.height(48.dp))
        ScreenHeader(title = "Siapa namamu?", subtitle = "Nama ini akan tampil di Home")
        Spacer(Modifier.height(24.dp))
        LooplnTextField(
            label = "Nama panggilan",
            value = name,
            onValueChange = { if (it.length <= 20) name = it },
            placeholder = "Contoh: Farhan"
        )
        Spacer(Modifier.weight(1f))
        PrimaryButton(
            text = "Lanjutkan",
            enabled = name.isNotBlank(),
            onClick = { onDone(name) }
        )
    }
}