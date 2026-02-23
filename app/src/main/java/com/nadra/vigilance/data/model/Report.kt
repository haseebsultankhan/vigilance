package com.nadra.vigilance.data.model

import java.io.Serializable

/**
 * Main Report entity containing all sections of a vigilance occurrence report.
 */
data class Report(
    val id: String = "",
    val occurrenceType: OccurrenceType? = null,
    val officerDetails: OfficerDetails? = null,
    val reportDetails: ReportDetails? = null,
    val suspectDetails: SuspectDetails? = null,
    val policyMediaDetails: PolicyMediaDetails? = null,
    val attachments: List<AttachmentFile> = emptyList(),
    val status: SyncStatus = SyncStatus.DRAFT,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Serializable

/**
 * Step 2: Information Officer & Incident Details
 */
data class OfficerDetails(
    val officerName: String = "",
    val designation: String = "",
    val zone: String = "",
    val region: String = "",
    val incidentDate: String = "",
    val incidentTime: String = "",
    val location: String = ""
) : Serializable

/**
 * Step 3: Report metadata, title, severity, description
 */
data class ReportDetails(
    val reportId: String = "",
    val reportDate: String = "",
    val shortTitle: String = "",
    val severityLevel: SeverityLevel? = null,
    val description: String = ""
) : Serializable

/**
 * Step 4 (Alien Detection only): Suspect information
 */
data class SuspectDetails(
    val dateOfBirth: String = "",
    val fullName: String = "",
    val fatherName: String = "",
    val citizenNumber: String = "",
    val region: String = "",
    val zone: String = "",
    val nrc: String = "",
    val suspicionType: String = "",
    val sourceOfDetection: String = "",
    val nadraRecordStatus: String = "",
    val previousCaseHistory: Boolean? = null
) : Serializable

/**
 * Step 3 extension for Policy & Media occurrence type
 */
data class PolicyMediaDetails(
    val mediaType: String = "",
    val externalLink: String = "",
    val articleTitle: String = "",
    val authorName: String = ""
) : Serializable

/**
 * Uploaded file attachment metadata
 */
data class AttachmentFile(
    val fileName: String = "",
    val filePath: String = "",
    val fileSize: Long = 0L,
    val mimeType: String = ""
) : Serializable

/**
 * Synchronization status for offline-first behavior
 */
enum class SyncStatus(val displayName: String) {
    DRAFT("Draft"),
    PENDING_SYNC("Not synchronized"),
    SYNCED("Synchronized"),
    SYNC_FAILED("Sync Failed")
}
