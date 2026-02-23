package com.nadra.vigilance.data.model

enum class OccurrenceType(val displayName: String, val totalSteps: Int) {
    POLICY_MEDIA("Policy & Media Related Occurrence", 4),
    OPERATIONAL_DISRUPTION("Operational Disruption", 4),
    HR_ADMIN("HR & Administrative Issue", 4),
    ALIEN_DETECTION("Alien Detection / Identity Fraud", 5),
    SECURITY_INCIDENT("Security Incident", 4),
    SYSTEM_TECHNICAL("System & Technical Incident", 4),
    ZONAL_BOARD("Zonal Board Proceedings", 4),
    PUBLIC_COMPLAINT("Public Complaint / Grievance", 4),
    COMPLIANCE_AUDIT("Compliance & Audit Observation", 4),
    MISC_INTELLIGENCE("Miscellaneous Intelligence / Info Report", 4);

    val hasMediaFields: Boolean
        get() = this == POLICY_MEDIA || this == OPERATIONAL_DISRUPTION

    val hasSuspectDetails: Boolean
        get() = this == ALIEN_DETECTION
}
