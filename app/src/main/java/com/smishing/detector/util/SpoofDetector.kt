package com.smishing.detector.util

/**
 * Detects potential sender ID spoofing by checking if an alphanumeric sender ID
 * attempts to impersonate a known, trusted brand.
 *
 * This helps flag messages from senders like "M_PESA" (fake) vs "MPESA" (real),
 * or "Vod4com" vs "Vodacom".
 */
object SpoofDetector {

    data class SpoofResult(
        val isSuspicious: Boolean,
        val matchedBrand: String? = null,
        val reason: String = ""
    )

    // Known legitimate alphanumeric sender IDs
    private val trustedBrands = setOf(
        "MPESA", "M-PESA", "VODACOM", "AIRTEL", "TIGO", "HALOTEL",
        "CRDB", "NMB", "NBC", "STANBIC", "DTB", "BOA",
        "DHL", "FEDEX", "UPS", "TNT",
        "FACEBOOK", "WHATSAPP", "INSTAGRAM", "TWITTER", "GOOGLE",
        "AMAZON", "PAYPAL", "APPLE", "MICROSOFT",
        "MTN", "SAFARICOM", "ORANGE", "MOOV",
        "TRA", "NIDA", "TANESCO", "DAWASCO", "LUKU",
        "VISA", "MASTERCARD", "EQUITY", "KCB",
        "UBER", "BOLT", "GRAB",
        "WHO", "UNICEF", "UNESCO",
        "NETFLIX", "SPOTIFY", "YOUTUBE",
        "BANK", "POLICE", "GOVT"
    )

    // Normalized versions for fuzzy matching
    private val normalizedBrands = trustedBrands.associateBy { normalize(it) }

    /**
     * Check if the sender ID appears to be spoofing a known brand.
     */
    fun checkSender(sender: String): SpoofResult {
        val cleaned = sender.trim()

        // Only check alphanumeric sender IDs (not regular phone numbers)
        if (isPhoneNumber(cleaned)) {
            return SpoofResult(isSuspicious = false, reason = "Regular phone number")
        }

        val normalizedSender = normalize(cleaned)

        // Exact match against known brands → legitimate
        if (normalizedSender in normalizedBrands) {
            return SpoofResult(
                isSuspicious = false,
                matchedBrand = normalizedBrands[normalizedSender],
                reason = "Verified sender ID"
            )
        }

        // Fuzzy match — check Levenshtein distance against all known brands
        for ((normalizedBrand, originalBrand) in normalizedBrands) {
            val distance = levenshteinDistance(normalizedSender, normalizedBrand)
            val maxLen = maxOf(normalizedSender.length, normalizedBrand.length)

            // If the sender is very similar to a known brand but not exact → suspicious
            if (maxLen > 0 && distance in 1..2 && normalizedSender.length >= 3) {
                return SpoofResult(
                    isSuspicious = true,
                    matchedBrand = originalBrand,
                    reason = "Sender ID closely resembles \"$originalBrand\" — possible impersonation"
                )
            }
        }

        // Alphanumeric sender that doesn't match any known brand
        // Short alphanumeric IDs are common for spammers
        if (cleaned.length <= 11 && cleaned.any { it.isLetter() }) {
            // Check if it contains a known brand as a substring
            for ((_, originalBrand) in normalizedBrands) {
                if (normalizedSender.contains(normalize(originalBrand)) && normalizedSender != normalize(originalBrand)) {
                    return SpoofResult(
                        isSuspicious = true,
                        matchedBrand = originalBrand,
                        reason = "Sender ID contains \"$originalBrand\" branding — possible impersonation"
                    )
                }
            }
        }

        return SpoofResult(
            isSuspicious = false,
            reason = "Unknown sender"
        )
    }

    private fun isPhoneNumber(sender: String): Boolean {
        val digits = sender.replace(Regex("[+\\-\\s()]"), "")
        return digits.length >= 7 && digits.all { it.isDigit() }
    }

    private fun normalize(text: String): String {
        return text.uppercase()
            .replace(Regex("[^A-Z0-9]"), "")
    }

    /**
     * Compute the Levenshtein edit distance between two strings.
     */
    private fun levenshteinDistance(s1: String, s2: String): Int {
        val m = s1.length
        val n = s2.length
        val dp = Array(m + 1) { IntArray(n + 1) }

        for (i in 0..m) dp[i][0] = i
        for (j in 0..n) dp[0][j] = j

        for (i in 1..m) {
            for (j in 1..n) {
                val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,      // deletion
                    dp[i][j - 1] + 1,      // insertion
                    dp[i - 1][j - 1] + cost // substitution
                )
            }
        }
        return dp[m][n]
    }
}
