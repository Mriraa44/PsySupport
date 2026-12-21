package com.example.psysupport.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psysupport.ui.theme.Crisis
import com.example.psysupport.ui.theme.Primary
import com.example.psysupport.ui.theme.PrimaryDark
import com.example.psysupport.ui.theme.PrimarySoft

enum class AppButtonStyle { Primary, Tonal, Outline, Text, Crisis }

/** Кнопка в стиле макета: скруглённая, на всю ширину. */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: AppButtonStyle = AppButtonStyle.Primary,
    height: Dp = 52.dp,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(percent = 50)
    val m = modifier
        .fillMaxWidth()
        .height(height)
    val label: @Composable () -> Unit = {
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }

    when (style) {
        AppButtonStyle.Primary -> Button(
            onClick = onClick, modifier = m, shape = shape, enabled = enabled,
            colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = Color.White)
        ) { label() }

        AppButtonStyle.Tonal -> Button(
            onClick = onClick, modifier = m, shape = shape, enabled = enabled,
            colors = ButtonDefaults.buttonColors(containerColor = PrimarySoft, contentColor = PrimaryDark)
        ) { label() }

        AppButtonStyle.Crisis -> Button(
            onClick = onClick, modifier = m, shape = shape, enabled = enabled,
            colors = ButtonDefaults.buttonColors(containerColor = Crisis, contentColor = Color.White)
        ) { label() }

        AppButtonStyle.Outline -> OutlinedButton(
            onClick = onClick, modifier = m, shape = shape, enabled = enabled,
            border = BorderStroke(1.5.dp, Primary),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryDark)
        ) { label() }

        AppButtonStyle.Text -> TextButton(
            onClick = onClick, modifier = m, shape = shape, enabled = enabled,
            colors = ButtonDefaults.textButtonColors(contentColor = PrimaryDark)
        ) { label() }
    }
}
