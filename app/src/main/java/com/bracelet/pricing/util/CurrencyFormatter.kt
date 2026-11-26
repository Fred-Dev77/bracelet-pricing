package com.bracelet.pricing.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Thread-safe, locale-deterministic utility helper for formatting currency amounts in South African Rand (R),
 * metric physical dimensions (cm and mm), clean numeric field defaults, and human-readable timestamps.
 */
object CurrencyFormatter {

    private val symbols: DecimalFormatSymbols = DecimalFormatSymbols(Locale.US)

    private val randFormat = ThreadLocal.withInitial { DecimalFormat("R #,##0.00", symbols) }
    private val compactRandFormat = ThreadLocal.withInitial { DecimalFormat("R #,##0", symbols) }
    private val decimalFormat = ThreadLocal.withInitial { DecimalFormat("#0.0", symbols) }
    private val inputDecimalFormat = ThreadLocal.withInitial { DecimalFormat("0.##", symbols) }

    /**
     * Formats a monetary amount into standard Rand currency with 2 decimal places (e.g. `R 45.00`).
     *
     * @param amount Numeric value in Rand.
     * @return Formatted currency string.
     */
    fun formatRand(amount: Double): String {
        return randFormat.get()!!.format(amount)
    }

    /**
     * Formats a monetary amount into integer Rand format without decimal cents (e.g. `R 45`).
     *
     * @param amount Numeric value in Rand.
     * @return Formatted compact currency string.
     */
    fun formatCompactRand(amount: Double): String {
        return compactRandFormat.get()!!.format(amount)
    }

    /**
     * Formats a centimeter measurement with 1 decimal place (e.g. `17.6 cm`).
     *
     * @param lengthCm Length in centimeters.
     * @return Formatted metric string with `cm` suffix.
     */
    fun formatCm(lengthCm: Double): String {
        return "${decimalFormat.get()!!.format(lengthCm)} cm"
    }

    /**
     * Formats a millimeter measurement with 1 decimal place (e.g. `176.0 mm`).
     *
     * @param lengthMm Length in millimeters.
     * @return Formatted metric string with `mm` suffix.
     */
    fun formatMm(lengthMm: Double): String {
        return "${decimalFormat.get()!!.format(lengthMm)} mm"
    }

    /**
     * Formats a numeric value cleanly for editable text fields, stripping unnecessary trailing `.0`
     * (e.g. `10.0` -> `"10"`, `3.5` -> `"3.5"`, `0.0` -> `""`).
     */
    fun formatInputNumber(value: Double): String {
        if (value <= 0.0) return ""
        return inputDecimalFormat.get()!!.format(value)
    }

    /**
     * Formats a meter measurement consistently with 2 decimal places (e.g. `4.80m`).
     */
    fun formatMeters(meters: Double): String {
        return String.format(Locale.US, "%.2fm", meters)
    }

    /**
     * Formats an epoch millisecond timestamp into a human-readable date and time string.
     *
     * @param timestampMs Epoch timestamp in milliseconds.
     * @return Formatted date string (e.g. `28 Aug 2026, 18:30`).
     */
    fun formatDate(timestampMs: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        return sdf.format(Date(timestampMs))
    }
}
