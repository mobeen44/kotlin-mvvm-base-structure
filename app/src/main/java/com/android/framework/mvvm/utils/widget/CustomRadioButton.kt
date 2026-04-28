package com.android.framework.mvvm.utils.widget

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatRadioButton
import com.android.framework.mvvm.R

class CustomRadioButton : AppCompatRadioButton {
    private val mDefaultFontValue = 7

    constructor(context: Context?) : super(context) {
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
        val tempFont = fontValue
        if (!isInEditMode) {
        }
        val myTypeFace = FontCache[fontValue, context!!]
        if (myTypeFace != null) {
            this.typeface = myTypeFace
        }
        /*  switch (tempFont) {
            case 7:
                this.setLineSpacing(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, (float) (this.getTextSize() * 0.75), getResources().getDisplayMetrics()), 1.0f);
                this.setIncludeFontPadding(true);
                break;

        }*/
    }
}