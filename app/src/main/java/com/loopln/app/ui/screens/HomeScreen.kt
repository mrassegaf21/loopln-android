package com.loopln.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.loopln.app.data.ActivityRepository
import com.loopln.app.data.BillFolder
import com.loopln.app.data.SplitBillRepository
import com.loopln.app.data.SplitBillStore
import com.loopln.app.data.formatDate
import com.loopln.app.data.todayUtcMillis
import com.loopln.app.navigation.Route
import com.loopln.app.ui.components.CameraCapture
import com.loopln.app.ui.components.ScreenHeader
import com.loopln.app.ui.components.rememberCameraController
import kotlinx.coroutines.delay

private val RayoBaseCream = Color(0xFFF6EFE2)
private val RayoCardIvory = Color(0xFFFCF7EE)
private val RayoCardBorder = Color(0xFFE4D8C4)
private val RayoTerracotta = Color(0xFFC84635)
private val RayoMustard = Color(0xFFF5B73E)
private val RayoBlushPink = Color(0xFFF7B7C4)
private val RayoEspresso = Color(0xFF231F1E)
private val RayoTaupe = Color(0xFF6E615A)

private fun rupiah(v: Long): String =
    "Rp " + v.toString().reversed().chunked(3).joinToString(".").reversed()

private fun unpaidOf(folders: List<BillFolder>): Pair<Long, Int> {
    var sum = 0L
    var people = 0
    folders.forEach { folder ->
        folder.payers.forEach { p ->
            if (!p.paid) {
                sum += p.amount
                people++
            }
        }
    }
    return sum to people
}

private fun reminderText(daysLeft: Long): String = when {
    daysLeft <= 0L -> "Hari ini"
    daysLeft == 1L -> "Besok"
    else -> "$daysLeft hari lagi"
}

@Composable
private fun AgendaCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(28.dp),
                clip = false,
                ambientColor = RayoEspresso.copy(alpha = 0.08f),
                spotColor = RayoEspresso.copy(alpha = 0.14f)
            )
            .clip(RoundedCornerShape(28.dp))
            .background(RayoCardIvory)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
private fun AddPlanCard(fontFamily: FontFamily?, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(24.dp),
                clip = false,
                ambientColor = RayoEspresso.copy(alpha = 0.08f),
                spotColor = RayoEspresso.copy(alpha = 0.14f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(RayoCardIvory)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = "Tambah rencana",
                tint = RayoTerracotta,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Tambah Rencana Baru",
                color = RayoTerracotta,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = fontFamily
            )
        }
    }
}

@Composable
fun HomeScreen(navController: NavController, name: String = "Teman") {
    val ctx = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val store = remember { SplitBillStore(ctx.applicationContext) }
    val camera = rememberCameraController()
    val fontFamily = LocalTextStyle.current.fontFamily

    val hangouts by ActivityRepository.items.collectAsState()
    val today = todayUtcMillis()
    val next = hangouts
        .filter { it.dateMillis >= today }
        .minByOrNull { it.dateMillis }

    val remoteFolders by SplitBillRepository.folders.collectAsState()
    val isBillLoading by SplitBillRepository.isLoading.collectAsState()
    val billError by SplitBillRepository.errorMessage.collectAsState()
    var localBill by remember { mutableStateOf(store.load()) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                localBill = store.load()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(Unit) {
        localBill = store.load()
        ActivityRepository.startObserving()
        SplitBillRepository.startObserving()
    }

    val activeFolders = if (!isBillLoading && billError == null) remoteFolders else localBill.folders
    val (unpaidTotal, unpaidPeople) = unpaidOf(activeFolders)

    val scroll = rememberScrollState()
    var showAgenda by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(showAgenda) {
        if (showAgenda) {
            delay(300)
            scroll.animateScrollTo(scroll.maxValue)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RayoBaseCream)
            .statusBarsPadding()
            .verticalScroll(scroll)
            .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader(title = "Halo, $name", subtitle = "Rencana dan kenangan bareng teman")

        CameraCapture(
            controller = camera,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(36.dp))
                .border(1.5.dp, RayoCardBorder, RoundedCornerShape(36.dp))
        )

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(52.dp)
                    .clickable { navController.navigate(Route.Photos.path) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.PhotoLibrary,
                    contentDescription = "Koleksi foto",
                    tint = RayoTerracotta,
                    modifier = Modifier.size(28.dp)
                )
            }

            Box(
                Modifier
                    .size(82.dp)
                    .border(4.dp, RayoTerracotta, CircleShape)
                    .padding(6.dp)
                    .background(RayoMustard, CircleShape)
                    .clickable { camera.takePhoto() }
            )

            Box(
                Modifier
                    .size(52.dp)
                    .clickable { camera.flip() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Cameraswitch,
                    contentDescription = "Putar kamera",
                    tint = RayoTerracotta,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .clickable { showAgenda = !showAgenda }
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Agenda",
                color = RayoEspresso,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = fontFamily
            )
            Icon(
                if (showAgenda) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = RayoTerracotta,
                modifier = Modifier.size(24.dp)
            )
        }

        if (showAgenda) {
            AgendaCard(
                modifier = Modifier.clickable { navController.navigate(Route.HangoutPlanner.path) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Hangout Planner",
                        color = RayoEspresso,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = fontFamily,
                        modifier = Modifier.weight(1f)
                    )
                    if (next != null) {
                        val days = (next.dateMillis - today) / 86_400_000L
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(50))
                                .background(RayoMustard.copy(alpha = 0.2f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = reminderText(days),
                                color = RayoTerracotta,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = fontFamily
                            )
                        }
                    }
                }
                if (next == null) {
                    Text(
                        text = "Belum ada rencana hangout.",
                        color = RayoTaupe,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        fontFamily = fontFamily
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = { navController.navigate(Route.HangoutPlanner.path) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RayoTerracotta,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Buat Rencana",
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            fontFamily = fontFamily
                        )
                    }
                } else {
                    Text(
                        text = next.title,
                        color = RayoEspresso,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = fontFamily
                    )
                    Text(
                        text = listOf(formatDate(next.dateMillis), next.time, next.location)
                            .filter { it.isNotBlank() }
                            .joinToString(" • "),
                        color = RayoTaupe,
                        fontSize = 13.sp,
                        fontFamily = fontFamily
                    )
                }
            }

            if (next != null) {
                AddPlanCard(
                    fontFamily = fontFamily,
                    onClick = { navController.navigate(Route.HangoutPlanner.path) }
                )
            }

            if (unpaidTotal > 0L) {
                AgendaCard(
                    modifier = Modifier.clickable { navController.navigate(Route.Split.path) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Tagihan belum lunas",
                                color = RayoEspresso,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = fontFamily
                            )
                            Text(
                                text = "${rupiah(unpaidTotal)} dari $unpaidPeople peserta",
                                color = RayoTaupe,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = fontFamily
                            )
                        }
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(50))
                                .background(RayoBlushPink.copy(alpha = 0.25f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Belum Lunas",
                                color = RayoTerracotta,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = fontFamily
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(120.dp))
        }
    }
}