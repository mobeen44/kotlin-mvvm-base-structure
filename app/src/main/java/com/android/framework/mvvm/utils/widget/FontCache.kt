package com.android.framework.mvvm.utils.widget

import android.content.Context
import android.graphics.Typeface
import java.util.Hashtable

object FontCache {
    private val fontCache = Hashtable<Int, Typeface?>()
    @JvmStatic
    operator fun get(fontValue: Int, context: Context): Typeface? {
        var tf = fontCache[fontValue]
        if (tf == null) {
            tf = try {
                Typeface.createFromAsset(
                    context.assets,
                    FontUtility.getApplicationFont(fontValue)
                )
            } catch (e: Exception) {
                return null
            }
            fontCache[fontValue] = tf
        }
        return tf
    }
}