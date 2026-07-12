package com.tankapp.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tankapp.app.ui.theme.ManropeFamily
import com.tankapp.app.ui.theme.TankColors

/**
 * "ANZEIGE / Werbeplatz - Banner 320x50" placeholder from Home, Stations and
 * Stats. Per design_handoff_tankapp/README.md ("Werbung"): a real AdMob
 * BannerAd composable slots in here later, once you have an AdMob app id -
 * this stays a static placeholder for now.
 */
@Composable
fun AdPlaceholder(adLabel: String, adSubLabel: String, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(TankColors.CardHover, RoundedCornerShape(12.dp))
            .drawBehind {
                drawRoundRect(
                    color = TankColors.BorderOff,
                    cornerRadius = CornerRadius(12.dp.toPx()),
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f)),
                    ),
                )
            },
    ) {
        Text(
            text = adLabel,
            color = TankColors.TextWeak,
            fontFamily = ManropeFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 9.sp,
            modifier = Modifier
                .border(1.dp, TankColors.BorderOff, RoundedCornerShape(4.dp))
                .padding(horizontal = 5.dp, vertical = 2.dp),
        )
        Text(
            text = adSubLabel,
            color = TankColors.TextWeak,
            fontFamily = ManropeFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}
