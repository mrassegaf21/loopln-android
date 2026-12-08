package com.loopln.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class BillPayer(val name: String, val paid: Boolean = false, val amount: Long = 0L)

data class BillState(
    val total: Long = 0L,
    val note: String = "",
    val payers: List<BillPayer> = emptyList(),
    val manual: Boolean = false
)

class SplitBillStore(context: Context) {
    private val prefs = context.getSharedPreferences("loopln_split", Context.MODE_PRIVATE)

    fun load(): BillState = try {
        val raw = prefs.getString("bill", null)
        if (raw == null) BillState() else {
            val o = JSONObject(raw)
            val arr = o.optJSONArray("payers") ?: JSONArray()
            BillState(
                total = o.optLong("total"),
                note = o.optString("note"),
                payers = (0 until arr.length()).map {
                    val p = arr.getJSONObject(it)
                    BillPayer(p.getString("name"), p.optBoolean("paid"), p.optLong("amount"))
                },
                manual = o.optBoolean("manual")
            )
        }
    } catch (e: Exception) {
        BillState()
    }

    fun save(s: BillState) {
        val o = JSONObject()
            .put("total", s.total)
            .put("note", s.note)
            .put("manual", s.manual)
            .put("payers", JSONArray().apply {
                s.payers.forEach {
                    put(
                        JSONObject()
                            .put("name", it.name)
                            .put("paid", it.paid)
                            .put("amount", it.amount)
                    )
                }
            })
        prefs.edit().putString("bill", o.toString()).apply()
    }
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
}