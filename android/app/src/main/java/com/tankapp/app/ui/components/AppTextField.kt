package com.tankapp.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tankapp.app.ui.theme.ManropeFamily
import com.tankapp.app.ui.theme.TankColors

/**
 * Text input matching the prototype's fields: 44-46dp tall, 1.5dp #ECEFEA
 * border (accent when focused), 12dp radius, 600-weight 13-14sp text.
 * Material3's OutlinedTextField enforces a 56dp minimum, hence this
 * BasicTextField-based variant.
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    height: Dp = 46.dp,
    fontSize: Int = 14,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused = interactionSource.collectIsFocusedAsState().value

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        interactionSource = interactionSource,
        keyboardOptions = keyboardOptions,
        textStyle = TextStyle(
            fontFamily = ManropeFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = fontSize.sp,
            color = TankColors.TextPrimary,
        ),
        cursorBrush = SolidColor(TankColors.Accent),
        decorationBox = { innerTextField ->
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .background(TankColors.White, RoundedCornerShape(12.dp))
                    .border(
                        1.5.dp,
                        if (focused) TankColors.Accent else TankColors.Border,
                        RoundedCornerShape(12.dp),
                    )
                    .padding(horizontal = 12.dp),
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = TankColors.TextWeak,
                        fontFamily = ManropeFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = fontSize.sp,
                    )
                }
                innerTextField()
            }
        },
        modifier = modifier.fillMaxWidth(),
    )
}
