package com.alash.keyboard

import android.content.Context
import org.json.JSONArray

class ClipboardStore(context: Context) {

    private val prefs = context.getSharedPreferences("alash_clipboard_prefs", Context.MODE_PRIVATE)
    private val keyItems = "items_json"

    fun getAll(): MutableList<String> {
        val raw = prefs.getString(keyItems, "[]") ?: "[]"
        val arr = JSONArray(raw)
        val list = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            list.add(arr.getString(i))
        }
        return list
    }

    fun addItem(text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        val list = getAll()
        list.remove(cleaned)
        list.add(0, cleaned)
        if (list.size > 200) {
            list.subList(200, list.size).clear()
        }
        save(list)
    }

    fun removeItem(text: String) {
        val list = getAll()
        list.remove(text)
        save(list)
    }

    fun clearAll() {
        save(mutableListOf())
    }

    private fun save(list: List<String>) {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        prefs.edit().putString(keyItems, arr.toString()).apply()
    }
}
