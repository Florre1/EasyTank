package com.tankapp.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.spacedBy
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tankapp.app.data.model.FuelType
import com.tankapp.app.ui.theme.ManropeFamily
import com.tankapp.app.ui.theme.TankColors

/** Pill chip used for the E5/E10/Diesel selector, ported from `chipStyle`/`fuelChipsFor`. */
@Composable
fun Chip(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(34.dp)
            .background(if (active) TankColors.Accent else TankColors.White, RoundedCornerShape(17.dp))
            .border(1.5.dp, if (active) TankColors.Accent else TankColors.Border, RoundedCornerShape(17.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
    ) {
        Text(
            text = label,
            color = if (active) TankColors.White else TankColors.TextPrimary,
            fontFamily = ManropeFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
        )
    }
}

@Composable
fun FuelChipRow(current: FuelType, onPick: (FuelType) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = spacedBy(8.dp)) {
        FuelType.entries.forEach { fuel ->
            Chip(label = fuel.label, active = fuel == current, onClick = { onPick(fuel) })
        }
    }
}
