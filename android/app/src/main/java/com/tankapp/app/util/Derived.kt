package com.tankapp.app.util

import com.tankapp.app.data.local.FillupEntity
import java.time.YearMonth

/**
 * Pure presentation calculations ported from the prototype's `renderVals()`
 * (fill-up consumption, stats aggregates, monthly bar chart). Kept outside
 * the ViewModel so screens can call them directly on whatever slice of
 * state they need, exactly like the original's small pure helper functions.
 */

data class ConsumedFillup(val entity: FillupEntity, val consumptionL100: Double?)

data class FillupRow(
    val brand: String,
    val initials: String,
    val dateStr: String,
    val litersStr: String,
    val priceStr: String,
    val totalStr: String,
    val consumptionL100: Double?,
)

data class MonthBar(val label: String, val amountStr: String, val heightFraction: Float, val isCurrent: Boolean)

object Derived {

    private val MONTH_LABELS_DE = listOf("Jan", "Feb", "Mär", "Apr", "Mai", "Jun", "Jul", "Aug", "Sep", "Okt", "Nov", "Dez")
    private val MONTH_LABELS_EN = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

    /**
     * Consumption per fill-up: only between two consecutive **full** tank
     * fill-ups (`liter / (odo_neu - odo_alt) * 100`). [fillups] must be
     * newest-first, as returned by FillupDao.observeAll().
     */
    fun withConsumption(fillups: List<FillupEntity>): List<ConsumedFillup> =
        fillups.mapIndexed { i, f ->
            val prev = fillups.getOrNull(i + 1)
            val cons = if (prev != null && f.isFull && prev.isFull && f.odometer > prev.odometer) {
                f.liters / (f.odometer - prev.odometer) * 100
            } else null
            ConsumedFillup(f, cons)
        }

    fun averageConsumption(withCons: List<ConsumedFillup>): Double {
        val values = withCons.mapNotNull { it.consumptionL100 }
        return if (values.isEmpty()) 0.0 else values.average()
    }

    fun averagePrice(fillups: List<FillupEntity>): Double =
        if (fillups.isEmpty()) 0.0 else fillups.map { it.pricePerLiter }.average()

    fun totalCost(fillups: List<FillupEntity>): Double = fillups.sumOf { it.liters * it.pricePerLiter }

    fun totalKm(fillups: List<FillupEntity>): Int {
        if (fillups.size < 2) return 0
        return fillups.first().odometer - fillups.last().odometer
    }

    fun monthCost(fillups: List<FillupEntity>, yearMonthKey: String): Double =
        fillups.filter { it.date.startsWith(yearMonthKey) }.sumOf { it.liters * it.pricePerLiter }

    fun row(f: ConsumedFillup, lang: Lang): FillupRow {
        val e = f.entity
        return FillupRow(
            brand = e.brand,
            initials = e.brand.take(2).uppercase(),
            dateStr = fmtDate(e.date, lang),
            litersStr = fmt(e.liters, 1, lang),
            priceStr = fmt(e.pricePerLiter, 3, lang),
            totalStr = fmt(e.liters * e.pricePerLiter, 2, lang) + " €",
            consumptionL100 = f.consumptionL100,
        )
    }

    fun monthLabel(monthNumber1to12: Int, lang: Lang): String =
        (if (lang == Lang.DE) MONTH_LABELS_DE else MONTH_LABELS_EN)[monthNumber1to12 - 1]

    /** Last [monthsBack] months (incl. current), oldest -> newest, for the "Kosten pro Monat" bar chart. */
    fun monthlyBars(fillups: List<FillupEntity>, lang: Lang, monthsBack: Int = 5): List<MonthBar> {
        val end = YearMonth.now()
        val months = (monthsBack - 1 downTo 0).map { end.minusMonths(it.toLong()) }
        val costs = months.map { ym -> monthCost(fillups, ym.toString()) }
        val maxCost = (costs.maxOrNull() ?: 0.0).coerceAtLeast(1.0)
        return months.mapIndexed { i, ym ->
            MonthBar(
                label = monthLabel(ym.monthValue, lang),
                amountStr = Math.round(costs[i]).toString() + " €",
                heightFraction = (costs[i] / maxCost).toFloat().coerceAtLeast(6f / 78f),
                isCurrent = i == months.lastIndex,
            )
        }
    }
}
