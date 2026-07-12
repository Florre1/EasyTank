package com.tankapp.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tankapp.app.ui.theme.ManropeFamily
import com.tankapp.app.ui.theme.TankColors
import com.tankapp.app.util.FillupRow
import com.tankapp.app.util.Lang
import com.tankapp.app.util.Strings
import com.tankapp.app.util.fmt

/**
 * Fill-up list row shared by Home ("Letzte Tankungen") and Stats ("Alle
 * Tankungen"). [showPricePerLiter] adds the "· 1,719 €/l" segment that only
 * the stats list shows.
 */
@Composable
fun FillupRowItem(
    row: FillupRow,
    t: Strings,
    lang: Lang,
    showPricePerLiter: Boolean = false,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, TankColors.Border, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(42.dp)
                .background(TankColors.SoftGray, RoundedCornerShape(12.dp)),
        ) {
            Text(
                text = row.initials,
                color = TankColors.Accent,
                fontFamily = ManropeFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = row.brand,
                color = TankColors.TextPrimary,
                fontFamily = ManropeFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            )
            val detail = buildString {
                append(row.dateStr)
                append(" · ")
                append(row.litersStr)
                append(" l")
                if (showPricePerLiter) {
                    append(" · ")
                    append(row.priceStr)
                    append(" ")
                    append(t.perL)
                }
            }
            Text(
                text = detail,
                color = TankColors.TextSecondary,
                fontFamily = ManropeFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = row.totalStr,
                color = TankColors.TextPrimary,
                fontFamily = ManropeFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            )
            Text(
                text = row.consumptionL100?.let { fmt(it, 1, lang) + " " + t.l100 } ?: "—",
                color = TankColors.TextSecondary,
                fontFamily = ManropeFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp,
            )
        }
    }
}
