package com.nadra.vigilance.utils

object Constants {

    // CNIC Format: 12345-1234567-1
    const val CNIC_REGEX = "^\\d{5}-\\d{7}-\\d{1}$"
    const val CNIC_MAX_LENGTH = 15

    // Attachment
    const val MAX_FILE_SIZE_KB = 300L
    val SUPPORTED_FILE_TYPES = listOf("jpg", "jpeg", "png")

    // Title
    const val MAX_TITLE_LENGTH = 120

    // Date Format
    const val DATE_FORMAT_DISPLAY = "dd/MM/yyyy"
    const val TIME_FORMAT_DISPLAY = "hh:mm a"
    const val DATETIME_FORMAT_DISPLAY = "dd/MM/yyyy hh:mma"

    // SharedPrefs keys
    const val PREF_KEY_IS_OFFLINE = "is_offline_mode"
    const val PREF_KEY_AUTH_TOKEN = "auth_token"
    const val PREF_KEY_USER_CNIC = "user_cnic"

    // Nav Argument keys
    const val ARG_OCCURRENCE_TYPE = "occurrenceType"
    const val ARG_TOTAL_STEPS = "totalSteps"
}
