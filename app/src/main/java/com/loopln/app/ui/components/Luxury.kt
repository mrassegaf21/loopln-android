package com.loopln.app.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import kotlin.random.Random

object Lux {
    val Midnight = Color(0xFF0D0D0D)
    val Espresso = Color(0xFF1A1210)
    val Charcoal = Color(0xFF171717)
    val Burgundy = Color(0xFF710912)
    val Gold = Color(0xFFC28D39)
    val Cream = Color(0xFFEFE5D2)
}

/** Tekstur grain halus yang di-tile, dibuat sekali. */
private fun grainBrush(): ShaderBrush {
    val s = 128
    val bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
    val rnd = Random(7)
    val px = IntArray(s * s) { android.graphics.Color.argb(rnd.nextInt(0, 22), 255, 255, 255) }
    bmp.setPixels(px, 0, s, 0, 0, s, s)
    return ShaderBrush(ImageShader(bmp.asImageBitmap(), TileMode.Repeated, TileMode.Repeated))
}

/** Latar gradasi gelap + glow burgundy/emas + grain. Bungkus seluruh aplikasi dengan ini. */
@Composable
fun LuxuryBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val grain = remember { grainBrush() }
    Box(
        modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Lux.Midnight, Lux.Espresso, Lux.Charcoal)))
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        listOf(Lux.Burgundy.copy(alpha = 0.40f), Color.Transparent),
                        center = Offset(size.width * 0.10f, size.height * 0.12f),
                        radius = size.width * 0.95f
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        listOf(Lux.Gold.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(size.width * 0.95f, size.height * 0.85f),
                        radius = size.width * 0.90f
                    )
                )
                drawRect(grain)
            },
        content = content
    )
}

/** Efek kaca: dasar gelap transparan, kilau gradasi, garis tepi 1dp, bayangan lembut. */
fun Modifier.glass(
    shape: Shape = RoundedCornerShape(24.dp),
    base: Color = Lux.Midnight.copy(alpha = 0.35f)
): Modifier = this
    .shadow(16.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
    .clip(shape)
    .background(base)
    .background(Brush.linearGradient(listOf(Lux.Cream.copy(alpha = 0.12f), Lux.Cream.copy(alpha = 0.03f))))
    .border(
        1.dp,
        Brush.linearGradient(listOf(Lux.Cream.copy(alpha = 0.22f), Lux.Cream.copy(alpha = 0.08f))),
        shape
    )

@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().glass().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

@Composable
fun luxFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Lux.Cream, unfocusedTextColor = Lux.Cream,
    focusedContainerColor = Lux.Cream.copy(alpha = 0.06f),
    unfocusedContainerColor = Lux.Cream.copy(alpha = 0.04f),
    focusedBorderColor = Lux.Gold, unfocusedBorderColor = Lux.Cream.copy(alpha = 0.18f),
    focusedLabelColor = Lux.Gold, unfocusedLabelColor = Lux.Cream.copy(alpha = 0.6f),
    cursorColor = Lux.Gold
)