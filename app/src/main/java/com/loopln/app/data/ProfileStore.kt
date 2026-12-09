package com.loopln.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProfileStore(context: Context) {
    private val prefs = context.getSharedPreferences("loopln_profile", Context.MODE_PRIVATE)

    private val _name = MutableStateFlow(prefs.getString("name", "") ?: "")
    val name: StateFlow<String> = _name.asStateFlow()

    fun saveName(value: String) {
        val clean = value.trim()
        prefs.edit().putString("name", clean).apply()
        _name.value = clean
    }
}