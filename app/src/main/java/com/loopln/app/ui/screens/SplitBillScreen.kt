package com.loopln.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.loopln.app.data.BillFolder
import com.loopln.app.data.BillPayer
import com.loopln.app.data.BillState
import com.loopln.app.data.SplitBillStore
import com.loopln.app.ui.theme.Mint
import com.loopln.app.ui.theme.NavyDeep
import com.loopln.app.ui.theme.Orange
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

private val FieldSlateBlue = Color(0xFF233E68)
private val FieldPlaceholder = Color(0xFFB8C7DC)

private enum class SplitSubPage {
    HOME, EQUAL, MANUAL
}

private fun rupiah(v: Long): String =
    (if (v < 0) "-" else "") + "Rp" + Math.abs(v).toString().reversed().chunked(3).joinToString(".").reversed()

private class RupiahVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter(Char::isDigit)
        if (digits.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }
        val formatted = rupiah(digits.toLong())
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int = formatted.length
            override fun transformedToOriginal(offset: Int): Int = digits.length
        }
        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}

@Composable
private fun SplitTopBanner(
    title: String,
    subtitle: String,
    onBack: (() -> Unit)? = null
) {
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
            Modifier.padding(start = 20.dp, end = 64.dp, top = 24.dp, bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Orange
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = Mint,
                fontSize = 14.sp
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LabeledSplitField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingPlusClick: (() -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    val bringIntoView = remember { BringIntoViewRequester() }

    Column(
        modifier = modifier
            .bringIntoViewRequester(bringIntoView)
            .onFocusEvent { state ->
                if (state.isFocused) {
                    scope.launch {
                        delay(250)
                        bringIntoView.bringIntoView()
                    }
                }
            },
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 4.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, color = FieldPlaceholder) },
            trailingIcon = if (trailingPlusClick != null) {
                {
                    IconButton(onClick = trailingPlusClick) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah nama",
                            tint = Orange
                        )
                    }
                }
            } else {
                null
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            visualTransformation = visualTransformation,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = FieldSlateBlue,
                unfocusedContainerColor = FieldSlateBlue,
                disabledContainerColor = FieldSlateBlue,
                focusedBorderColor = Orange.copy(alpha = 0.55f),
                unfocusedBorderColor = Color.Transparent,
                disabledBorderColor = Color.Transparent,
                errorBorderColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = Orange
            )
        )
    }
}

@Composable
private fun PayerRowItem(
    payer: BillPayer,
    onTogglePaid: () -> Unit
) {
    val paid = payer.paid
    val rowBg = if (paid) Color(0xFF3A3F47) else Color.White.copy(alpha = 0.08f)
    val textColor = if (paid) Color(0xFF9EA4B0) else Color.White
    val amountColor = if (paid) Color(0xFF8C929E) else Orange
    val strike = if (paid) TextDecoration.LineThrough else TextDecoration.None

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(rowBg)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = payer.name,
                color = textColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textDecoration = strike
            )
            Text(
                text = rupiah(payer.amount),
                color = amountColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textDecoration = strike
            )
            Text(
                text = if (paid) "Sudah Bayar" else "Belum Bayar",
                color = textColor,
                fontSize = 12.sp,
                textDecoration = strike
            )
        }

        Button(
            onClick = onTogglePaid,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (paid) Color(0xFF555B66) else Orange,
                contentColor = if (paid) Color(0xFFD0D5DD) else NavyDeep
            )
        ) {
            Text(
                text = if (paid) "Sudah Bayar" else "Tandai Bayar",
                color = if (paid) Color(0xFFD0D5DD) else NavyDeep,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun BillFolderCard(
    folder: BillFolder,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onTogglePayerPaid: (payerIndex: Int) -> Unit,
    onDeleteFolder: () -> Unit
) {
    val allPaid = folder.payers.isNotEmpty() && folder.payers.all { it.paid }
    val paidCount = folder.payers.count { it.paid }
    val folderBg = if (allPaid) Color(0xFF2B2F36) else NavyDeep
    val titleColor = if (allPaid) Color(0xFF9EA4B0) else Color.White
    val subColor = if (allPaid) Color(0xFF8C929E) else Orange
    val iconColor = if (allPaid) Color(0xFF9EA4B0) else Orange
    val titleStrike = if (allPaid) TextDecoration.LineThrough else TextDecoration.None

    val sortedPayers = remember(folder.payers) {
        folder.payers.mapIndexed { idx, p -> idx to p }
            .sortedBy { (_, p) -> if (p.paid) 1 else 0 }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(folderBg)
            .animateContentSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleExpand() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = folder.title,
                    color = titleColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textDecoration = titleStrike
                )
                Text(
                    text = "${folder.modeLabel} · Total ${rupiah(folder.total)} ($paidCount/${folder.payers.size} lunas)",
                    color = subColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = titleStrike
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = if (expanded) "Tutup folder" else "Buka folder",
                tint = iconColor,
                modifier = Modifier.size(28.dp)
            )
        }

        if (expanded) {
            sortedPayers.forEach { (originalIdx, payer) ->
                PayerRowItem(
                    payer = payer,
                    onTogglePaid = { onTogglePayerPaid(originalIdx) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDeleteFolder) {
                    Text(
                        "Hapus Folder",
                        color = if (allPaid) Color(0xFF9EA4B0) else Orange,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun SplitBillScreen(userName: String) {
    val ctx = LocalContext.current
    val store = remember { SplitBillStore(ctx.applicationContext) }
    var bill by remember { mutableStateOf(store.load()) }
    var page by remember { mutableStateOf(SplitSubPage.HOME) }

    BackHandler(enabled = page != SplitSubPage.HOME) {
        page = SplitSubPage.HOME
    }

    val expandedFolders = remember { mutableStateMapOf<String, Boolean>() }

    // Form Bagi Rata
    var eqItemName by remember { mutableStateOf("") }
    var eqTotalRaw by remember { mutableStateOf("") }
    var eqPeopleCountRaw by remember { mutableStateOf("") }
    var eqNameInput by remember { mutableStateOf("") }
    val eqNames = remember { mutableStateListOf<String>() }

    // Form Manual
    var manItemName by remember { mutableStateOf("") }
    var manTotalRaw by remember { mutableStateOf("") }
    var manPeopleCountRaw by remember { mutableStateOf("") }
    val manNames = remember { mutableStateListOf<String>() }
    val manAmountsRaw = remember { mutableStateListOf<String>() }

    fun syncManRows(count: Int) {
        val target = count.coerceIn(0, 20)
        while (manNames.size < target) {
            manNames.add("")
            manAmountsRaw.add("")
        }
        while (manNames.size > target) {
            manNames.removeAt(manNames.lastIndex)
            manAmountsRaw.removeAt(manAmountsRaw.lastIndex)
        }
    }

    fun saveBill(updated: BillState) {
        bill = updated
        store.save(updated)
    }

    fun togglePaidInFolder(folderId: String, payerIdx: Int) {
        val updatedFolders = bill.folders.map { folder ->
            if (folder.id == folderId) {
                val nextPayers = folder.payers.mapIndexed { idx, p ->
                    if (idx == payerIdx) p.copy(paid = !p.paid) else p
                }
                folder.copy(payers = nextPayers)
            } else {
                folder
            }
        }
        saveBill(bill.copy(folders = updatedFolders))
    }

    fun deleteFolder(folderId: String) {
        expandedFolders.remove(folderId)
        saveBill(bill.copy(folders = bill.folders.filterNot { it.id == folderId }))
    }

    val orderedFolders = remember(bill.folders) {
        val active = bill.folders.filter { f -> f.payers.isEmpty() || !f.payers.all { it.paid } }
        val completed = bill.folders.filter { f -> f.payers.isNotEmpty() && f.payers.all { it.paid } }
        active + completed
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        when (page) {
            SplitSubPage.HOME -> {
                item {
                    SplitTopBanner(
                        title = "Split Bill",
                        subtitle = "Pilih cara membagi lalu simpan jadi folder item"
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(28.dp))
                                .background(NavyDeep)
                                .clickable { page = SplitSubPage.EQUAL }
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Bagi Rata",
                                color = Orange,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Total dibagi sama rata ke beberapa orang",
                                color = Color.White,
                                fontSize = 13.sp
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(28.dp))
                                .background(NavyDeep)
                                .clickable {
                                    syncManRows(manPeopleCountRaw.toIntOrNull() ?: 0)
                                    page = SplitSubPage.MANUAL
                                }
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Manual",
                                color = Orange,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Atur nominal berbeda untuk tiap orang",
                                color = Color.White,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                if (orderedFolders.isNotEmpty()) {
                    item {
                        Text(
                            text = "Folder Tagihan",
                            color = NavyDeep,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    items(orderedFolders, key = { it.id }) { folder ->
                        val isExpanded = expandedFolders[folder.id] ?: false
                        BillFolderCard(
                            folder = folder,
                            expanded = isExpanded,
                            onToggleExpand = { expandedFolders[folder.id] = !isExpanded },
                            onTogglePayerPaid = { idx -> togglePaidInFolder(folder.id, idx) },
                            onDeleteFolder = { deleteFolder(folder.id) }
                        )
                    }
                }
            }

            SplitSubPage.EQUAL -> {
                item {
                    SplitTopBanner(
                        title = "Bagi Rata",
                        subtitle = "Rincian item, jumlah orang, dan nama peserta",
                        onBack = { page = SplitSubPage.HOME }
                    )
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(28.dp))
                            .background(NavyDeep)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            "Rincian",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        LabeledSplitField(
                            label = "Nama Item",
                            value = eqItemName,
                            onValueChange = { eqItemName = it },
                            placeholder = "Misal: Kopi & Makan",
                            modifier = Modifier.fillMaxWidth()
                        )
                        LabeledSplitField(
                            label = "Total Harga",
                            value = eqTotalRaw,
                            onValueChange = { raw -> eqTotalRaw = raw.filter(Char::isDigit).take(12) },
                            placeholder = "Rp0",
                            modifier = Modifier.fillMaxWidth(),
                            keyboardType = KeyboardType.Number,
                            visualTransformation = RupiahVisualTransformation()
                        )
                        LabeledSplitField(
                            label = "Jumlah Orang",
                            value = eqPeopleCountRaw,
                            onValueChange = { raw -> eqPeopleCountRaw = raw.filter(Char::isDigit).take(2) },
                            placeholder = "Masukkan jumlah orang",
                            modifier = Modifier.fillMaxWidth(),
                            keyboardType = KeyboardType.Number
                        )
                        LabeledSplitField(
                            label = "Nama Peserta",
                            value = eqNameInput,
                            onValueChange = { eqNameInput = it },
                            placeholder = "Masukkan nama lalu tekan +",
                            modifier = Modifier.fillMaxWidth(),
                            trailingPlusClick = {
                                val clean = eqNameInput.trim()
                                if (clean.isNotEmpty()) {
                                    eqNames.add(clean)
                                    eqNameInput = ""
                                }
                            }
                        )

                        if (eqNames.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                eqNames.forEachIndexed { idx, n ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "${idx + 1}. $n",
                                            color = Mint,
                                            fontSize = 14.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(onClick = { eqNames.removeAt(idx) }) {
                                            Text("Hapus", color = Orange)
                                        }
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val total = eqTotalRaw.toLongOrNull() ?: 0L
                                val targetCount = (eqPeopleCountRaw.toIntOrNull() ?: 0)
                                    .coerceAtLeast(eqNames.size)
                                    .coerceAtLeast(1)

                                val finalNames = (0 until targetCount).map { idx ->
                                    eqNames.getOrNull(idx)?.takeIf { it.isNotBlank() }
                                        ?: if (idx == 0) userName else "Orang ${idx + 1}"
                                }

                                val per = total / targetCount
                                val rem = total % targetCount
                                val folderTitle = eqItemName.trim().ifBlank { "Item Bagi Rata" }

                                val createdPayers = finalNames.mapIndexed { idx, person ->
                                    BillPayer(
                                        name = person,
                                        amount = per + if (idx == 0) rem else 0L,
                                        paid = false
                                    )
                                }

                                val newId = UUID.randomUUID().toString()
                                val newFolder = BillFolder(
                                    id = newId,
                                    title = folderTitle,
                                    modeLabel = "Bagi Rata · ${rupiah(per)}/orang",
                                    total = total,
                                    payers = createdPayers
                                )

                                expandedFolders[newId] = true
                                saveBill(bill.copy(folders = listOf(newFolder) + bill.folders))

                                eqItemName = ""
                                eqTotalRaw = ""
                                eqPeopleCountRaw = ""
                                eqNameInput = ""
                                eqNames.clear()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Orange,
                                contentColor = NavyDeep
                            )
                        ) {
                            Text("Simpan ke Folder", color = NavyDeep, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }

                if (orderedFolders.isNotEmpty()) {
                    item {
                        Text(
                            "Folder Tersimpan",
                            color = NavyDeep,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(orderedFolders, key = { "eq_f_${it.id}" }) { folder ->
                        val isExpanded = expandedFolders[folder.id] ?: false
                        BillFolderCard(
                            folder = folder,
                            expanded = isExpanded,
                            onToggleExpand = { expandedFolders[folder.id] = !isExpanded },
                            onTogglePayerPaid = { idx -> togglePaidInFolder(folder.id, idx) },
                            onDeleteFolder = { deleteFolder(folder.id) }
                        )
                    }
                }
            }

            SplitSubPage.MANUAL -> {
                item {
                    SplitTopBanner(
                        title = "Manual",
                        subtitle = "Atur nama dan nominal masing-masing peserta",
                        onBack = { page = SplitSubPage.HOME }
                    )
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(28.dp))
                            .background(NavyDeep)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            "Rincian",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        LabeledSplitField(
                            label = "Nama Item",
                            value = manItemName,
                            onValueChange = { manItemName = it },
                            placeholder = "Misal: Nongki & Kuliner",
                            modifier = Modifier.fillMaxWidth()
                        )
                        LabeledSplitField(
                            label = "Total Harga",
                            value = manTotalRaw,
                            onValueChange = { raw -> manTotalRaw = raw.filter(Char::isDigit).take(12) },
                            placeholder = "Rp0",
                            modifier = Modifier.fillMaxWidth(),
                            keyboardType = KeyboardType.Number,
                            visualTransformation = RupiahVisualTransformation()
                        )
                        LabeledSplitField(
                            label = "Jumlah Orang",
                            value = manPeopleCountRaw,
                            onValueChange = { raw ->
                                val cleanDigits = raw.filter(Char::isDigit).take(2)
                                manPeopleCountRaw = cleanDigits
                                syncManRows(cleanDigits.toIntOrNull() ?: 0)
                            },
                            placeholder = "Masukkan berapa orang",
                            modifier = Modifier.fillMaxWidth(),
                            keyboardType = KeyboardType.Number
                        )

                        for (idx in manNames.indices) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    "Orang ke-${idx + 1}",
                                    color = Mint,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                LabeledSplitField(
                                    label = "Nama",
                                    value = manNames[idx],
                                    onValueChange = { manNames[idx] = it },
                                    placeholder = "Masukkan nama",
                                    modifier = Modifier.fillMaxWidth()
                                )
                                LabeledSplitField(
                                    label = "Nominal Manual",
                                    value = manAmountsRaw[idx],
                                    onValueChange = { raw ->
                                        manAmountsRaw[idx] = raw.filter(Char::isDigit).take(12)
                                    },
                                    placeholder = "Rp0",
                                    modifier = Modifier.fillMaxWidth(),
                                    keyboardType = KeyboardType.Number,
                                    visualTransformation = RupiahVisualTransformation()
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val folderTitle = manItemName.trim().ifBlank { "Item Manual" }
                                val createdPayers = manNames.indices.map { idx ->
                                    val personName = manNames[idx].trim().ifBlank { "Orang ${idx + 1}" }
                                    val personAmt = manAmountsRaw[idx].toLongOrNull() ?: 0L
                                    BillPayer(
                                        name = personName,
                                        amount = personAmt,
                                        paid = false
                                    )
                                }
                                val totalVal = manTotalRaw.toLongOrNull()
                                    ?.takeIf { it > 0L }
                                    ?: createdPayers.sumOf { it.amount }

                                val newId = UUID.randomUUID().toString()
                                val newFolder = BillFolder(
                                    id = newId,
                                    title = folderTitle,
                                    modeLabel = "Manual",
                                    total = totalVal,
                                    payers = createdPayers
                                )

                                expandedFolders[newId] = true
                                saveBill(bill.copy(folders = listOf(newFolder) + bill.folders))

                                manItemName = ""
                                manTotalRaw = ""
                                manPeopleCountRaw = ""
                                manNames.clear()
                                manAmountsRaw.clear()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Orange,
                                contentColor = NavyDeep
                            )
                        ) {
                            Text("Simpan ke Folder", color = NavyDeep, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }

                if (orderedFolders.isNotEmpty()) {
                    item {
                        Text(
                            "Folder Tersimpan",
                            color = NavyDeep,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(orderedFolders, key = { "man_f_${it.id}" }) { folder ->
                        val isExpanded = expandedFolders[folder.id] ?: false
                        BillFolderCard(
                            folder = folder,
                            expanded = isExpanded,
                            onToggleExpand = { expandedFolders[folder.id] = !isExpanded },
                            onTogglePayerPaid = { idx -> togglePaidInFolder(folder.id, idx) },
                            onDeleteFolder = { deleteFolder(folder.id) }
                        )
                    }
                }
            }
        }
    }
}