package com.pdaa.crayon.di

import com.pdaa.crayon.common.analytics.AnalyticsManager
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/**
 * Koin module for analytics layer dependencies.
 * Provides AnalyticsManager as a singleton for Firebase Analytics integration.
 */
val analyticsModule =
    module {

        /**
         * Provides singleton AnalyticsManager instance.
         *
         * AnalyticsManager wraps FirebaseAnalytics and provides:
         * - Type-safe event logging methods
         * - Automatic parameter validation
         * - Debug logging in DEBUG builds
         * - Centralized analytics configuration
         */
        single {
            AnalyticsManager(androidContext())
        }
    }
