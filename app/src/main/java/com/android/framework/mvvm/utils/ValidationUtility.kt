package com.android.framework.mvvm.utils

import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.android.framework.mvvm.R

import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout



class ValidationUtility {
    var TYPE_TEXT_GENERAL = "0"
    var TYPE_TEXT_EMAIL_ADDRESS = "1"
    var TYPE_TEXT_CNIC = "2"
    var TYPE_TEXT_PHONE = "3"
    var TYPE_TEXT_CONFIRM_PASSWORD = "4"
    var DEPENDENCY_OPTIONAL = "0"
    var DEPENDENCY_REQUIRED = "1"
    private var previousParent: ViewGroup? = null

    //Tag Pattern
    // - splits the metadata from the error
    //MetaData Pattern
    //Contains 3 integer
    // 1. (0 or 1) for optional or mandatory
    // 2. Type of edittext
    // 3. (0 or 1) Dependency for previous
    // 4. How much index we have to go back
    fun validateUI(
        parentLayout: ViewGroup?,
        params: MutableMap<String, Any>,
        isMultipart: Boolean,
        addInvisibleKeys: Boolean
    ): String? {
        if (parentLayout != null) {
            for (i in 0 until parentLayout.childCount) {
                val v = parentLayout.getChildAt(i)
                //also add this && parentLayout.getVisibility() ==View.VISIBLE in if to check  parent visibility q ky function ma child ki visibility check ho rahi ha or hum to bus parent hi hide karty ha ....
                if (v.visibility == View.VISIBLE) {
                    if (v is EditText) {
                        val error = validEditText(v, params)
                        if (error != null && error.isNotEmpty()) {
                            return error
                        }
                        previousParent = parentLayout
                    } /*else if (v is CustomPhoneNumber) {
                        val error = v.isValidNumber
                        if (error != null && error.isNotEmpty()) {
                            return error
                        }
                        params[v.getTag().toString()] = (v as CustomPhoneNumber).phoneNumber()
                    }*/ else if (v is MaterialButtonToggleGroup) {
                        val tag = v.getTag().toString().split("-".toRegex())
                            .dropLastWhile { it.isEmpty() }
                            .toTypedArray()
                        if (tag != null && tag.size == 2) {
                            if (v.checkedButtonId == -1) {
                                return tag[1]
                            }
                        }
                        params[tag!![0]] = v.getTag(R.string.tag_value)
                    } else if (v is Spinner) {
                        val tag = v.getTag().toString().split("-".toRegex())
                            .dropLastWhile { it.isEmpty() }
                            .toTypedArray()
                        val metaData = tag!![0].split(",".toRegex()).dropLastWhile { it.isEmpty() }
                            .toTypedArray()
                        if (metaData[0].equals("1", ignoreCase = true)) {
                            if (tag != null && tag.size == 2) {
                                if (v.selectedItemPosition == 0) {
                                    return tag[1]
                                }
                            }
                            params[metaData[4]] = (v as Spinner).selectedItem.toString()
                        }
                    } else if (v is RadioGroup) {
                        val canAdd = true
                        val tag = v.getTag().toString().split("-".toRegex())
                            .dropLastWhile { it.isEmpty() }
                            .toTypedArray()
                        val metaData = tag!![0].split(",".toRegex()).dropLastWhile { it.isEmpty() }
                            .toTypedArray()
                        if (metaData[0].equals("1", ignoreCase = true)) {
                            if (tag != null && tag.size == 2) {
                                if (v.checkedRadioButtonId == -1) {
                                    return tag[1]
                                }
                            }
                        }
                        if (v.checkedRadioButtonId != -1) {
                            val radioButton = v.findViewById<RadioButton>(v.checkedRadioButtonId)
                            if (radioButton.tag != null) {
                                params[metaData[4]] = radioButton.tag.toString()
                            } else {
                                params[metaData[4]] = radioButton.text.toString()
                            }
                        }
                    } else if (v is TextInputLayout) {
                        var error: String? = ""
                        if (v.childCount > 0) {
                            if (v.getChildAt(0) is FrameLayout) {
                                if ((v.getChildAt(0) as FrameLayout).childCount > 0) {
                                    if ((v.getChildAt(0) as FrameLayout).getChildAt(0) is AutoCompleteTextView) {
                                        if (v.tag != null) {
                                            val tag = v.tag.toString().split("-".toRegex())
                                                .dropLastWhile { it.isEmpty() }
                                                .toTypedArray()
                                            if (((v.getChildAt(0) as FrameLayout).getChildAt(0) as AutoCompleteTextView).text.toString()
                                                    .isEmpty()
                                            ) {
                                                if (tag.size == 3) {
                                                    if (tag[2].equals("1", ignoreCase = true)) {
                                                        return tag[1]
                                                    }
                                                } else if (tag.size == 2) {
                                                    return tag[1]
                                                }
                                            }
                                            if (((v.getChildAt(0) as FrameLayout).getChildAt(0) as AutoCompleteTextView).getTag(
                                                    R.string.tag_value
                                                ) != null
                                            ) {
                                                params[tag[0]] =
                                                    ((v.getChildAt(0) as FrameLayout).getChildAt(
                                                        0
                                                    ) as AutoCompleteTextView).getTag(R.string.tag_value)
                                                        .toString()
                                            } else {
                                                params[tag[0]] =
                                                    ((v.getChildAt(0) as FrameLayout).getChildAt(
                                                        0
                                                    ) as AutoCompleteTextView).text
                                            }
                                        }
                                    } else if (v.editText is EditText) {
                                        error = validEditText(
                                            v.editText as EditText, params
                                        )
                                        if (error.isNotEmpty()) {
                                            v.editText!!.error = error
                                        }
                                    }
                                }
                            }
                        }
                        if (error != null && error.isNotEmpty()) {
                            return error
                        }
                    } else if (v is ImageView) {
                        if (parentLayout.tag != null) {
                            val tag = parentLayout.tag.toString().split("-".toRegex())
                                .dropLastWhile { it.isEmpty() }
                                .toTypedArray()
                            if (tag != null && tag.size == 3) {
                                if (tag[0].equals("1", ignoreCase = true)) {
                                    if (v.getTag(R.string.tag_value) == null) {
                                        return tag[2]
                                    }
                                }
                            }
                            params[tag!![1]] = v.getTag(R.string.tag_value)
                        }
                    } else if (v is RelativeLayout) {
                        val error = validateUI(
                            v,
                            params,
                            isMultipart,
                            addInvisibleKeys
                        )
                        if (error != null && error.isNotEmpty()) {
                            return error
                        }
                    } else if (v is LinearLayout) {
                        val error = validateUI(
                            v,
                            params,
                            isMultipart,
                            addInvisibleKeys
                        )
                        if (error != null && error.isNotEmpty()) {
                            return error
                        }
                    }
                } else if (addInvisibleKeys) {
                    if (v.tag != null) {
                        val tag =
                            v.tag.toString().split("-".toRegex()).dropLastWhile { it.isEmpty() }
                                .toTypedArray()
                        val metaData = tag[0].split(",".toRegex()).dropLastWhile { it.isEmpty() }
                            .toTypedArray()
                        if (v is ImageView) {
                            params[metaData[1]] = ""
                        } else {
                            params[metaData[4]] = ""
                        }
                    }
                }
            }
            return ""
        }
        return null
    }

    fun validateView(parentLayout: ViewGroup?): String {
        if (parentLayout != null) {
            for (i in 0 until parentLayout.childCount) {
                val v = parentLayout.getChildAt(i)
                if (v.visibility == View.VISIBLE) {
                    if (v is EditText) {

                        if (v.text.toString().trim().isEmpty()) {
                            if (v.tag != null && v.tag.toString() == "0") {
                                return ""
                            }
                            v.requestFocus()
                            v.error = "Required"
                            return "Required"
                        }
                    } else if (v is RadioGroup) {
                        if (v.checkedRadioButtonId == -1) {
                            v.requestFocus()
                            return v.tag.toString() + "radioType"

                        }
                    } else if (v is TextInputLayout) {
                        val error = validateView(
                            v
                        )
                        if (error != null && error.isNotEmpty()) {
                            return error
                        }
                    } else if (v is RelativeLayout) {
                        val error = validateView(
                            v
                        )
                        if (error != null && error.isNotEmpty()) {
                            return error
                        }
                    } else if (v is LinearLayout) {
                        val error = validateView(
                            v
                        )
                        if (error != null && error.isNotEmpty()) {
                            return error
                        }
                    } else if (v is FrameLayout) {
                        val error = validateView(
                            v
                        )
                        if (error != null && error.isNotEmpty()) {
                            return error
                        }
                    }
                }
            }
        }
        return ""
    }


    private fun validEditText(v: View, params: MutableMap<String, Any>): String {
        val tag = v.tag.toString().split("-").toTypedArray()
        val metaData = tag[0].split(",").toTypedArray()
        if ((v as EditText).text.toString().isEmpty()) {
            if (metaData[0].equals("1", ignoreCase = true)) {
                return tag[1]
            }
            params[metaData[4]] = v.text.toString().trim { it <= ' ' }
        } else {
            if (metaData[1].equals(TYPE_TEXT_EMAIL_ADDRESS, ignoreCase = true)) {
                if (!AppUtil.isEmailValid(v.text.toString())) {
                    return tag[1]
                }
                params[metaData[4]] = v.text.toString().trim { it <= ' ' }
            } else if (metaData[1].equals(TYPE_TEXT_PHONE, ignoreCase = true)) {
                if (AppUtil.isValidPhoneNumber((v.text.toString()))) {
                    return tag[1]
                }
                params[metaData[4]] =
                    v.text.toString().trim { it <= ' ' }.replace("-".toRegex(), "")
            } else if (metaData[1].equals(TYPE_TEXT_CNIC, ignoreCase = true)) {
                if (v.text.toString().replace("-".toRegex(), "").length != 13) {
                    return tag[1]
                }
                params[metaData[4]] = v.text.toString().trim { it <= ' ' }
            } else if (metaData[1].equals(TYPE_TEXT_GENERAL, ignoreCase = true)) {
                if (metaData[2].equals(DEPENDENCY_REQUIRED, ignoreCase = true)) {
                    val index = metaData[3].toInt()
                    if (previousParent != null && previousParent!!.getChildAt(
                            previousParent!!.childCount - index
                        ) is EditText
                    ) {
                        if (!v.text.toString().equals(
                                (previousParent!!.getChildAt(
                                    previousParent!!.childCount - index
                                ) as EditText).text.toString(), ignoreCase = true
                            )
                        ) {
                            return tag[2]
                        }
                    }
                }
                params[metaData[4]] = v.text.toString().trim { it <= ' ' }
            }
        }
        return ""
    }

}