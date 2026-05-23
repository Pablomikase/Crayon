package com.pdaa.crayon.sync.storage

import android.content.Context
import android.content.SharedPreferences
import com.pdaa.crayon.BuildConfig
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Covers the contract that protects users from the stale-thumbnail incident:
 *
 *  - migration runs at most once per APK versionCode
 *  - purge() wipes the on-disk thumbnail cache when called
 *  - markComplete() only persists the flag after a successful run
 *
 * The Coil cache side-effect is intentionally not asserted: it depends on the
 * Coil singleton, which is awkward to stub in pure-JVM tests, and the migration
 * already swallows failures defensively.
 */
class ThumbnailCacheMigrationTest {
    private lateinit var context: Context
    private lateinit var prefs: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor
    private lateinit var fileStorage: FileStorage
    private lateinit var migration: ThumbnailCacheMigration

    private val storedVersionSlot = mutableMapOf<String, Int>()

    @Before
    fun setUp() {
        context = mockk(relaxed = true)
        prefs = mockk(relaxed = true)
        editor = mockk(relaxed = true)
        fileStorage = mockk(relaxed = true)

        every { context.getSharedPreferences(any(), any()) } returns prefs
        every { prefs.getInt(any(), any()) } answers {
            val key = firstArg<String>()
            val default = secondArg<Int>()
            storedVersionSlot[key] ?: default
        }
        every { prefs.edit() } returns editor
        every { editor.putInt(any(), any()) } answers {
            val key = firstArg<String>()
            val value = secondArg<Int>()
            storedVersionSlot[key] = value
            editor
        }
        every { editor.apply() } answers { /* no-op */ }

        migration =
            ThumbnailCacheMigration(
                context,
                fileStorage,
                imageCacheClearer = ThumbnailCacheMigration.ImageCacheClearer { /* no-op for tests */ },
            )
    }

    @Test
    fun `isPending returns true on first run when no flag is stored`() {
        // SharedPreferences default returns 0; current versionCode is always > 0
        assertTrue(migration.isPending())
    }

    @Test
    fun `isPending returns false once the current versionCode is recorded`() {
        storedVersionSlot[KEY_LAST_RUN_VERSION] = BuildConfig.VERSION_CODE
        assertFalse(migration.isPending())
    }

    @Test
    fun `isPending stays true after a stale versionCode is recorded`() {
        // Simulates a previous APK that ran the migration: flag is set but to
        // a lower versionCode than the currently installed APK.
        storedVersionSlot[KEY_LAST_RUN_VERSION] = BuildConfig.VERSION_CODE - 1
        assertTrue(migration.isPending())
    }

    @Test
    fun `purge wipes the thumbnail cache directory`() {
        every { fileStorage.clearAllThumbnails() } returns true

        migration.purge()

        verify(exactly = 1) { fileStorage.clearAllThumbnails() }
    }

    @Test
    fun `purge tolerates a clearAllThumbnails failure without throwing`() {
        every { fileStorage.clearAllThumbnails() } returns false

        // Should not throw — a partial purge is still better than a hard crash
        // during sync. The migration logs and moves on.
        migration.purge()

        verify(exactly = 1) { fileStorage.clearAllThumbnails() }
    }

    @Test
    fun `markComplete records the current versionCode`() {
        migration.markComplete()

        assertEquals(BuildConfig.VERSION_CODE, storedVersionSlot[KEY_LAST_RUN_VERSION])
    }

    @Test
    fun `pending-purge-markComplete sequence flips isPending to false`() {
        assertTrue("starts pending", migration.isPending())

        every { fileStorage.clearAllThumbnails() } returns true
        migration.purge()
        migration.markComplete()

        assertFalse("no longer pending once committed", migration.isPending())
    }

    companion object {
        // Mirrors the private constant in the production class. Keeping a
        // literal copy here is intentional: if production code renames the
        // key, this test breaks and forces us to think about migration of
        // existing devices' SharedPreferences entries.
        private const val KEY_LAST_RUN_VERSION = "thumbnail_cache_last_run_version"
    }
}
