package com.example.psysupport.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psysupport.data.mood.MoodLabels
import com.example.psysupport.ui.theme.MoodColors
import com.example.psysupport.ui.theme.PrimaryDark
import com.example.psysupport.ui.theme.TextSecondary

private val FaceDark = Color(0xFF3B4A4D)

/** Смайлик настроения [level] от 0 («Тяжело») до 4 («Отлично»), нарисованный как в макете. */
@Composable
fun MoodFace(
    level: Int,
    size: Dp,
    modifier: Modifier = Modifier,
    selected: Boolean = false
) {
    Canvas(modifier.size(size)) {
        val s = this.size.width
        drawCircle(MoodColors[level])
        if (selected) {
            val w = 3.dp.toPx()
            drawCircle(PrimaryDark, radius = s / 2 - w / 2, style = Stroke(w))
        }
        // глаза
        drawOval(FaceDark, Offset(s * 0.28f, s * 0.34f), Size(s * 0.10f, s * 0.13f))
        drawOval(FaceDark, Offset(s * 0.62f, s * 0.34f), Size(s * 0.10f, s * 0.13f))
        // рот
        when (level) {
            0 -> mouthArc(s, w = 0.40f, h = 0.34f, top = 0.58f, start = 194.4f, sweep = 151.2f) // грустный
            1 -> mouthArc(s, w = 0.38f, h = 0.24f, top = 0.63f, start = 201.6f, sweep = 136.8f) // чуть грустный
            2 -> drawRoundRect( // ровный
                color = FaceDark,
                topLeft = Offset(s / 2 - s * 0.14f, s * 0.67f),
                size = Size(s * 0.28f, maxOf(2.5.dp.toPx(), s * 0.05f)),
                cornerRadius = CornerRadius(2.dp.toPx())
            )
            3 -> mouthArc(s, w = 0.40f, h = 0.28f, top = 0.38f, start = 21.6f, sweep = 136.8f) // улыбка
            else -> drawArc( // широкая улыбка: закрашенный полукруг
                color = FaceDark,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(s / 2 - s * 0.22f, s * 0.36f),
                size = Size(s * 0.44f, s * 0.44f)
            )
        }
    }
}

/** Дуга-рот: размеры и положение заданы долями от размера смайлика. */
private fun DrawScope.mouthArc(s: Float, w: Float, h: Float, top: Float, start: Float, sweep: Float) {
    val ww = s * w
    val hh = s * h
    val stroke = ww * 0.14f
    drawArc(
        color = FaceDark,
        startAngle = start,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = Offset((s - ww) / 2 + stroke / 2, s * top + stroke / 2),
        size = Size(ww - stroke, hh - stroke),
        style = Stroke(width = stroke, cap = StrokeCap.Round)
    )
}

/**
 * Ряд из пяти смайликов. [selected] — индекс 0..4 или null.
 * Если [onSelect] задан, смайлики нажимаются (область нажатия не меньше 48dp).
 */
@Composable
fun MoodRow(
    selected: Int?,
    faceSize: Dp,
    modifier: Modifier = Modifier,
    showLabels: Boolean = false,
    onSelect: ((Int) -> Unit)? = null
) {
    val box = maxOf(faceSize, 48.dp)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        repeat(5) { i ->
            val isSelected = selected == i
            Column(
                modifier = Modifier.width(box),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                var item = Modifier
                    .size(box)
                    .clip(CircleShape)
                if (onSelect != null) {
                    item = item.clickable(role = Role.RadioButton) { onSelect(i) }
                }
                Box(
                    modifier = item.semantics {
                        contentDescription = MoodLabels[i]
                        this.selected = isSelected
                    },
                    contentAlignment = Alignment.Center
                ) {
                    MoodFace(level = i, size = faceSize, selected = isSelected)
                }
                if (showLabels) {
                    Text(
                        text = MoodLabels[i],
                        modifier = Modifier.requiredWidth(box + 16.dp),
                        color = if (isSelected) PrimaryDark else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
