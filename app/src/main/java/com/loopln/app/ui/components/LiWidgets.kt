package com.loopln.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.loopln.app.ui.theme.Ink
import com.loopln.app.ui.theme.LiTheme
import com.loopln.app.ui.theme.Lime
import com.loopln.app.ui.theme.Royal

val LiRoyal = Royal

@Composable
fun LiCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val c = LiTheme.colors
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier.fillMaxWidth()
            .background(c.surface, shape)
            .border(1.dp, c.outline, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

/** lime = tombol aksen Lime (teks hitam). Default = Royal (teks putih). */
@Composable
fun LiButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    lime: Boolean = false,
    enabled: Boolean = true
) {
    val c = LiTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (lime) Lime else LiRoyal,
            contentColor = if (lime) Ink else Color.White,
            disabledContainerColor = c.outline,
            disabledContentColor = c.textSecondary
        )
    ) { Text(text, fontWeight = FontWeight.Bold) }
}

@Composable
fun LiField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    keyboard: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    val c = LiTheme.colors
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = minLines,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = c.text, unfocusedTextColor = c.text,
            focusedBorderColor = Lime, unfocusedBorderColor = c.outline,
            focusedLabelColor = c.text, unfocusedLabelColor = c.textSecondary,
            cursorColor = Lime
        )
    )
}

@Composable
fun LiChip(text: String, selected: Boolean = false, onClick: () -> Unit) {
    val c = LiTheme.colors
    val shape = RoundedCornerShape(50)
    Box(
        Modifier.clip(shape)
            .background(if (selected) Lime else c.surface)
            .border(BorderStroke(1.dp, if (selected) Lime else c.outline), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text,
            color = if (selected) Ink else c.text,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
    }
}

@Composable
fun LiPill(text: String, bg: Color, fg: Color, outline: Boolean = false, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        Modifier.clip(shape)
            .background(bg)
            .then(if (outline) Modifier.border(1.dp, Color.White, shape) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) { Text(text, color = fg, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
}