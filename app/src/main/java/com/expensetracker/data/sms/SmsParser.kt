package com.expensetracker.data.sms

import java.text.Normalizer

object SmsParser {

    private val CREDIT_KEYWORDS = listOf(
        "credited", "credit", "received", "deposited", "added", "refund",
        "salary", "cashback", "reward", "transferred to your account"
    )

    private val DEBIT_KEYWORDS = listOf(
        "debited", "debit", "spent", "paid", "payment", "purchase",
        "withdrawn", "transferred from", "charged", "deducted"
    )

    private val FINANCIAL_GATE = CREDIT_KEYWORDS + DEBIT_KEYWORDS + listOf(
        "transaction", "upi", "neft", "imps", "rtgs",
        "a/c", "account no", "balance", "avl bal",
        "inr", "rs.", "rs ", "₹", "atm"
    )

    fun looksFinancial(smsBody: String): Boolean {
        val lower = normalizeUnicode(smsBody).lowercase()
        val matched = FINANCIAL_GATE.firstOrNull { lower.contains(it) }


        return matched != null
    }

    private fun normalizeUnicode(text: String): String {
        val nfkc = Normalizer.normalize(text, Normalizer.Form.NFKC)
        val sb = StringBuilder(nfkc.length)
        nfkc.codePoints().forEach { cp -> sb.appendCodePoint(mathToAscii(cp)) }
        return sb.toString()
    }

    private fun mathToAscii(cp: Int): Int = when (cp) {
        in 0x1D400..0x1D419 -> 'A'.code + (cp - 0x1D400)
        in 0x1D41A..0x1D433 -> 'a'.code + (cp - 0x1D41A)
        in 0x1D5A0..0x1D5B9 -> 'A'.code + (cp - 0x1D5A0)
        in 0x1D5BA..0x1D5D3 -> 'a'.code + (cp - 0x1D5BA)
        in 0x1D7CE..0x1D7D7 -> '0'.code + (cp - 0x1D7CE)
        in 0x1D7E2..0x1D7EB -> '0'.code + (cp - 0x1D7E2)
        else -> cp
    }
}