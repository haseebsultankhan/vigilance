package com.nadra.vigilance.data.model

data class OccurrenceReport(
    val reportId: String = "",
    val reportDate: String = "",
    var occurrenceType: OccurrenceType? = null,

    // Officer Details
    var officerName: String = "",
    var designation: String = "",
    var zone: String = "",
    var region: String = "",

    // Incident Details
    var incidentDate: String = "",
    var incidentTime: String = "",
    var location: String = "",

    // Report Details
    var shortTitle: String = "",
    var severityLevel: SeverityLevel? = null,
    var detailedDescription: String = "",

    // Media Fields (Policy & Media / Operational Disruption)
    var mediaType: String = "",
    var externalLink: String = "",
    var articleTitle: String = "",
    var authorName: String = "",

    // Suspect Details (Alien Detection only)
    var suspectDob: String = "",
    var suspectFullName: String = "",
    var suspectFatherName: String = "",
    var suspectCnic: String = "",
    var suspectRegion: String = "",
    var suspectZone: String = "",
    var suspectNrc: String = "",
    var suspicionType: String = "",
    var sourceOfDetection: String = "",
    var nadraRecordStatus: String = "",
    var previousCaseHistory: Boolean? = null,

    // Attachments
    var attachments: MutableList<AttachmentFile> = mutableListOf(),

    // Sync
    var isSynchronized: Boolean = false,
    var isDraft: Boolean = true
)
