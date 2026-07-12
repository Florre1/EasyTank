package com.tankapp.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tankapp.app.ui.components.AdPlaceholder
import com.tankapp.app.ui.components.FillupRowItem
import com.tankapp.app.ui.theme.ManropeFamily
import com.tankapp.app.ui.theme.TankColors
import com.tankapp.app.util.Derived
import com.tankapp.app.util.Strings
import com.tankapp.app.util.fmt
import com.tankapp.app.viewmodel.TankAppViewModel
import com.tankapp.app.viewmodel.UiState
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun StatsScreen(state: UiState, t: Strings, viewModel: TankAppViewModel) {
    val lang = state.lang
    val withCons = Derived.withConsumption(state.fillups)
    val avgCons = Derived.averageConsumption(withCons)
    val avgPrice = Derived.averagePrice(state.fillups)
    val totalCost = Derived.totalCost(state.fillups)
    val totalKm = Derived.totalKm(state.fillups)
    val bars = Derived.monthlyBars(state.fillups, lang)

    Column(modifier = Modifier.fillMaxSize().background(TankColors.White)) {
        Column(modifier = Modifier.padding(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 10.dp)) {
            Text(t.statsTitle, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            Text(state.vehicleName, color = TankColors.TextSecondary, fontFamily = ManropeFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, modifier = Modifier.padding(top = 2.dp))
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 100.dp),
        ) {
            // 2x2 stat tiles
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile2(fmt(avgCons, 1, lang), t.l100, t.sAvg, Modifier.weight(1f))
                StatTile2(fmt(avgPrice, 3, lang), t.perL, t.sAvgp, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile2("${totalCost.roundToInt()} €", null, t.sTotal, Modifier.weight(1f))
                StatTile2(formatKm(totalKm, lang), null, t.sKm, Modifier.weight(1f))
            }

            // monthly bar chart
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, TankColors.Border, RoundedCornerShape(16.dp))
                    .padding(16.dp),
            ) {
                Text(t.sCost, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(bottom = 14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                ) {
                    bars.forEach { bar ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.Bottom),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(bar.amountStr, color = TankColors.TextSecondary, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 10.5.sp)
                            Box(
                                modifier = Modifier
                                    .widthIn(max = 34.dp)
                                    .fillMaxWidth()
                                    .height((78 * bar.heightFraction).dp)
                                    .background(
                                        if (bar.isCurrent) TankColors.Accent else TankColors.ChartInactive,
                                        RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp),
                                    ),
                            )
                            Text(bar.label, color = TankColors.TextSecondary, fontFamily = ManropeFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                        }
                    }
                }
            }

            AdPlaceholder(adLabel = t.ad, adSubLabel = t.adPh)

            Text(t.fills, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(top = 4.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (withCons.isEmpty()) {
                    Text(t.noFillups, color = TankColors.TextWeak, fontFamily = ManropeFamily, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                }
                withCons.forEach { f ->
                    FillupRowItem(row = Derived.row(f, lang), t = t, lang = lang, showPricePerLiter = true)
                }
            }
        }
    }
}

private fun formatKm(km: Int, lang: com.tankapp.app.util.Lang): String =
    String.format(if (lang == com.tankapp.app.util.Lang.DE) Locale.GERMANY else Locale.US, "%,d", km)

@Composable
private fun StatTile2(value: String, unit: String?, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .border(1.5.dp, TankColors.Border, RoundedCornerShape(16.dp))
            .padding(14.dp),
    ) {
        Text(
            buildAnnotatedString {
                append(value)
                if (unit != null) {
                    withStyle(
                        androidx.compose.ui.text.SpanStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TankColors.TextSecondary,
                        )
                    ) { append(" $unit") }
                }
            },
            color = TankColors.TextPrimary,
            fontFamily = ManropeFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
        )
        Text(label, color = TankColors.TextSecondary, fontFamily = ManropeFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, modifier = Modifier.padding(top = 2.dp))
    }
}
