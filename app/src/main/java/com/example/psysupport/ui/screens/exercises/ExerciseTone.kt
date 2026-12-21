package com.example.psysupport.ui.screens.exercises

import androidx.compose.ui.graphics.Color
import com.example.psysupport.data.exercises.Tone
import com.example.psysupport.ui.theme.Lav
import com.example.psysupport.ui.theme.LavDark
import com.example.psysupport.ui.theme.Ok
import com.example.psysupport.ui.theme.OkDark
import com.example.psysupport.ui.theme.PrimaryDark
import com.example.psysupport.ui.theme.PrimarySoft
import com.example.psysupport.ui.theme.Sand
import com.example.psysupport.ui.theme.SandDark

/** Цвет кружка упражнения: (фон, цвет символа). */
fun toneColors(tone: Tone): Pair<Color, Color> = when (tone) {
    Tone.LAV -> Lav to LavDark
    Tone.MINT -> PrimarySoft to PrimaryDark
    Tone.SAND -> Sand to SandDark
    Tone.GREEN -> Ok to OkDark
}
