package com.tankapp.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tankapp.app.data.model.ChartData
import com.tankapp.app.data.model.FuelType
import com.tankapp.app.data.model.Station
import com.tankapp.app.ui.components.PriceHistoryChart
import com.tankapp.app.ui.theme.ManropeFamily
import com.tankapp.app.ui.theme.TankColors
import com.tankapp.app.util.Strings
import com.tankapp.app.util.fmt
import com.tankapp.app.util.mapsSearchIntent
import com.tankapp.app.util.splitPrice
import com.tankapp.app.viewmodel.TankAppViewModel
import com.tankapp.app.viewmodel.UiState

/**
 * Station detail bottom sheet: prices for all three fuels, 7-day price
 * history + forecast chart, recommendation row, Route / "Hier getankt"
 * actions. Overlays whatever screen is active, like the prototype's
 * fixed-position sheet with scrim.
 */
@Composable
fun StationSheetOverlay(state: UiState, t: Strings, viewModel: TankAppViewModel) {
    val station = state.stations.find { it.id == state.selectedStationId } ?: return
    val context = LocalContext.current

    val chart = produceState<ChartData?>(initialValue = null, station.id, state.fuel) {
        value = viewModel.chartData(station, state.fuel)
    }.value

    // scrim
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TankColors.TextPrimary.copy(alpha = 0.35f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { viewModel.closeStation() },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(TankColors.White, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { /* swallow clicks so the scrim doesn't close */ }
                .padding(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 26.dp),
        ) {
            // grabber
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 16.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .background(TankColors.BorderOff, RoundedCornerShape(2.dp)),
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(station.brand, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Text(
                        "${station.street} · ${fmt(station.distKm, 1, state.lang)} km",
                        color = TankColors.TextSecondary,
                        fontFamily = ManropeFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                Box(modifier = Modifier.padding(top = 4.dp)) { OpenBadge(isOpen = station.isOpen, t = t) }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            ) {
                FuelType.entries.forEach { fuel ->
                    PriceTile(fuel.label, station.price(fuel), state, Modifier.weight(1f))
                }
            }

            ChartCard(chart, state, t)

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            ) {
                // Route -> geo: intent (design doc: "Google Maps Intent mit geo:-URI")
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .border(1.5.dp, TankColors.Accent, RoundedCornerShape(24.dp))
                        .clickable {
                            runCatching { context.startActivity(mapsSearchIntent("${station.brand} ${station.street}")) }
                            viewModel.onRouteOpened()
                        },
                ) {
                    Text(t.route, color = TankColors.Accent, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .background(TankColors.Accent, RoundedCornerShape(24.dp))
                        .clickable { viewModel.tankHere() },
                ) {
                    Text(t.tankedHere, color = TankColors.White, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun PriceTile(label: String, price: Double, state: UiState, modifier: Modifier = Modifier) {
    val sp = splitPrice(price, state.lang)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .border(1.5.dp, TankColors.Border, RoundedCornerShape(14.dp))
            .padding(10.dp),
    ) {
        Text(label, color = TankColors.TextSecondary, fontFamily = ManropeFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        Text(
            buildAnnotatedString {
                append(sp.main)
                withStyle(androidx.compose.ui.text.SpanStyle(fontSize = 11.sp, baselineShift = BaselineShift(0.4f))) { append(sp.sup) }
                append(" €")
            },
            color = TankColors.TextPrimary,
            fontFamily = ManropeFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 17.sp,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Composable
private fun ChartCard(chart: ChartData?, state: UiState, t: Strings) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .border(1.5.dp, TankColors.Border, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                "${t.chartT} · ${state.fuel.label}",
                color = TankColors.TextPrimary,
                fontFamily = ManropeFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                modifier = Modifier.weight(1f),
            )
            LegendSwatch(TankColors.Accent, t.chart7d)
            Box(Modifier.width(10.dp))
            LegendSwatch(TankColors.FavoriteStar, t.forecast)
        }
        if (chart != null) {
            PriceHistoryChart(chart, modifier = Modifier.padding(top = 8.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                Text(
                    fmt(chart.lo, 3, state.lang) + " €",
                    color = TankColors.TextWeak, fontFamily = ManropeFamily, fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    fmt(chart.hi, 3, state.lang) + " €",
                    color = TankColors.TextWeak, fontFamily = ManropeFamily, fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp,
                )
            }
            // recommendation row under the chart
            val recColor = if (chart.recommendNow) TankColors.Accent else TankColors.WarnText
            Column(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                Box(Modifier.fillMaxWidth().height(1.5.dp).background(TankColors.Border))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.padding(top = 10.dp),
                ) {
                    Box(Modifier.size(8.dp).background(recColor, RoundedCornerShape(4.dp)))
                    Text(
                        if (chart.recommendNow) t.recNow else t.recWait,
                        color = recColor, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                    )
                    Text(
                        fmt(chart.centsDelta, 1, state.lang) + " ct " + (if (chart.recommendNow) t.recNowSub else t.recWaitSub),
                        color = TankColors.TextSecondary, fontFamily = ManropeFamily, fontWeight = FontWeight.Medium, fontSize = 11.5.sp,
                    )
                }
            }
        } else {
            Box(Modifier.fillMaxWidth().height(84.dp))
        }
    }
}

@Composable
private fun LegendSwatch(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(width = 10.dp, height = 2.5.dp).background(color, RoundedCornerShape(2.dp)))
        Text(label, color = TankColors.TextWeak, fontFamily = ManropeFamily, fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp)
    }
}
