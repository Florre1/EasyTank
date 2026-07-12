package com.tankapp.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tankapp.app.ui.screens.AddFillupScreen
import com.tankapp.app.ui.screens.HomeScreen
import com.tankapp.app.ui.screens.MapScreen
import com.tankapp.app.ui.screens.OnboardingScreen
import com.tankapp.app.ui.screens.SettingsScreen
import com.tankapp.app.ui.screens.StationSheetOverlay
import com.tankapp.app.ui.screens.StationsScreen
import com.tankapp.app.ui.screens.StatsScreen
import com.tankapp.app.ui.theme.ManropeFamily
import com.tankapp.app.ui.theme.TankColors
import com.tankapp.app.util.AppStrings
import com.tankapp.app.viewmodel.Screen
import com.tankapp.app.viewmodel.TankAppViewModel

@Composable
fun AppRoot(viewModel: TankAppViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val t = AppStrings.of(state.lang)

    if (!state.settingsLoaded) {
        // brief blank frame while DataStore loads; avoids flashing onboarding for returning users
        Box(Modifier.fillMaxSize().background(TankColors.White))
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TankColors.White)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // screen switch with ~180ms fade, like the prototype's fadeIn .18s
        Crossfade(targetState = state.screen, animationSpec = tween(180), label = "screen") { screen ->
            when (screen) {
                Screen.ONBOARDING -> OnboardingScreen(
                    state = state,
                    t = t,
                    onSkip = viewModel::obSkip,
                    onNext = viewModel::obNext,
                    onPickFuel = viewModel::obSetFuel,
                    onNameChange = viewModel::setUserName,
                )
                Screen.HOME -> HomeScreen(state, t, viewModel)
                Screen.STATIONS -> StationsScreen(state, t, viewModel)
                Screen.MAP -> MapScreen(state, t, viewModel)
                Screen.STATS -> StatsScreen(state, t, viewModel)
                Screen.SETTINGS -> SettingsScreen(state, t, viewModel)
                Screen.ADD -> AddFillupScreen(state, t, viewModel)
            }
        }

        if (state.showBottomNav) {
            BottomNav(state.screen, t, viewModel, modifier = Modifier.align(Alignment.BottomCenter))
            // FAB overlapping the nav
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = (-34).dp)
                    .size(58.dp)
                    .shadow(10.dp, CircleShape, spotColor = TankColors.Accent.copy(alpha = 0.35f))
                    .background(TankColors.Accent, CircleShape)
                    .clickable { viewModel.goAdd() },
            ) {
                Icon(Icons.Filled.Add, contentDescription = t.addTitle, tint = TankColors.White, modifier = Modifier.size(24.dp))
            }
        }

        // station detail bottom sheet + scrim
        AnimatedVisibility(
            visible = state.selectedStationId != null,
            enter = fadeIn(tween(120)) + slideInVertically(tween(220)) { it / 6 },
            exit = fadeOut(tween(120)),
        ) {
            StationSheetOverlay(state, t, viewModel)
        }

        // snackbar
        AnimatedVisibility(
            visible = state.snackbar.isNotEmpty(),
            enter = fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 4 },
            exit = fadeOut(tween(200)),
            modifier = Modifier.align(Alignment.BottomCenter).padding(start = 20.dp, end = 20.dp, bottom = 84.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TankColors.Snackbar, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 13.dp),
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = TankColors.SnackbarCheck, modifier = Modifier.size(16.dp))
                Text(state.snackbar, color = TankColors.White, fontFamily = ManropeFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun BottomNav(
    current: Screen,
    t: com.tankapp.app.util.Strings,
    viewModel: TankAppViewModel,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(1.5.dp).background(TankColors.Border))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.5.dp)
                .background(TankColors.White.copy(alpha = 0.96f)),
        ) {
            NavItem(Icons.Outlined.Home, t.navHome, current == Screen.HOME) { viewModel.goHome() }
            NavItem(Icons.Outlined.LocalGasStation, t.navSt, current == Screen.STATIONS) { viewModel.goStations() }
            Box(Modifier.width(64.dp))
            NavItem(Icons.Outlined.Map, t.navMap, current == Screen.MAP) { viewModel.goMap() }
            NavItem(Icons.Outlined.BarChart, t.navStats, current == Screen.STATS) { viewModel.goStats() }
        }
    }
}

@Composable
private fun RowScope.NavItem(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    val color = if (active) TankColors.Accent else TankColors.TextWeak
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
        modifier = Modifier
            .weight(1f)
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(21.dp))
        Text(label, color = color, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 10.5.sp)
    }
}
