package com.tankapp.app.data.repository

import com.tankapp.app.data.model.FuelType
import com.tankapp.app.data.model.Station

/**
 * Same six seeded stations as the prototype (TankApp Prototype.dc.html,
 * `Component.STATIONS`). Replace with a real Tankerkönig HTTP client behind
 * [StationRepository] once the API code is ready - see that interface's
 * kdoc for the extension seam.
 */
class MockStationRepository : StationRepository {

    private val stations = listOf(
        Station(1, "JET", "Hauptstraße 12", 0.8, 1.789, 1.729, 1.649, true, 32f, 36f),
        Station(2, "ARAL", "Berliner Allee 101", 1.2, 1.809, 1.749, 1.669, true, 58f, 20f),
        Station(3, "Shell", "Am Ring 3", 1.5, 1.819, 1.759, 1.679, true, 72f, 56f),
        Station(4, "ESSO", "Gartenweg 44", 2.1, 1.799, 1.739, 1.659, false, 18f, 64f),
        Station(5, "STAR", "Industriestraße 7", 2.4, 1.779, 1.719, 1.639, true, 44f, 76f),
        Station(6, "HEM", "Lindenplatz 2", 3.0, 1.784, 1.724, 1.644, true, 84f, 34f),
    )

    override suspend fun listStations(radiusKm: Int, fuel: FuelType): List<Station> =
        stations.filter { it.distKm <= radiusKm }

    override suspend fun station(id: Int): Station? = stations.find { it.id == id }
}
