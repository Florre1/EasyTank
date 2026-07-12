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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tankapp.app.ui.components.AppTextField
import com.tankapp.app.ui.components.FuelChipRow
import com.tankapp.app.ui.theme.ManropeFamily
import com.tankapp.app.ui.theme.TankColors
import com.tankapp.app.util.Lang
import com.tankapp.app.util.Strings
import com.tankapp.app.viewmodel.TankAppViewModel
import com.tankapp.app.viewmodel.UiState

@Composable
fun SettingsScreen(state: UiState, t: Strings, viewModel: TankAppViewModel) {
    Column(modifier = Modifier.fillMaxSize().background(TankColors.White)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 14.dp, end = 12.dp, bottom = 6.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(42.dp).clickable { viewModel.goHome() },
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = TankColors.TextPrimary, modifier = Modifier.size(20.dp))
            }
            Text(t.setTitle, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 40.dp),
        ) {
            // Profile
            SettingsCard {
                Text(t.profile, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    FieldLabel(t.yourName)
                    AppTextField(
                        value = state.userName,
                        onValueChange = viewModel::setUserName,
                        placeholder = "Max",
                        height = 44.dp,
                        fontSize = 13,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    )
                }
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    FieldLabel(t.vehName)
                    AppTextField(
                        value = state.vehicleName,
                        onValueChange = viewModel::setVehicleName,
                        placeholder = "VW Golf 1.5 TSI",
                        height = 44.dp,
                        fontSize = 13,
                    )
                }
            }

            // Language
            SettingsCard {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(t.setLang, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Row(modifier = Modifier.background(TankColors.SoftGray, RoundedCornerShape(18.dp)).padding(3.dp)) {
                        SegmentButton("DE", active = state.lang == Lang.DE) { viewModel.setLanguage(Lang.DE) }
                        SegmentButton("EN", active = state.lang == Lang.EN) { viewModel.setLanguage(Lang.EN) }
                    }
                }
            }

            // Default fuel
            SettingsCard {
                Text(t.setFuel, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(bottom = 10.dp))
                FuelChipRow(current = state.fuel, onPick = viewModel::setFuel)
            }

            // Search radius
            SettingsCard {
                Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.fillMaxWidth()) {
                    Text(t.setRadius, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text("${state.searchRadiusKm} km", color = TankColors.Accent, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Slider(
                    value = state.searchRadiusKm.toFloat(),
                    onValueChange = { viewModel.setRadius(it.toInt().coerceIn(1, 25)) },
                    valueRange = 1f..25f,
                    steps = 23,
                    colors = SliderDefaults.colors(
                        thumbColor = TankColors.Accent,
                        activeTrackColor = TankColors.Accent,
                        inactiveTrackColor = TankColors.BorderOff,
                        activeTickColor = TankColors.Accent,
                        inactiveTickColor = TankColors.BorderOff,
                    ),
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            // Price alert
            SettingsCard {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(t.setAlarm, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(t.setAlarmSub, color = TankColors.TextSecondary, fontFamily = ManropeFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                    ToggleSwitch(on = state.priceAlertEnabled) { viewModel.toggleAlarm() }
                }
            }

            // API key
            SettingsCard {
                Text(t.setApi, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(t.setApiSub, color = TankColors.TextSecondary, fontFamily = ManropeFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                Box(modifier = Modifier.padding(top = 10.dp)) {
                    AppTextField(
                        value = state.apiKey,
                        onValueChange = viewModel::setApiKey,
                        placeholder = "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx",
                        height = 44.dp,
                        fontSize = 13,
                    )
                }
                Text(
                    "creativecommons.tankerkoenig.de",
                    color = TankColors.TextWeak,
                    fontFamily = ManropeFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            Text(
                "TankApp Prototyp · v0.1 · ${state.vehicleName}",
                color = TankColors.TextWeak,
                fontFamily = ManropeFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SettingsCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, TankColors.Border, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        content = content,
    )
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text,
        color = TankColors.TextSecondary,
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        modifier = Modifier.padding(bottom = 6.dp),
    )
}

@Composable
private fun SegmentButton(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .background(if (active) TankColors.Accent else androidx.compose.ui.graphics.Color.Transparent, RoundedCornerShape(15.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Text(
            label,
            color = if (active) TankColors.White else TankColors.TextSecondary,
            fontFamily = ManropeFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
        )
    }
}

/** 48x28 pill switch with 22dp knob, per the design tokens. */
@Composable
private fun ToggleSwitch(on: Boolean, onToggle: () -> Unit) {
    Row(
        horizontalArrangement = if (on) Arrangement.End else Arrangement.Start,
        modifier = Modifier
            .size(width = 48.dp, height = 28.dp)
            .background(if (on) TankColors.Accent else TankColors.BorderOff, RoundedCornerShape(14.dp))
            .clickable(onClick = onToggle)
            .padding(3.dp),
    ) {
        Box(modifier = Modifier.size(22.dp).background(TankColors.White, CircleShape))
    }
}
