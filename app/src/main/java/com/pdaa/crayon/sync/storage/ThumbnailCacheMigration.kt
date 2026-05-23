package com.pdaa.crayon.sync.storage

import android.content.Context
import coil.Coil
import coil.annotation.ExperimentalCoilApi
import com.pdaa.crayon.BuildConfig
import timber.log.Timber

/**
 * One-time migration that wipes every cached remote thumbnail the first time
 * each new APK runs.
 *
 * Why this exists: until the fix that compares manifest checksum against the
 * stored one (DrawingSyncManagerImpl), users could end up with the new
 * checksum recorded in the DB but the old bytes still on disk under the same
 * filename. The checksum-based purge only triggers on the *next* content
 * change, so existing victims of the stale-cache bug would never recover on
 * their own. This migration clears the slate once per APK upgrade so the
 * forward-looking logic has a clean baseline.
 *
 * The pending/purge/markComplete split is intentional: callers purge before
 * the sync attempts to repopulate, but only mark complete after a successful
 * sync. If the sync fails halfway, the next launch retries the migration
 * instead of leaving the user with an empty cache.
 */
class ThumbnailCacheMigration(
    private val context: Context,
    private val fileStorage: FileStorage,
    // Indirection so unit tests can pass a no-op instead of touching the Coil
    // singleton, which can't initialize in pure-JVM tests.
    private val imageCacheClearer: ImageCacheClearer = CoilImageCacheClearer,
) {
    fun interface ImageCacheClearer {
        fun clear(context: Context)
    }

    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun isPending(): Boolean {
        val lastRun = prefs.getInt(KEY_LAST_RUN_VERSION, 0)
        return lastRun < BuildConfig.VERSION_CODE
    }

    fun purge() {
        Timber.i("ThumbnailCacheMigration: purging thumbnail cache")
        val cleared = fileStorage.clearAllThumbnails()
        if (!cleared) {
            Timber.w("ThumbnailCacheMigration: thumbnail dir purge reported failure")
        }
        try {
            imageCacheClearer.clear(context)
        } catch (e: Exception) {
            Timber.w(e, "ThumbnailCacheMigration: image cache clear failed (non-fatal)")
        }
    }

    fun markComplete() {
        prefs
            .edit()
            .putInt(KEY_LAST_RUN_VERSION, BuildConfig.VERSION_CODE)
            .apply()
        Timber.d(
            "ThumbnailCacheMigration: marked complete for versionCode " +
                BuildConfig.VERSION_CODE,
        )
    }

    companion object {
        private const val PREFS_NAME = "crayon_cache_migration"
        private const val KEY_LAST_RUN_VERSION = "thumbnail_cache_last_run_version"
    }
}

/**
 * Production strategy: also wipe Coil's memory + disk image caches alongside
 * the on-disk thumbnail purge. Coil keys its disk cache by source URL, so
 * when the manifest URL stays the same but the bytes at that URL change (the
 * original incident), Coil happily serves the previously-cached image until
 * evicted. Clearing here closes that loop for the migration's one-shot
 * recovery.
 */
internal object CoilImageCacheClearer : ThumbnailCacheMigration.ImageCacheClearer {
    @OptIn(ExperimentalCoilApi::class)
    override fun clear(context: Context) {
        val loader = Coil.imageLoader(context)
        loader.memoryCache?.clear()
        loader.diskCache?.clear()
        Timber.d("ThumbnailCacheMigration: cleared Coil memory + disk caches")
    }
}
