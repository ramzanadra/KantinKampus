package com.ramza.kantinkampus.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    private val localeId = Locale.Builder().setLanguage("in").setRegion("ID").build()
    private val displayFormat = SimpleDateFormat("dd MMM yyyy, HH:mm 'WIB'", localeId)

    fun formatDateTime(timestamp: Long): String {
        return displayFormat.format(Date(timestamp))
    }
}
