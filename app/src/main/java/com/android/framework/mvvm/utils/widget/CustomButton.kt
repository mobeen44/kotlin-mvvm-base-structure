package com.android.framework.mvvm.utils.widget

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatButton
import com.android.framework.mvvm.R

class CustomButton : AppCompatButton {
    private val mDefaultFontValue = 1

    constructor(context: Context?) : super(context!!) {
        setTypeFace(mDefaultFontValue, context)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        val attriutes = context.obtainStyledAttributes(
            attrs,
            R.styleable.CustomTextView
        )
        val fontValue = attriutes.getInt(
            R.styleable.CustomTextView_CustomFontFamily, mDefaultFontValue
        )
        setTypeFace(fontValue, context)
        attriutes.recycle()
    }

    constructor(context: Context, attrs: AttributeSet?, defStyle: Int) : super(
        context,
        attrs,
        defStyle
    ) {
        val a = context.obtainStyledAttributes(
            attrs,
            R.styleable.CustomTextView
        )
        val fontValue = a.getInt(
            R.styleable.CustomTextView_CustomFontFamily, mDefaultFontValue
        )
        setTypeFace(fontValue, context)
        a.recycle()
    }

    fun setTypeFace(fontValue: Int, context: Context?) {
        if (!isInEditMode) {
            val myTypeFace = FontCache[fontValue, context!!]
            if (myTypeFace != null) {
                this.typeface = myTypeFace
            }
        }
    }
}