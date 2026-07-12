package com.tankapp.app.util

enum class Lang(val code: String) {
    DE("de"), EN("en");

    companion object {
        fun fromCode(code: String?): Lang = entries.firstOrNull { it.code == code } ?: DE
    }
}
