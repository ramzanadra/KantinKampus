package com.ramza.kantinkampus.utils

import java.text.NumberFormat
import java.util.Locale

object CurrencyUtils {
    private val localeId = Locale.Builder().setLanguage("in").setRegion("ID").build()

    fun formatRupiah(amount: Double): String {
        val format = NumberFormat.getCurrencyInstance(localeId)
        format.maximumFractionDigits = 0
        return format.format(amount)
    }

    fun formatRupiah(amount: Long): String {
        return formatRupiah(amount.toDouble())
    }

    fun formatRupiah(amount: Int): String {
        return formatRupiah(amount.toDouble())
    }
}
