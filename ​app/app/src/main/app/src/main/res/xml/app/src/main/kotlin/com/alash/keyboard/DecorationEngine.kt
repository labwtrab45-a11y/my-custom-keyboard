package com.alash.keyboard

object DecorationEngine {

    enum class Style(val label: String) {
        NORMAL("عادي"),
        FIRST_DECOR("زخرفه اولىَ")
    }

    val topBarSymbols = listOf(
        "﮼ٍِ?ެ",
        "﮼ٍِ?ެ؍؍",
        ".ِِ!ެ!",
        "ہَِ.ِ",
        "﮼?ެ﮼",
        "?ެ!.",
        "ــــــــﮧَِ",
        "ﮧَِ"
    )

    private val firstDecorMap = mapOf(
        'ا' to "ﺎﺎ",
        'أ' to "ﺎﺎ",
        'إ' to "ﺎﺎ",
        'آ' to "ﺎﺎ",
        'ب' to "ﺑ",
        'ت' to "ﺗ",
        'ث' to "ﺛ",
        'ج' to "ﺟ",
        'ح' to "ﺣ",
        'خ' to "ﺧ",
        'د' to "د",
        'ذ' to "ذ",
        'ر' to "ر",
        'ز' to "ز",
        'س' to "ﺳ",
        'ش' to "ﺷ",
        'ص' to "ﺻ",
        'ض' to "ﺿ",
        'ط' to "ﻃ",
        'ظ' to "ﻇ",
        'ع' to "ﻋ",
        'غ' to "ﻏ",
        'ف' to "ﻓ",
        'ق' to "ﻗ",
        'ك' to "ﻛ",
        'ل' to "ﻟ",
        'م' to "ﻣ",
        'ن' to "ﻧ",
        'ه' to "ﮪ",
        'ة' to "ﻬ",
        'و' to "و",
        'ي' to "ﻳ",
        'ى' to "ى"
    )

    fun decorateText(text: String, style: Style): String {
        if (style == Style.NORMAL) return text
        val out = StringBuilder()
        for (ch in text) {
            out.append(firstDecorMap[ch] ?: ch.toString())
        }
        return out.toString()
    }
}
