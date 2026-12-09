package com.loopln.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val RayoBaseCream = Color(0xFFF6EFE2)
private val RayoFieldBg = Color(0xFFF2E9DA)
private val RayoTerracotta = Color(0xFFC84635)
private val RayoEspresso = Color(0xFF231F1E)
private val RayoTaupe = Color(0xFF6E615A)

@Composable
fun NameScreen(onDone: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    val isEnabled = name.isNotBlank()
    val fontFamily = LocalTextStyle.current.fontFamily

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RayoBaseCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(24.dp)
    ) {
        Spacer(Modifier.height(48.dp))
        Text(
            text = "Siapa namamu?",
            color = RayoEspresso,
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = fontFamily
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Nama ini akan tampil di Home",
            color = RayoTaupe,
            fontSize = 14.sp,
            fontFamily = fontFamily
        )
        Spacer(Modifier.height(24.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Nama panggilan",
                color = RayoTerracotta,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = fontFamily
            )
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 20) name = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(RayoFieldBg),
                placeholder = {
                    Text(
                        text = "Masukkan nama",
                        color = RayoTaupe.copy(alpha = 0.85f),
                        fontSize = 14.sp,
                        fontFamily = fontFamily
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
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
        Spacer(Modifier.weight(1f))
        Button(
            onClick = { onDone(name.trim()) },
            enabled = isEnabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(50),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp,
                focusedElevation = 0.dp,
                hoveredElevation = 0.dp,
                disabledElevation = 0.dp
            ),
            colors = ButtonDefaults.buttonColors(
                containerColor = RayoTerracotta,
                contentColor = Color.White,
                disabledContainerColor = RayoFieldBg,
                disabledContentColor = RayoTaupe
            )
        ) {
            Text(
                text = "Lanjutkan",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = fontFamily
            )
        }
    }
}