package com.example.psysupport.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psysupport.ui.theme.Line
import com.example.psysupport.ui.theme.Primary
import com.example.psysupport.ui.theme.PrimaryDark
import com.example.psysupport.ui.theme.PrimarySoft
import com.example.psysupport.ui.theme.TextSecondary

/**
 * Чип (скруглённая «таблетка»). Если onClick не задан, чип просто метка.
 * Если задан containerColor, рамки нет; иначе рамка зависит от selected.
 */
@Composable
fun AppChip(
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    containerColor: Color? = null,
    contentColor: Color? = null,
    height: Dp = 32.dp,
    fontSize: TextUnit = 13.sp,
    horizontalPadding: Dp = 14.dp,
    onClick: (() -> Unit)? = null
) {
    val bg = containerColor ?: if (selected) PrimarySoft else Color.White
    val fg = contentColor ?: if (selected) PrimaryDark else TextSecondary
    val borderColor = when {
        containerColor != null -> null
        selected -> Primary
        else -> Line
    }
    val shape = RoundedCornerShape(percent = 50)

    var m = modifier
        .height(height)
        .clip(shape)
        .background(bg, shape)
    if (borderColor != null) m = m.border(1.dp, borderColor, shape)
    if (onClick != null) m = m.clickable(onClick = onClick)

    Box(
        modifier = m.padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, color = fg, fontSize = fontSize, fontWeight = FontWeight.Medium)
    }
}
