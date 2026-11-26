package com.bracelet.pricing.security

import com.bracelet.pricing.data.repository.AppPreferencesRepository
import com.bracelet.pricing.data.repository.KeyValueStore
import com.bracelet.pricing.data.repository.PinVerifyResult
import com.bracelet.pricing.ui.theme.AppThemeId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying [AppPreferencesRepository] PIN setup, 5-attempt lockout cooldown,
 * theme persistence, and [AppLockController] auto-lock grace windows.
 */
class AppLockControllerTest {

    private class InMemoryStore : KeyValueStore {
        private val map = mutableMapOf<String, Any?>()
        override fun getString(key: String, default: String?): String? = map[key] as? String ?: default
        override fun getBoolean(key: String, default: Boolean): Boolean = map[key] as? Boolean ?: default
        override fun getInt(key: String, default: Int): Int = map[key] as? Int ?: default
        override fun getLong(key: String, default: Long): Long = map[key] as? Long ?: default
        override fun putString(key: String, value: String?) { map[key] = value }
        override fun putBoolean(key: String, value: Boolean) { map[key] = value }
        override fun putInt(key: String, value: Int) { map[key] = value }
        override fun putLong(key: String, value: Long) { map[key] = value }
        override fun remove(key: String) { map.remove(key) }
    }

    @Test
    fun testThemeSelectionPersistsAcrossRepositoryInstances() {
        val store = InMemoryStore()
        val repo1 = AppPreferencesRepository(store)
        assertEquals(AppThemeId.LIGHT, repo1.selectedTheme.value)

        repo1.setTheme(AppThemeId.NEO_BRUTALISM)
        assertEquals(AppThemeId.NEO_BRUTALISM, repo1.selectedTheme.value)

        val repo2 = AppPreferencesRepository(store)
        assertEquals(AppThemeId.NEO_BRUTALISM, repo2.selectedTheme.value)
    }

    @Test
    fun testFiveFailedAttemptsTriggersThirtySecondLockout() {
        var now = 1_000_000L
        val store = InMemoryStore()
        val repo = AppPreferencesRepository(store, clockMs = { now })

        assertTrue(repo.setupPin("1357"))

        // 4 incorrect attempts decrement remaining count
        for (expectedRemaining in 4 downTo 1) {
            val res = repo.verifyPin("9999")
            assertTrue(res is PinVerifyResult.Incorrect)
            assertEquals(expectedRemaining, (res as PinVerifyResult.Incorrect).attemptsRemaining)
        }

        // 5th incorrect attempt triggers 30s lockout
        val lockout = repo.verifyPin("9999")
        assertTrue(lockout is PinVerifyResult.LockedOut)
        assertEquals(AppPreferencesRepository.LOCKOUT_DURATION_MS, (lockout as PinVerifyResult.LockedOut).remainingMs)

        // Even the right PIN is blocked during cooldown
        now += 10_000L
        val stillLocked = repo.verifyPin("1357")
        assertTrue(stillLocked is PinVerifyResult.LockedOut)
        assertEquals(20_000L, (stillLocked as PinVerifyResult.LockedOut).remainingMs)

        // After cooldown expires, correct PIN succeeds
        now += 25_000L
        assertEquals(PinVerifyResult.Success, repo.verifyPin("1357"))
    }

    @Test
    fun testAutoLockControllerImmediateAndDelayedTimeouts() {
        var now = 500_000L
        val store = InMemoryStore()
        val repo = AppPreferencesRepository(store, clockMs = { now })
        repo.setupPin("2468")
        repo.setAutoLockTimeout(AutoLockTimeout.ONE_MINUTE)

        // Cold start with PIN enabled starts locked
        val controller = AppLockController(repo, clockMs = { now })
        assertTrue(controller.isLocked.value)

        controller.unlock()
        assertFalse(controller.isLocked.value)

        // Background for 30s (< 1 min) -> stays unlocked
        controller.onAppBackgrounded()
        now += 30_000L
        controller.onAppForegrounded()
        assertFalse(controller.isLocked.value)

        // Background for 61s (>= 1 min) -> locks automatically
        controller.onAppBackgrounded()
        now += 61_000L
        controller.onAppForegrounded()
        assertTrue(controller.isLocked.value)

        // Immediate mode locks right away even after 0ms
        controller.unlock()
        repo.setAutoLockTimeout(AutoLockTimeout.IMMEDIATE)
        controller.onAppBackgrounded()
        controller.onAppForegrounded()
        assertTrue(controller.isLocked.value)
    }
}
