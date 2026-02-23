package com.nadra.vigilance.data.model

data class DraftReport(
    val reportId: String,
    val occurrenceType: String,
    val title: String,
    val dateLocation: String,
    val severity: SeverityLevel,
    val description: String,
    val isSynchronized: Boolean = false
)
