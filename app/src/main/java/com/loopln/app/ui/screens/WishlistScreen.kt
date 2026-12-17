package com.loopln.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.loopln.app.data.WishItem
import com.loopln.app.data.WishlistRepository
import kotlinx.coroutines.launch

private val RayoBaseCream = Color(0xFFF6EFE2)
private val RayoCardIvory = Color(0xFFFCF7EE)
private val RayoFieldBg = Color(0xFFF2E9DA)
private val RayoTerracotta = Color(0xFFC84635)
private val RayoMustard = Color(0xFFF5B73E)
private val RayoBlushPink = Color(0xFFF7B7C4)
private val RayoSkyBlue = Color(0xFFB4CFE0)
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
private fun WishlistBanner(fontFamily: FontFamily?) {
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
                "Wishlist",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = fontFamily
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Daftar wishlist bareng teman",
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 14.sp,
                fontFamily = fontFamily
            )
        }
    }
}

@Composable
private fun WishlistField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    fontFamily: FontFamily?,
    modifier: Modifier = Modifier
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
}

@Composable
private fun WishTextPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    fontFamily: FontFamily?,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = fontFamily
        )
    }
}

@Composable
private fun WishlistItemCard(
    item: WishItem,
    fontFamily: FontFamily?,
    onToggleDone: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(RayoCardIvory)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(RayoBaseCream)
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.title,
                    color = RayoEspresso,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = fontFamily,
                    textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None
                )
                if (item.note.isNotBlank()) {
                    Text(
                        text = item.note,
                        color = RayoTaupe,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = fontFamily
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (item.done) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(RayoSkyBlue.copy(alpha = 0.45f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Selesai",
                            color = RayoEspresso,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = fontFamily
                        )
                    }
                }
                Box(
                    Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(RayoCardIvory)
                        .clickable { onEdit() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = RayoTerracotta,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WishTextPill(
                text = if (item.done) "Batal" else "Selesai",
                containerColor = if (item.done) RayoSkyBlue.copy(alpha = 0.45f) else RayoMustard,
                contentColor = RayoEspresso,
                fontFamily = fontFamily,
                onClick = onToggleDone
            )
            WishTextPill(
                text = "Hapus",
                containerColor = RayoBlushPink.copy(alpha = 0.35f),
                contentColor = RayoTerracotta,
                fontFamily = fontFamily,
                onClick = onDelete
            )
        }
    }
}

@Composable
fun WishlistScreen() {
    val all by WishlistRepository.items.collectAsState()
    val isLoading by WishlistRepository.isLoading.collectAsState()
    val errorMessage by WishlistRepository.errorMessage.collectAsState()
    val fontFamily = LocalTextStyle.current.fontFamily
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<WishItem?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    val list = all.sortedWith(compareBy<WishItem> { it.done }.thenBy { it.createdAt })

    LaunchedEffect(Unit) {
        WishlistRepository.startObserving()
    }

    if (showForm) {
        val w = editing
        var title by remember(w) { mutableStateOf(w?.title ?: "") }
        var note by remember(w) { mutableStateOf(w?.note ?: "") }
        AlertDialog(
            onDismissRequest = { if (!isSaving) showForm = false },
            containerColor = RayoCardIvory,
            titleContentColor = RayoEspresso,
            title = {
                Text(
                    text = if (w == null) "Tambah wishlist" else "Edit wishlist",
                    fontWeight = FontWeight.Medium,
                    fontFamily = fontFamily
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    WishlistField(
                        label = "Judul",
                        value = title,
                        onValueChange = { title = it.take(60) },
                        placeholder = "Masukkan wishlist",
                        fontFamily = fontFamily
                    )
                    WishlistField(
                        label = "Catatan / rekomendasi tempat",
                        value = note,
                        onValueChange = { note = it.take(100) },
                        placeholder = "Opsional",
                        fontFamily = fontFamily
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank() && !isSaving,
                    onClick = {
                        isSaving = true
                        scope.launch {
                            val itemToSave = (w ?: WishItem(title = "")).copy(
                                title = title.trim(),
                                note = note.trim()
                            )
                            val result = WishlistRepository.save(itemToSave)
                            isSaving = false
                            result.onSuccess {
                                showForm = false
                            }.onFailure { err ->
                                snackbarHostState.showSnackbar(
                                    err.localizedMessage ?: "Gagal menyimpan wishlist"
                                )
                            }
                        }
                    }
                ) {
                    Text(
                        text = if (isSaving) "Menyimpan..." else "Simpan",
                        color = if (title.isNotBlank() && !isSaving) RayoTerracotta else RayoTaupe,
                        fontWeight = FontWeight.Medium,
                        fontFamily = fontFamily
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSaving,
                    onClick = { showForm = false }
                ) {
                    Text(
                        "Batal",
                        color = RayoTaupe,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = fontFamily
                    )
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(RayoBaseCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        containerColor = RayoBaseCream,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 192.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            item { WishlistBanner(fontFamily = fontFamily) }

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
                                WishlistRepository.startObserving(forceRestart = true)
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

            if (isLoading && list.isEmpty()) {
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
                            text = "Memuat wishlist...",
                            color = RayoTaupe,
                            fontSize = 14.sp,
                            fontFamily = fontFamily
                        )
                    }
                }
            } else if (list.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(28.dp))
                            .background(RayoCardIvory)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = null,
                            tint = RayoTerracotta,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "Belum ada wishlist.",
                            color = RayoEspresso,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = fontFamily,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Tambahkan ide tempat atau aktivitas seru bareng teman.",
                            color = RayoTaupe,
                            fontSize = 13.sp,
                            fontFamily = fontFamily,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(list, key = { it.id }) { w ->
                    WishlistItemCard(
                        item = w,
                        fontFamily = fontFamily,
                        onToggleDone = {
                            scope.launch {
                                WishlistRepository.save(w.copy(done = !w.done)).onFailure { err ->
                                    snackbarHostState.showSnackbar(
                                        err.localizedMessage ?: "Gagal memperbarui wishlist"
                                    )
                                }
                            }
                        },
                        onEdit = { editing = w; showForm = true },
                        onDelete = {
                            scope.launch {
                                WishlistRepository.delete(w.id).onFailure { err ->
                                    snackbarHostState.showSnackbar(
                                        err.localizedMessage ?: "Gagal menghapus wishlist"
                                    )
                                }
                            }
                        }
                    )
                }
            }
            }

            if (!(isLoading && list.isEmpty())) {
                Button(
                    onClick = { editing = null; showForm = true },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 20.dp, bottom = 112.dp)
                        .height(52.dp)
                        .shadow(8.dp, RoundedCornerShape(50), clip = false),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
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
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Tambah wishlist",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = fontFamily
                    )
                }
            }
        }
    }
}