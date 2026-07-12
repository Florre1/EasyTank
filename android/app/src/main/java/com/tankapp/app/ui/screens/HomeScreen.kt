package com.tankapp.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tankapp.app.data.model.Recommendation
import com.tankapp.app.data.model.Station
import com.tankapp.app.ui.components.AdPlaceholder
import com.tankapp.app.ui.components.FillupRowItem
import com.tankapp.app.ui.theme.ManropeFamily
import com.tankapp.app.ui.theme.TankColors
import com.tankapp.app.util.Derived
import com.tankapp.app.util.Strings
import com.tankapp.app.util.fmt
import com.tankapp.app.util.splitPrice
import com.tankapp.app.viewmodel.TankAppViewModel
import com.tankapp.app.viewmodel.UiState
import java.time.YearMonth
import kotlin.math.roundToInt

@Composable
fun HomeScreen(state: UiState, t: Strings, viewModel: TankAppViewModel) {
    val lang = state.lang
    val best: Station? = state.stations.filter { it.isOpen }.minByOrNull { it.price(state.fuel) }

    // Tank recommendation for the best station (live price vs 7-day average).
    val recommendation = produceState<Recommendation?>(initialValue = null, best?.id, state.fuel) {
        value = best?.let { viewModel.recommendation(it, state.fuel) }
    }.value

    val withCons = Derived.withConsumption(state.fillups)
    val avgCons = Derived.averageConsumption(withCons)
    val monthCost = Derived.monthCost(state.fillups, YearMonth.now().toString())
    val lastPrice = state.fillups.firstOrNull()?.pricePerLiter

    Column(modifier = Modifier.fillMaxSize().background(TankColors.White)) {
        // header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 8.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                val greet = if (state.userName.isNotBlank()) "${t.greet}, ${state.userName}" else t.greet
                Text(greet, color = TankColors.TextSecondary, fontFamily = ManropeFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                Text("TankApp", color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .border(1.5.dp, TankColors.Border, CircleShape)
                    .clickable { viewModel.goSettings() },
            ) {
                Icon(Icons.Outlined.Settings, contentDescription = t.setTitle, tint = TankColors.TextPrimary, modifier = Modifier.size(19.dp))
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 100.dp),
        ) {
            if (best != null) {
                BestPriceCard(best, state, t, onClick = { viewModel.goStations() })
            }
            if (recommendation != null) {
                RecommendationCard(recommendation, t, lang = lang)
            }
            QuickStats(
                avgConsStr = fmt(avgCons, 1, lang),
                monthCostStr = "${monthCost.roundToInt()} €",
                lastPriceStr = lastPrice?.let { fmt(it, 3, lang) } ?: "—",
                t = t,
            )
            AdPlaceholder(adLabel = t.ad, adSubLabel = t.adPh)

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(t.recent, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Text(
                    t.seeAll,
                    color = TankColors.Accent,
                    fontFamily = ManropeFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    modifier = Modifier.clickable { viewModel.goStats() }.padding(4.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val recent = withCons.take(3)
                if (recent.isEmpty()) {
                    Text(t.noFillups, color = TankColors.TextWeak, fontFamily = ManropeFamily, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                }
                recent.forEach { f ->
                    FillupRowItem(row = Derived.row(f, lang), t = t, lang = lang)
                }
            }
        }
    }
}

@Composable
private fun BestPriceCard(best: Station, state: UiState, t: Strings, onClick: () -> Unit) {
    val sp = splitPrice(best.price(state.fuel), state.lang)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(TankColors.Accent, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(start = 18.dp, top = 18.dp, end = 18.dp, bottom = 16.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                t.bestNear.uppercase(),
                color = TankColors.White.copy(alpha = 0.75f),
                fontFamily = ManropeFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                letterSpacing = 0.8.sp,
                modifier = Modifier.weight(1f),
            )
            Text(
                state.fuel.label,
                color = TankColors.White,
                fontFamily = ManropeFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                modifier = Modifier
                    .background(TankColors.White.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    buildAnnotatedString {
                        withStyle(androidx.compose.ui.text.SpanStyle(fontSize = 40.sp, fontWeight = FontWeight.ExtraBold)) { append(sp.main) }
                        withStyle(androidx.compose.ui.text.SpanStyle(fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, baselineShift = BaselineShift(0.55f))) { append(sp.sup) }
                        withStyle(
                            androidx.compose.ui.text.SpanStyle(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TankColors.White.copy(alpha = 0.7f),
                            )
                        ) { append(" " + t.perL) }
                    },
                    color = TankColors.White,
                    fontFamily = ManropeFamily,
                )
                Text(
                    "${best.brand} · ${best.street}",
                    color = TankColors.White.copy(alpha = 0.85f),
                    fontFamily = ManropeFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(fmt(best.distKm, 1, state.lang), color = TankColors.White, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(t.km, color = TankColors.White.copy(alpha = 0.7f), fontFamily = ManropeFamily, fontWeight = FontWeight.Medium, fontSize = 11.5.sp)
            }
        }
    }
}

@Composable
private fun RecommendationCard(rec: Recommendation, t: Strings, lang: com.tankapp.app.util.Lang) {
    val color = if (rec.recommendNow) TankColors.Accent else TankColors.WarnText
    val bg = if (rec.recommendNow) TankColors.AccentSurface else TankColors.WarnSurface
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, TankColors.Border, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 13.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(42.dp).background(bg, RoundedCornerShape(12.dp)),
        ) {
            Icon(Icons.Outlined.Bolt, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (rec.recommendNow) t.recNow else t.recWait,
                color = color,
                fontFamily = ManropeFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
            )
            Text(
                fmt(rec.centsDelta, 1, lang) + " ct " + (if (rec.recommendNow) t.recNowSub else t.recWaitSub),
                color = TankColors.TextSecondary,
                fontFamily = ManropeFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun QuickStats(avgConsStr: String, monthCostStr: String, lastPriceStr: String, t: Strings) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        StatTile(avgConsStr, "${t.quickCons} · ${t.l100}", Modifier.weight(1f))
        StatTile(monthCostStr, t.quickMonth, Modifier.weight(1f))
        StatTile(lastPriceStr, "${t.quickLast} · ${t.perL}", Modifier.weight(1f))
    }
}

@Composable
private fun StatTile(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .border(1.5.dp, TankColors.Border, RoundedCornerShape(16.dp))
            .padding(12.dp),
    ) {
        Text(value, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
        Text(label, color = TankColors.TextSecondary, fontFamily = ManropeFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
    }
}
