package com.tankapp.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tankapp.app.ui.theme.ManropeFamily
import com.tankapp.app.ui.theme.TankColors

/**
 * 52dp pill primary button from the design tokens ("Buttons: Primär 52px
 * hoch, #0E5F4F, weißer Text 15px/700; Disabled: #E4E9E4 / Text #9AA49E").
 */
@Composable
fun PrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(
                if (enabled) TankColors.Accent else TankColors.DisabledBg,
                RoundedCornerShape(26.dp),
            )
            .clickable(enabled = enabled, onClick = onClick),
    ) {
        Text(
            text = label,
            color = if (enabled) TankColors.White else TankColors.DisabledText,
            fontFamily = ManropeFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
        )
    }
}
