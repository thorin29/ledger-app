package com.budget.app.data

import kotlinx.coroutines.flow.MutableStateFlow

/**
 * The fingerprint lock. When it's on, Ledger locks when it starts and after five minutes away;
 * the phone's own PIN or pattern unlocks it when a fingerprint doesn't work. Loyalty cards stay
 * open so checkout is quick.
 */
object AppLock {
    /** How long Ledger can be in the background before it locks again. */
    const val RELOCK_AFTER_MS = 5 * 60 * 1000L

    /** The setting, kept here too so the activity can read it without waiting. */
    val enabled = MutableStateFlow(false)

    /** Locked now: the lock screen shows (except over loyalty cards). */
    val locked = MutableStateFlow(false)

    /** When Ledger last went to the background; null means it hasn't since it started. */
    private var awaySince: Long? = null

    fun wentAway(now: Long) {
        awaySince = now
    }

    fun cameBack(now: Long) {
        if (shouldLock(enabled.value, awaySince, now)) locked.value = true
        awaySince = null
    }

    /** Starts locked when the lock is on; locks again after [RELOCK_AFTER_MS] away. */
    fun shouldLock(enabled: Boolean, awaySince: Long?, now: Long): Boolean =
        enabled && (awaySince == null || now - awaySince >= RELOCK_AFTER_MS)

    /** Cold start: lock if it's on. */
    fun started(on: Boolean) {
        enabled.value = on
        if (on) locked.value = true
    }
}
