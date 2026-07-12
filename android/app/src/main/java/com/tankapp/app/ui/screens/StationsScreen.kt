package com.tankapp.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tankapp.app.data.model.Station
import com.tankapp.app.ui.components.AdPlaceholder
import com.tankapp.app.ui.components.FuelChipRow
import com.tankapp.app.ui.theme.ManropeFamily
import com.tankapp.app.ui.theme.TankColors
import com.tankapp.app.util.Strings
import com.tankapp.app.util.fmt
import com.tankapp.app.util.splitPrice
import com.tankapp.app.viewmodel.TankAppViewModel
import com.tankapp.app.viewmodel.UiState

@Composable
fun StationsScreen(state: UiState, t: Strings, viewModel: TankAppViewModel) {
    val sorted = state.stations.sortedBy { if (state.sortByPrice) it.price(state.fuel) else it.distKm }
    val minOpenPrice = state.stations.filter { it.isOpen }.minOfOrNull { it.price(state.fuel) }

    Column(modifier = Modifier.fillMaxSize().background(TankColors.White)) {
        Column(modifier = Modifier.padding(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 10.dp)) {
            Text(t.stTitle, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            ) {
                FuelChipRow(current = state.fuel, onPick = viewModel::setFuel)
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .border(1.5.dp, TankColors.Border, RoundedCornerShape(17.dp))
                        .clickable { viewModel.toggleSort() }
                        .padding(horizontal = 12.dp),
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Sort, contentDescription = null, tint = TankColors.TextPrimary, modifier = Modifier.size(13.dp))
                    Text(
                        if (state.sortByPrice) t.sortPrice else t.sortDist,
                        color = TankColors.TextPrimary,
                        fontFamily = ManropeFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    )
                }
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 100.dp),
            modifier = Modifier.weight(1f),
        ) {
            item { AdPlaceholder(adLabel = t.ad, adSubLabel = t.adPh) }
            items(count = sorted.size, key = { sorted[it].id }) { index ->
                val s = sorted[index]
                StationRow(
                    station = s,
                    state = state,
                    t = t,
                    isCheapestOpen = s.isOpen && s.price(state.fuel) == minOpenPrice,
                    isFavorite = s.id in state.favorites,
                    onOpen = { viewModel.selectStation(s.id) },
                    onToggleFavorite = { viewModel.toggleFavorite(s.id) },
                )
            }
        }
    }
}

@Composable
private fun StationRow(
    station: Station,
    state: UiState,
    t: Strings,
    isCheapestOpen: Boolean,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val sp = splitPrice(station.price(state.fuel), state.lang)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, TankColors.Border, RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen)
            .padding(start = 14.dp, top = 13.dp, end = 4.dp, bottom = 13.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(station.brand, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.ExtraBold, fontSize = 14.5.sp)
                OpenBadge(isOpen = station.isOpen, t = t)
            }
            Text(
                "${station.street} · ${fmt(station.distKm, 1, state.lang)} km",
                color = TankColors.TextSecondary,
                fontFamily = ManropeFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                modifier = Modifier.padding(top = 3.dp),
            )
        }
        Text(
            buildAnnotatedString {
                append(sp.main)
                withStyle(androidx.compose.ui.text.SpanStyle(fontSize = 12.sp, baselineShift = BaselineShift(0.4f))) { append(sp.sup) }
            },
            color = if (isCheapestOpen) TankColors.Accent else TankColors.TextPrimary,
            fontFamily = ManropeFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(36.dp).clickable(onClick = onToggleFavorite),
        ) {
            Icon(
                if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                contentDescription = null,
                tint = if (isFavorite) TankColors.FavoriteStar else Color(0xFFB9C1BB),
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

/** Green "Geöffnet" / warn "Geschlossen" pill, shared with the bottom sheet. */
@Composable
fun OpenBadge(isOpen: Boolean, t: Strings) {
    Text(
        text = if (isOpen) t.open else t.closed,
        color = if (isOpen) TankColors.Accent else TankColors.WarnText,
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 10.5.sp,
        modifier = Modifier
            .background(if (isOpen) TankColors.AccentSurface else TankColors.WarnSurface, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}
