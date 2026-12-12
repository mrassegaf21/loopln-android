package com.loopln.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

typealias Payer = BillPayer

data class BillItem(
    val title: String,
    val price: Long,
    val splitEqually: Boolean = true
)

data class PaidRecord(
    val id: String = UUID.randomUUID().toString(),
    val payerName: String,
    val amount: Long,
    val note: String = ""
)

data class BillPayer(
    val name: String = "",
    val paid: Boolean = false,
    val amount: Long = 0L,
    val note: String = ""
)

data class BillFolder(
    val id: String = "",
    val groupId: String = "grup1",
    val authorUid: String = "",
    val title: String = "",
    val modeLabel: String = "",
    val totalAmount: Long = 0L,
    val payers: List<BillPayer> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

data class BillState(
    val total: Long = 0L,
    val totalAmount: Long = total,
    val note: String = "",
    val payers: List<BillPayer> = emptyList(),
    val manual: Boolean = false,
    val items: List<BillItem> = emptyList(),
    val history: List<PaidRecord> = emptyList(),
    val folders: List<BillFolder> = emptyList()
)

object LocalPhotoStore {
    private val _photos = MutableStateFlow<List<File>>(emptyList())
    val photos: StateFlow<List<File>> = _photos.asStateFlow()

    fun refresh(context: Context) {
        val dir = File(context.filesDir, "loopln_photos")
        if (dir.exists() && dir.isDirectory) {
            val list = dir.listFiles { f -> f.isFile && f.extension.equals("jpg", true) }
                ?.sortedByDescending { it.lastModified() } ?: emptyList()
            _photos.value = list
        } else {
            _photos.value = emptyList()
        }
    }

    fun addPhoto(context: Context, file: File) {
        refresh(context)
    }
}

class SplitBillStore(context: Context) {
    private val prefs = context.getSharedPreferences("loopln_split", Context.MODE_PRIVATE)

    fun load(): BillState = try {
        val raw = prefs.getString("bill", null)
        if (raw == null) BillState() else {
            val o = JSONObject(raw)
            val arrPayers = o.optJSONArray("payers") ?: JSONArray()
            val arrItems = o.optJSONArray("items") ?: JSONArray()
            val arrHistory = o.optJSONArray("history") ?: JSONArray()
            val arrFolders = o.optJSONArray("folders") ?: JSONArray()

            val mainTotal = o.optLong("total", o.optLong("totalAmount"))

            BillState(
                total = mainTotal,
                totalAmount = mainTotal,
                note = o.optString("note"),
                manual = o.optBoolean("manual"),
                payers = (0 until arrPayers.length()).map {
                    val p = arrPayers.getJSONObject(it)
                    BillPayer(
                        name = p.getString("name"),
                        paid = p.optBoolean("paid"),
                        amount = p.optLong("amount"),
                        note = p.optString("note", "")
                    )
                },
                items = (0 until arrItems.length()).map {
                    val i = arrItems.getJSONObject(it)
                    BillItem(
                        title = i.getString("title"),
                        price = i.getLong("price"),
                        splitEqually = i.optBoolean("splitEqually", true)
                    )
                },
                history = (0 until arrHistory.length()).map {
                    val h = arrHistory.getJSONObject(it)
                    PaidRecord(
                        id = h.optString("id", UUID.randomUUID().toString()),
                        payerName = h.getString("payerName"),
                        amount = h.getLong("amount"),
                        note = h.optString("note", "")
                    )
                },
                folders = (0 until arrFolders.length()).map {
                    val f = arrFolders.getJSONObject(it)
                    val arrP = f.optJSONArray("payers") ?: JSONArray()
                    val folderTotal = f.optLong("totalAmount", f.optLong("total"))
                    BillFolder(
                        id = f.optString("id", UUID.randomUUID().toString()),
                        groupId = f.optString("groupId", "grup1"),
                        authorUid = f.optString("authorUid", ""),
                        title = f.getString("title"),
                        modeLabel = f.getString("modeLabel"),
                        totalAmount = folderTotal,
                        payers = (0 until arrP.length()).map { pi ->
                            val p = arrP.getJSONObject(pi)
                            BillPayer(
                                name = p.getString("name"),
                                paid = p.optBoolean("paid"),
                                amount = p.optLong("amount"),
                                note = p.optString("note", "")
                            )
                        },
                        createdAt = f.optLong("createdAt", System.currentTimeMillis())
                    )
                }
            )
        }
    } catch (e: Exception) {
        BillState()
    }

    fun save(s: BillState) {
        val o = JSONObject()
            .put("total", s.total)
            .put("totalAmount", s.total)
            .put("note", s.note)
            .put("manual", s.manual)
            .put("payers", JSONArray().apply {
                s.payers.forEach {
                    put(
                        JSONObject()
                            .put("name", it.name)
                            .put("paid", it.paid)
                            .put("amount", it.amount)
                            .put("note", it.note)
                    )
                }
            })
            .put("items", JSONArray().apply {
                s.items.forEach {
                    put(
                        JSONObject()
                            .put("title", it.title)
                            .put("price", it.price)
                            .put("splitEqually", it.splitEqually)
                    )
                }
            })
            .put("history", JSONArray().apply {
                s.history.forEach {
                    put(
                        JSONObject()
                            .put("id", it.id)
                            .put("payerName", it.payerName)
                            .put("amount", it.amount)
                            .put("note", it.note)
                    )
                }
            })
            .put("folders", JSONArray().apply {
                s.folders.forEach { f ->
                    put(
                        JSONObject()
                            .put("id", f.id)
                            .put("groupId", f.groupId)
                            .put("authorUid", f.authorUid)
                            .put("title", f.title)
                            .put("modeLabel", f.modeLabel)
                            .put("totalAmount", f.totalAmount)
                            .put("createdAt", f.createdAt)
                            .put("payers", JSONArray().apply {
                                f.payers.forEach { p ->
                                    put(
                                        JSONObject()
                                            .put("name", p.name)
                                            .put("paid", p.paid)
                                            .put("amount", p.amount)
                                            .put("note", p.note)
                                    )
                                }
                            })
                    )
                }
            })
        prefs.edit().putString("bill", o.toString()).apply()
    }

    var isMigratedToCloud: Boolean
        get() = prefs.getBoolean("migrated_to_cloud", false)
        set(v) { prefs.edit().putBoolean("migrated_to_cloud", v).apply() }
}

class SpinStore(context: Context) {
    private val prefs = context.getSharedPreferences("loopln_spin", Context.MODE_PRIVATE)

    var text: String
        get() = prefs.getString("text", "Kafe\nBioskop\nTaman\nKaraoke") ?: ""
        set(v) { prefs.edit().putString("text", v).apply() }

    var results: List<String>
        get() = try {
            val a = JSONArray(prefs.getString("results", "[]"))
            (0 until a.length()).map { a.getString(it) }
        } catch (e: Exception) {
            emptyList()
        }
        set(v) { prefs.edit().putString("results", JSONArray(v).toString()).apply() }

    var isMigratedToCloud: Boolean
        get() = prefs.getBoolean("migrated_to_cloud", false)
        set(v) { prefs.edit().putBoolean("migrated_to_cloud", v).apply() }
}
