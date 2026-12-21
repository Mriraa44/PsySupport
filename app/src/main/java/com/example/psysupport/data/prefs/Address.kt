package com.example.psysupport.data.prefs

/** Обращение по полу. Значение задаётся при запуске и при входе. */
object Address {
    var female = false

    fun pick(male: String, female: String): String = if (this.female) female else male
}
