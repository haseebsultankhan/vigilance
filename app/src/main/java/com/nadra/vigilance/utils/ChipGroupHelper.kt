package com.nadra.vigilance.utils

import android.widget.TextView

/**
 * Helper to manage chip selection in LinearLayout-based chip groups.
 * Ensures single-selection behavior across a group of TextViews.
 */
object ChipGroupHelper {

    /**
     * Set up single-selection chip group.
     * @param chips List of TextView chips.
     * @param onSelected Callback with the selected chip index.
     */
    fun setupSingleSelect(
        chips: List<TextView>,
        onSelected: (index: Int) -> Unit
    ) {
        chips.forEachIndexed { index, chip ->
            chip.setOnClickListener {
                chips.forEach { it.deselectChip() }
                chip.selectChip()
                onSelected(index)
            }
        }
    }

    /**
     * Programmatically select a chip by index.
     */
    fun selectChip(chips: List<TextView>, index: Int) {
        chips.forEach { it.deselectChip() }
        if (index in chips.indices) {
            chips[index].selectChip()
        }
    }
}
