package org.ligi.passandroid.model

import org.ligi.passandroid.model.pass.Pass
import org.ligi.passandroid.model.pass.PassType
import org.threeten.bp.ZonedDateTime

enum class PassTemporalBucket {
    ACTIVE_NOW,
    UNDATED,
    UPCOMING,
    EXPIRED
}

data class GroupedPasses(
    val active: List<Pass>,
    val upcoming: List<Pass>,
    val expired: List<Pass>
)

object PassTemporalGrouping {

    private const val EXPIRED_GRACE_HOURS = 24L
    private const val ACTIVE_SOON_HOURS = 48L
    private const val EXPIRY_ONLY_SOON_DAYS = 7L

    private fun isEvergreenType(type: PassType): Boolean =
        type == PassType.LOYALTY || type == PassType.GENERIC

    fun effectiveStart(pass: Pass): ZonedDateTime? =
        pass.calendarTimespan?.from ?: pass.validTimespans?.firstOrNull()?.from

    fun effectiveEnd(pass: Pass): ZonedDateTime? =
        pass.calendarTimespan?.to ?: pass.validTimespans?.firstOrNull()?.to

    fun primaryDate(pass: Pass): ZonedDateTime? =
        effectiveStart(pass) ?: effectiveEnd(pass)

    fun classify(pass: Pass, now: ZonedDateTime = ZonedDateTime.now()): PassTemporalBucket {
        val start = effectiveStart(pass)
        val end = effectiveEnd(pass)

        if (start == null && end == null) {
            return PassTemporalBucket.UNDATED
        }

        val expiredCutoff = now.minusHours(EXPIRED_GRACE_HOURS)
        val soonCutoff = now.plusHours(ACTIVE_SOON_HOURS)

        // Explicit expiration date more than 24h ago -> expired for any pass type
        if (end != null && end.isBefore(expiredCutoff)) {
            return PassTemporalBucket.EXPIRED
        }

        // Loyalty & generic cards without an explicit expiration date never expire
        // (their relevantDate is typically the issue/creation timestamp).
        if (isEvergreenType(pass.type) && end == null) {
            return PassTemporalBucket.UNDATED
        }

        // Time-bound passes (event, boarding, coupon, voucher) whose start date is > 24h ago
        if (end == null && start != null && start.isBefore(expiredCutoff)) {
            return PassTemporalBucket.EXPIRED
        }

        // Future event starting more than 48h from now
        if (start != null && start.isAfter(soonCutoff)) {
            return PassTemporalBucket.UPCOMING
        }

        // Pass with only an expiration date more than 7 days away (e.g. upcoming conference ticket)
        if (start == null && end != null && end.isAfter(now.plusDays(EXPIRY_ONLY_SOON_DAYS))) {
            return PassTemporalBucket.UPCOMING
        }

        return PassTemporalBucket.ACTIVE_NOW
    }

    fun group(passes: List<Pass>, now: ZonedDateTime = ZonedDateTime.now()): GroupedPasses {
        val activeNow = mutableListOf<Pass>()
        val undated = mutableListOf<Pass>()
        val upcoming = mutableListOf<Pass>()
        val expired = mutableListOf<Pass>()

        for (pass in passes) {
            when (classify(pass, now)) {
                PassTemporalBucket.ACTIVE_NOW -> activeNow.add(pass)
                PassTemporalBucket.UNDATED -> undated.add(pass)
                PassTemporalBucket.UPCOMING -> upcoming.add(pass)
                PassTemporalBucket.EXPIRED -> expired.add(pass)
            }
        }

        // Active: imminent dated passes first (soonest first), then undated passes alphabetically
        activeNow.sortBy { primaryDate(it)?.toEpochSecond() ?: Long.MAX_VALUE }
        undated.sortBy { it.description.orEmpty().lowercase() }

        // Upcoming: soonest first
        upcoming.sortBy { primaryDate(it)?.toEpochSecond() ?: Long.MAX_VALUE }

        // Expired: most recently expired first
        expired.sortByDescending { (effectiveEnd(it) ?: effectiveStart(it))?.toEpochSecond() ?: Long.MIN_VALUE }

        return GroupedPasses(
            active = activeNow + undated,
            upcoming = upcoming,
            expired = expired
        )
    }
}
