package com.tankapp.app.data.model

/**
 * A gas station as returned by the station source (today: [MockStationRepository],
 * later: a real Tankerkönig-backed implementation of [com.tankapp.app.data.repository.StationRepository]).
 *
 * [xPercent]/[yPercent] place the station on the stylized placeholder map
 * (0-100, matching the prototype's `x`/`y` fields) and have no real-world
 * meaning; a real map integration would use lat/lng instead.
 */
data class Station(
    val id: Int,
    val brand: String,
    val street: String,
    val distKm: Double,
    val e5: Double,
    val e10: Double,
    val diesel: Double,
    val isOpen: Boolean,
    val xPercent: Float,
    val yPercent: Float,
) {
    fun price(fuel: FuelType): Double = when (fuel) {
        FuelType.E5 -> e5
        FuelType.E10 -> e10
        FuelType.DIESEL -> diesel
    }
}
