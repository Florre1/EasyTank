package com.tankapp.app.data.model

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** A single plotted point in the chart's local 300x84 coordinate space (mirrors the original SVG viewBox). */
data class ChartPoint(val x: Float, val y: Float)

data class ChartData(
    val historyPoints: List<ChartPoint>,
    val forecastPoints: List<ChartPoint>,
    val hi: Double,
    val lo: Double,
    val recommendNow: Boolean,
    val centsDelta: Double,
)

data class Recommendation(val recommendNow: Boolean, val centsDelta: Double)

object PriceForecast {
    private const val VIEW_W = 300f
    private const val TOP = 12f
    private const val PLOT_H = 60f

    /**
     * Deterministic pseudo-random 7-day history ending at [basePrice], seeded by
     * [stationId] so the same station always produces the same synthetic curve.
     * Ported 1:1 from the prototype's `chartFor` seed formula. Used to backfill
     * days that don't have a real logged price yet (new install, new station) -
     * see PriceHistoryRepository, which overwrites synthetic days with real
     * WorkManager-polled prices as they accumulate.
     */
    fun seedHistory(stationId: Int, basePrice: Double): List<Double> =
        (0 until 7).map { i ->
            val d = (6 - i).toDouble()
            if (i == 6) basePrice
            else basePrice + 0.018 * sin(stationId * 2.7 + d * 1.1) + 0.012 * cos(d * 0.7 - stationId)
        }

    /**
     * Builds chart geometry + the tank recommendation from a 7-value price
     * history (oldest -> newest; last entry = today's/live price).
     *
     * Forecast heuristic: prices typically dip in the 18:00-20:00 window (see
     * design_handoff_tankapp/README.md, "Preisverlauf-Chart"). Until the real
     * Tankerkönig client is wired in and enough same-day samples have been
     * logged to fit a real intraday curve, this keeps the prototype's
     * validated placeholder shape: a small step away from the 7-day average,
     * in the direction that mean-reverts.
     */
    fun build(history7: List<Double>): ChartData {
        require(history7.size == 7) { "expected exactly 7 history points" }
        val base = history7.last()
        val rec = recommendationFrom(base, history7)
        val forecast = if (rec.recommendNow) {
            listOf(base + 0.006, base + 0.013, base + 0.009)
        } else {
            listOf(base - 0.007, base - 0.018, base - 0.012)
        }
        val all = history7 + forecast
        val min = all.min()
        val max = all.max()
        val range = (max - min).takeIf { it != 0.0 } ?: 1.0

        fun y(v: Double) = (TOP + (max - v) / range * PLOT_H).toFloat()
        fun x(i: Int) = i * (VIEW_W / 9f)

        val historyPoints = history7.mapIndexed { i, v -> ChartPoint(x(i), y(v)) }
        val forecastPoints = (listOf(history7[6]) + forecast).mapIndexed { j, v -> ChartPoint(x(6 + j), y(v)) }

        return ChartData(
            historyPoints = historyPoints,
            forecastPoints = forecastPoints,
            hi = max,
            lo = min,
            recommendNow = rec.recommendNow,
            centsDelta = rec.centsDelta,
        )
    }

    fun recommendationFrom(basePrice: Double, history7: List<Double>): Recommendation {
        val avg = history7.average()
        val now = basePrice < avg - 0.003
        return Recommendation(now, abs(basePrice - avg) * 100)
    }
}
