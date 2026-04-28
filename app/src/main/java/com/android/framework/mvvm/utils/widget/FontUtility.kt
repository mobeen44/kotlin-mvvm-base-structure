package com.android.framework.mvvm.utils.widget

object FontUtility {
    fun getApplicationFont(value: Int): String {
        return when (value) {
            1 -> "fonts/Regular.ttf"
            2 -> "fonts/Bold.ttf"
            3 -> "fonts/Light.ttf"
            4 -> "fonts/Medium.ttf"
            5 -> "fonts/SemiBold.ttf"
            6 -> "fonts/BoldItalic.ttf"
            7 -> "fonts/Urdu.ttf"
            else -> "fonts/Regular.ttf"
        }
    }
}