package com.budget.app

import com.budget.app.data.AppLock
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockTest {
    private val min = 60_000L

    @Test fun offNeverLocks() {
        assertFalse(AppLock.shouldLock(false, null, 0))
        assertFalse(AppLock.shouldLock(false, 0, 60 * min))
    }

    @Test fun startsLocked() = assertTrue(AppLock.shouldLock(true, null, 0))

    @Test fun shortTripsStayOpen() = assertFalse(AppLock.shouldLock(true, 0, 4 * min))

    @Test fun fiveMinutesAwayLocks() = assertTrue(AppLock.shouldLock(true, 0, 5 * min))
}
