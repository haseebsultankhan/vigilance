package com.nadra.vigilance.utils

import android.widget.EditText
import android.widget.TextView

/**
 * Helper to set up reusable component_input_field instances
 * after they are included via <include>.
 */
object ViewBindingHelper {

    data class InputFieldViews(
        val label: TextView,
        val input: EditText,
        val error: TextView
    )

    /**
     * Bind an included component_input_field by finding its child views.
     * @param root The root view of the included layout.
     * @param labelText The label text to set.
     * @param hintText The hint text to set on the EditText.
     */
    fun bindInputField(
        root: android.view.View,
        labelText: String,
        hintText: String,
        inputType: Int? = null
    ): InputFieldViews {
        val label = root.findViewById<TextView>(com.nadra.vigilance.R.id.tvLabel)
        val input = root.findViewById<EditText>(com.nadra.vigilance.R.id.etInput)
        val error = root.findViewById<TextView>(com.nadra.vigilance.R.id.tvError)

        label.text = labelText
        input.hint = hintText
        inputType?.let { input.inputType = it }

        return InputFieldViews(label, input, error)
    }

    /**
     * Bind an included component_dropdown_field.
     */
    fun bindDropdownField(
        root: android.view.View,
        labelText: String,
        hintText: String
    ) {
        val label = root.findViewById<TextView>(com.nadra.vigilance.R.id.tvLabel)
        val selected = root.findViewById<TextView>(com.nadra.vigilance.R.id.tvSelected)

        label.text = labelText
        selected.text = hintText
    }
}
