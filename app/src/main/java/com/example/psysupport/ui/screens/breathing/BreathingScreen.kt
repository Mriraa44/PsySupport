package com.example.psysupport.ui.screens.breathing

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.psysupport.ui.components.AppButton
import com.example.psysupport.ui.components.AppButtonStyle
import com.example.psysupport.ui.theme.BreathingBg
import com.example.psysupport.ui.theme.LavDark
import com.example.psysupport.ui.theme.TextMain
import com.example.psysupport.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val SMALL = 0.5f
private const val BIG = 1f

/** Фаза дыхания: подпись, длительность и размер круга в конце фазы. */
private data class Phase(val label: String, val seconds: Int, val scale: Float = BIG)

private enum class Visual { Square, Triangle, Circle }

private data class Technique(
    val name: String,
    val subtitle: String,
    val description: String,
    val tip: String,
    val visual: Visual,
    val cycles: Int,
    val phases: List<Phase>
) {
    /** Схема ритма для экрана перед стартом, например «Вдох 4 · Задержка 4 · Выдох 4». */
    val pattern: String get() = phases.joinToString(" · ") { "${it.label} ${it.seconds}" }

    /** Примерная длительность в минутах. */
    val minutes: Int get() = ((cycles * phases.sumOf { it.seconds } + 30) / 60).coerceAtLeast(1)
}

private val Techniques = listOf(
    Technique(
        name = "Дыхание по квадрату",
        subtitle = "Если тебе тревожно",
        description = "Четыре равные части: вдох, задержка, выдох, задержка. Ровный ритм помогает собраться и успокоить мысли.",
        tip = "Дыши спокойно, без усилий. Если задержки даются тяжело, сделай их короче.",
        visual = Visual.Square, cycles = 11,
        phases = listOf(Phase("Вдох", 4), Phase("Задержка", 4), Phase("Выдох", 4), Phase("Задержка", 4))
    ),
    Technique(
        name = "Дыхание по треугольнику",
        subtitle = "Если чувствуешь напряжение",
        description = "Три равные части: вдох, задержка, выдох. Помогает замедлиться и отпустить напряжение.",
        tip = "Дыши спокойно, без усилий. Если задержка неприятна, сделай её короче.",
        visual = Visual.Triangle, cycles = 15,
        phases = listOf(Phase("Вдох", 4), Phase("Задержка", 4), Phase("Выдох", 4))
    ),
    Technique(
        name = "Длинный выдох",
        subtitle = "Чтобы успокоиться и расслабиться",
        description = "Выдох длиннее вдоха: так тело быстрее переключается в спокойный режим. Подходит и перед сном.",
        tip = "Вдыхай носом, выдыхай медленно и мягко, как будто через трубочку.",
        visual = Visual.Circle, cycles = 18,
        phases = listOf(Phase("Вдох", 4, BIG), Phase("Выдох", 6, SMALL))
    ),
    Technique(
        name = "Двойной вдох",
        subtitle = "Чтобы быстро снять напряжение",
        description = "Вдох, затем ещё один короткий вдох сверху и долгий выдох. Помогает быстро успокоиться, когда накрыло.",
        tip = "Оба вдоха делай носом, выдыхай медленно. Выдох должен быть длиннее обоих вдохов.",
        visual = Visual.Circle, cycles = 18,
        phases = listOf(Phase("Вдох", 3, 0.82f), Phase("Ещё вдох", 1, BIG), Phase("Выдох", 6, SMALL))
    )
)

/** Дыхательные упражнения: сначала меню, затем анимация выбранного метода. */
@Composable
fun BreathingScreen(onClose: () -> Unit) {
    // -1 означает, что открыто меню
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    // Сначала экран с описанием, само упражнение идёт только после «Начать»
    var started by rememberSaveable { mutableStateOf(false) }

    if (selected < 0) {
        BreathingMenu(onSelect = { selected = it; started = false }, onClose = onClose)
    } else {
        // Системная кнопка «назад» возвращает в меню, а не закрывает раздел
        BackHandler { selected = -1; started = false }
        val back = { selected = -1; started = false }
        if (started) {
            Exercise(technique = Techniques[selected], onBack = back)
        } else {
            ExerciseIntro(technique = Techniques[selected], onStart = { started = true }, onBack = back)
        }
    }
}

@Composable
private fun BreathingMenu(onSelect: (Int) -> Unit, onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BreathingBg)
    ) {
        Header("Дыхательные упражнения", onClose)
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Techniques.forEachIndexed { index, item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .clickable { onSelect(index) }
                        .padding(16.dp)
                ) {
                    Text(item.name, color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(4.dp))
                    Text(item.subtitle, color = TextSecondary, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun Header(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = TextMain)
        }
        Spacer(Modifier.width(4.dp))
        Text(title, color = TextMain, fontSize = 20.sp, fontWeight = FontWeight.Medium)
    }
}

/** Экран перед стартом: что это за дыхание, какой ритм и сколько займёт. */
@Composable
private fun ExerciseIntro(technique: Technique, onStart: () -> Unit, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BreathingBg)
    ) {
        Header(technique.name, onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(technique.subtitle, color = TextSecondary, fontSize = 14.sp)
            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(16.dp)
            ) {
                Text(
                    technique.description,
                    color = TextMain,
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )
                Spacer(Modifier.height(16.dp))
                Text("Ритм", color = TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(2.dp))
                Text(
                    "${technique.pattern} (сек)",
                    color = LavDark,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(12.dp))
                Text("Длительность", color = TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(2.dp))
                Text(
                    "около ${technique.minutes} мин",
                    color = LavDark,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Сядь поудобнее и расслабь плечи. ${technique.tip}",
                color = TextMain,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Если закружится голова, остановись и дыши как обычно.",
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
        AppButton(
            text = "Начать",
            onClick = onStart,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
        )
    }
}

@Composable
private fun Exercise(technique: Technique, onBack: () -> Unit) {
    var running by rememberSaveable { mutableStateOf(true) }
    var finished by rememberSaveable { mutableStateOf(false) }

    var phaseIndex by remember { mutableIntStateOf(-1) }
    var secondsLeft by remember { mutableIntStateOf(0) }
    var cycle by remember { mutableIntStateOf(1) }
    val scale = remember { Animatable(SMALL) }
    // Доля пройденной фазы (0..1) для точки на квадрате и треугольнике
    val progress = remember { Animatable(0f) }
    val phase = technique.phases.getOrNull(phaseIndex)

    // Эффект перезапускается при смене техники и отменяется при остановке
    LaunchedEffect(running) {
        if (!running) {
            phaseIndex = -1
            progress.snapTo(0f)
            scale.animateTo(SMALL, tween(600))
            return@LaunchedEffect
        }
        scale.snapTo(SMALL)
        for (c in 1..technique.cycles) {
            cycle = c
            for ((i, p) in technique.phases.withIndex()) {
                progress.snapTo(0f)
                phaseIndex = i
                launch {
                    progress.animateTo(1f, tween(p.seconds * 1000, easing = LinearEasing))
                }
                launch {
                    scale.animateTo(p.scale, tween(p.seconds * 1000, easing = EaseInOutSine))
                }
                // Время считаем отдельно от анимации: даже если анимации
                // в системе отключены, ритм упражнения сохранится
                for (s in p.seconds downTo 1) {
                    secondsLeft = s
                    delay(1000)
                }
            }
        }
        finished = true
        running = false
    }

    // Не даём экрану погаснуть во время упражнения
    val view = LocalView.current
    DisposableEffect(running) {
        view.keepScreenOn = running
        onDispose { view.keepScreenOn = false }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BreathingBg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Header(technique.name, onBack)
        Text(technique.subtitle, color = TextSecondary, fontSize = 14.sp)

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            val size = min(280.dp, min(maxWidth, maxHeight))

            if (technique.visual == Visual.Circle) {
                BreathCircle(size, Color(0x99D9D4EE)) { scale.value }
                BreathCircle(size * 0.75f, Color(0xCCC6C0E6)) { scale.value }
                BreathCircle(size * 0.5f, LavDark) { 0.8f + 0.2f * scale.value }
            } else {
                BreathPath(technique.visual, size, phaseIndex) { progress.value }
            }

            val textColor = if (technique.visual == Visual.Circle) Color.White else LavDark
            Column(
                // у треугольника центр тяжести ниже середины
                modifier = Modifier.offset(
                    y = if (technique.visual == Visual.Triangle) size * 0.12f else 0.dp
                ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = phase?.label ?: if (finished) "Готово" else "Пауза",
                    color = textColor,
                    fontSize = if (phase?.label == "Задержка") 20.sp else 26.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (phase != null) {
                    Text(text = "$secondsLeft", color = textColor, fontSize = 16.sp)
                }
            }
        }

        Text(
            text = if (finished) "Ты молодец. Заметь, как ты себя чувствуешь." else "Следи за анимацией и дыши в её ритме.",
            color = TextMain,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 40.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = if (running) "Цикл $cycle из ${technique.cycles}" else " ",
            color = TextSecondary,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Если закружится голова, остановись и дыши как обычно.",
            color = TextSecondary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )

        AppButton(
            text = when {
                running -> "Остановить"
                finished -> "Повторить"
                else -> "Начать заново"
            },
            onClick = {
                finished = false
                running = !running
            },
            style = AppButtonStyle.Tonal,
            modifier = Modifier.padding(16.dp)
        )
    }
}

/** Квадрат или треугольник: точка проходит одну сторону за одну фазу. */
@Composable
private fun BreathPath(
    visual: Visual,
    size: androidx.compose.ui.unit.Dp,
    phaseIndex: Int,
    progress: () -> Float
) {
    Canvas(Modifier.size(size)) {
        val pad = 14.dp.toPx()
        val left = pad
        val right = this.size.width - pad
        val bottom: Float
        val points: List<Offset>
        if (visual == Visual.Square) {
            bottom = this.size.height - pad
            // снизу слева по часовой стрелке
            points = listOf(Offset(left, bottom), Offset(left, pad), Offset(right, pad), Offset(right, bottom))
        } else {
            val height = (right - left) * 0.866f
            val top = (this.size.height - height) / 2
            bottom = top + height
            points = listOf(Offset(left, bottom), Offset(this.size.width / 2, top), Offset(right, bottom))
        }

        val outline = Path().apply {
            moveTo(points[0].x, points[0].y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
            close()
        }
        drawPath(outline, Color(0xFFC6C0E6), style = Stroke(width = 8.dp.toPx(), join = StrokeJoin.Round))

        val from = points[phaseIndex.coerceAtLeast(0) % points.size]
        val to = points[(phaseIndex.coerceAtLeast(0) + 1) % points.size]
        val dot = if (phaseIndex < 0) points[0] else lerp(from, to, progress())
        drawCircle(LavDark, radius = 12.dp.toPx(), center = dot)
    }
}

/** Круг, который растёт и сжимается. Масштаб читается на этапе отрисовки, без лишних рекомпозиций. */
@Composable
private fun BreathCircle(size: androidx.compose.ui.unit.Dp, color: Color, scale: () -> Float) {
    Box(
        Modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale()
                scaleY = scale()
            }
            .background(color, CircleShape)
    )
}
