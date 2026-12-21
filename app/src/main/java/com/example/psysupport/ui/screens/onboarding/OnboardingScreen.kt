package com.example.psysupport.ui.screens.onboarding

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.psysupport.ui.components.AppButton
import com.example.psysupport.ui.theme.Lav
import com.example.psysupport.ui.theme.MoodColors
import com.example.psysupport.ui.theme.Primary
import com.example.psysupport.ui.theme.PrimaryDark
import com.example.psysupport.ui.theme.PrimarySoft
import com.example.psysupport.ui.theme.Line
import com.example.psysupport.ui.theme.Sand
import com.example.psysupport.ui.theme.TextSecondary
import kotlinx.coroutines.launch

private data class OnboardingPage(val title: String, val text: String, val glyph: String)

private val pages = listOf(
    OnboardingPage(
        "Это твоё спокойное место",
        "Приложение помогает между встречами со специалистами колледжа: отмечать настроение, выполнять упражнения и быть на связи.",
        "☺"
    ),
    OnboardingPage(
        "Отмечай, как ты себя чувствуешь",
        "Две отметки в день — днём и вечером — и специалисты лучше понимают, как тебе помочь. Пропуски — это нормально, ничего не «сгорает».",
        "☼"
    ),
    OnboardingPage(
        "Помощь рядом в любой момент",
        "Кнопка «Помощь» есть на каждом экране. Приложение не заменяет консультацию специалиста и экстренные службы.",
        "♡"
    )
)

/** Онбоардинг: 3 вводных экрана со свайпом. «Пропустить» и «Начать» ведут ко входу. */
@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == pages.lastIndex

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onFinish) {
                Text(
                    "Пропустить",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { index ->
            OnboardingPageContent(page = pages[index], index = index)
        }

        // индикатор страниц
        Row(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(pages.size) { i ->
                val selected = i == pagerState.currentPage
                val dotWidth = animateDpAsState(if (selected) 28.dp else 8.dp, label = "dot").value
                Box(
                    Modifier
                        .width(dotWidth)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(if (selected) Primary else Line)
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        AppButton(
            text = if (isLast) "Начать" else "Далее",
            onClick = {
                if (isLast) {
                    onFinish()
                } else {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }
            },
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage, index: Int) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Illustration(
            index = index,
            glyph = page.glyph,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(24.dp))
        Text(
            text = page.title,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 26.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = page.text,
            color = TextSecondary,
            fontSize = 15.sp,
            lineHeight = 22.sp
        )
    }
}

/** Иллюстрация из мягких кругов. На каждой странице круги чуть смещаются. */
@Composable
private fun Illustration(index: Int, glyph: String, modifier: Modifier = Modifier) {
    Box(modifier.size(width = 280.dp, height = 260.dp)) {
        // большой круг
        Box(
            Modifier
                .offset(30.dp, 30.dp)
                .size(220.dp)
                .clip(CircleShape)
                .background(PrimarySoft)
        )
        // сиреневый
        Box(
            Modifier
                .offset((30 * index).dp, (10 + 10 * index).dp)
                .size(110.dp)
                .clip(CircleShape)
                .background(Lav.copy(alpha = 0.9f))
        )
        // песочный
        Box(
            Modifier
                .offset((160 - 20 * index).dp, 150.dp)
                .size(100.dp)
                .clip(CircleShape)
                .background(Sand.copy(alpha = 0.9f))
        )
        // центральный круг с символом
        Box(
            modifier = Modifier
                .offset(85.dp, 85.dp)
                .size(110.dp)
                .clip(CircleShape)
                .background(MoodColors[1 + index].copy(alpha = 0.95f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = glyph, color = PrimaryDark, fontSize = 52.sp)
        }
    }
}
