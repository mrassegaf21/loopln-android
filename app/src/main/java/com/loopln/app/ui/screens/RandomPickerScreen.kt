package com.loopln.app.ui.screens

import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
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
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import androidx.navigation.NavController
import com.loopln.app.R
import com.loopln.app.data.SpinStore
import com.loopln.app.data.SpinWheelRepository
import com.loopln.app.data.WishlistRepository
import com.loopln.app.navigation.Route
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val RayoBaseCream = Color(0xFFF6EFE2)
private val RayoCardIvory = Color(0xFFFCF7EE)
private val RayoFieldBg = Color(0xFFF2E9DA)
private val RayoTerracotta = Color(0xFFC84635)
private val RayoMustard = Color(0xFFF5B73E)
private val RayoBlushPink = Color(0xFFF7B7C4)
private val RayoSkyBlue = Color(0xFFB4CFE0)
private val RayoSageGreen = Color(0xFF7FA39E)
private val RayoEspresso = Color(0xFF231F1E)
private val RayoTaupe = Color(0xFF6E615A)

private fun Modifier.raisedCardSurface(
    baseColor: Color,
    highlightColor: Color = Color.White,
    shape: Shape = RoundedCornerShape(28.dp),
    elevation: Dp = 10.dp
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        clip = false,
        ambientColor = RayoEspresso.copy(alpha = 0.12f),
        spotColor = RayoEspresso.copy(alpha = 0.20f)
    )
    .clip(shape)
    .background(
        brush = Brush.verticalGradient(
            0.0f to highlightColor.copy(alpha = 0.72f),
            0.16f to baseColor,
            1.0f to baseColor
        )
    )

@Composable
private fun SpinBanner(fontFamily: FontFamily?) {
    val bannerShape = RoundedCornerShape(28.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .raisedCardSurface(
                baseColor = RayoTerracotta,
                highlightColor = Color(0xFFE56A58),
                shape = bannerShape,
                elevation = 12.dp
            )
    ) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 30.dp, y = (-30).dp)
                .size(120.dp)
                .background(RayoMustard.copy(alpha = 0.9f), CircleShape)
        )
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-48).dp, y = 28.dp)
                .size(72.dp)
                .background(RayoBlushPink.copy(alpha = 0.55f), CircleShape)
        )
        Column(
            Modifier.padding(start = 24.dp, end = 64.dp, top = 28.dp, bottom = 28.dp)
        ) {
            Text(
                text = "Spin Wheel",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = fontFamily
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Biar roda yang menentukan",
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 14.sp,
                fontFamily = fontFamily
            )
        }
    }
}

@Composable
private fun AccentPill(
    text: String,
    fontFamily: FontFamily?,
    containerColor: Color = RayoMustard,
    contentColor: Color = RayoEspresso,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = fontFamily
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RandomPickerScreen(navController: NavController) {
    val ctx = LocalContext.current
    val store = remember { SpinStore(ctx.applicationContext) }
    val fontFamily = LocalTextStyle.current.fontFamily

    val remoteState by SpinWheelRepository.state.collectAsState()
    val hasRemoteState by SpinWheelRepository.hasRemoteState.collectAsState()
    val spinError by SpinWheelRepository.errorMessage.collectAsState()

    var text by remember { mutableStateOf(store.text) }
    var results by remember { mutableStateOf(store.results) }
    var syncError by remember { mutableStateOf<String?>(null) }
    var isEditingLocally by remember { mutableStateOf(false) }
    var textSyncJob by remember { mutableStateOf<Job?>(null) }

    val wishes by WishlistRepository.items.collectAsState()
    val items = remember(text) { text.lines().map { it.trim() }.filter { it.isNotEmpty() } }
    val rotation = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var spinning by remember { mutableStateOf(false) }
    var winner by remember { mutableStateOf<String?>(null) }
    val fieldBringIntoView = remember { BringIntoViewRequester() }

    LaunchedEffect(Unit) {
        WishlistRepository.startObserving()
        SpinWheelRepository.startObserving()
        SpinWheelRepository.migrateLocalIfNeeded(store)
    }

    LaunchedEffect(hasRemoteState, remoteState) {
        if (hasRemoteState && !isEditingLocally) {
            text = remoteState.optionsText
            results = remoteState.results
            store.text = remoteState.optionsText
            store.results = remoteState.results
        }
    }

    fun persistCloud(nextText: String, nextResults: List<String>) {
        scope.launch {
            SpinWheelRepository.save(nextText, nextResults).onSuccess {
                syncError = null
            }.onFailure { err ->
                syncError = err.localizedMessage ?: "Gagal menyinkronkan Spin Wheel"
            }
        }
    }

    fun setText(v: String, immediate: Boolean = false) {
        val limited = v.take(2000)
        text = limited
        store.text = limited
        textSyncJob?.cancel()
        if (immediate) {
            isEditingLocally = false
            persistCloud(limited, results)
        } else {
            isEditingLocally = true
            textSyncJob = scope.launch {
                delay(550.milliseconds)
                SpinWheelRepository.save(limited, results).onSuccess {
                    syncError = null
                }.onFailure { err ->
                    syncError = err.localizedMessage ?: "Gagal menyinkronkan pilihan"
                }
                isEditingLocally = false
            }
        }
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
            val nextResults = (listOf(result) + results).take(50)
            results = nextResults
            store.results = nextResults
            persistCloud(text, nextResults)
            spinning = false
        }
    }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(RayoBaseCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SpinBanner(fontFamily = fontFamily) }

        val activeError = syncError ?: spinError
        if (activeError != null) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(RayoBlushPink.copy(alpha = 0.35f))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = activeError,
                        color = RayoEspresso,
                        fontSize = 13.sp,
                        fontFamily = fontFamily,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            syncError = null
                            SpinWheelRepository.startObserving(forceRestart = true)
                            persistCloud(text, results)
                        }
                    ) {
                        Text(
                            text = "Coba lagi",
                            color = RayoTerracotta,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = fontFamily
                        )
                    }
                }
            }
        }

        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .raisedCardSurface(
                        baseColor = RayoCardIvory,
                        highlightColor = Color.White,
                        shape = RoundedCornerShape(28.dp),
                        elevation = 10.dp
                    )
                    .padding(16.dp)
            ) {
                SpinWheel(
                    items = items,
                    rotation = rotation.value,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                )
            }
        }

        item {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Button(
                    onClick = { spin() },
                    enabled = items.size >= 2 && !spinning,
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(50),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 8.dp,
                        pressedElevation = 2.dp
                    ),
                    contentPadding = PaddingValues(horizontal = 32.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RayoTerracotta,
                        contentColor = Color.White,
                        disabledContainerColor = RayoTerracotta.copy(alpha = 0.45f),
                        disabledContentColor = Color.White.copy(alpha = 0.7f)
                    )
                ) {
                    Text(
                        text = if (spinning) "Memutar..." else "Tap to Spin",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = fontFamily
                    )
                }
            }
        }

        winner?.let { w ->
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .raisedCardSurface(
                            baseColor = RayoCardIvory,
                            highlightColor = Color.White,
                            shape = RoundedCornerShape(28.dp),
                            elevation = 11.dp
                        )
                ) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 26.dp, y = (-26).dp)
                            .size(100.dp)
                            .background(RayoMustard.copy(alpha = 0.45f), CircleShape)
                    )
                    Box(
                        Modifier
                            .align(Alignment.BottomStart)
                            .offset(x = (-24).dp, y = 24.dp)
                            .size(76.dp)
                            .background(RayoBlushPink.copy(alpha = 0.45f), CircleShape)
                    )
                    Column(Modifier.padding(24.dp)) {
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(50))
                                .background(RayoMustard.copy(alpha = 0.25f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Pemenang",
                                color = RayoEspresso,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = fontFamily
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = w,
                            color = RayoEspresso,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = fontFamily
                        )
                        Spacer(Modifier.height(18.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            AccentPill(
                                text = "Jadikan Rencana Hangout",
                                fontFamily = fontFamily,
                                containerColor = RayoTerracotta,
                                contentColor = Color.White
                            ) {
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
                    .raisedCardSurface(
                        baseColor = RayoCardIvory,
                        highlightColor = Color.White,
                        shape = RoundedCornerShape(28.dp),
                        elevation = 10.dp
                    )
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Daftar pilihan",
                    color = RayoEspresso,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = fontFamily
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
                            .raisedCardSurface(
                                baseColor = RayoFieldBg,
                                highlightColor = Color.White,
                                shape = RoundedCornerShape(20.dp),
                                elevation = 3.dp
                            )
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
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = RayoFieldBg,
                            disabledContainerColor = RayoFieldBg,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            disabledBorderColor = Color.Transparent,
                            errorBorderColor = Color.Transparent,
                            focusedTextColor = RayoEspresso,
                            unfocusedTextColor = RayoEspresso,
                            cursorColor = RayoTerracotta
                        )
                    )
                    if (text.isEmpty()) {
                        Text(
                            text = "Isi satu pilihan per baris",
                            color = RayoTaupe,
                            fontSize = 14.sp,
                            fontFamily = fontFamily,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(horizontal = 16.dp, vertical = 16.dp)
                        )
                    }
                }
                AccentPill(
                    text = "Dari Wishlist",
                    fontFamily = fontFamily,
                    containerColor = RayoMustard,
                    contentColor = RayoEspresso
                ) {
                    if (wishes.isNotEmpty()) {
                        setText(wishes.joinToString("\n") { it.title }, immediate = true)
                    }
                }
            }
        }

        item {
            Text(
                text = "Results",
                color = RayoEspresso,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = fontFamily
            )
        }

        if (results.isEmpty()) {
            item {
                Text(
                    text = "Belum ada hasil.",
                    color = RayoTaupe,
                    fontFamily = fontFamily
                )
            }
        } else {
            val ordered = results.reversed()
            itemsIndexed(ordered) { i, r ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .raisedCardSurface(
                            baseColor = RayoCardIvory,
                            highlightColor = Color.White,
                            shape = RoundedCornerShape(20.dp),
                            elevation = 6.dp
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(RayoBlushPink.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${i + 1}",
                            color = RayoTerracotta,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = fontFamily
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = r,
                        color = RayoEspresso,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = fontFamily
                    )
                }
            }
            item {
                TextButton(
                    onClick = {
                        results = emptyList()
                        store.results = emptyList()
                        persistCloud(text, emptyList())
                    }
                ) {
                    Text(
                        text = "Hapus riwayat",
                        color = RayoTerracotta,
                        fontWeight = FontWeight.Medium,
                        fontFamily = fontFamily
                    )
                }
            }
        }
    }
}

private fun wheelWinnerIndex(rotation: Float, count: Int): Int {
    if (count <= 0) return -1
    val sweep = 360f / count
    val angle = ((360f - (rotation % 360f)) + 360f) % 360f
    return (angle / sweep).toInt().coerceIn(0, count - 1)
}

@Composable
private fun SpinWheel(items: List<String>, rotation: Float, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val fredokaTypeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.fredoka_medium)
    }
    val paint = remember(fredokaTypeface) {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            if (fredokaTypeface != null) {
                typeface = fredokaTypeface
            }
        }
    }
    val sliceColors = remember {
        listOf(
            RayoBlushPink,
            RayoMustard,
            RayoSkyBlue,
            RayoTerracotta,
            RayoCardIvory,
            RayoSageGreen
        )
    }
    Canvas(modifier.aspectRatio(1f)) {
        val outerRadius = size.minDimension * 0.47f
        val rimWidth = outerRadius * 0.135f
        val innerRadius = outerRadius - rimWidth
        val n = items.size

        drawCircle(
            color = RayoEspresso.copy(alpha = 0.08f),
            radius = outerRadius * 1.015f,
            center = Offset(center.x, center.y + outerRadius * 0.025f)
        )

        rotate(rotation, pivot = center) {
            if (n == 0) {
                drawCircle(RayoBaseCream, innerRadius, center = center)
            } else {
                val sweep = 360f / n
                items.forEachIndexed { i, label ->
                    val sliceColor = sliceColors[i % sliceColors.size]
                    val start = -90f + i * sweep
                    drawArc(
                        color = sliceColor,
                        startAngle = start,
                        sweepAngle = sweep,
                        useCenter = true,
                        topLeft = Offset(center.x - innerRadius, center.y - innerRadius),
                        size = Size(innerRadius * 2f, innerRadius * 2f)
                    )

                    val midDeg = start + sweep / 2f
                    val midRad = Math.toRadians(midDeg.toDouble())
                    val textR = innerRadius * 0.56f
                    val x = center.x + (textR * cos(midRad)).toFloat()
                    val y = center.y + (textR * sin(midRad)).toFloat()
                    paint.color = (if (sliceColor == RayoTerracotta) Color.White else RayoEspresso).toArgb()
                    paint.textSize = (innerRadius * 0.12f).coerceAtMost(32f)
                    drawIntoCanvas { canvas ->
                        val nc = canvas.nativeCanvas
                        nc.save()
                        nc.rotate(midDeg, x, y)
                        nc.drawText(label.take(12), x, y + paint.textSize / 3f, paint)
                        nc.restore()
                    }
                }

                val dividerStroke = (innerRadius * 0.014f).coerceAtLeast(1.5f)
                for (i in 0 until n) {
                    val boundaryRad = Math.toRadians((-90.0 + i * sweep))
                    val endX = center.x + (innerRadius * cos(boundaryRad)).toFloat()
                    val endY = center.y + (innerRadius * sin(boundaryRad)).toFloat()
                    drawLine(
                        color = RayoCardIvory.copy(alpha = 0.85f),
                        start = center,
                        end = Offset(endX, endY),
                        strokeWidth = dividerStroke,
                        cap = StrokeCap.Round
                    )
                }
            }

            drawCircle(
                color = RayoTerracotta,
                radius = outerRadius,
                center = center,
                style = Stroke(width = rimWidth)
            )
            drawCircle(
                color = RayoMustard.copy(alpha = 0.75f),
                radius = outerRadius + rimWidth * 0.48f,
                center = center,
                style = Stroke(width = (rimWidth * 0.055f).coerceAtLeast(1.2f))
            )
            drawCircle(
                color = RayoMustard.copy(alpha = 0.65f),
                radius = innerRadius,
                center = center,
                style = Stroke(width = (rimWidth * 0.055f).coerceAtLeast(1.2f))
            )

            val pegCount = 12
            val pegTrackRadius = outerRadius - rimWidth * 0.5f
            val pegDotRadius = rimWidth * 0.14f
            for (p in 0 until pegCount) {
                val angleRad = Math.toRadians(-90.0 + p * (360.0 / pegCount))
                val px = center.x + (pegTrackRadius * cos(angleRad)).toFloat()
                val py = center.y + (pegTrackRadius * sin(angleRad)).toFloat()
                drawCircle(
                    color = Color(0xFFFFE082),
                    radius = pegDotRadius,
                    center = Offset(px, py)
                )
            }
        }

        val knobR = innerRadius * 0.165f
        drawIntoCanvas { canvas ->
            val gradient = RadialGradient(
                center.x - knobR * 0.25f,
                center.y - knobR * 0.25f,
                knobR * 1.2f,
                intArrayOf(
                    Color(0xFFFFE599).toArgb(),
                    RayoMustard.toArgb(),
                    Color(0xFFC78A1E).toArgb()
                ),
                floatArrayOf(0f, 0.65f, 1f),
                Shader.TileMode.CLAMP
            )
            val knobPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = gradient }
            canvas.nativeCanvas.drawCircle(center.x, center.y, knobR, knobPaint)
        }
        drawCircle(
            color = RayoTerracotta.copy(alpha = 0.7f),
            radius = knobR,
            center = center,
            style = Stroke(width = knobR * 0.11f)
        )
        drawCircle(
            color = RayoEspresso,
            radius = knobR * 0.24f,
            center = center
        )

        val topY = center.y - outerRadius - rimWidth * 0.22f
        val tipY = center.y - innerRadius * 0.76f
        val halfW = rimWidth * 0.5f
        val pointerPath = Path().apply {
            moveTo(center.x, tipY)
            cubicTo(
                center.x - halfW * 1.15f, topY + (tipY - topY) * 0.45f,
                center.x - halfW, topY,
                center.x, topY
            )
            cubicTo(
                center.x + halfW, topY,
                center.x + halfW * 1.15f, topY + (tipY - topY) * 0.45f,
                center.x, tipY
            )
            close()
        }
        drawPath(pointerPath, color = RayoTerracotta)
        drawPath(pointerPath, color = RayoMustard, style = Stroke(width = rimWidth * 0.09f))
        drawCircle(
            color = RayoCardIvory,
            radius = rimWidth * 0.17f,
            center = Offset(center.x, topY + rimWidth * 0.35f)
        )
    }
}