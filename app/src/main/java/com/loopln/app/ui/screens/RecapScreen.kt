package com.loopln.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.loopln.app.data.ActivityRepository
import com.loopln.app.data.DiaryPhoto
import com.loopln.app.data.SplitBillStore
import com.loopln.app.data.UploadStatus
import com.loopln.app.ui.theme.LooplnTheme
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val RayoBaseCream = Color(0xFFF6EFE2)
private val RayoCardIvory = Color(0xFFFCF7EE)
private val RayoCardBorder = Color(0xFFE4D8C4)
private val RayoTerracotta = Color(0xFFC84635)
private val RayoMustard = Color(0xFFF5B73E)
private val RayoBlushPink = Color(0xFFF7B7C4)
private val RayoSkyBlue = Color(0xFFB4CFE0)
private val RayoEspresso = Color(0xFF231F1E)
private val RayoTaupe = Color(0xFF6E615A)

private enum class ArchiveViewMode {
    CALENDAR,
    GRID
}

private fun formatRupiah(value: Long): String =
    "Rp " + value.toString().reversed().chunked(3).joinToString(".").reversed()

private val IndonesianLocale: Locale = Locale.forLanguageTag("id-ID")

private fun formatMonthTitle(yearMonth: YearMonth): String {
    val formatter = DateTimeFormatter.ofPattern("MMMM yyyy", IndonesianLocale)
    val raw = yearMonth.format(formatter)
    return raw.replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(IndonesianLocale) else it.toString()
    }
}

private fun formatDayTime(millis: Long): String {
    val formatter = DateTimeFormatter.ofPattern("d MMM yyyy • HH:mm", IndonesianLocale)
    return Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(formatter)
}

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
private fun RecapBanner(
    title: String = "Recap",
    subtitle: String = "Kumpulan kenangan bareng teman"
) {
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
                text = title,
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = Color.White,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun RecapScreen(diaryViewModel: DiaryViewModel = viewModel()) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val diaryState by diaryViewModel.uiState.collectAsState()
    val hangouts by ActivityRepository.items.collectAsState()

    val billStore = remember { SplitBillStore(context.applicationContext) }
    var billState by remember { mutableStateOf(billStore.load()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                billState = billStore.load()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(Unit) {
        billState = billStore.load()
    }

    val totalBillAmount = remember(billState) {
        val folderTotal = billState.folders.sumOf { it.total }
        if (folderTotal > 0L) folderTotal else billState.total
    }

    RecapContent(
        hangoutCount = hangouts.size,
        totalBill = formatRupiah(totalBillAmount),
        diaryState = diaryState,
        onRetry = diaryViewModel::retry,
        onDeletePhoto = diaryViewModel::deletePhoto
    )
}

@Composable
fun RecapContent(
    hangoutCount: Int,
    totalBill: String,
    diaryState: DiaryUiState,
    onRetry: () -> Unit = {},
    onDeletePhoto: (DiaryPhoto) -> Unit = {}
) {
    var viewMode by remember { mutableStateOf(ArchiveViewMode.CALENDAR) }
    var selectedPhotos by remember { mutableStateOf<List<DiaryPhoto>?>(null) }
    var initialPageIndex by remember { mutableStateOf(0) }

    BackHandler(enabled = selectedPhotos != null) {
        selectedPhotos = null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RayoBaseCream)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 132.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { RecapBanner() }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(RayoBlushPink.copy(alpha = 0.65f))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = hangoutCount.toString(),
                            color = RayoEspresso,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Rencana",
                            color = RayoEspresso.copy(alpha = 0.78f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(RayoSkyBlue.copy(alpha = 0.55f))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = diaryState.photos.size.toString(),
                            color = RayoEspresso,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Kenangan",
                            color = RayoEspresso.copy(alpha = 0.78f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(RayoCardIvory)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Total Patungan",
                        color = RayoTaupe,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = totalBill,
                        color = RayoEspresso,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            item {
                DiaryArchiveHeader(
                    viewMode = viewMode,
                    onChangeMode = { viewMode = it },
                    uploadStatus = diaryState.uploadStatus
                )
            }

            if (diaryState.errorMessage != null) {
                item {
                    DiaryErrorCard(
                        message = diaryState.errorMessage,
                        onRetry = onRetry
                    )
                }
            }

            if (diaryState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(28.dp))
                            .background(RayoCardIvory)
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = RayoTerracotta)
                    }
                }
            } else if (viewMode == ArchiveViewMode.CALENDAR) {
                items(
                    items = diaryState.months,
                    key = { it.toString() }
                ) { yearMonth ->
                    DiaryMonthCalendarCard(
                        yearMonth = yearMonth,
                        photosByDate = diaryState.photosByDate,
                        onDateClick = { dayPhotos ->
                            initialPageIndex = 0
                            selectedPhotos = dayPhotos
                        }
                    )
                }

                if (diaryState.photos.isEmpty() && diaryState.errorMessage == null) {
                    item { EmptyDiaryHintCard() }
                }
            } else {
                if (diaryState.photos.isEmpty()) {
                    item { EmptyDiaryHintCard() }
                } else {
                    val rows = diaryState.photos.chunked(3)
                    items(rows) { rowPhotos ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPhotos.forEach { photo ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(RayoCardIvory)
                                        .clickable {
                                            val index = diaryState.photos.indexOf(photo).coerceAtLeast(0)
                                            initialPageIndex = index
                                            selectedPhotos = diaryState.photos
                                        }
                                ) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(photo.imageUrl)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "Foto diary",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                            repeat(3 - rowPhotos.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        selectedPhotos?.let { activeList ->
            DiaryStoryViewerOverlay(
                photos = activeList,
                initialIndex = initialPageIndex,
                currentUid = diaryState.currentUid,
                onClose = { selectedPhotos = null },
                onDelete = { photo ->
                    onDeletePhoto(photo)
                    val remaining = activeList.filterNot { it.id == photo.id }
                    if (remaining.isEmpty()) {
                        selectedPhotos = null
                    } else {
                        initialPageIndex = initialPageIndex.coerceAtMost(remaining.lastIndex)
                        selectedPhotos = remaining
                    }
                }
            )
        }
    }
}

@Composable
private fun DiaryArchiveHeader(
    viewMode: ArchiveViewMode,
    onChangeMode: (ArchiveViewMode) -> Unit,
    uploadStatus: UploadStatus
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Diary Archive",
                    color = RayoEspresso,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Jejak foto harian bareng teman",
                    color = RayoEspresso.copy(alpha = 0.72f),
                    fontSize = 13.sp
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(RayoCardIvory)
                    .border(1.dp, RayoCardBorder, RoundedCornerShape(50))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ModeSwitchIcon(
                    selected = viewMode == ArchiveViewMode.CALENDAR,
                    icon = Icons.Default.CalendarMonth,
                    contentDescription = "Tampilan Kalender",
                    onClick = { onChangeMode(ArchiveViewMode.CALENDAR) }
                )
                ModeSwitchIcon(
                    selected = viewMode == ArchiveViewMode.GRID,
                    icon = Icons.Default.GridView,
                    contentDescription = "Tampilan Grid",
                    onClick = { onChangeMode(ArchiveViewMode.GRID) }
                )
            }
        }

        if (uploadStatus is UploadStatus.Uploading) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(RayoMustard.copy(alpha = 0.2f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = RayoTerracotta
                )
                Text(
                    text = "Mengunggah foto terbaru ke Diary Archive...",
                    color = RayoEspresso,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        } else if (uploadStatus is UploadStatus.Error) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(RayoBlushPink.copy(alpha = 0.4f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Gagal upload foto ke Firebase: ${uploadStatus.message}",
                    color = RayoEspresso,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun ModeSwitchIcon(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (selected) RayoTerracotta else Color.Transparent)
            .clickable(role = Role.Tab) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) Color.White else RayoEspresso.copy(alpha = 0.72f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun DiaryMonthCalendarCard(
    yearMonth: YearMonth,
    photosByDate: Map<LocalDate, List<DiaryPhoto>>,
    onDateClick: (List<DiaryPhoto>) -> Unit
) {
    val weekHeaders = remember { listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab") }
    val firstDay = remember(yearMonth) { yearMonth.atDay(1) }
    val daysInMonth = remember(yearMonth) { yearMonth.lengthOfMonth() }
    val leadingEmpty = remember(firstDay) { firstDay.dayOfWeek.value % 7 }

    val cells = remember(yearMonth, leadingEmpty, daysInMonth) {
        val totalSlots = leadingEmpty + daysInMonth
        val trailingEmpty = (7 - (totalSlots % 7)) % 7
        buildList<Int?> {
            repeat(leadingEmpty) { add(null) }
            for (d in 1..daysInMonth) add(d)
            repeat(trailingEmpty) { add(null) }
        }.chunked(7)
    }

    Column(
        modifier = Modifier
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
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = formatMonthTitle(yearMonth),
            color = RayoEspresso,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            weekHeaders.forEach { dayLabel ->
                Text(
                    text = dayLabel,
                    color = RayoTaupe,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            cells.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    week.forEach { dayNumber ->
                        if (dayNumber == null) {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            )
                        } else {
                            val date = yearMonth.atDay(dayNumber)
                            val dayPhotos = photosByDate[date].orEmpty()
                            DiaryCalendarDayCell(
                                dayNumber = dayNumber,
                                photos = dayPhotos,
                                isToday = date == LocalDate.now(),
                                onClick = {
                                    if (dayPhotos.isNotEmpty()) {
                                        onDateClick(dayPhotos)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiaryCalendarDayCell(
    dayNumber: Int,
    photos: List<DiaryPhoto>,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coverPhoto = photos.firstOrNull()
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        if (coverPhoto != null) {
            val cellDescription = "Tanggal $dayNumber, ${photos.size} foto"
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(
                        width = if (isToday) 2.dp else 1.dp,
                        color = if (isToday) RayoTerracotta else RayoCardBorder,
                        shape = CircleShape
                    )
                    .semantics(mergeDescendants = true) {
                        contentDescription = cellDescription
                    }
                    .clickable(role = Role.Button) { onClick() },
                contentAlignment = Alignment.Center
            ) {
                if (coverPhoto.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(coverPhoto.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(RayoTerracotta)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.36f))
                )

                Text(
                    text = dayNumber.toString(),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }

            if (photos.size > 1) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(RayoMustard)
                        .border(1.5.dp, RayoCardIvory, CircleShape)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .then(
                        if (isToday) {
                            Modifier.border(1.5.dp, RayoTerracotta.copy(alpha = 0.7f), CircleShape)
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = dayNumber.toString(),
                    color = if (isToday) RayoTerracotta else RayoEspresso.copy(alpha = 0.72f),
                    fontSize = 14.sp,
                    fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun EmptyDiaryHintCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(RayoCardIvory)
            .border(1.dp, RayoCardBorder, RoundedCornerShape(24.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(RayoMustard.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PhotoCamera,
                contentDescription = null,
                tint = RayoTerracotta,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = "Belum ada foto di Diary Archive",
            color = RayoEspresso,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Ambil foto lewat kamera di Home, nanti otomatis muncul di tanggal kalender hari ini.",
            color = RayoTaupe,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DiaryErrorCard(
    message: String,
    onRetry: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(RayoBlushPink.copy(alpha = 0.35f))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Koneksi Diary belum siap",
                color = RayoEspresso,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = message,
                color = RayoTaupe,
                fontSize = 12.sp
            )
        }
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(RayoCardIvory)
                .clickable { onRetry() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "Coba lagi",
                tint = RayoTerracotta,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun DiaryStoryViewerOverlay(
    photos: List<DiaryPhoto>,
    initialIndex: Int,
    currentUid: String?,
    onClose: () -> Unit,
    onDelete: (DiaryPhoto) -> Unit
) {
    val pagerState = rememberPagerState(
        initialPage = initialIndex.coerceIn(0, (photos.size - 1).coerceAtLeast(0)),
        pageCount = { photos.size }
    )
    val currentPhoto = photos.getOrNull(pagerState.currentPage)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RayoEspresso.copy(alpha = 0.96f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (photos.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    photos.forEachIndexed { index, _ ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (index <= pagerState.currentPage) Color.White
                                    else Color.White.copy(alpha = 0.28f)
                                )
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                currentPhoto?.let { active ->
                    val initial = active.authorName.firstOrNull()?.uppercaseChar()?.toString() ?: "T"
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(RayoTerracotta),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = active.authorName.ifBlank { "Teman" },
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = formatDayTime(active.createdAt),
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 12.sp
                        )
                    }

                    if (currentUid != null && active.authorUid == currentUid) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable { onDelete(active) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Hapus foto",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                    }
                } ?: Spacer(Modifier.weight(1f))

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(RayoCardIvory)
                        .clickable { onClose() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup viewer",
                        tint = RayoTerracotta,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val photo = photos[page]
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(photo.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Foto diary",
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.88f)
                            .clip(RoundedCornerShape(24.dp)),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Text(
                text = "${pagerState.currentPage + 1} dari ${photos.size} foto",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
        }
    }
}

@Preview(name = "Recap Diary Calendar Archive", showSystemUi = true)
@Composable
private fun RecapCalendarPreview() {
    val sampleMonth = YearMonth.of(2026, 12)
    val samplePhotos = listOf(
        DiaryPhoto(
            id = "1",
            authorName = "Rina",
            createdAt = sampleMonth.atDay(1).atTime(14, 30).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
            dateKey = sampleMonth.atDay(1).toString()
        ),
        DiaryPhoto(
            id = "2",
            authorName = "Farhan",
            createdAt = sampleMonth.atDay(4).atTime(18, 15).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
            dateKey = sampleMonth.atDay(4).toString()
        ),
        DiaryPhoto(
            id = "3",
            authorName = "Dimas",
            createdAt = sampleMonth.atDay(4).atTime(19, 10).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
            dateKey = sampleMonth.atDay(4).toString()
        ),
        DiaryPhoto(
            id = "4",
            authorName = "Salsa",
            createdAt = sampleMonth.atDay(9).atTime(20, 45).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
            dateKey = sampleMonth.atDay(9).toString()
        )
    )

    LooplnTheme {
        RecapContent(
            hangoutCount = 3,
            totalBill = "Rp 245.000",
            diaryState = DiaryUiState(
                photos = samplePhotos,
                photosByDate = samplePhotos.groupBy { it.localDate() },
                months = listOf(sampleMonth),
                isLoading = false
            )
        )
    }
}
