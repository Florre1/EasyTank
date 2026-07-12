package com.tankapp.app.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tankapp.app.data.model.AppSettings
import com.tankapp.app.data.model.FuelType
import com.tankapp.app.util.Lang
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "tankapp_settings")

/** Persists everything the design calls "Settings (persistent -> DataStore)" and "Profil". */
class SettingsRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val DEFAULT_FUEL = stringPreferencesKey("default_fuel")
        val RADIUS_KM = intPreferencesKey("search_radius_km")
        val PRICE_ALERT = booleanPreferencesKey("price_alert_enabled")
        val API_KEY = stringPreferencesKey("tankerkoenig_api_key")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val USER_NAME = stringPreferencesKey("user_name")
        val VEHICLE_NAME = stringPreferencesKey("vehicle_name")
        val FAVORITES = stringSetPreferencesKey("favorite_station_ids")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            language = Lang.fromCode(prefs[Keys.LANGUAGE]),
            defaultFuel = prefs[Keys.DEFAULT_FUEL]
                ?.let { key -> runCatching { FuelType.fromApiKey(key) }.getOrNull() }
                ?: FuelType.E10,
            searchRadiusKm = prefs[Keys.RADIUS_KM] ?: 5,
            priceAlertEnabled = prefs[Keys.PRICE_ALERT] ?: true,
            tankerkoenigApiKey = prefs[Keys.API_KEY] ?: "",
            onboardingDone = prefs[Keys.ONBOARDING_DONE] ?: false,
            userName = prefs[Keys.USER_NAME] ?: "",
            vehicleName = prefs[Keys.VEHICLE_NAME] ?: "VW Golf 1.5 TSI",
            favoriteStationIds = prefs[Keys.FAVORITES]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet(),
        )
    }

    suspend fun setLanguage(lang: Lang) = context.dataStore.edit { it[Keys.LANGUAGE] = lang.code }
    suspend fun setDefaultFuel(fuel: FuelType) = context.dataStore.edit { it[Keys.DEFAULT_FUEL] = fuel.apiKey }
    suspend fun setSearchRadiusKm(km: Int) = context.dataStore.edit { it[Keys.RADIUS_KM] = km }
    suspend fun setPriceAlertEnabled(enabled: Boolean) = context.dataStore.edit { it[Keys.PRICE_ALERT] = enabled }
    suspend fun setApiKey(key: String) = context.dataStore.edit { it[Keys.API_KEY] = key }
    suspend fun setOnboardingDone(done: Boolean) = context.dataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    suspend fun setUserName(name: String) = context.dataStore.edit { it[Keys.USER_NAME] = name }
    suspend fun setVehicleName(name: String) = context.dataStore.edit { it[Keys.VEHICLE_NAME] = name }

    suspend fun toggleFavorite(stationId: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES]?.mapNotNull { it.toIntOrNull() }?.toMutableSet() ?: mutableSetOf()
            if (!current.remove(stationId)) current.add(stationId)
            prefs[Keys.FAVORITES] = current.map { it.toString() }.toSet()
        }
    }
}
