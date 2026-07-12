package com.tankapp.app.data.model

enum class FuelType(val apiKey: String, val label: String) {
    E5("e5", "Super E5"),
    E10("e10", "Super E10"),
    DIESEL("diesel", "Diesel");

    companion object {
        fun fromApiKey(key: String): FuelType = entries.first { it.apiKey == key }
    }
}
