package com.tankapp.app.ui.screens

import android.Manifest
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.tankapp.app.data.model.FuelType
import com.tankapp.app.ui.components.AppTextField
import com.tankapp.app.ui.components.FuelChipRow
import com.tankapp.app.ui.components.PrimaryButton
import com.tankapp.app.ui.theme.ManropeFamily
import com.tankapp.app.ui.theme.TankColors
import com.tankapp.app.util.Strings
import com.tankapp.app.viewmodel.UiState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun OnboardingScreen(
    state: UiState,
    t: Strings,
    onSkip: () -> Unit,
    onNext: () -> Unit,
    onPickFuel: (FuelType) -> Unit,
    onNameChange: (String) -> Unit,
) {
    val locationPermission = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

    LaunchedEffect(state.onboardingStep) {
        if (state.onboardingStep == 2 && !locationPermission.status.isGranted) {
            locationPermission.launchPermissionRequest()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TankColors.White)
            .padding(start = 24.dp, top = 28.dp, end = 24.dp, bottom = 24.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onSkip) {
                Text(t.skip, color = TankColors.TextSecondary, fontFamily = ManropeFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            when (state.onboardingStep) {
                0 -> StepWelcome(t)
                1 -> StepVehicle(state, t, onPickFuel, onNameChange)
                else -> StepLocation(t, locationPermission.status.shouldShowRationale)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) { i -> Dot(active = state.onboardingStep == i) }
                }
            }
            PrimaryButton(
                label = if (state.onboardingStep == 2) t.start else t.next,
                onClick = onNext,
            )
        }
    }
}

@Composable
private fun Dot(active: Boolean) {
    Box(
        modifier = Modifier
            .height(7.dp)
            .width(if (active) 22.dp else 7.dp)
            .background(if (active) TankColors.Accent else TankColors.BorderOff, RoundedCornerShape(4.dp)),
    )
}

@Composable
private fun StepWelcome(t: Strings) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Box(
            modifier = Modifier.size(76.dp).background(TankColors.Accent, RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.LocalGasStation, contentDescription = null, tint = TankColors.White, modifier = Modifier.size(38.dp))
        }
        Text(t.ob1T, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, lineHeight = 34.sp)
        Text(t.ob1S, color = TankColors.TextSecondary, fontFamily = ManropeFamily, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 23.sp, modifier = Modifier.widthIn(max = 300.dp))
    }
}

@Composable
private fun StepVehicle(state: UiState, t: Strings, onPickFuel: (FuelType) -> Unit, onNameChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text(t.ob2T, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
        Text(t.ob2S, color = TankColors.TextSecondary, fontFamily = ManropeFamily, fontWeight = FontWeight.Medium, fontSize = 15.sp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, TankColors.Border, RoundedCornerShape(16.dp))
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(44.dp).background(TankColors.AccentSurface, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.DirectionsCar, contentDescription = null, tint = TankColors.Accent, modifier = Modifier.size(22.dp))
            }
            Column {
                Text(state.vehicleName, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("50 l · ${state.onboardingFuel.label}", color = TankColors.TextSecondary, fontFamily = ManropeFamily, fontWeight = FontWeight.Medium, fontSize = 12.5.sp)
            }
        }
        FuelChipRow(current = state.onboardingFuel, onPick = onPickFuel)
        Column {
            Text(t.yourName, color = TankColors.TextSecondary, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
            AppTextField(
                value = state.userName,
                onValueChange = onNameChange,
                placeholder = "Max",
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            )
        }
    }
}

@Composable
private fun StepLocation(t: Strings, showDeniedNotice: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Box(
            modifier = Modifier.size(76.dp).background(TankColors.AccentSurface, RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = TankColors.Accent, modifier = Modifier.size(36.dp))
        }
        Text(t.ob3T, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
        Text(t.ob3S, color = TankColors.TextSecondary, fontFamily = ManropeFamily, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 23.sp)
        if (showDeniedNotice) {
            Text(t.locationDenied, color = TankColors.WarnText, fontFamily = ManropeFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp)
        }
    }
}
