package com.tankapp.app.data.model

import com.tankapp.app.util.Lang

data class AppSettings(
    val language: Lang = Lang.DE,
    val defaultFuel: FuelType = FuelType.E10,
    val searchRadiusKm: Int = 5,
    val priceAlertEnabled: Boolean = true,
    val tankerkoenigApiKey: String = "",
    val onboardingDone: Boolean = false,
    val userName: String = "",
    val vehicleName: String = "VW Golf 1.5 TSI",
    val favoriteStationIds: Set<Int> = emptySet(),
)
