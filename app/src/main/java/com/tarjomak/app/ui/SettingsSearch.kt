package com.tarjomak.app.ui

object SettingsSearch {
    fun matches(query: String, vararg texts: String): Boolean {
        val needle = query.trim()
        if (needle.isEmpty()) return true
        return texts.any { it.contains(needle, ignoreCase = true) }
    }
}
