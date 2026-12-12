package com.loopln.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.loopln.app.data.BillFolder
import com.loopln.app.data.BillState
import com.loopln.app.data.Payer
import com.loopln.app.data.SplitBillRepository
import com.loopln.app.data.SplitBillStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val RayoBaseCream = Color(0xFFF6EFE2)
private val RayoCardIvory = Color(0xFFFCF7EE)
private val RayoCardHighlight = Color(0xFFFFFFFF)
private val RayoFieldBg = Color(0xFFF2E9DA)
private val RayoTerracotta = Color(0xFFC84635)
private val RayoMustard = Color(0xFFF5B73E)
private val RayoBlushPink = Color(0xFFF7B7C4)
private val RayoSkyBlue = Color(0xFFB4CFE0)
private val RayoEspresso = Color(0xFF231F1E)
private val RayoTaupe = Color(0xFF6E615A)

private data class ManualPersonInput(
    val name: String = "",
    val amountText: String = ""
)

private enum class SplitSubScreen {
    HUB, EQUAL, MANUAL
}

private fun formatThousands(raw: String): String {
    val digits = raw.filter { it.isDigit() }.trimStart('0')
    if (digits.isEmpty()) return ""
    return digits.reversed().chunked(3).joinToString(".").reversed()
}

private fun rupiah(v: Long): String =
    "Rp " + v.toString().reversed().chunked(3).joinToString(".").reversed()

private fun parseAmount(raw: String): Long =
    raw.filter { it.isDigit() }.toLongOrNull() ?: 0L

private fun Modifier.raisedCardSurface(
    baseColor: Color,
    highlightColor: Color = RayoCardHighlight,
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
            0.0f to highlightColor.copy(alpha = 0.75f),
            0.14f to baseColor,
            1.0f to baseColor
        )
    )

@Composable
private fun SplitBanner(
    title: String,
    subtitle: String,
    fontFamily: FontFamily?,
    showBack: Boolean = false,
    onBack: () -> Unit = {}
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
            modifier = Modifier.padding(start = 24.dp, end = 64.dp, top = 28.dp, bottom = 28.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
            }
            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = fontFamily
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 14.sp,
                    fontFamily = fontFamily
                )
            }
        }
    }
}

@Composable
private fun SplitField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    fontFamily: FontFamily?,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            color = RayoTerracotta,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = fontFamily
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(RayoFieldBg),
            placeholder = {
                Text(
                    text = placeholder,
                    color = RayoTaupe.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    fontFamily = fontFamily
                )
            },
            trailingIcon = trailingIcon,
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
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
}

@Composable
private fun ModeChoiceCard(
    title: String,
    description: String,
    icon: ImageVector,
    containerColor: Color,
    iconBoxColor: Color,
    fontFamily: FontFamily?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(28.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scope = rememberCoroutineScope()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "mode_card_scale"
    )
    val iconRotate by animateFloatAsState(
        targetValue = if (isPressed) -8f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "mode_icon_rotate"
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(cardShape)
            .background(containerColor)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true)
            ) {
                scope.launch {
                    delay(90)
                    onClick()
                }
            }
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .graphicsLayer { rotationZ = iconRotate }
                .clip(RoundedCornerShape(14.dp))
                .background(iconBoxColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = RayoTerracotta,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                color = RayoEspresso,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = fontFamily,
                textAlign = TextAlign.Center
            )
            Text(
                text = description,
                color = RayoEspresso.copy(alpha = 0.78f),
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontFamily = fontFamily,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FolderCard(
    folder: BillFolder,
    expanded: Boolean,
    fontFamily: FontFamily?,
    onToggleExpand: () -> Unit,
    onTogglePaid: (payerIndex: Int) -> Unit,
    onDeleteFolder: () -> Unit
) {
    val paidCount = folder.payers.count { it.paid }
    val totalCount = folder.payers.size
    val allPaid = totalCount > 0 && paidCount == totalCount
    val cardShape = RoundedCornerShape(28.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(RayoCardIvory)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleExpand() },
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = folder.title.ifBlank { "Tanpa Judul" },
                        color = RayoEspresso,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = fontFamily
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (allPaid) RayoSkyBlue.copy(alpha = 0.45f)
                                else RayoBlushPink.copy(alpha = 0.4f)
                            )
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (allPaid) "Lunas" else "$paidCount/$totalCount lunas",
                            color = if (allPaid) RayoEspresso else RayoTerracotta,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = fontFamily
                        )
                    }
                }
                Text(
                    text = "${folder.modeLabel} • Total ${rupiah(folder.totalAmount)}",
                    color = RayoTaupe,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = fontFamily
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Tutup rincian" else "Buka rincian",
                tint = RayoTerracotta,
                modifier = Modifier.size(24.dp)
            )
        }

        if (expanded) {
            Spacer(Modifier.height(2.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                folder.payers.forEachIndexed { idx, payer ->
                    val itemShape = RoundedCornerShape(18.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(itemShape)
                            .background(RayoBaseCream)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = payer.name.ifBlank { "Peserta ${idx + 1}" },
                                color = RayoEspresso,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = fontFamily,
                                textDecoration = if (payer.paid) TextDecoration.LineThrough else TextDecoration.None
                            )
                            Text(
                                text = rupiah(payer.amount),
                                color = if (payer.paid) RayoTaupe else RayoTerracotta,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = fontFamily,
                                textDecoration = if (payer.paid) TextDecoration.LineThrough else TextDecoration.None
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (payer.paid) RayoCardIvory else RayoMustard)
                                .clickable { onTogglePaid(idx) }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (payer.paid) "Sudah Bayar" else "Tandai Bayar",
                                color = if (payer.paid) RayoTaupe else RayoEspresso,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = fontFamily
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDeleteFolder) {
                    Text(
                        text = "Hapus Folder",
                        color = RayoTerracotta,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = fontFamily
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniAboveNavbarNotice(message: String?, fontFamily: FontFamily?) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(tween(150)) + slideInVertically(tween(180)) { it / 2 },
        exit = fadeOut(tween(150)) + slideOutVertically(tween(180)) { it / 2 }
    ) {
        Box(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(bottom = 96.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(RayoEspresso.copy(alpha = 0.92f))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = message.orEmpty(),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SplitBillScreen() {
    val ctx = LocalContext.current
    val store = remember { SplitBillStore(ctx.applicationContext) }
    val fontFamily = LocalTextStyle.current.fontFamily
    val scope = rememberCoroutineScope()

    val folders by SplitBillRepository.folders.collectAsState()
    val isLoading by SplitBillRepository.isLoading.collectAsState()
    val errorMessage by SplitBillRepository.errorMessage.collectAsState()

    var screen by remember { mutableStateOf(SplitSubScreen.HUB) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    var itemTitle by remember { mutableStateOf("") }
    var totalPriceText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    var peopleCountText by remember { mutableStateOf("") }
    var participantInput by remember { mutableStateOf("") }
    val equalParticipants = remember { mutableStateListOf<String>() }

    var manualPeopleCountText by remember { mutableStateOf("") }
    val manualInputs = remember { mutableStateListOf<ManualPersonInput>() }

    var expandedFolderId by remember(folders) {
        mutableStateOf(folders.firstOrNull()?.id)
    }

    LaunchedEffect(Unit) {
        SplitBillRepository.startObserving()
        SplitBillRepository.migrateLocalFoldersIfNeeded(store)
    }

    LaunchedEffect(folders, isLoading, errorMessage) {
        if (!isLoading && errorMessage == null) {
            store.save(BillState(folders = folders))
        }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(1800)
            toastMessage = null
        }
    }

    fun syncManualSlots(rawCount: String) {
        val digits = rawCount.filter { it.isDigit() }.take(2)
        manualPeopleCountText = digits
        val targetCount = (digits.toIntOrNull() ?: 0).coerceAtMost(20)
        while (manualInputs.size < targetCount) {
            manualInputs.add(ManualPersonInput())
        }
        while (manualInputs.size > targetCount) {
            manualInputs.removeAt(manualInputs.lastIndex)
        }
        errorMsg = null
    }

    fun resetForm() {
        itemTitle = ""
        totalPriceText = ""
        errorMsg = null
        peopleCountText = ""
        participantInput = ""
        equalParticipants.clear()
        manualPeopleCountText = ""
        manualInputs.clear()
    }

    BackHandler(enabled = screen != SplitSubScreen.HUB) {
        if (!isSaving) {
            resetForm()
            screen = SplitSubScreen.HUB
        }
    }

    fun addEqualParticipant() {
        val cleaned = participantInput.trim()
        if (cleaned.isNotEmpty() && equalParticipants.size < 20) {
            equalParticipants.add(cleaned)
            participantInput = ""
            errorMsg = null
        }
    }

    fun saveEqualFolder() {
        if (isSaving) return
        val total = parseAmount(totalPriceText)
        val typedCount = peopleCountText.filter { it.isDigit() }.toIntOrNull() ?: 0
        val count = when {
            equalParticipants.isNotEmpty() && typedCount > 0 -> maxOf(equalParticipants.size, typedCount)
            equalParticipants.isNotEmpty() -> equalParticipants.size
            else -> typedCount
        }

        if (itemTitle.isBlank()) {
            errorMsg = "Nama item wajib diisi"
            return
        }
        if (total <= 0L) {
            errorMsg = "Total harga wajib diisi"
            return
        }
        if (count < 2) {
            errorMsg = "Minimal 2 orang untuk bagi rata"
            return
        }

        val baseShare = total / count
        val remainder = (total % count).toInt()
        val payers = (0 until count).map { idx ->
            val name = equalParticipants.getOrNull(idx)?.takeIf { it.isNotBlank() } ?: "Peserta ${idx + 1}"
            val share = baseShare + if (idx < remainder) 1L else 0L
            Payer(name = name, amount = share, paid = false)
        }

        val newFolder = BillFolder(
            id = "",
            title = itemTitle.trim(),
            modeLabel = "Bagi Rata",
            totalAmount = total,
            payers = payers
        )

        isSaving = true
        scope.launch {
            val result = SplitBillRepository.save(newFolder)
            isSaving = false
            result.onSuccess { saved ->
                expandedFolderId = saved.id
                resetForm()
                screen = SplitSubScreen.HUB
                toastMessage = "Folder ditambahkan"
            }.onFailure { err ->
                errorMsg = err.localizedMessage ?: "Gagal menyimpan folder ke database"
            }
        }
    }

    fun saveManualFolder() {
        if (isSaving) return
        val count = manualPeopleCountText.toIntOrNull() ?: manualInputs.size
        if (itemTitle.isBlank()) {
            errorMsg = "Nama item wajib diisi"
            return
        }
        if (count < 1 || manualInputs.isEmpty()) {
            errorMsg = "Masukkan jumlah orang minimal 1"
            return
        }

        val payers = manualInputs.mapIndexed { idx, entry ->
            Payer(
                name = entry.name.trim().ifBlank { "Peserta ${idx + 1}" },
                amount = parseAmount(entry.amountText),
                paid = false
            )
        }

        val enteredTotal = parseAmount(totalPriceText)
        val sumPayers = payers.sumOf { it.amount }
        val finalTotal = if (enteredTotal > 0L) enteredTotal else sumPayers

        val newFolder = BillFolder(
            id = "",
            title = itemTitle.trim(),
            modeLabel = "Manual",
            totalAmount = finalTotal,
            payers = payers
        )

        isSaving = true
        scope.launch {
            val result = SplitBillRepository.save(newFolder)
            isSaving = false
            result.onSuccess { saved ->
                expandedFolderId = saved.id
                resetForm()
                screen = SplitSubScreen.HUB
                toastMessage = "Folder ditambahkan"
            }.onFailure { err ->
                errorMsg = err.localizedMessage ?: "Gagal menyimpan folder ke database"
            }
        }
    }

    fun togglePaid(folder: BillFolder, payerIndex: Int) {
        scope.launch {
            SplitBillRepository.togglePaid(folder, payerIndex).onFailure { err ->
                toastMessage = err.localizedMessage ?: "Gagal memperbarui status bayar"
            }
        }
    }

    fun deleteFolder(folderId: String) {
        scope.launch {
            SplitBillRepository.delete(folderId).onSuccess {
                toastMessage = "Folder dihapus"
            }.onFailure { err ->
                toastMessage = err.localizedMessage ?: "Gagal menghapus folder"
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RayoBaseCream)
    ) {
        AnimatedContent(
            targetState = screen,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            transitionSpec = {
                val goingForward = targetState != SplitSubScreen.HUB
                val enter = slideInHorizontally(
                    animationSpec = tween(260)
                ) { fullWidth -> if (goingForward) fullWidth / 4 else -fullWidth / 4 } +
                        fadeIn(animationSpec = tween(220))
                val exit = slideOutHorizontally(
                    animationSpec = tween(220)
                ) { fullWidth -> if (goingForward) -fullWidth / 5 else fullWidth / 5 } +
                        fadeOut(animationSpec = tween(180))
                enter togetherWith exit
            },
            label = "split_sub_screen_transition"
        ) { currentSubScreen ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                when (currentSubScreen) {
                    SplitSubScreen.HUB -> {
                        item {
                            SplitBanner(
                                title = "Split Bill",
                                subtitle = "Split bill bareng teman",
                                fontFamily = fontFamily
                            )
                        }

                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "Pilih Cara Membagi",
                                    color = RayoEspresso,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = fontFamily
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    ModeChoiceCard(
                                        title = "Bagi Rata",
                                        description = "Total dibagi sama rata ke beberapa orang",
                                        icon = Icons.Default.Calculate,
                                        containerColor = RayoBlushPink.copy(alpha = 0.65f),
                                        iconBoxColor = RayoCardIvory,
                                        fontFamily = fontFamily,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            resetForm()
                                            screen = SplitSubScreen.EQUAL
                                        }
                                    )
                                    ModeChoiceCard(
                                        title = "Manual",
                                        description = "Atur nominal berbeda untuk tiap orang",
                                        icon = Icons.Default.Edit,
                                        containerColor = RayoSkyBlue.copy(alpha = 0.55f),
                                        iconBoxColor = RayoCardIvory,
                                        fontFamily = fontFamily,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            resetForm()
                                            screen = SplitSubScreen.MANUAL
                                        }
                                    )
                                }
                            }
                        }

                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Folder Tagihan (${folders.size})",
                                    color = RayoEspresso,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = fontFamily
                                )
                                Text(
                                    text = "Kelola patungan bersama teman",
                                    color = RayoTaupe,
                                    fontSize = 13.sp,
                                    fontFamily = fontFamily
                                )
                            }
                        }

                        errorMessage?.let { err ->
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
                                        text = err,
                                        color = RayoEspresso,
                                        fontSize = 13.sp,
                                        fontFamily = fontFamily,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        onClick = {
                                            SplitBillRepository.startObserving(forceRestart = true)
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

                        if (isLoading && folders.isEmpty()) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(28.dp))
                                        .background(RayoCardIvory)
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = RayoTerracotta,
                                        modifier = Modifier.size(28.dp),
                                        strokeWidth = 2.5.dp
                                    )
                                    Text(
                                        text = "Memuat folder tagihan...",
                                        color = RayoTaupe,
                                        fontSize = 14.sp,
                                        fontFamily = fontFamily
                                    )
                                }
                            }
                        } else if (folders.isEmpty()) {
                            item {
                                val emptyShape = RoundedCornerShape(28.dp)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(emptyShape)
                                        .background(RayoCardIvory)
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.ReceiptLong,
                                        contentDescription = null,
                                        tint = RayoTerracotta,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = "Belum ada folder tagihan",
                                        color = RayoEspresso,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        fontFamily = fontFamily,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Pilih Bagi Rata atau Manual di atas untuk mulai mencatat patungan.",
                                        color = RayoTaupe,
                                        fontSize = 13.sp,
                                        fontFamily = fontFamily,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            items(folders, key = { it.id }) { folder ->
                                FolderCard(
                                    folder = folder,
                                    expanded = expandedFolderId == folder.id,
                                    fontFamily = fontFamily,
                                    onToggleExpand = {
                                        expandedFolderId = if (expandedFolderId == folder.id) null else folder.id
                                    },
                                    onTogglePaid = { idx -> togglePaid(folder, idx) },
                                    onDeleteFolder = { deleteFolder(folder.id) }
                                )
                            }
                        }
                    }

                    SplitSubScreen.EQUAL -> {
                        item {
                            SplitBanner(
                                title = "Bagi Rata",
                                subtitle = "Rincian item, jumlah orang, dan nama peserta",
                                fontFamily = fontFamily,
                                showBack = true,
                                onBack = {
                                    resetForm()
                                    screen = SplitSubScreen.HUB
                                }
                            )
                        }

                        item {
                            val formShape = RoundedCornerShape(28.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(formShape)
                                    .background(RayoCardIvory)
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Rincian",
                                    color = RayoEspresso,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = fontFamily
                                )

                                SplitField(
                                    label = "Nama Item",
                                    value = itemTitle,
                                    onValueChange = { itemTitle = it.take(50) },
                                    placeholder = "Misal: Kopi & Makan",
                                    fontFamily = fontFamily
                                )

                                SplitField(
                                    label = "Total Harga",
                                    value = totalPriceText,
                                    onValueChange = { totalPriceText = formatThousands(it) },
                                    placeholder = "0",
                                    fontFamily = fontFamily,
                                    keyboardType = KeyboardType.Number,
                                    trailingIcon = {
                                        Text(
                                            text = "Rp",
                                            color = RayoTaupe,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            fontFamily = fontFamily,
                                            modifier = Modifier.padding(end = 14.dp)
                                        )
                                    }
                                )

                                SplitField(
                                    label = "Jumlah Orang",
                                    value = peopleCountText,
                                    onValueChange = { peopleCountText = it.filter { c -> c.isDigit() }.take(2) },
                                    placeholder = "Masukkan jumlah orang",
                                    fontFamily = fontFamily,
                                    keyboardType = KeyboardType.Number,
                                    trailingIcon = {
                                        Icon(
                                            Icons.Default.Groups,
                                            contentDescription = null,
                                            tint = RayoTerracotta,
                                            modifier = Modifier.padding(end = 14.dp).size(20.dp)
                                        )
                                    }
                                )

                                SplitField(
                                    label = "Nama Peserta (Opsional)",
                                    value = participantInput,
                                    onValueChange = { participantInput = it.take(30) },
                                    placeholder = "Masukkan nama lalu tekan +",
                                    fontFamily = fontFamily,
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { addEqualParticipant() },
                                            modifier = Modifier.padding(end = 4.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Add,
                                                contentDescription = "Tambah peserta",
                                                tint = RayoTerracotta
                                            )
                                        }
                                    }
                                )

                                if (equalParticipants.isNotEmpty()) {
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        equalParticipants.forEachIndexed { i, pName ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(Color.White)
                                                    .clickable { equalParticipants.removeAt(i) }
                                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = "$pName ×",
                                                    color = RayoEspresso,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontFamily = fontFamily
                                                )
                                            }
                                        }
                                    }
                                }

                                errorMsg?.let { msg ->
                                    Text(
                                        text = msg,
                                        color = RayoTerracotta,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFamily = fontFamily
                                    )
                                }

                                Button(
                                    enabled = !isSaving,
                                    onClick = { saveEqualFolder() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(50),
                                    elevation = ButtonDefaults.buttonElevation(
                                        defaultElevation = 0.dp,
                                        pressedElevation = 0.dp,
                                        focusedElevation = 0.dp,
                                        hoveredElevation = 0.dp
                                    ),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RayoTerracotta,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text(
                                        text = if (isSaving) "Menyimpan..." else "Simpan ke Folder",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        fontFamily = fontFamily
                                    )
                                }
                            }
                        }
                    }

                    SplitSubScreen.MANUAL -> {
                        item {
                            SplitBanner(
                                title = "Manual",
                                subtitle = "Rincian item, jumlah orang, dan nominal tiap orang",
                                fontFamily = fontFamily,
                                showBack = true,
                                onBack = {
                                    resetForm()
                                    screen = SplitSubScreen.HUB
                                }
                            )
                        }

                        item {
                            val formShape = RoundedCornerShape(28.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(formShape)
                                    .background(RayoCardIvory)
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Rincian",
                                    color = RayoEspresso,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = fontFamily
                                )

                                SplitField(
                                    label = "Nama Item",
                                    value = itemTitle,
                                    onValueChange = { itemTitle = it.take(50) },
                                    placeholder = "Misal: Nongki & Kuliner",
                                    fontFamily = fontFamily
                                )

                                SplitField(
                                    label = "Total Harga",
                                    value = totalPriceText,
                                    onValueChange = { totalPriceText = formatThousands(it) },
                                    placeholder = "0",
                                    fontFamily = fontFamily,
                                    keyboardType = KeyboardType.Number,
                                    trailingIcon = {
                                        Text(
                                            text = "Rp",
                                            color = RayoTaupe,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            fontFamily = fontFamily,
                                            modifier = Modifier.padding(end = 14.dp)
                                        )
                                    }
                                )

                                SplitField(
                                    label = "Jumlah Orang",
                                    value = manualPeopleCountText,
                                    onValueChange = { syncManualSlots(it) },
                                    placeholder = "Masukkan jumlah orang",
                                    fontFamily = fontFamily,
                                    keyboardType = KeyboardType.Number,
                                    trailingIcon = {
                                        Icon(
                                            Icons.Default.Groups,
                                            contentDescription = null,
                                            tint = RayoTerracotta,
                                            modifier = Modifier.padding(end = 14.dp).size(20.dp)
                                        )
                                    }
                                )

                                if (manualInputs.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        manualInputs.forEachIndexed { idx, entry ->
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(20.dp))
                                                    .background(RayoBaseCream)
                                                    .padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Text(
                                                    text = "Orang ${idx + 1}",
                                                    color = RayoEspresso,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    fontFamily = fontFamily
                                                )
                                                SplitField(
                                                    label = "Nama",
                                                    value = entry.name,
                                                    onValueChange = { updatedName ->
                                                        manualInputs[idx] = entry.copy(name = updatedName.take(30))
                                                    },
                                                    placeholder = "Nama orang ${idx + 1}",
                                                    fontFamily = fontFamily
                                                )
                                                SplitField(
                                                    label = "Nominal",
                                                    value = entry.amountText,
                                                    onValueChange = { updatedAmount ->
                                                        manualInputs[idx] = entry.copy(
                                                            amountText = formatThousands(updatedAmount)
                                                        )
                                                    },
                                                    placeholder = "0",
                                                    fontFamily = fontFamily,
                                                    keyboardType = KeyboardType.Number,
                                                    trailingIcon = {
                                                        Text(
                                                            text = "Rp",
                                                            color = RayoTaupe,
                                                            fontSize = 13.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            fontFamily = fontFamily,
                                                            modifier = Modifier.padding(end = 14.dp)
                                                        )
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                errorMsg?.let { msg ->
                                    Text(
                                        text = msg,
                                        color = RayoTerracotta,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFamily = fontFamily
                                    )
                                }

                                Button(
                                    enabled = !isSaving,
                                    onClick = { saveManualFolder() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(50),
                                    elevation = ButtonDefaults.buttonElevation(
                                        defaultElevation = 0.dp,
                                        pressedElevation = 0.dp,
                                        focusedElevation = 0.dp,
                                        hoveredElevation = 0.dp
                                    ),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RayoTerracotta,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text(
                                        text = if (isSaving) "Menyimpan..." else "Simpan ke Folder",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        fontFamily = fontFamily
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter
        ) {
            MiniAboveNavbarNotice(message = toastMessage, fontFamily = fontFamily)
        }
    }
}