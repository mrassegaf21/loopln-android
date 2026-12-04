package com.loopln.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.loopln.app.data.BillPayer
import com.loopln.app.data.BillState
import com.loopln.app.data.SplitBillStore
import com.loopln.app.data.sampleMembers
import com.loopln.app.ui.components.LiButton
import com.loopln.app.ui.components.LiCard
import com.loopln.app.ui.components.LiChip
import com.loopln.app.ui.components.LiField
import com.loopln.app.ui.components.LiPill
import com.loopln.app.ui.components.LiRoyal
import com.loopln.app.ui.theme.Ink
import com.loopln.app.ui.theme.Lime
import com.loopln.app.ui.theme.Surface as Navy
import com.loopln.app.ui.theme.TextSecondary

private fun rupiah(v: Long): String =
    (if (v < 0) "-" else "") + "Rp" + Math.abs(v).toString().reversed().chunked(3).joinToString(".").reversed()

@Composable
fun SplitBillScreen(userName: String) {
    val ctx = LocalContext.current
    val store = remember { SplitBillStore(ctx.applicationContext) }
    var bill by remember { mutableStateOf(store.load()) }
    var newName by remember { mutableStateOf("") }

    // peserta pertama selalu pengguna (otomatis)
    val payers = if (bill.payers.isEmpty()) listOf(BillPayer(userName)) else bill.payers
    val count = payers.size
    val per = bill.total / count
    val rem = bill.total % count

    fun save(b: BillState) {
        bill = b
        store.save(b)
    }

    fun equalAmounts(): List<BillPayer> =
        payers.mapIndexed { i, p -> p.copy(amount = per + if (i == 0) rem else 0L) }

    fun addPayer(name: String) {
        val n = name.trim()
        if (n.isNotEmpty() && payers.none { it.name.equals(n, true) }) {
            save(bill.copy(payers = payers + BillPayer(n)))
        }
    }

    fun amountOf(i: Int): Long =
        if (bill.manual) payers[i].amount else per + if (i == 0) rem else 0L

    val assigned = payers.indices.sumOf { amountOf(it) }
    val diff = bill.total - assigned
    val collected = payers.indices.filter { payers[it].paid }.sumOf { amountOf(it) }
    val quick = sampleMembers.filter { m -> payers.none { it.name.equals(m, true) } }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Split Bill", color = Color.White,
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold
            )
        }
        item {
            LiCard {
                LiField(
                    if (bill.total == 0L) "" else bill.total.toString(),
                    { v -> save(bill.copy(total = v.filter(Char::isDigit).take(12).toLongOrNull() ?: 0L, payers = payers)) },
                    "Total harga (Rp)", keyboard = KeyboardType.Number
                )
                if (bill.total > 0) Text(rupiah(bill.total), color = Lime, fontWeight = FontWeight.SemiBold)
                LiField(bill.note, { v -> save(bill.copy(note = v, payers = payers)) }, "Catatan pengeluaran")
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiChip("Bagi Rata", selected = !bill.manual) {
                    save(bill.copy(manual = false, payers = payers))
                }
                LiChip("Manual", selected = bill.manual) {
                    // pertama kali masuk manual: isi dulu dengan hasil bagi rata, lalu bisa diubah
                    val first = payers.all { it.amount == 0L }
                    save(bill.copy(manual = true, payers = if (first) equalAmounts() else payers))
                }
            }
        }
        item {
            LiCard {
                if (!bill.manual) {
                    Text("Per orang", color = TextSecondary)
                    Text(
                        rupiah(per), color = Color.White,
                        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold
                    )
                    Text("$count peserta · terkumpul ${rupiah(collected)} dari ${rupiah(bill.total)}", color = Color.White)
                    if (rem > 0) {
                        Text(
                            "Pembulatan: ${rupiah(bill.total)} ÷ $count = ${rupiah(per)} sisa ${rupiah(rem)}. " +
                                    "Sisa ditanggung ${payers[0].name}, jadi ia bayar ${rupiah(per + rem)}.",
                            color = Lime
                        )
                    }
                } else {
                    Text("Total terisi", color = TextSecondary)
                    Text(
                        "${rupiah(assigned)} / ${rupiah(bill.total)}", color = Color.White,
                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold
                    )
                    when {
                        bill.total == 0L -> Text("Isi total harga dulu.", color = TextSecondary)
                        diff == 0L -> Text("✓ Pas, semua sudah terbagi.", color = Lime, fontWeight = FontWeight.SemiBold)
                        diff > 0L -> Text("Masih kurang ${rupiah(diff)} yang belum dibagi.", color = Lime)
                        else -> Text("Kelebihan ${rupiah(-diff)} dari total. Kurangi salah satu.", color = Color.White)
                    }
                    Text("Terkumpul ${rupiah(collected)}", color = Color.White)
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiField(newName, { newName = it }, "Nama peserta", modifier = Modifier.weight(1f))
                LiButton("Tambah", { addPayer(newName); newName = "" })
            }
        }
        if (quick.isNotEmpty()) {
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    quick.forEach { m -> LiChip("+ $m") { addPayer(m) } }
                }
            }
        }
        if (bill.manual) {
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiChip("Isi ulang rata") { save(bill.copy(payers = equalAmounts())) }
                    if (diff != 0L && payers.size > 1) {
                        LiChip("Sisa ke ${payers.last().name}") {
                            val last = payers.lastIndex
                            val newAmount = (payers[last].amount + diff).coerceAtLeast(0L)
                            save(bill.copy(payers = payers.mapIndexed { i, p -> if (i == last) p.copy(amount = newAmount) else p }))
                        }
                    }
                }
            }
        }
        itemsIndexed(payers) { index, p ->
            Column(
                Modifier.fillMaxWidth().background(Navy, RoundedCornerShape(14.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(p.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                        if (!bill.manual) Text(rupiah(amountOf(index)), color = TextSecondary)
                    }
                    LiPill(
                        if (p.paid) "Sudah Bayar" else "Belum Bayar",
                        if (p.paid) Lime else LiRoyal,
                        if (p.paid) Ink else Color.White,
                        outline = !p.paid
                    ) {
                        save(bill.copy(payers = payers.mapIndexed { i, x -> if (i == index) x.copy(paid = !x.paid) else x }))
                    }
                    if (index > 0) {
                        TextButton(onClick = { save(bill.copy(payers = payers.filterIndexed { i, _ -> i != index })) }) {
                            Text("✕", color = Color.White)
                        }
                    }
                }
                if (bill.manual) {
                    LiField(
                        if (p.amount == 0L) "" else p.amount.toString(),
                        { v ->
                            val a = v.filter(Char::isDigit).take(12).toLongOrNull() ?: 0L
                            save(bill.copy(payers = payers.mapIndexed { i, x -> if (i == index) x.copy(amount = a) else x }))
                        },
                        "Bagian ${p.name} (Rp)", keyboard = KeyboardType.Number
                    )
                }
            }
        }
        item {
            TextButton(onClick = { save(bill.copy(payers = payers.map { it.copy(paid = false) })) }) {
                Text("Reset status pembayaran", color = Color.White)
            }
        }
    }
}