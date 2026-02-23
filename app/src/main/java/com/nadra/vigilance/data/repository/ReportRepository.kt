package com.nadra.vigilance.data.repository

import com.nadra.vigilance.data.model.DraftReport
import com.nadra.vigilance.data.model.OccurrenceReport
import com.nadra.vigilance.data.model.Report

/**
 * Repository stub – replace with Room DB / Retrofit API calls later.
 */
class ReportRepository {

    // In-memory cache (replace with Room DAO)
    private val reports = mutableListOf<Report>()

    fun saveReport(report: Report) {
        val existing = reports.indexOfFirst { it.id == report.id }
        if (existing >= 0) {
            reports[existing] = report
        } else {
            reports.add(report)
        }
    }

    fun getAllReports(): List<Report> {
        return reports.toList()
    }

    // TODO: Replace with Room DAO calls
    fun saveDraft(report: OccurrenceReport): Boolean = true

    // TODO: Replace with Room DAO calls
    fun getDraftReports(): List<DraftReport> = emptyList()

    // TODO: Replace with Retrofit API call
    fun submitReport(report: OccurrenceReport): Boolean = true

    // TODO: Replace with Retrofit API call
    fun syncPendingReports(): Boolean = true
}
