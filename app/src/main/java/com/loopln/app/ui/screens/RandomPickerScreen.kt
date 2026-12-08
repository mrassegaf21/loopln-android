package com.loopln.app.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusEvent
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
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.loopln.app.data.SpinStore
import com.loopln.app.data.WishlistRepository
import com.loopln.app.navigation.Route
import com.loopln.app.ui.theme.Mint
import com.loopln.app.ui.theme.NavyDeep
import com.loopln.app.ui.theme.Orange
import com.loopln.app.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val RedAccent = Color(0xFFE53935)
private val NavyLight = Color(0xFF2A3F8F)
private val FieldSlateBlue = Color(0xFF233E68)
private val FieldPlaceholderLight = Color(0xFFB8C7DC)

/** Banner judul biru dengan lingkaran dekoratif. */
@Composable
private fun SpinBanner() {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(NavyDeep)
    ) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 30.dp, y = (-30).dp)
                .size(120.dp)
                .background(Orange, CircleShape)
        )
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-48).dp, y = 28.dp)
                .size(72.dp)
                .background(Mint.copy(alpha = 0.35f), CircleShape)
        )
        Column(
            Modifier.padding(start = 24.dp, end = 72.dp, top = 28.dp, bottom = 28.dp)
        ) {
            Text(
                "Spin Wheel",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Bingung pilih? Biar roda yang menentukan",
                color = Mint,
                fontSize = 14.sp
            )
        }
    }
}

/** Tombol pil kuning dengan tulisan biru. */
@Composable
private fun OrangePill(text: String, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(Orange)
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = NavyDeep, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RandomPickerScreen(navController: NavController) {
    val ctx = LocalContext.current
    val store = remember { SpinStore(ctx.applicationContext) }
    var text by remember { mutableStateOf(store.text) }
    var results by remember { mutableStateOf(store.results) }
    val wishes by WishlistRepository.items.collectAsState()
    val items = remember(text) { text.lines().map { it.trim() }.filter { it.isNotEmpty() } }
    val rotation = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var spinning by remember { mutableStateOf(false) }
    var winner by remember { mutableStateOf<String?>(null) }
    val fieldBringIntoView = remember { BringIntoViewRequester() }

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
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SpinBanner() }
        item { SpinWheel(items, rotation.value, Modifier.fillMaxWidth().padding(8.dp)) }
        item {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Button(
                    onClick = { spin() },
                    enabled = items.size >= 2 && !spinning,
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 32.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Orange,
                        contentColor = NavyDeep,
                        disabledContainerColor = Orange.copy(alpha = 0.5f),
                        disabledContentColor = NavyDeep.copy(alpha = 0.6f)
                    )
                ) {
                    Text(
                        if (spinning) "Memutar..." else "Tap to Spin",
                        color = NavyDeep,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        winner?.let { w ->
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(NavyDeep)
                ) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 30.dp, y = (-30).dp)
                            .size(110.dp)
                            .background(Orange.copy(alpha = 0.9f), CircleShape)
                    )
                    Box(
                        Modifier
                            .align(Alignment.BottomStart)
                            .offset(x = (-24).dp, y = 24.dp)
                            .size(80.dp)
                            .background(Mint.copy(alpha = 0.25f), CircleShape)
                    )
                    Column(Modifier.padding(24.dp)) {
                        Text("Pemenang", color = Color.White, fontSize = 15.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            w, color = Color.White,
                            fontSize = 26.sp, fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(20.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            OrangePill("Jadikan Rencana Hangout") {
                                navController.navigate(
                                    Route.HangoutPlanner.path + "?title=" + Uri.encode(w)
                                )
                            }
                        }
                    }
                }
            }
        }
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(NavyDeep)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "Daftar pilihan", color = Color.White,
                    fontSize = 18.sp, fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewRequester(fieldBringIntoView)
                ) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { setText(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusEvent { state ->
                                if (state.isFocused) {
                                    scope.launch {
                                        delay(300)
                                        fieldBringIntoView.bringIntoView()
                                    }
                                }
                            },
                        minLines = 5,
                        singleLine = false,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = FieldSlateBlue,
                            unfocusedContainerColor = FieldSlateBlue,
                            disabledContainerColor = FieldSlateBlue,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            disabledBorderColor = Color.Transparent,
                            errorBorderColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = Orange
                        )
                    )
                    if (text.isEmpty()) {
                        Text(
                            text = "Isi satu pilihan per baris",
                            color = FieldPlaceholderLight,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(horizontal = 16.dp, vertical = 16.dp)
                        )
                    }
                }
                OrangePill("Dari Wishlist") {
                    if (wishes.isNotEmpty()) setText(wishes.joinToString("\n") { it.title })
                }
            }
        }
        item {
            Text(
                "Results", color = NavyDeep,
                fontSize = 18.sp, fontWeight = FontWeight.Bold
            )
        }
        if (results.isEmpty()) {
            item { Text("Belum ada hasil.", color = TextSecondary) }
        } else {
            val ordered = results.reversed()
            itemsIndexed(ordered) { i, r ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Mint)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${i + 1}.", color = NavyDeep, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Text(r, color = NavyDeep)
                }
            }
            item {
                TextButton(onClick = { results = emptyList(); store.results = emptyList() }) {
                    Text("Hapus riwayat", color = NavyDeep, fontWeight = FontWeight.SemiBold)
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
            drawCircle(NavyDeep, radius * 0.95f)
        } else {
            val sweep = 360f / n
            rotate(rotation, pivot = center) {
                items.forEachIndexed { i, label ->
                    var color = if (i % 2 == 0) NavyDeep else Mint
                    if (i == n - 1 && n > 1 && color == NavyDeep) color = NavyLight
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
                    paint.color = (if (color == Mint) NavyDeep else Color.White).toArgb()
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
        drawCircle(Orange, radius * 0.95f, style = Stroke(width = radius * 0.05f))
        drawCircle(RedAccent, radius * 0.07f)
        val pointer = Path().apply {
            moveTo(center.x, center.y - radius * 0.80f)
            lineTo(center.x - radius * 0.07f, center.y - radius * 1.0f)
            lineTo(center.x + radius * 0.07f, center.y - radius * 1.0f)
            close()
        }
        drawPath(pointer, RedAccent)
    }
}