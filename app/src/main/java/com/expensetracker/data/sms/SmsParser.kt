package com.expensetracker.data.sms

import com.expensetracker.domain.model.SmsNotification
import com.expensetracker.domain.model.TransactionType
import java.text.Normalizer
import java.util.Date
import java.util.regex.Pattern

object SmsParser {

    private val AMOUNT_PATTERNS = listOf(
        Pattern.compile("(?i)(?:rs\\.?|inr|₹)\\s*([\\d,]+(?:\\.\\d{1,2})?)"),
        Pattern.compile("(?i)([\\d,]+(?:\\.\\d{1,2})?)\\s*(?:rs\\.?|inr|₹)"),
        Pattern.compile("(?i)(?:amount of|for)\\s+(?:rs\\.?|inr|₹)?\\s*([\\d,]+(?:\\.\\d{1,2})?)")
    )

    private val CREDIT_KEYWORDS = listOf(
        "credited", "credit", "received", "deposited", "added", "refund",
        "salary", "cashback", "reward", "transferred to your account"
    )

    private val DEBIT_KEYWORDS = listOf(
        "debited", "debit", "spent", "paid", "payment", "purchase",
        "withdrawn", "transferred from", "charged", "deducted"
    )

    private val BANK_PATTERNS = mapOf(
        "SBI" to listOf("sbi", "state bank"),
        "HDFC" to listOf("hdfc"),
        "ICICI" to listOf("icici"),
        "Axis" to listOf("axis bank", "axisbank"),
        "Kotak" to listOf("kotak"),
        "Yes Bank" to listOf("yes bank", "yesbank"),
        "PNB" to listOf("pnb", "punjab national"),
        "Bank of Baroda" to listOf("bob", "bank of baroda"),
        "Paytm" to listOf("paytm"),
        "PhonePe" to listOf("phonepe"),
        "GPay" to listOf("gpay", "google pay"),
        "BHIM" to listOf("bhim")
    )

    data class ParseResult(
        val isFinancial: Boolean,
        val amount: Double = 0.0,
        val type: TransactionType = TransactionType.DEBIT,
        val description: String = "",
        val bankName: String = "",
        val failReason: String = ""
    )

    fun parse(smsBody: String): ParseResult {

        val normalizedBody = normalizeUnicode(smsBody).toString()
        val lower = normalizedBody.lowercase()

        val isFinancial = isFinancialSms(lower)
        if (!isFinancial) {
            return ParseResult(isFinancial = false, failReason = "No financial keywords found")
        }

        val amount = extractAmountWithLog(normalizedBody) ?: return ParseResult(
            isFinancial = false,
            failReason = "Amount not found in SMS"
        )
        val creditMatches = CREDIT_KEYWORDS.filter { lower.contains(it) }
        val debitMatches = DEBIT_KEYWORDS.filter { lower.contains(it) }
        val type = if (creditMatches.size > debitMatches.size) TransactionType.CREDIT else TransactionType.DEBIT
        val bankName = detectBankNameWithLog(lower)
        val description = buildDescriptionWithLog(normalizedBody, type, bankName)

        val result = ParseResult(
            isFinancial = true,
            amount = amount,
            type = type,
            description = description,
            bankName = bankName
        )
        return result
    }

    fun toSmsNotification(smsBody: String, result: ParseResult): SmsNotification {
        return SmsNotification(
            smsBody = smsBody,           // store original SMS (not normalized) for display
            parsedAmount = result.amount,
            parsedType = result.type,
            parsedDescription = result.description,
            parsedBankName = result.bankName,
            receivedAt = Date()
        )
    }

    private fun normalizeUnicode(text: String): StringBuilder {

        val nfkc = Normalizer.normalize(text, Normalizer.Form.NFKC)

        val sb = StringBuilder(nfkc.length)
        for (cp in nfkc.codePoints()) {
            sb.appendCodePoint(mathAlphanumericToAscii(cp))
        }
        return sb
    }

    private fun mathAlphanumericToAscii(cp: Int): Int {
        return when (cp) {
            // ── Mathematical Bold (U+1D400–U+1D433) ──────────────────────────────
            in 0x1D400..0x1D419 -> 'A'.code + (cp - 0x1D400)   // A-Z bold
            in 0x1D41A..0x1D433 -> 'a'.code + (cp - 0x1D41A)   // a-z bold

            // ── Mathematical Italic (U+1D434–U+1D467) ────────────────────────────
            in 0x1D434..0x1D44D -> 'A'.code + (cp - 0x1D434)
            in 0x1D44E..0x1D467 -> 'a'.code + (cp - 0x1D44E)

            // ── Mathematical Bold Italic (U+1D468–U+1D49B) ───────────────────────
            in 0x1D468..0x1D481 -> 'A'.code + (cp - 0x1D468)
            in 0x1D482..0x1D49B -> 'a'.code + (cp - 0x1D482)

            // ── Mathematical Script (U+1D49C–U+1D4CF) ────────────────────────────
            in 0x1D49C..0x1D4B5 -> 'A'.code + (cp - 0x1D49C)
            in 0x1D4B6..0x1D4CF -> 'a'.code + (cp - 0x1D4B6)

            // ── Mathematical Bold Script (U+1D4D0–U+1D503) ───────────────────────
            in 0x1D4D0..0x1D4E9 -> 'A'.code + (cp - 0x1D4D0)
            in 0x1D4EA..0x1D503 -> 'a'.code + (cp - 0x1D4EA)

            // ── Mathematical Fraktur (U+1D504–U+1D537) ───────────────────────────
            in 0x1D504..0x1D51D -> 'A'.code + (cp - 0x1D504)
            in 0x1D51E..0x1D537 -> 'a'.code + (cp - 0x1D51E)

            // ── Mathematical Double-Struck (U+1D538–U+1D56B) ─────────────────────
            in 0x1D538..0x1D551 -> 'A'.code + (cp - 0x1D538)
            in 0x1D552..0x1D56B -> 'a'.code + (cp - 0x1D552)

            // ── Mathematical Bold Fraktur (U+1D56C–U+1D59F) ──────────────────────
            in 0x1D56C..0x1D585 -> 'A'.code + (cp - 0x1D56C)
            in 0x1D586..0x1D59F -> 'a'.code + (cp - 0x1D586)

            // ── Mathematical Sans-Serif (U+1D5A0–U+1D5D3) ← PNB uses this ────────
            in 0x1D5A0..0x1D5B9 -> 'A'.code + (cp - 0x1D5A0)   // A-Z sans-serif
            in 0x1D5BA..0x1D5D3 -> 'a'.code + (cp - 0x1D5BA)   // a-z sans-serif

            // ── Mathematical Sans-Serif Bold (U+1D5D4–U+1D607) ───────────────────
            in 0x1D5D4..0x1D5ED -> 'A'.code + (cp - 0x1D5D4)
            in 0x1D5EE..0x1D607 -> 'a'.code + (cp - 0x1D5EE)

            // ── Mathematical Sans-Serif Italic (U+1D608–U+1D63B) ─────────────────
            in 0x1D608..0x1D621 -> 'A'.code + (cp - 0x1D608)
            in 0x1D622..0x1D63B -> 'a'.code + (cp - 0x1D622)

            // ── Mathematical Sans-Serif Bold Italic (U+1D63C–U+1D66F) ─────────────
            in 0x1D63C..0x1D655 -> 'A'.code + (cp - 0x1D63C)
            in 0x1D656..0x1D66F -> 'a'.code + (cp - 0x1D656)

            // ── Mathematical Monospace (U+1D670–U+1D6A3) ─────────────────────────
            in 0x1D670..0x1D689 -> 'A'.code + (cp - 0x1D670)
            in 0x1D68A..0x1D6A3 -> 'a'.code + (cp - 0x1D68A)

            // ── Mathematical Bold Digits (U+1D7CE–U+1D7D7) ───────────────────────
            in 0x1D7CE..0x1D7D7 -> '0'.code + (cp - 0x1D7CE)

            // ── Mathematical Double-Struck Digits (U+1D7D8–U+1D7E1) ──────────────
            in 0x1D7D8..0x1D7E1 -> '0'.code + (cp - 0x1D7D8)

            // ── Mathematical Sans-Serif Digits (U+1D7E2–U+1D7EB) ─────────────────
            in 0x1D7E2..0x1D7EB -> '0'.code + (cp - 0x1D7E2)

            // ── Mathematical Sans-Serif Bold Digits (U+1D7EC–U+1D7F5) ─────────────
            in 0x1D7EC..0x1D7F5 -> '0'.code + (cp - 0x1D7EC)

            // ── Mathematical Monospace Digits (U+1D7F6–U+1D7FF) ──────────────────
            in 0x1D7F6..0x1D7FF -> '0'.code + (cp - 0x1D7F6)

            // ── Not a math alphanumeric — return unchanged ────────────────────────
            else -> cp
        }
    }

    // ─── Private helpers ─────────────────────────────────────────────────────────

    private fun isFinancialSms(lower: String): Boolean {
        val financialKeywords = CREDIT_KEYWORDS + DEBIT_KEYWORDS + listOf(
            "transaction", "account", "balance", "upi", "neft", "imps", "rtgs"
        )
        return financialKeywords.any { lower.contains(it) }
    }

    private fun extractAmountWithLog(smsBody: String): Double? {
        AMOUNT_PATTERNS.forEachIndexed { _, pattern ->
            val matcher = pattern.matcher(smsBody)
            if (matcher.find()) {
                val raw = matcher.group(1)
                val cleaned = raw?.replace(",", "")
                val parsed = cleaned?.toDoubleOrNull()
                return parsed
            }
        }
        return null
    }

    private fun detectBankNameWithLog(lower: String): String {
        for ((bank, keywords) in BANK_PATTERNS) {
            val matched = keywords.find { lower.contains(it) }
            if (matched != null) {
                return bank
            }
        }
        return "Bank"
    }

    private fun buildDescriptionWithLog(
        smsBody: String,
        type: TransactionType,
        bankName: String
    ): String {
        val typeStr = if (type == TransactionType.CREDIT) "Credited" else "Debited"
        val merchantPattern = Pattern.compile(
            "(?i)(?:at|to|from|by)\\s+([A-Z][\\w\\s]{2,20}?)(?:\\s+on|\\s+for|\\s+via|\\.|,|\$)"
        )
        val matcher = merchantPattern.matcher(smsBody)
        return if (matcher.find()) {
            val merchant = matcher.group(1)?.trim() ?: ""
            "$typeStr $merchant via $bankName"
        } else {
            "$typeStr via $bankName"
        }
    }
}