package com.tankapp.app.viewmodel

import com.tankapp.app.data.local.FillupEntity
import com.tankapp.app.data.model.FuelType
import com.tankapp.app.data.model.Station
import com.tankapp.app.util.Lang
import java.time.LocalDate

enum class Screen { ONBOARDING, HOME, STATIONS, MAP, STATS, SETTINGS, ADD }

data class FillupForm(
    val date: String = LocalDate.now().toString(),
    val stationId: Int? = null,
    val fuel: FuelType = FuelType.E10,
    val liters: String = "",
    val price: String = "",
    val odo: String = "",
    val isFull: Boolean = true,
)

data class UiState(
    val settingsLoaded: Boolean = false,
    val screen: Screen = Screen.ONBOARDING,
    val lang: Lang = Lang.DE,
    val fuel: FuelType = FuelType.E10,
    val sortByPrice: Boolean = true,
    val favorites: Set<Int> = emptySet(),
    val selectedStationId: Int? = null,
    val onboardingStep: Int = 0,
    val onboardingFuel: FuelType = FuelType.E10,
    val userName: String = "",
    val vehicleName: String = "VW Golf 1.5 TSI",
    val fillups: List<FillupEntity> = emptyList(),
    val stations: List<Station> = emptyList(),
    val form: FillupForm = FillupForm(),
    val snackbar: String = "",
    val searchRadiusKm: Int = 5,
    val priceAlertEnabled: Boolean = true,
    val apiKey: String = "",
) {
    val showBottomNav: Boolean
        get() = screen in setOf(Screen.HOME, Screen.STATIONS, Screen.MAP, Screen.STATS)
}
