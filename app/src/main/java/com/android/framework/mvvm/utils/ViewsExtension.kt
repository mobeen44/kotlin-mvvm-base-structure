package com.android.framework.mvvm.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.inputmethod.InputMethodManager



fun View.showOrHideKeyboard(show :Boolean) {
    val inputMethodManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    if(show) {
        this.requestFocus()
        inputMethodManager.showSoftInput(this, 0)
    }else{
        inputMethodManager.hideSoftInputFromWindow(null, 0)
    }
}

/*

To use this, simply call:

editTextName.showKeyboard()
context.hideKeyboard()*/
/**
 * Show a snackbar with [message]
 */
/*
fun View.snack(message: String, length: Int = Snackbar.LENGTH_LONG) = snack(message, length){}
*/
/**
 * Show a snackbar with [messageRes]
 *//*

fun View.snack(@StringRes messageRes: Int, length: Int = Snackbar.LENGTH_LONG) = snack(messageRes, length) {}

*/

/*
To use the above 2 extensions, simply call:

buttonSubmit.snack(R.string.name_submitted, Snackbar.LENGTH_SHORT)
buttonSubmit.snack(R.string.name_submitted)*/
/**
 * Show the view  (visibility = View.VISIBLE)
 */
fun View.show(): View {
    if (visibility != View.VISIBLE) {
        visibility = View.VISIBLE
    }
    return this
}

/**
 * Show the view if [condition] returns true
 * (visibility = View.VISIBLE)
 */
inline fun View.showIf(): View {
    if (visibility != View.VISIBLE) {
        visibility = View.VISIBLE
    }
    return this
}

fun View.showOrHide(b: Boolean): View {
    visibility = if (b) View.VISIBLE else View.GONE
    return this
}


/**
 * Remove the view (visibility = View.GONE)
 */
fun View.hide(): View {
    if (visibility != View.GONE) {
        visibility = View.GONE
    }
    return this
}

/**
 * Remove the view if [predicate] returns true
 * (visibility = View.GONE)
 */
inline fun View.hideIf(): View {
    if (visibility != View.GONE) {
        visibility = View.GONE
    }
    return this
}

/**
 * Extension method to get a view as bitmap.
 */
fun View.getBitmap(): Bitmap {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    draw(canvas)
    canvas.save()
    return bmp
}

/*To use the above extension, simply call:

val profileImageBitmap = imageViewProfile.getBitmap()*/

/*
buttonSubmit.hide()
buttonSubmit.show()
buttonSubmit.showIf {
    editTextName.text != null
}
buttonSubmit.hideIf {
    editTextName.text == null
}*/
