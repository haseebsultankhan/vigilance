package com.nadra.vigilance.utils

import android.content.Context
import android.view.View
import android.widget.TextView
import android.widget.Toast
import com.nadra.vigilance.R

/** Show a short toast */
fun Context.showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

/** Toggle visibility */
fun View.visible() { visibility = View.VISIBLE }
fun View.gone() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }

/** Set chip as selected */
fun TextView.selectChip() {
    setBackgroundResource(R.drawable.bg_chip_selected)
    setTextColor(context.getColor(R.color.color_chip_selected_text))
}

/** Set chip as unselected */
fun TextView.deselectChip() {
    setBackgroundResource(R.drawable.bg_chip_unselected)
    setTextColor(context.getColor(R.color.color_chip_unselected_text))
}

/** Validate CNIC format */
fun String.isValidCnic(): Boolean {
    return Regex(Constants.CNIC_REGEX).matches(this)
}
