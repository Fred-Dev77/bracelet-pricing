package com.bracelet.pricing.security

/**
 * Configurable grace period before the app automatically locks after going to the background.
 */
enum class AutoLockTimeout(val label: String, val durationMs: Long) {
    IMMEDIATE("Immediately", 0L),
    ONE_MINUTE("After 1 min", 60_000L),
    FIVE_MINUTES("After 5 min", 300_000L);

    companion object {
        fun fromDurationMs(ms: Long): AutoLockTimeout {
            return entries.firstOrNull { it.durationMs == ms } ?: IMMEDIATE
        }
    }
}
