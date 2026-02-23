package com.nadra.vigilance.utils

import kotlin.random.Random

object ReportIdGenerator {

    /**
     * Generates a report ID in format "A01209" (letter + 5 digits).
     * Replace with server-side generation in production.
     */
    fun generate(): String {
        val prefix = "A"
        val number = Random.nextInt(10000, 99999)
        return "$prefix$number"
    }
}
