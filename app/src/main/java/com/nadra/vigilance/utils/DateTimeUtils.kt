package com.nadra.vigilance.utils

import java.text.SimpleDateFormat
import java.util.*

object DateTimeUtils {

    fun getCurrentDateTimeFormatted(): String {
        val sdf = SimpleDateFormat(Constants.DATETIME_FORMAT_DISPLAY, Locale.getDefault())
        return sdf.format(Date())
    }

    fun getCurrentDateFormatted(): String {
        val sdf = SimpleDateFormat(Constants.DATE_FORMAT_DISPLAY, Locale.getDefault())
        return sdf.format(Date())
    }

    fun getCurrentTimeFormatted(): String {
        val sdf = SimpleDateFormat(Constants.TIME_FORMAT_DISPLAY, Locale.getDefault())
        return sdf.format(Date())
    }
}
