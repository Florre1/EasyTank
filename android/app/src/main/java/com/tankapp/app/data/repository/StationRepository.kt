package com.tankapp.app.data.repository

import com.tankapp.app.data.model.FuelType
import com.tankapp.app.data.model.Station

/**
 * Seam for real station data. [MockStationRepository] is wired in today via
 * [com.tankapp.app.di.AppContainer]; swap it for a Tankerkönig-backed
 * implementation of this same interface without touching any UI or
 * ViewModel code.
 *
 * See design_handoff_tankapp/README.md, "Tankerkönig-API (echte
 * Datenquelle)" for the two endpoints (list.php / detail.php) and their
 * rules (25 km max radius, poll no more than every ~5 min, show the
 * "Daten: Tankerkönig / MTS-K" attribution).
 */
interface StationRepository {
    suspend fun listStations(radiusKm: Int, fuel: FuelType): List<Station>
    suspend fun station(id: Int): Station?
}
