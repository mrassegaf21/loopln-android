package com.loopln.app.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.loopln.app.data.PlaceRepository
import com.loopln.app.data.SpinStore
import com.loopln.app.data.WishlistRepository
import com.loopln.app.navigation.Route
import com.loopln.app.ui.components.LiButton
import com.loopln.app.ui.components.LiCard
import com.loopln.app.ui.components.LiChip
import com.loopln.app.ui.components.LiField
import com.loopln.app.ui.components.LiRoyal
import com.loopln.app.ui.theme.Ink
import com.loopln.app.ui.theme.LiTheme
import com.loopln.app.ui.theme.Lime
import com.loopln.app.ui.theme.Navy
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun RandomPickerScreen(navController: NavController) {
    val c = LiTheme.colors
    val ctx = LocalContext.current
    val store = remember { SpinStore(ctx.applicationContext) }
    var text by remember { mutableStateOf(store.text) }
    var results by remember { mutableStateOf(store.results) }
    val places by PlaceRepository.items.collectAsState()
    val wishes by WishlistRepository.items.collectAsState()

    val items = remember(text) { text.lines().map { it.trim() }.filter { it.isNotEmpty() } }
    val rotation = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var spinning by remember { mutableStateOf(false) }
    var winner by remember { mutableStateOf<String?>(null) }

    fun setText(v: String) {
        text = v
        store.text = v
    }

    fun spin() {
        if (items.size < 2 || spinning) return
        spinning = true
        winner = null
        scope.launch {
            val target = rotation.value + 360f * 5 + Random.nextFloat() * 360f
            rotation.animateTo(target, tween(4000, easing = FastOutSlowInEasing))
            val result = items[wheelWinnerIndex(rotation.value, items.size)]
            winner = result
            results = listOf(result) + results
            store.results = results
            spinning = false
        }
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                "Spin Wheel", color = c.text,
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold
            )
        }
        item { SpinWheel(items, rotation.value, Modifier.fillMaxWidth().padding(8.dp)) }
        item {
            LiButton(
                if (spinning) "Memutar..." else "Tap to Spin", { spin() },
                Modifier.fillMaxWidth().height(56.dp),
                lime = true, enabled = items.size >= 2 && !spinning
            )
        }
        winner?.let { w ->
            item {
                Column(
                    Modifier.fillMaxWidth().background(Lime, RoundedCornerShape(16.dp)).padding(16.dp)
                ) {
                    Text("Pemenang", color = Ink)
                    Text(
                        w, color = Ink,
                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    LiButton("Jadikan Rencana Hangout", {
                        navController.navigate(Route.HangoutPlanner.path + "?title=" + Uri.encode(w))
                    })
                }
            }
        }
        item {
            LiCard {
                Text("Daftar pilihan (satu per baris)", color = c.text, fontWeight = FontWeight.SemiBold)
                LiField(text, { setText(it) }, "Tempat / kuliner", singleLine = false, minLines = 4)
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiChip("Shuffle") { setText(items.shuffled().joinToString("\n")) }
                    LiChip("Sort") { setText(items.sorted().joinToString("\n")) }
                    LiChip("Dari Places") {
                        if (places.isNotEmpty()) setText(places.joinToString("\n") { it.name })
                    }
                    LiChip("Dari Wishlist") {
                        if (wishes.isNotEmpty()) setText(wishes.joinToString("\n") { it.title })
                    }
                }
            }
        }
        item { Text("Results", color = c.text, fontWeight = FontWeight.SemiBold) }
        if (results.isEmpty()) {
            item { Text("Belum ada hasil.", color = c.textSecondary) }
        } else {
            itemsIndexed(results) { i, r ->
                Row(
                    Modifier.fillMaxWidth().background(c.surface, RoundedCornerShape(12.dp)).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // nomor urut sebagai highlight Lime
                    Text("${results.size - i}.", color = Lime, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Text(r, color = c.text)
                }
            }
            item {
                TextButton(onClick = { results = emptyList(); store.results = emptyList() }) {
                    Text("Hapus riwayat", color = c.text)
                }
            }
        }
    }
}

/** Index pemenang dari rotasi roda (derajat, searah jarum jam). Pointer ada di atas. */
private fun wheelWinnerIndex(rotation: Float, count: Int): Int {
    if (count <= 0) return -1
    val sweep = 360f / count
    val angle = ((360f - (rotation % 360f)) + 360f) % 360f
    return (angle / sweep).toInt().coerceIn(0, count - 1)
}

@Composable
private fun SpinWheel(items: List<String>, rotation: Float, modifier: Modifier = Modifier) {
    val palette = listOf(Navy, LiRoyal, Lime)
    val pointerColor = Color.White
    val paint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
    }

    Canvas(modifier.aspectRatio(1f)) {
        val radius = size.minDimension / 2f
        val n = items.size

        if (n == 0) {
            drawCircle(Navy, radius * 0.95f)
        } else {
            val sweep = 360f / n
            rotate(rotation, pivot = center) {
                items.forEachIndexed { i, label ->
                    var color = palette[i % palette.size]
                    // irisan terakhir tidak boleh sama warna dengan irisan pertama
                    if (i == n - 1 && n > 1 && color == palette[0]) color = palette[1]
                    val start = -90f + i * sweep
                    drawArc(
                        color = color,
                        startAngle = start,
                        sweepAngle = sweep,
                        useCenter = true,
                        topLeft = Offset(center.x - radius * 0.95f, center.y - radius * 0.95f),
                        size = Size(radius * 1.9f, radius * 1.9f)
                    )
                    val mid = Math.toRadians((start + sweep / 2f).toDouble())
                    val x = center.x + (radius * 0.6f * cos(mid)).toFloat()
                    val y = center.y + (radius * 0.6f * sin(mid)).toFloat()
                    // Lime terang: teks hitam. Navy dan Royal: teks putih
                    paint.color = (if (color == Lime) Ink else Color.White).toArgb()
                    paint.textSize = radius * 0.11f
                    drawIntoCanvas { canvas ->
                        val nc = canvas.nativeCanvas
                        nc.save()
                        nc.rotate(Math.toDegrees(mid).toFloat(), x, y)
                        nc.drawText(label.take(12), x, y + paint.textSize / 3f, paint)
                        nc.restore()
                    }
                }
            }
        }

        // ring luar dan hub tengah
        drawCircle(Lime, radius * 0.95f, style = Stroke(width = radius * 0.05f))
        drawCircle(Ink, radius * 0.12f)
        drawCircle(Lime, radius * 0.12f, style = Stroke(width = radius * 0.03f))

        // pointer di atas
        val pointer = Path().apply {
            moveTo(center.x, center.y - radius * 0.80f)
            lineTo(center.x - radius * 0.07f, center.y - radius * 1.0f)
            lineTo(center.x + radius * 0.07f, center.y - radius * 1.0f)
            close()
        }
        drawPath(pointer, pointerColor)
    }
}