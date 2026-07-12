package com.tankapp.app.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tankapp.app.ui.components.AppTextField
import com.tankapp.app.ui.components.FuelChipRow
import com.tankapp.app.ui.components.PrimaryButton
import com.tankapp.app.ui.theme.ManropeFamily
import com.tankapp.app.ui.theme.TankColors
import com.tankapp.app.util.Strings
import com.tankapp.app.util.fmt
import com.tankapp.app.util.fmtDate
import com.tankapp.app.util.parseNum
import com.tankapp.app.viewmodel.TankAppViewModel
import com.tankapp.app.viewmodel.UiState
import java.time.LocalDate

@Composable
fun AddFillupScreen(state: UiState, t: Strings, viewModel: TankAppViewModel) {
    val form = state.form
    val liters = parseNum(form.liters)
    val price = parseNum(form.price)
    val total = liters * price
    val canSave = liters > 0 && price > 0 && parseNum(form.odo) > 0

    Column(modifier = Modifier.fillMaxSize().background(TankColors.White)) {
        // header with close button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 14.dp, end = 12.dp, bottom = 6.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(42.dp).clickable { viewModel.goHome() },
            ) {
                Icon(Icons.Filled.Close, contentDescription = null, tint = TankColors.TextPrimary, modifier = Modifier.size(20.dp))
            }
            Text(t.addTitle, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 24.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    FieldLabel(t.date)
                    DateField(state, onPick = viewModel::setFormDate)
                }
                Column(modifier = Modifier.weight(1f)) {
                    FieldLabel(t.station)
                    StationDropdown(state, onPick = viewModel::setFormStation)
                }
            }

            Column {
                FieldLabel(t.fuel)
                FuelChipRow(current = form.fuel, onPick = viewModel::setFormFuel)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    FieldLabel(t.liters)
                    AppTextField(
                        value = form.liters,
                        onValueChange = viewModel::setFormLiters,
                        placeholder = "41,20",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    FieldLabel(t.ppl)
                    AppTextField(
                        value = form.price,
                        onValueChange = viewModel::setFormPrice,
                        placeholder = "1,719",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                }
            }

            Column {
                FieldLabel(t.odo)
                AppTextField(
                    value = form.odo,
                    onValueChange = viewModel::setFormOdo,
                    placeholder = "48830",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }

            // "Vollgetankt" checkbox row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, TankColors.Border, RoundedCornerShape(14.dp))
                    .clickable { viewModel.toggleFormFull() }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(24.dp)
                        .background(if (form.isFull) TankColors.Accent else TankColors.White, RoundedCornerShape(8.dp))
                        .then(
                            if (form.isFull) Modifier
                            else Modifier.border(2.dp, TankColors.BorderOff, RoundedCornerShape(8.dp))
                        ),
                ) {
                    if (form.isFull) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = TankColors.White, modifier = Modifier.size(13.dp))
                    }
                }
                Text(t.fulltank, color = TankColors.TextPrimary, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            }

            // live total
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TankColors.SoftGray, RoundedCornerShape(16.dp))
                    .padding(16.dp),
            ) {
                Text(t.total, color = TankColors.TextSecondary, fontFamily = ManropeFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Text(
                    if (total > 0) fmt(total, 2, state.lang) + " €" else "– €",
                    color = TankColors.TextPrimary,
                    fontFamily = ManropeFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                )
            }

            PrimaryButton(label = t.save, enabled = canSave, onClick = { viewModel.saveFillup() })
        }
    }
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
private fun DateField(state: UiState, onPick: (String) -> Unit) {
    val context = LocalContext.current
    val current = runCatching { LocalDate.parse(state.form.date) }.getOrDefault(LocalDate.now())
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .border(1.5.dp, TankColors.Border, RoundedCornerShape(12.dp))
            .clickable {
                DatePickerDialog(
                    context,
                    { _, y, m, d -> onPick(LocalDate.of(y, m + 1, d).toString()) },
                    current.year, current.monthValue - 1, current.dayOfMonth,
                ).show()
            }
            .padding(horizontal = 12.dp),
    ) {
        Text(
            fmtDate(state.form.date, state.lang),
            color = TankColors.TextPrimary,
            fontFamily = ManropeFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.5.sp,
        )
    }
}

@Composable
private fun StationDropdown(state: UiState, onPick: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val selected = state.stations.find { it.id == state.form.stationId }
    Box {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .border(1.5.dp, TankColors.Border, RoundedCornerShape(12.dp))
                .clickable { expanded = true }
                .padding(horizontal = 10.dp),
        ) {
            Text(
                selected?.brand ?: "—",
                color = TankColors.TextPrimary,
                fontFamily = ManropeFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.Outlined.ExpandMore, contentDescription = null, tint = TankColors.TextSecondary, modifier = Modifier.size(18.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            state.stations.forEach { s ->
                DropdownMenuItem(
                    text = {
                        Text("${s.brand} · ${s.street}", fontFamily = ManropeFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                    },
                    onClick = {
                        onPick(s.id)
                        expanded = false
                    },
                )
            }
        }
    }
}
