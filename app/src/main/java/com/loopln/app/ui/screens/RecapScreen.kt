package com.loopln.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.loopln.app.R
import com.loopln.app.data.DiaryPhoto
import com.loopln.app.data.DiaryRepository
import com.loopln.app.data.ProfileStore
import com.loopln.app.data.RecapVideoExporter
import com.loopln.app.data.UploadStatus
import com.loopln.app.ui.theme.LooplnTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

private val RayoBaseCream = Color(0xFFF6EFE2)
private val RayoCardIvory = Color(0xFFFCF7EE)
private val RayoCardBorder = Color(0xFFE4D8C4)
private val RayoTerracotta = Color(0xFFC84635)
private val RayoMustard = Color(0xFFF5B73E)
private val RayoBlushPink = Color(0xFFF7B7C4)
private val RayoEspresso = Color(0xFF231F1E)
private val RayoTaupe = Color(0xFF6E615A)

enum class ArchiveViewMode {
    CALENDAR,
    GRID
}

enum class RecapVideoPeriod {
    MONTH,
    YEAR
}

private const val MIN_VIDEO_PHOTOS = 5

private val PreviewSlideDuration = 1000.milliseconds

private val IndonesianLocale: Locale = Locale.forLanguageTag("id-ID")

private fun formatMonthTitle(yearMonth: YearMonth): String {
    val formatter = DateTimeFormatter.ofPattern("MMMM yyyy", IndonesianLocale)
    val raw = yearMonth.format(formatter)
    return raw.replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(IndonesianLocale) else it.toString()
    }
}

private fun formatShortMonth(date: LocalDate): String {
    val formatter = DateTimeFormatter.ofPattern("MMM", IndonesianLocale)
    val raw = date.format(formatter)
    return raw.replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(IndonesianLocale) else it.toString()
    }
}

private fun formatSlideDate(date: LocalDate): String {
    val formatter = DateTimeFormatter.ofPattern("d MMM yyyy", IndonesianLocale)
    return date.format(formatter)
}

private fun diaryThumbnailUrl(url: String, size: Int): String =
    if (url.isBlank()) url
    else if (url.contains("res.cloudinary.com") && url.contains("/upload/")) {
        url.replaceFirst("/upload/", "/upload/w_$size,h_$size,c_fill,q_auto,f_auto/")
    } else {
        url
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
    elevation: Dp = 10.dp,
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        clip = false,
        ambientColor = RayoEspresso.copy(alpha = 0.12f),
        spotColor = RayoEspresso.copy(alpha = 0.20f),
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
    subtitle: String = "Kumpulan kenangan bareng teman",
    viewMode: ArchiveViewMode,
    onChangeMode: (ArchiveViewMode) -> Unit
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 18.dp, top = 24.dp, bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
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
    }
}

@Composable
fun RecapScreen(
    diaryViewModel: DiaryViewModel = viewModel(),
    onFullScreenOverlayChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val diaryState by diaryViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        val authorName = ProfileStore(context.applicationContext).name.value
        DiaryRepository.syncPendingLocalPhotos(
            context = context.applicationContext,
            authorName = authorName
        )
    }

    RecapContent(
        diaryState = diaryState,
        onRetry = diaryViewModel::retry,
        onRetrySync = {
            val authorName = ProfileStore(context.applicationContext).name.value
            diaryViewModel.retrySync(authorName)
        },
        onDeletePhoto = diaryViewModel::deletePhoto,
        onFullScreenOverlayChange = onFullScreenOverlayChange
    )
}

@Composable
fun RecapContent(
    diaryState: DiaryUiState,
    initialViewMode: ArchiveViewMode = ArchiveViewMode.CALENDAR,
    onRetry: () -> Unit = {},
    onRetrySync: () -> Unit = {},
    onDeletePhoto: (DiaryPhoto) -> Unit = {},
    onFullScreenOverlayChange: (Boolean) -> Unit = {}
) {
    val maxMonth = YearMonth.now()
    var viewMode by remember { mutableStateOf(initialViewMode) }
    var selectedMonth by remember { mutableStateOf(maxMonth) }
    var videoPeriod by remember { mutableStateOf(RecapVideoPeriod.MONTH) }
    var showMonthYearPicker by remember { mutableStateOf(false) }
    var showVideoModal by remember { mutableStateOf(false) }
    var selectedPhotos by remember { mutableStateOf<List<DiaryPhoto>?>(null) }
    var initialPageIndex by remember { mutableIntStateOf(0) }

    val hasFullScreenOverlay = (selectedPhotos != null) || showVideoModal
    LaunchedEffect(hasFullScreenOverlay) {
        onFullScreenOverlayChange(hasFullScreenOverlay)
    }
    DisposableEffect(Unit) {
        onDispose { onFullScreenOverlayChange(false) }
    }

    val monthsWithPhotos = remember(diaryState.photos) {
        diaryState.photos.asSequence().map { YearMonth.from(it.localDate()) }.toSet()
    }

    val periodPhotos = remember(diaryState.photos, selectedMonth, videoPeriod) {
        when (videoPeriod) {
            RecapVideoPeriod.MONTH -> diaryState.photos.filter {
                YearMonth.from(it.localDate()) == selectedMonth
            }
            RecapVideoPeriod.YEAR -> diaryState.photos.filter {
                it.localDate().year == selectedMonth.year
            }
        }
    }

    val periodTitle = remember(selectedMonth, videoPeriod) {
        when (videoPeriod) {
            RecapVideoPeriod.MONTH -> formatMonthTitle(selectedMonth)
            RecapVideoPeriod.YEAR -> "Tahun ${selectedMonth.year}"
        }
    }

    val gridPhotos = remember(diaryState.photos) {
        diaryState.photos.mapIndexed { index, photo ->
            val date = photo.localDate()
            val showBadge = index == 0 || date != diaryState.photos[index - 1].localDate()
            Triple(index, photo, showBadge)
        }
    }

    BackHandler(enabled = selectedPhotos != null || showVideoModal) {
        when {
            selectedPhotos != null -> selectedPhotos = null
            showVideoModal -> showVideoModal = false
        }
    }

    val uploadingStatus = diaryState.uploadStatus as? UploadStatus.Uploading
    val isUploading = uploadingStatus != null
    val showEmptySyncCard = diaryState.photos.isEmpty() && uploadingStatus != null && !diaryState.isLoading

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RayoBaseCream)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 132.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                RecapBanner(
                    viewMode = viewMode,
                    onChangeMode = { viewMode = it }
                )
            }

            if (showEmptySyncCard) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    SyncingDiaryCard(message = uploadingStatus.message)
                }
            } else if (diaryState.uploadStatus is UploadStatus.Uploading ||
                diaryState.uploadStatus is UploadStatus.Success ||
                diaryState.uploadStatus is UploadStatus.Error
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    UploadStatusBanner(
                        uploadStatus = diaryState.uploadStatus,
                        onRetrySync = onRetrySync
                    )
                }
            }

            if (diaryState.errorMessage != null) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    DiaryErrorCard(
                        message = diaryState.errorMessage,
                        onRetry = onRetry
                    )
                }
            }

            if (diaryState.isLoading) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(28.dp))
                            .background(RayoCardIvory)
                            .border(1.dp, RayoCardBorder, RoundedCornerShape(28.dp))
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = RayoTerracotta)
                        Text(
                            text = "Memuat foto Recap...",
                            color = RayoEspresso,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Menyinkronkan kenangan bareng teman...",
                            color = RayoTaupe,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else if (viewMode == ArchiveViewMode.CALENDAR) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    DiaryMonthCalendarCard(
                        yearMonth = selectedMonth,
                        maxMonth = maxMonth,
                        photosByDate = diaryState.photosByDate,
                        onPreviousMonth = { selectedMonth = selectedMonth.minusMonths(1) },
                        onNextMonth = {
                            if (selectedMonth < maxMonth) {
                                selectedMonth = selectedMonth.plusMonths(1)
                            }
                        },
                        onMonthYearClick = { showMonthYearPicker = true },
                        onDateClick = { dayPhotos ->
                            initialPageIndex = 0
                            selectedPhotos = dayPhotos
                        }
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    VideoRecapCard(
                        selectedPeriod = videoPeriod,
                        periodTitle = periodTitle,
                        periodPhotos = periodPhotos,
                        onSelectPeriod = { videoPeriod = it },
                        onCreateVideo = {
                            if (periodPhotos.size >= MIN_VIDEO_PHOTOS) {
                                showVideoModal = true
                            }
                        }
                    )
                }

                if (diaryState.photos.isEmpty() && diaryState.errorMessage == null && !isUploading) {
                    item(span = { GridItemSpan(maxLineSpan) }) { EmptyDiaryHintCard() }
                }
            } else {
                if (diaryState.photos.isEmpty()) {
                    if (!isUploading && diaryState.errorMessage == null) {
                        item(span = { GridItemSpan(maxLineSpan) }) { EmptyDiaryHintCard() }
                    }
                } else {
                    items(
                        items = gridPhotos,
                        key = { (index, photo, _) -> photo.id.ifBlank { index.toString() } }
                    ) { (index, photo, showBadge) ->
                        DiaryArchiveGridCell(
                            index = index,
                            photo = photo,
                            showBadge = showBadge,
                            onClick = {
                                initialPageIndex = index
                                selectedPhotos = diaryState.photos
                            }
                        )
                    }
                }
            }
        }

        if (showMonthYearPicker) {
            MonthYearPickerDialog(
                currentMonth = selectedMonth,
                maxMonth = maxMonth,
                monthsWithPhotos = monthsWithPhotos,
                onSelectMonth = { picked ->
                    selectedMonth = if (picked > maxMonth) maxMonth else picked
                    showMonthYearPicker = false
                },
                onDismiss = { showMonthYearPicker = false }
            )
        }

        if (showVideoModal && periodPhotos.size >= MIN_VIDEO_PHOTOS) {
            RecapVideoModal(
                photos = periodPhotos,
                periodTitle = periodTitle,
                onClose = { showVideoModal = false }
            )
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
private fun UploadStatusBanner(
    uploadStatus: UploadStatus,
    onRetrySync: () -> Unit
) {
    when (uploadStatus) {
        is UploadStatus.Uploading -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(RayoMustard.copy(alpha = 0.22f))
                    .border(1.dp, RayoMustard.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.2.dp,
                    color = RayoTerracotta
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = uploadStatus.message,
                        color = RayoEspresso,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Foto akan otomatis tampil di Recap setelah proses selesai.",
                        color = RayoTaupe,
                        fontSize = 11.sp
                    )
                }
            }
        }
        is UploadStatus.Success -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFD4EDDA))
                    .border(1.dp, Color(0xFF9ED0AA), RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF155724),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Foto berhasil diunggah & disinkronkan ke Recap",
                    color = Color(0xFF155724),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        is UploadStatus.Error -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(RayoBlushPink.copy(alpha = 0.4f))
                    .border(1.dp, RayoTerracotta.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Gagal upload/sync foto",
                        color = RayoEspresso,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = uploadStatus.message,
                        color = RayoTaupe,
                        fontSize = 12.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(RayoCardIvory)
                        .clickable(role = Role.Button) { onRetrySync() }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Coba lagi",
                        color = RayoTerracotta,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        UploadStatus.Idle -> Unit
    }
}

@Composable
private fun SyncingDiaryCard(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(RayoCardIvory)
            .border(1.dp, RayoMustard.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(RayoMustard.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.5.dp,
                color = RayoTerracotta
            )
        }
        Text(
            text = message,
            color = RayoEspresso,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Mohon tunggu sebentar, foto kamu sedang diunggah dan disinkronkan agar tampil di Recap.",
            color = RayoTaupe,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ModeSwitchIcon(
    selected: Boolean,
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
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
    maxMonth: YearMonth = YearMonth.now(),
    photosByDate: Map<LocalDate, List<DiaryPhoto>>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onMonthYearClick: () -> Unit,
    onDateClick: (List<DiaryPhoto>) -> Unit
) {
    val weekHeaders = remember { listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab") }
    val firstDay = remember(yearMonth) { yearMonth.atDay(1) }
    val daysInMonth = remember(yearMonth) { yearMonth.lengthOfMonth() }
    val leadingEmpty = remember(firstDay) { firstDay.dayOfWeek.value % 7 }

    val today = LocalDate.now()

    val cells = remember(yearMonth, leadingEmpty, daysInMonth) {
        val totalSlots = leadingEmpty + daysInMonth
        val trailingEmpty = (7 - (totalSlots % 7)) % 7
        buildList {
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(RayoBaseCream)
                    .border(1.dp, RayoCardBorder, CircleShape)
                    .clickable(role = Role.Button) { onPreviousMonth() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Bulan sebelumnya",
                    tint = RayoTerracotta,
                    modifier = Modifier.size(22.dp)
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(role = Role.Button) { onMonthYearClick() }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = formatMonthTitle(yearMonth),
                    color = RayoEspresso,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Pilih bulan dan tahun",
                    tint = RayoTerracotta,
                    modifier = Modifier.size(18.dp)
                )
            }

            val canGoNext = yearMonth < maxMonth
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (canGoNext) RayoBaseCream else RayoBaseCream.copy(alpha = 0.55f))
                    .border(
                        width = 1.dp,
                        color = if (canGoNext) RayoCardBorder else RayoCardBorder.copy(alpha = 0.5f),
                        shape = CircleShape
                    )
                    .clickable(enabled = canGoNext, role = Role.Button) { onNextMonth() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Bulan berikutnya",
                    tint = if (canGoNext) RayoTerracotta else RayoTaupe.copy(alpha = 0.35f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }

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
                                isToday = date == today,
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
            val context = LocalContext.current
            val cellDescription = "Tanggal $dayNumber, ${photos.size} foto"
            val thumbUrl = remember(coverPhoto.imageUrl) {
                diaryThumbnailUrl(coverPhoto.imageUrl, 120)
            }
            val imageRequest = remember(context, thumbUrl) {
                ImageRequest.Builder(context)
                    .data(thumbUrl)
                    .build()
            }
            var isImageLoading by remember(coverPhoto.imageUrl) {
                mutableStateOf(coverPhoto.imageUrl.isNotBlank())
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(RayoTerracotta.copy(alpha = 0.35f))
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
                        model = imageRequest,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        onLoading = { isImageLoading = true },
                        onSuccess = { isImageLoading = false },
                        onError = { isImageLoading = false }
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

                if (isImageLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 1.5.dp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }

                Text(
                    text = dayNumber.toString(),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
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
                    color = if (isToday) RayoTerracotta else RayoEspresso,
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
            text = "Belum ada foto di Recap",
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
                text = "Koneksi Recap belum siap",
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

                    if ((currentUid != null) && (active.authorUid == currentUid)) {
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
                var isImageLoading by remember(photo.imageUrl) {
                    mutableStateOf(photo.imageUrl.isNotBlank())
                }
                var isImageError by remember(photo.imageUrl) {
                    mutableStateOf(photo.imageUrl.isBlank())
                }
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (photo.imageUrl.isNotBlank()) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(photo.imageUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Foto recap",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                onLoading = {
                                    isImageLoading = true
                                    isImageError = false
                                },
                                onSuccess = {
                                    isImageLoading = false
                                    isImageError = false
                                },
                                onError = {
                                    isImageLoading = false
                                    isImageError = true
                                }
                            )
                        }

                        if (isImageLoading) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = RayoMustard)
                                Text(
                                    text = "Memuat foto...",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 12.sp
                                )
                            }
                        } else if (isImageError) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BrokenImage,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.6f),
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = "Foto gagal dimuat",
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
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

@Composable
private fun MonthYearPickerDialog(
    currentMonth: YearMonth,
    maxMonth: YearMonth = YearMonth.now(),
    monthsWithPhotos: Set<YearMonth>,
    onSelectMonth: (YearMonth) -> Unit,
    onDismiss: () -> Unit
) {
    var pickerYear by remember(currentMonth, maxMonth) {
        mutableIntStateOf(currentMonth.year.coerceAtMost(maxMonth.year))
    }
    val monthNames = remember {
        listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
    }
    val canGoNextYear = pickerYear < maxMonth.year

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(RayoCardIvory)
                .border(1.dp, RayoCardBorder, RoundedCornerShape(28.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(RayoBaseCream)
                        .border(1.dp, RayoCardBorder, CircleShape)
                        .clickable(role = Role.Button) { pickerYear-- },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Tahun sebelumnya",
                        tint = RayoTerracotta,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Text(
                    text = pickerYear.toString(),
                    color = RayoEspresso,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (canGoNextYear) RayoBaseCream else RayoBaseCream.copy(alpha = 0.55f))
                        .border(
                            width = 1.dp,
                            color = if (canGoNextYear) RayoCardBorder else RayoCardBorder.copy(alpha = 0.5f),
                            shape = CircleShape
                        )
                        .clickable(enabled = canGoNextYear, role = Role.Button) { pickerYear++ },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Tahun berikutnya",
                        tint = if (canGoNextYear) RayoTerracotta else RayoTaupe.copy(alpha = 0.35f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                monthNames.chunked(3).forEachIndexed { rowIndex, rowLabels ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowLabels.forEachIndexed { colIndex, label ->
                            val monthNumber = rowIndex * 3 + colIndex + 1
                            val target = YearMonth.of(pickerYear, monthNumber)
                            val isSelected = target == currentMonth
                            val hasPhotos = target in monthsWithPhotos
                            val isFutureMonth = target > maxMonth

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        when {
                                            isSelected -> RayoTerracotta
                                            isFutureMonth -> RayoBaseCream.copy(alpha = 0.5f)
                                            else -> RayoBaseCream
                                        }
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = when {
                                            isSelected -> RayoTerracotta
                                            isFutureMonth -> RayoCardBorder.copy(alpha = 0.45f)
                                            else -> RayoCardBorder
                                        },
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable(enabled = !isFutureMonth, role = Role.Button) {
                                        onSelectMonth(target)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = when {
                                        isSelected -> Color.White
                                        isFutureMonth -> RayoTaupe.copy(alpha = 0.4f)
                                        else -> RayoEspresso
                                    },
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                )
                                if (hasPhotos && !isFutureMonth) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) Color.White else RayoMustard)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { onSelectMonth(maxMonth) }) {
                    Text(
                        text = "Bulan Ini",
                        color = RayoTerracotta,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Batal",
                        color = RayoTaupe,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun DiaryArchiveGridCell(
    index: Int,
    photo: DiaryPhoto,
    showBadge: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val date = remember(photo) { photo.localDate() }
    val thumbUrl = remember(photo.imageUrl) { diaryThumbnailUrl(photo.imageUrl, 320) }
    val imageRequest = remember(context, thumbUrl) {
        ImageRequest.Builder(context)
            .data(thumbUrl)
            .build()
    }
    var isImageLoading by remember(photo.imageUrl) {
        mutableStateOf(photo.imageUrl.isNotBlank())
    }
    var isImageError by remember(photo.imageUrl) {
        mutableStateOf(false)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(14.dp))
            .background(RayoCardIvory)
            .border(1.dp, RayoCardBorder, RoundedCornerShape(14.dp))
            .clickable(role = Role.Image) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (photo.imageUrl.isNotBlank()) {
            AsyncImage(
                model = imageRequest,
                contentDescription = "Foto recap ${date.dayOfMonth} ${formatShortMonth(date)}",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onLoading = {
                    isImageLoading = true
                    isImageError = false
                },
                onSuccess = {
                    isImageLoading = false
                    isImageError = false
                },
                onError = {
                    isImageLoading = false
                    isImageError = true
                }
            )

            if (isImageLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = RayoTerracotta.copy(alpha = 0.7f)
                )
            } else if (isImageError) {
                Icon(
                    imageVector = Icons.Default.BrokenImage,
                    contentDescription = "Gagal memuat foto",
                    tint = RayoTaupe.copy(alpha = 0.6f),
                    modifier = Modifier.size(24.dp)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (index % 2 == 0) RayoTerracotta.copy(alpha = 0.72f)
                        else RayoMustard.copy(alpha = 0.65f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CloudSync,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        if (showBadge) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xCC1E1A18))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = date.dayOfMonth.toString(),
                    color = Color.White,
                    fontSize = 13.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = formatShortMonth(date),
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 10.sp,
                    lineHeight = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun VideoRecapCard(
    selectedPeriod: RecapVideoPeriod,
    periodTitle: String,
    periodPhotos: List<DiaryPhoto>,
    onSelectPeriod: (RecapVideoPeriod) -> Unit,
    onCreateVideo: () -> Unit
) {
    val isReady = periodPhotos.size >= MIN_VIDEO_PHOTOS
    val missingPhotos = (MIN_VIDEO_PHOTOS - periodPhotos.size).coerceAtLeast(0)
    val progress = (periodPhotos.size.toFloat() / MIN_VIDEO_PHOTOS.toFloat()).coerceIn(0f, 1f)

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
            .border(1.dp, RayoCardBorder, RoundedCornerShape(28.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(RayoTerracotta.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Movie,
                    contentDescription = null,
                    tint = RayoTerracotta,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Video Recap Slideshow",
                    color = RayoEspresso,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Ubah momen jadi video MP4 siap simpan & share",
                    color = RayoTaupe,
                    fontSize = 12.sp
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(RayoBaseCream)
                .border(1.dp, RayoCardBorder, RoundedCornerShape(50))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            PeriodSelectorChip(
                label = "Bulan ini",
                selected = selectedPeriod == RecapVideoPeriod.MONTH,
                onClick = { onSelectPeriod(RecapVideoPeriod.MONTH) },
                modifier = Modifier.weight(1f)
            )
            PeriodSelectorChip(
                label = "1 Tahun",
                selected = selectedPeriod == RecapVideoPeriod.YEAR,
                onClick = { onSelectPeriod(RecapVideoPeriod.YEAR) },
                modifier = Modifier.weight(1f)
            )
        }

        if (periodPhotos.isNotEmpty()) {
            val context = LocalContext.current
            val previewThumbs = remember(periodPhotos) { periodPhotos.take(4) }
            val remainingThumbs = periodPhotos.size - previewThumbs.size
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
                    previewThumbs.forEachIndexed { idx, photo ->
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(2.dp, RayoCardIvory, CircleShape)
                                .background(
                                    if (idx % 2 == 0) RayoTerracotta.copy(alpha = 0.72f)
                                    else RayoMustard.copy(alpha = 0.72f)
                                )
                        ) {
                            if (photo.imageUrl.isNotBlank()) {
                                val thumbUrl = remember(photo.imageUrl) {
                                    diaryThumbnailUrl(photo.imageUrl, 96)
                                }
                                val thumbRequest = remember(context, thumbUrl) {
                                    ImageRequest.Builder(context)
                                        .data(thumbUrl)
                                        .build()
                                }
                                AsyncImage(
                                    model = thumbRequest,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                    if (remainingThumbs > 0) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(2.dp, RayoCardIvory, CircleShape)
                                .background(RayoBaseCream),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+$remainingThumbs",
                                color = RayoTerracotta,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Text(
                    text = if (isReady) {
                        "${periodPhotos.size} foto • Siap jadi slideshow"
                    } else {
                        "${periodPhotos.size}/$MIN_VIDEO_PHOTOS foto • Butuh $missingPhotos lagi"
                    },
                    color = if (isReady) RayoEspresso else RayoTaupe,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Text(
                text = "Minimal 5 foto di $periodTitle untuk membuat video recap.",
                color = RayoTaupe,
                fontSize = 12.sp
            )
        }

        if (!isReady) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = RayoMustard,
                trackColor = RayoBaseCream
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(50))
                .background(if (isReady) RayoTerracotta else RayoTerracotta.copy(alpha = 0.08f))
                .border(
                    width = 1.dp,
                    color = if (isReady) RayoTerracotta else RayoTerracotta.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(50)
                )
                .clickable(enabled = isReady, role = Role.Button) { onCreateVideo() }
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = if (isReady) Color.White else RayoTerracotta.copy(alpha = 0.65f),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isReady) "Buat Video Recap" else "Butuh $missingPhotos foto lagi",
                    color = if (isReady) Color.White else RayoTerracotta.copy(alpha = 0.75f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun PeriodSelectorChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) RayoTerracotta else Color.Transparent)
            .clickable(role = Role.Tab) { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else RayoEspresso,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private enum class PendingVideoAction {
    SAVE,
    SHARE_INSTAGRAM,
    SHARE_TIKTOK,
    SHARE_WHATSAPP,
    SHARE_OTHER
}

@Composable
private fun RecapVideoModal(
    photos: List<DiaryPhoto>,
    periodTitle: String,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentIndex by remember(photos) { mutableIntStateOf(0) }
    var isPlaying by remember(photos) { mutableStateOf(true) }
    var speed by remember(photos) { mutableFloatStateOf(1f) }
    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableFloatStateOf(0f) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    var cachedVideoFile by remember(periodTitle, photos, speed) { mutableStateOf<File?>(null) }
    var pendingSaveAfterPermission by remember { mutableStateOf(false) }

    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && pendingSaveAfterPermission) {
            pendingSaveAfterPermission = false
            scope.launch {
                val file = cachedVideoFile ?: run {
                    isExporting = true
                    exportProgress = 0f
                    statusMessage = "Menyiapkan video MP4..."
                    statusIsError = false
                    val res = RecapVideoExporter.exportSlideshowMp4(
                        context = context,
                        photos = photos,
                        speed = speed,
                        onProgress = { exportProgress = it }
                    )
                    isExporting = false
                    res.getOrElse { err ->
                        statusIsError = true
                        statusMessage = err.message ?: "Gagal membuat video"
                        return@launch
                    }.also { cachedVideoFile = it }
                }
                val saveRes = RecapVideoExporter.saveVideoToGallery(context, file)
                saveRes.onSuccess {
                    statusIsError = false
                    statusMessage = "Video tersimpan di Galeri (Movies/Loopln)"
                }.onFailure { err ->
                    statusIsError = true
                    statusMessage = err.message ?: "Gagal menyimpan ke Galeri"
                }
            }
        } else {
            pendingSaveAfterPermission = false
            statusIsError = true
            statusMessage = "Izin penyimpanan diperlukan untuk menyimpan video ke Galeri"
        }
    }

    LaunchedEffect(isPlaying, currentIndex, photos, speed) {
        if (isPlaying && photos.size > 1) {
            delay(PreviewSlideDuration / speed.toDouble())
            currentIndex = (currentIndex + 1) % photos.size
        }
    }

    fun executeAction(action: PendingVideoAction) {
        if (isExporting) return

        if (action == PendingVideoAction.SAVE &&
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            pendingSaveAfterPermission = true
            storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            return
        }

        scope.launch {
            val file = cachedVideoFile?.takeIf { it.exists() } ?: run {
                isExporting = true
                exportProgress = 0f
                statusMessage = "Membuat video MP4..."
                statusIsError = false
                val exported = RecapVideoExporter.exportSlideshowMp4(
                    context = context,
                    photos = photos,
                    speed = speed,
                    onProgress = { exportProgress = it }
                )
                isExporting = false
                exported.getOrElse { err ->
                    statusIsError = true
                    statusMessage = err.message ?: "Gagal mengekspor video"
                    return@launch
                }.also { cachedVideoFile = it }
            }

            when (action) {
                PendingVideoAction.SAVE -> {
                    val saved = RecapVideoExporter.saveVideoToGallery(context, file)
                    saved.onSuccess {
                        statusIsError = false
                        statusMessage = "Video tersimpan di Galeri (Movies/Loopln)"
                    }.onFailure { err ->
                        statusIsError = true
                        statusMessage = err.message ?: "Gagal menyimpan ke Galeri"
                    }
                }
                PendingVideoAction.SHARE_INSTAGRAM -> {
                    statusMessage = null
                    launchShare(context, file, "com.instagram.android")
                }
                PendingVideoAction.SHARE_TIKTOK -> {
                    statusMessage = null
                    val tikTokPkg = when {
                        RecapVideoExporter.isAppInstalled(context, "com.zhiliaoapp.musically") ->
                            "com.zhiliaoapp.musically"
                        RecapVideoExporter.isAppInstalled(context, "com.ss.android.ugc.trill") ->
                            "com.ss.android.ugc.trill"
                        else -> null
                    }
                    launchShare(context, file, tikTokPkg)
                }
                PendingVideoAction.SHARE_WHATSAPP -> {
                    statusMessage = null
                    launchShare(context, file, "com.whatsapp")
                }
                PendingVideoAction.SHARE_OTHER -> {
                    statusMessage = null
                    launchShare(context, file, null)
                }
            }
        }
    }

    val currentPhoto = photos.getOrElse(currentIndex) { photos.first() }
    val currentDateLabel = remember(currentPhoto) { formatSlideDate(currentPhoto.localDate()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RayoBaseCream)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Centered Date/Period Title + Right Close X button (consistent with other screens)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text(
                    text = periodTitle,
                    color = RayoEspresso,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 56.dp)
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(RayoCardIvory)
                        .border(1.dp, RayoCardBorder, CircleShape)
                        .clickable(role = Role.Button) { onClose() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup video recap",
                        tint = RayoTerracotta,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Center: 1:1 Rounded Slideshow Frame + Arrows + Play/Pause + Date Pill
            Column(
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(28.dp),
                            clip = false,
                            ambientColor = RayoEspresso.copy(alpha = 0.10f),
                            spotColor = RayoEspresso.copy(alpha = 0.16f)
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .background(RayoCardIvory)
                        .border(1.dp, RayoCardBorder, RoundedCornerShape(28.dp))
                ) {
                    // Pindah foto dengan cut langsung (tanpa fade) seperti Locket
                    AnimatedContent(
                        targetState = currentIndex,
                        transitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
                        label = "recap_slide_transition"
                    ) { targetIdx ->
                        val slidePhoto = photos.getOrElse(targetIdx) { currentPhoto }
                        if (slidePhoto.imageUrl.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(RayoCardIvory),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(28.dp),
                                    strokeWidth = 2.5.dp,
                                    color = RayoTerracotta.copy(alpha = 0.45f)
                                )
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(slidePhoto.imageUrl)
                                        .crossfade(false)
                                        .build(),
                                    contentDescription = "Slide ${targetIdx + 1}",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        brush = Brush.linearGradient(
                                            if (targetIdx % 2 == 0) {
                                                listOf(RayoTerracotta, Color(0xFF8C2F23))
                                            } else {
                                                listOf(RayoMustard, RayoTerracotta)
                                            }
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.35f),
                                    modifier = Modifier.size(64.dp)
                                )
                            }
                        }
                    }

                    // Center tap target for Play/Pause
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(96.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) { isPlaying = !isPlaying },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!isPlaying) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(RayoEspresso.copy(alpha = 0.72f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Putar slideshow",
                                    tint = Color.White,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                    }

                    // Left arrow
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 10.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(RayoEspresso.copy(alpha = 0.56f))
                            .clickable(role = Role.Button) {
                                isPlaying = false
                                currentIndex = if (currentIndex == 0) photos.lastIndex else currentIndex - 1
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Foto sebelumnya",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    // Right arrow
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 10.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(RayoEspresso.copy(alpha = 0.56f))
                            .clickable(role = Role.Button) {
                                isPlaying = false
                                currentIndex = (currentIndex + 1) % photos.size
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Foto berikutnya",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    // Date pill at bottom-left: transparan gelap + teks putih (seperti badge Locket)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = currentDateLabel,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Small play/pause toggle pill at bottom-right
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(RayoCardIvory.copy(alpha = 0.94f))
                            .border(1.dp, RayoCardBorder, CircleShape)
                            .clickable(role = Role.Button) { isPlaying = !isPlaying },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Jeda slideshow" else "Putar slideshow",
                            tint = RayoTerracotta,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Segmented progress + slide counter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    photos.forEachIndexed { idx, _ ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    when {
                                        idx < currentIndex -> RayoMustard
                                        idx == currentIndex -> RayoTerracotta
                                        else -> RayoCardBorder
                                    }
                                )
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(1f, 2f, 3f).forEach { option ->
                        val selected = speed == option
                        val label = if (option == option.toInt().toFloat()) "${option.toInt()}x" else "${option}x"
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) RayoTerracotta else RayoCardIvory)
                                .border(1.dp, if (selected) RayoTerracotta else RayoCardBorder, RoundedCornerShape(50))
                                .clickable(enabled = !isExporting, role = Role.Button) { speed = option }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (selected) Color.White else RayoTaupe,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Text(
                    text = "${currentIndex + 1} / ${photos.size} • Ketuk foto untuk ${if (isPlaying) "jeda" else "putar"}",
                    color = RayoTaupe,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(16.dp))

            // Bottom Export Progress, Share Shortcuts Row, and Save Button
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (isExporting) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(RayoCardIvory)
                            .border(1.dp, RayoCardBorder, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Membuat video MP4...",
                                color = RayoEspresso,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${(exportProgress * 100).toInt()}%",
                                color = RayoTerracotta,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { exportProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = RayoTerracotta,
                            trackColor = RayoBaseCream
                        )
                    }
                } else if (statusMessage != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (statusIsError) RayoBlushPink.copy(alpha = 0.45f)
                                else Color(0xFFD4EDDA)
                            )
                            .border(
                                width = 1.dp,
                                color = if (statusIsError) RayoTerracotta.copy(alpha = 0.35f)
                                else Color(0xFF9ED0AA),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!statusIsError) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF155724),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = statusMessage.orEmpty(),
                            color = if (statusIsError) RayoEspresso else Color(0xFF155724),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Social Share Shortcuts (using app color palette text)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ShareTargetButton(
                        label = "Instagram",
                        enabled = !isExporting,
                        onClick = { executeAction(PendingVideoAction.SHARE_INSTAGRAM) }
                    ) {
                        InstagramBadgeIcon()
                    }
                    ShareTargetButton(
                        label = "TikTok",
                        enabled = !isExporting,
                        onClick = { executeAction(PendingVideoAction.SHARE_TIKTOK) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(RayoEspresso)
                                .border(1.5.dp, Color(0xFF25F4EE), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_tiktok),
                                contentDescription = null,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    ShareTargetButton(
                        label = "WhatsApp",
                        enabled = !isExporting,
                        onClick = { executeAction(PendingVideoAction.SHARE_WHATSAPP) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF25D366)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_whatsapp),
                                contentDescription = null,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    ShareTargetButton(
                        label = "Lainnya",
                        enabled = !isExporting,
                        onClick = { executeAction(PendingVideoAction.SHARE_OTHER) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(RayoCardIvory)
                                .border(1.dp, RayoCardBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = RayoTerracotta,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Bottom Save Button (Terracotta CTA)
                Box(
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (isExporting) RayoTerracotta.copy(alpha = 0.45f) else RayoTerracotta
                        )
                        .clickable(enabled = !isExporting, role = Role.Button) {
                            executeAction(PendingVideoAction.SAVE)
                        }
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Simpan ke Galeri",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

private fun launchShare(context: Context, videoFile: File, targetPackage: String?) {
    val intent = RecapVideoExporter.buildShareIntent(
        context = context,
        videoFile = videoFile,
        targetPackage = targetPackage
    )
    context.startActivity(intent)
}

@Composable
private fun ShareTargetButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, role = Role.Button) { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        iconContent()
        Text(
            text = label,
            color = RayoEspresso.copy(alpha = if (enabled) 1f else 0.45f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun InstagramBadgeIcon() {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFF58529),
                        Color(0xFFDD2A7B),
                        Color(0xFF8134AF),
                        Color(0xFF515BD4)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            val stroke = Stroke(width = 2.4.dp.toPx())
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                style = stroke
            )
            drawCircle(
                color = Color.White,
                radius = 4.8.dp.toPx(),
                style = stroke
            )
            drawCircle(
                color = Color.White,
                radius = 1.4.dp.toPx(),
                center = Offset(size.width - 6.dp.toPx(), 6.dp.toPx())
            )
        }
    }
}

@Preview(name = "Recap Kalender", showSystemUi = true)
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
        ),
        DiaryPhoto(
            id = "5",
            authorName = "Rina",
            createdAt = sampleMonth.atDay(10).atTime(10, 15).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
            dateKey = sampleMonth.atDay(10).toString()
        )
    )

    LooplnTheme {
        RecapContent(
            diaryState = DiaryUiState(
                photos = samplePhotos,
                photosByDate = samplePhotos.groupBy { it.localDate() },
                months = listOf(sampleMonth),
                isLoading = false
            )
        )
    }
}

@Preview(name = "Recap Grid Archive", showSystemUi = true)
@Composable
private fun RecapGridPreview() {
    val sampleMonth = YearMonth.of(2026, 12)
    val samplePhotos = listOf(
        DiaryPhoto(id = "1", authorName = "Dimas", dateKey = sampleMonth.atDay(1).toString()),
        DiaryPhoto(id = "2", authorName = "Rina", dateKey = sampleMonth.atDay(4).toString()),
        DiaryPhoto(id = "3", authorName = "Farhan", dateKey = sampleMonth.atDay(4).toString()),
        DiaryPhoto(id = "4", authorName = "Salsa", dateKey = sampleMonth.atDay(7).toString()),
        DiaryPhoto(id = "5", authorName = "Farhan", dateKey = sampleMonth.atDay(9).toString()),
        DiaryPhoto(id = "6", authorName = "Dimas", dateKey = sampleMonth.atDay(9).toString()),
        DiaryPhoto(id = "7", authorName = "Rina", dateKey = sampleMonth.atDay(10).toString())
    )

    LooplnTheme {
        RecapContent(
            diaryState = DiaryUiState(
                photos = samplePhotos,
                photosByDate = samplePhotos.groupBy { it.localDate() },
                months = listOf(sampleMonth),
                isLoading = false
            ),
            initialViewMode = ArchiveViewMode.GRID
        )
    }
}

@Preview(name = "Recap Video Modal", showSystemUi = true)
@Composable
private fun RecapVideoModalPreview() {
    val sampleMonth = YearMonth.of(2026, 12)
    val samplePhotos = listOf(
        DiaryPhoto(id = "1", authorName = "Rina", dateKey = sampleMonth.atDay(1).toString()),
        DiaryPhoto(id = "2", authorName = "Farhan", dateKey = sampleMonth.atDay(4).toString()),
        DiaryPhoto(id = "3", authorName = "Dimas", dateKey = sampleMonth.atDay(6).toString()),
        DiaryPhoto(id = "4", authorName = "Salsa", dateKey = sampleMonth.atDay(9).toString()),
        DiaryPhoto(id = "5", authorName = "Rina", dateKey = sampleMonth.atDay(10).toString())
    )

    LooplnTheme {
        RecapVideoModal(
            photos = samplePhotos,
            periodTitle = "Desember 2026",
            onClose = {}
        )
    }
}

@Preview(name = "Video Recap Card States")
@Composable
private fun VideoRecapCardStatesPreview() {
    val sampleMonth = YearMonth.of(2026, 12)
    val threePhotos = listOf(
        DiaryPhoto(id = "1", authorName = "Rina", dateKey = sampleMonth.atDay(1).toString()),
        DiaryPhoto(id = "2", authorName = "Farhan", dateKey = sampleMonth.atDay(4).toString()),
        DiaryPhoto(id = "3", authorName = "Dimas", dateKey = sampleMonth.atDay(9).toString())
    )
    val fivePhotos = threePhotos + listOf(
        DiaryPhoto(id = "4", authorName = "Salsa", dateKey = sampleMonth.atDay(10).toString()),
        DiaryPhoto(id = "5", authorName = "Rina", dateKey = sampleMonth.atDay(11).toString())
    )

    LooplnTheme {
        Column(
            modifier = Modifier
                .background(RayoBaseCream)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            VideoRecapCard(
                selectedPeriod = RecapVideoPeriod.MONTH,
                periodTitle = "Desember 2026",
                periodPhotos = threePhotos,
                onSelectPeriod = {},
                onCreateVideo = {}
            )
            VideoRecapCard(
                selectedPeriod = RecapVideoPeriod.YEAR,
                periodTitle = "Tahun 2026",
                periodPhotos = fivePhotos,
                onSelectPeriod = {},
                onCreateVideo = {}
            )
        }
    }
}