package com.bracelet.pricing.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import com.bracelet.pricing.domain.model.BraceletCalculation
import com.bracelet.pricing.domain.model.WristFit

/**
 * Available formatting modes when sharing or copying a bracelet calculation.
 */
enum class ShareFormat(val title: String, val subtitle: String) {
    /**
     * Clean client-facing quote showing title, sizing, materials, and retail price (hides COGS & profit).
     */
    CUSTOMER_QUOTE(
        title = "Customer Quote",
        subtitle = "Retail price, sizing & materials (hides cost & profit)"
    ),

    /**
     * Complete artisan breakdown including unit costs, total COGS, markup, and profit margin.
     */
    INTERNAL_SPEC_SHEET(
        title = "Internal Spec Sheet",
        subtitle = "Full bill of materials, cost breakdown & profit margin"
    )
}

/**
 * Utility helper generating formatted quote / spec text, copying to clipboard,
 * and triggering Android share intents.
 */
object ShareHelper {

    /**
     * Builds a formatted quote or internal specification summary string for a bracelet calculation.
     *
     * @param calculation The [BraceletCalculation] snapshot to format.
     * @param format Whether to produce a [ShareFormat.CUSTOMER_QUOTE] or [ShareFormat.INTERNAL_SPEC_SHEET].
     * @return Formatted text ready for WhatsApp, messaging, or clipboard.
     */
    fun generateQuoteText(
        calculation: BraceletCalculation,
        format: ShareFormat = ShareFormat.CUSTOMER_QUOTE
    ): String {
        return when (format) {
            ShareFormat.CUSTOMER_QUOTE -> buildCustomerQuote(calculation)
            ShareFormat.INTERNAL_SPEC_SHEET -> buildInternalSpecSheet(calculation)
        }
    }

    private fun buildCustomerQuote(calculation: BraceletCalculation): String {
        val sb = StringBuilder()
        val title = calculation.title.ifBlank { "Custom Handmade Bracelet" }
        sb.appendLine("✨ *$title*")
        sb.appendLine("───────────────")

        calculation.sizing?.let { sizing ->
            if (sizing.totalLengthCm > 0.0) {
                val fitSuffix = if (sizing.wristFit != WristFit.EMPTY) " (${sizing.wristFit.displayName})" else ""
                sb.appendLine("📏 *Size:* ${CurrencyFormatter.formatCm(sizing.totalLengthCm)}$fitSuffix")
            }
        }

        if (calculation.beadSets.isNotEmpty()) {
            sb.appendLine("\n💎 *Materials:*")
            calculation.beadSets.forEachIndexed { i, b ->
                val name = b.name.ifBlank { "Bead #${i + 1}" }
                val sizeLabel = "${b.sizeMm.toInt()}mm"
                sb.appendLine(" • ${b.quantityUsed}× $name ($sizeLabel)")
            }
        }

        if (calculation.charms.isNotEmpty()) {
            sb.appendLine("\n🌟 *Charms & Accents:*")
            calculation.charms.forEachIndexed { i, c ->
                val name = c.name.ifBlank { "Charm #${i + 1}" }
                val finishSuffix = if (c.finish.isNotBlank()) " (${c.finish})" else ""
                sb.appendLine(" • ${c.quantityUsed}× $name$finishSuffix")
            }
        }

        if (calculation.includePackaging) {
            sb.appendLine("\n🎁 *Includes gift packaging*")
        }

        calculation.summary?.let { summary ->
            sb.appendLine("\n───────────────")
            sb.appendLine("🏷️ *Price:* ${CurrencyFormatter.formatRand(summary.finalSellingPrice)}")
        }

        sb.appendLine("───────────────")
        return sb.toString().trimEnd()
    }

    private fun buildInternalSpecSheet(calculation: BraceletCalculation): String {
        val sb = StringBuilder()
        val title = calculation.title.ifBlank { "Custom Bracelet Design" }
        sb.appendLine("📿 *Internal Spec Sheet: $title*")
        if (calculation.notes.isNotBlank()) {
            sb.appendLine("📝 Notes: ${calculation.notes}")
        }
        sb.appendLine("───────────────")

        calculation.sizing?.let { sizing ->
            val fitSuffix = if (sizing.wristFit != WristFit.EMPTY) " • Fit: ${sizing.wristFit.shortLabel}" else ""
            sb.appendLine("📏 *Length:* ${CurrencyFormatter.formatCm(sizing.totalLengthCm)} (${sizing.totalBeadsCount} beads)$fitSuffix")
        }

        if (calculation.beadSets.isNotEmpty()) {
            sb.appendLine("\n💎 *Bead Components:*")
            calculation.beadSets.forEachIndexed { i, b ->
                val name = b.name.ifBlank { "Bead #${i + 1}" }
                sb.appendLine(" • ${b.quantityUsed}× $name (${b.sizeMm.toInt()}mm) — ${CurrencyFormatter.formatRand(b.subtotalCost)}")
            }
        }

        if (calculation.charms.isNotEmpty()) {
            sb.appendLine("\n✨ *Charms & Accents:*")
            calculation.charms.forEachIndexed { i, c ->
                val name = c.name.ifBlank { "Charm #${i + 1}" }
                sb.appendLine(" • ${c.quantityUsed}× $name (${c.finish}) — ${CurrencyFormatter.formatRand(c.subtotalCost)}")
            }
        }

        calculation.summary?.let { summary ->
            if (summary.stringCost > 0.0 || summary.packagingCost > 0.0) {
                sb.appendLine("\n🧵 *Cord & Packaging:*")
                if (summary.stringCost > 0.0) {
                    sb.appendLine(" • Cord (${CurrencyFormatter.formatCm(calculation.stringLengthUsedCm)}) — ${CurrencyFormatter.formatRand(summary.stringCost)}")
                }
                if (summary.packagingCost > 0.0) {
                    sb.appendLine(" • Packaging — ${CurrencyFormatter.formatRand(summary.packagingCost)}")
                }
            }

            sb.appendLine("\n───────────────")
            sb.appendLine("💰 *Cost to Make:* ${CurrencyFormatter.formatRand(summary.totalCost)}")
            sb.appendLine("📊 *Markup:* +${summary.markupPercent.toInt()}%")
            sb.appendLine("🏷️ *Retail Selling Price:* ${CurrencyFormatter.formatRand(summary.finalSellingPrice)}")
            sb.appendLine("📈 *Profit:* +${CurrencyFormatter.formatRand(summary.profit)} (${summary.profitMarginPercent.toInt()}% margin)")
        }

        sb.appendLine("───────────────")
        sb.appendLine("Generated by Bracelet Pricing App")
        return sb.toString().trimEnd()
    }

    /**
     * Launches the system share chooser intent with formatted quote text.
     */
    fun shareQuote(
        context: Context,
        calculation: BraceletCalculation,
        format: ShareFormat = ShareFormat.CUSTOMER_QUOTE
    ) {
        val text = generateQuoteText(calculation, format)
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val chooserTitle = if (format == ShareFormat.CUSTOMER_QUOTE) "Share Customer Quote" else "Share Internal Spec Sheet"
        val shareIntent = Intent.createChooser(sendIntent, chooserTitle)
        context.startActivity(shareIntent)
    }

    /**
     * Copies the formatted quote text directly to the system clipboard.
     */
    fun copyQuoteToClipboard(
        context: Context,
        calculation: BraceletCalculation,
        format: ShareFormat = ShareFormat.CUSTOMER_QUOTE
    ) {
        val text = generateQuoteText(calculation, format)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        val clip = ClipData.newPlainText(format.title, text)
        clipboard.setPrimaryClip(clip)
    }
}
