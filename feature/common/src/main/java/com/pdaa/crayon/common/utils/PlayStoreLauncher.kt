package com.pdaa.crayon.common.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import timber.log.Timber

object PlayStoreLauncher {
    private const val MARKET_URI_TEMPLATE = "market://details?id=%s"
    private const val WEB_URI_TEMPLATE = "https://play.google.com/store/apps/details?id=%s"

    fun open(context: Context, packageName: String) {
        val marketIntent =
            Intent(
                Intent.ACTION_VIEW,
                MARKET_URI_TEMPLATE.format(packageName).toUri(),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

        try {
            context.startActivity(marketIntent)
        } catch (_: ActivityNotFoundException) {
            Timber.w("Play Store app not available — falling back to web URL")
            val webIntent =
                Intent(
                    Intent.ACTION_VIEW,
                    WEB_URI_TEMPLATE.format(packageName).toUri(),
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            context.startActivity(webIntent)
        }
    }
}
