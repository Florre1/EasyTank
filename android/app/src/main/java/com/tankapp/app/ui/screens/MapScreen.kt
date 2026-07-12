package com.tankapp.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tankapp.app.ui.theme.ManropeFamily
import com.tankapp.app.ui.theme.TankColors
import com.tankapp.app.util.Strings
import com.tankapp.app.util.splitPrice
import com.tankapp.app.viewmodel.TankAppViewModel
import com.tankapp.app.viewmodel.UiState

/**
 * Stylized placeholder map ported 1:1 from the prototype (roads, blocks,
 * water, user dot, price pins at percentage positions). The design doc
 * says: "In echt: Google Maps SDK oder MapLibre/OSM" - swap this composable
 * body for a real map once an API key / map stack is chosen.
 */
@Composable
fun MapScreen(state: UiState, t: Strings, viewModel: TankAppViewModel) {
    Column(modifier = Modifier.fillMaxSize().background(TankColors.White)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 10.dp),
        ) {
            Text(
                t.mapTitle,
                color = TankColors.TextPrimary,
                fontFamily = ManropeFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                modifier = Modifier.weight(1f),
            )
            Text(
                state.fuel.label,
                color = TankColors.Accent,
                fontFamily = ManropeFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                modifier = Modifier
                    .background(TankColors.AccentSurface, RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .padding(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 100.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(TankColors.MapSurface),
        ) {
            val w = maxWidth
            val h = maxHeight

            // stylized roads
            Box(Modifier.offset(y = h * 0.30f).fillMaxWidth().height(14.dp).rotate(-4f).background(TankColors.MapRoad))
            Box(Modifier.offset(y = h * 0.62f).fillMaxWidth().height(10.dp).rotate(3f).background(TankColors.MapRoad))
            Box(Modifier.offset(x = w * 0.38f).width14(h).rotate(6f).background(TankColors.MapRoad))
            Box(Modifier.offset(x = w * 0.74f).width8(h).rotate(-3f).background(TankColors.MapRoad))
            // blocks + water
            Box(Modifier.offset(x = w * 0.08f, y = h * 0.08f).size(w * 0.22f, h * 0.14f).background(TankColors.MapBlock, RoundedCornerShape(10.dp)))
            Box(Modifier.offset(x = w * 0.52f, y = h * 0.72f).size(w * 0.26f, h * 0.16f).background(TankColors.MapBlock, RoundedCornerShape(10.dp)))
            Box(Modifier.offset(x = w * 0.12f, y = h * 0.78f).size(w * 0.18f, h * 0.12f).background(TankColors.MapWater, RoundedCornerShape(10.dp)))

            // user position (blue dot, white ring, soft blue glow)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset(x = w * 0.48f - 14.dp, y = h * 0.48f - 14.dp)
                    .size(28.dp)
                    .background(TankColors.MapUser.copy(alpha = 0.18f), CircleShape),
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(TankColors.White, CircleShape)
                        .padding(3.dp)
                        .background(TankColors.MapUser, CircleShape),
                )
            }

            // price pins
            state.stations.forEach { s ->
                val active = state.selectedStationId == s.id
                val sp = splitPrice(s.price(state.fuel), state.lang)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset(x = w * (s.xPercent / 100f) - 24.dp, y = h * (s.yPercent / 100f) - 15.dp)
                        .height(30.dp)
                        .shadow(4.dp, RoundedCornerShape(15.dp))
                        .background(if (active) TankColors.Accent else TankColors.White, RoundedCornerShape(15.dp))
                        .then(
                            if (active) Modifier
                            else Modifier.border(1.5.dp, TankColors.BorderOff, RoundedCornerShape(15.dp))
                        )
                        .clickable { viewModel.selectStation(s.id) }
                        .padding(horizontal = 10.dp),
                ) {
                    Text(
                        sp.main + sp.sup,
                        color = when {
                            active -> TankColors.White
                            s.isOpen -> TankColors.TextPrimary
                            else -> TankColors.TextWeak
                        },
                        fontFamily = ManropeFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                    )
                }
            }
        }
    }
}

private fun Modifier.width14(h: androidx.compose.ui.unit.Dp) =
    this.then(Modifier.size(width = 12.dp, height = h))

private fun Modifier.width8(h: androidx.compose.ui.unit.Dp) =
    this.then(Modifier.size(width = 8.dp, height = h))
