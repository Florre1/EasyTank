package com.tankapp.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tankapp.app.TankApplication
import com.tankapp.app.data.local.FillupEntity
import com.tankapp.app.data.model.ChartData
import com.tankapp.app.data.model.FuelType
import com.tankapp.app.data.model.Recommendation
import com.tankapp.app.data.model.Station
import com.tankapp.app.util.AppStrings
import com.tankapp.app.util.Lang
import com.tankapp.app.util.fmt
import com.tankapp.app.util.parseNum
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Central app state, playing the same role as the prototype's single
 * `Component` (state + action handlers). Screens read [state] and call the
 * `go*`/`set*` functions below, which is a direct port of the prototype's
 * `go()`, `setState({...})` calls and inline onClick/onChange handlers.
 */
class TankAppViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as TankApplication).container

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var snackJob: Job? = null

    init {
        viewModelScope.launch {
            // Settings are loaded once into in-memory state; from then on this
            // ViewModel's StateFlow is the single source of truth for the running
            // session (persisted writes below are fire-and-forget, purely so the
            // values survive a process restart - re-collecting the DataStore flow
            // continuously would race against fast typing in text fields).
            val s = container.settingsRepository.settings.first()
            _state.update {
                it.copy(
                    lang = s.language,
                    fuel = s.defaultFuel,
                    onboardingFuel = s.defaultFuel,
                    userName = s.userName,
                    vehicleName = s.vehicleName,
                    favorites = s.favoriteStationIds,
                    searchRadiusKm = s.searchRadiusKm,
                    priceAlertEnabled = s.priceAlertEnabled,
                    apiKey = s.tankerkoenigApiKey,
                    screen = if (s.onboardingDone) Screen.HOME else Screen.ONBOARDING,
                    settingsLoaded = true,
                )
            }
            loadStations()
        }
        viewModelScope.launch {
            container.fillupRepository.observeAll().collect { list ->
                _state.update { it.copy(fillups = list) }
            }
        }
    }

    private suspend fun loadStations() {
        val s = _state.value
        val stations = container.stationRepository.listStations(s.searchRadiusKm, s.fuel)
        _state.update { it.copy(stations = stations) }
    }

    // ---- navigation ----

    private fun go(screen: Screen) = _state.update { it.copy(screen = screen, snackbar = "") }
    fun goHome() = go(Screen.HOME)
    fun goStations() = go(Screen.STATIONS)
    fun goMap() = go(Screen.MAP)
    fun goStats() = go(Screen.STATS)
    fun goSettings() = go(Screen.SETTINGS)

    fun goAdd() {
        val s = _state.value
        _state.update {
            it.copy(screen = Screen.ADD, form = FillupForm(fuel = s.fuel, stationId = s.stations.firstOrNull()?.id), snackbar = "")
        }
    }

    // ---- fuel filter / sort / favorites ----

    fun setFuel(fuel: FuelType) {
        _state.update { it.copy(fuel = fuel) }
        viewModelScope.launch { container.settingsRepository.setDefaultFuel(fuel) }
    }

    fun toggleSort() = _state.update { it.copy(sortByPrice = !it.sortByPrice) }

    fun toggleFavorite(stationId: Int) {
        _state.update { s ->
            val favs = if (stationId in s.favorites) s.favorites - stationId else s.favorites + stationId
            s.copy(favorites = favs)
        }
        viewModelScope.launch { container.settingsRepository.toggleFavorite(stationId) }
    }

    // ---- station detail sheet ----

    fun selectStation(id: Int) = _state.update { it.copy(selectedStationId = id) }
    fun closeStation() = _state.update { it.copy(selectedStationId = null) }

    fun onRouteOpened() {
        val lang = _state.value.lang
        _state.update { it.copy(selectedStationId = null) }
        snack(AppStrings.of(lang).snackRoute)
    }

    fun tankHere() {
        val s = _state.value
        val station = s.stations.find { it.id == s.selectedStationId }
        val prefillPrice = station?.let { fmt(it.price(s.fuel), 3, s.lang) } ?: ""
        _state.update {
            it.copy(
                selectedStationId = null,
                screen = Screen.ADD,
                form = FillupForm(fuel = s.fuel, stationId = station?.id, price = prefillPrice),
            )
        }
    }

    suspend fun chartData(station: Station, fuel: FuelType): ChartData = container.priceHistoryRepository.chartData(station, fuel)
    suspend fun recommendation(station: Station, fuel: FuelType): Recommendation = container.priceHistoryRepository.recommendation(station, fuel)

    // ---- onboarding ----

    fun obSetFuel(fuel: FuelType) = _state.update { it.copy(onboardingFuel = fuel) }

    fun obNext() {
        val s = _state.value
        if (s.onboardingStep < 2) {
            _state.update { it.copy(onboardingStep = it.onboardingStep + 1) }
        } else {
            _state.update { it.copy(screen = Screen.HOME, fuel = s.onboardingFuel) }
            viewModelScope.launch {
                container.settingsRepository.setDefaultFuel(s.onboardingFuel)
                container.settingsRepository.setOnboardingDone(true)
            }
            loadStationsAsync()
        }
    }

    fun obSkip() {
        _state.update { it.copy(screen = Screen.HOME) }
        viewModelScope.launch { container.settingsRepository.setOnboardingDone(true) }
    }

    // ---- profile / settings ----

    fun setUserName(name: String) {
        _state.update { it.copy(userName = name) }
        viewModelScope.launch { container.settingsRepository.setUserName(name) }
    }

    fun setVehicleName(name: String) {
        _state.update { it.copy(vehicleName = name) }
        viewModelScope.launch { container.settingsRepository.setVehicleName(name) }
    }

    fun setLanguage(lang: Lang) {
        _state.update { it.copy(lang = lang) }
        viewModelScope.launch { container.settingsRepository.setLanguage(lang) }
    }

    fun setRadius(km: Int) {
        _state.update { it.copy(searchRadiusKm = km) }
        viewModelScope.launch { container.settingsRepository.setSearchRadiusKm(km) }
        loadStationsAsync()
    }

    fun toggleAlarm() {
        val enabled = !_state.value.priceAlertEnabled
        _state.update { it.copy(priceAlertEnabled = enabled) }
        viewModelScope.launch { container.settingsRepository.setPriceAlertEnabled(enabled) }
    }

    fun setApiKey(key: String) {
        _state.update { it.copy(apiKey = key) }
        viewModelScope.launch { container.settingsRepository.setApiKey(key) }
    }

    private fun loadStationsAsync() {
        viewModelScope.launch { loadStations() }
    }

    // ---- add fill-up form ----

    private fun updateForm(fn: (FillupForm) -> FillupForm) = _state.update { it.copy(form = fn(it.form)) }

    fun setFormDate(v: String) = updateForm { it.copy(date = v) }
    fun setFormStation(id: Int) = updateForm { it.copy(stationId = id) }
    fun setFormFuel(fuel: FuelType) = updateForm { it.copy(fuel = fuel) }
    fun setFormLiters(v: String) = updateForm { it.copy(liters = v) }
    fun setFormPrice(v: String) = updateForm { it.copy(price = v) }
    fun setFormOdo(v: String) = updateForm { it.copy(odo = v) }
    fun toggleFormFull() = updateForm { it.copy(isFull = !it.isFull) }

    fun saveFillup() {
        val s = _state.value
        val liters = parseNum(s.form.liters)
        val price = parseNum(s.form.price)
        val odo = parseNum(s.form.odo).toInt()
        if (!(liters > 0 && price > 0 && odo > 0)) return

        val station = s.stations.find { it.id == s.form.stationId }
        val entity = FillupEntity(
            date = s.form.date,
            stationId = station?.id,
            brand = station?.brand ?: "—",
            fuel = s.form.fuel.apiKey,
            liters = liters,
            pricePerLiter = price,
            odometer = odo,
            isFull = s.form.isFull,
        )
        viewModelScope.launch {
            container.fillupRepository.add(entity)
            _state.update { it.copy(screen = Screen.HOME) }
            snack(AppStrings.of(s.lang).saved)
        }
    }

    // ---- snackbar ----

    private fun snack(msg: String) {
        _state.update { it.copy(snackbar = msg) }
        snackJob?.cancel()
        snackJob = viewModelScope.launch {
            delay(2200)
            _state.update { it.copy(snackbar = "") }
        }
    }
}
