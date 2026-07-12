package com.tankapp.app.util

import java.util.Locale

/**
 * Number/date formatting ported from the `fmt`, `splitPrice`, `fmtDate` and
 * `parseNum` helpers on the prototype's Component class.
 */

data class PriceParts(val main: String, val sup: String)

/** e.g. fmt(41.2, 1) -> "41,2" (DE) or "41.2" (EN) */
fun fmt(x: Double, dec: Int = 2, lang: Lang): String {
    val s = String.format(Locale.ROOT, "%.${dec}f", x)
    return if (lang == Lang.DE) s.replace('.', ',') else s
}

/**
 * Splits a 3-decimal fuel price into the big/leading part and the
 * superscript third decimal, e.g. 1.719 -> main "1,71" sup "9" (DE).
 * Mirrors the prototype's slice(0,4)/slice(4) on a fixed(3) string, so it
 * assumes single-digit-euro prices exactly like the original.
 */
fun splitPrice(p: Double, lang: Lang): PriceParts {
    val s = String.format(Locale.ROOT, "%.3f", p)
    val main = if (lang == Lang.DE) s.take(4).replace('.', ',') else s.take(4)
    val sup = s.drop(4)
    return PriceParts(main, sup)
}

/** ISO "2026-07-05" -> "05.07.26" (DE) or "07/05/26" (EN) */
fun fmtDate(iso: String, lang: Lang): String {
    val (y, m, d) = iso.split("-")
    val yy = y.takeLast(2)
    return if (lang == Lang.DE) "$d.$m.$yy" else "$m/$d/$yy"
}

/** Accepts both comma and dot as the decimal separator; blank/invalid -> 0.0 */
fun parseNum(s: String): Double = s.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
