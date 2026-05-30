package com.pdaa.crayon.remoteconfig

object RemoteConfigKeys {
    const val MIN_REQUIRED_VERSION_CODE = "min_required_version_code"
    const val DEFAULT_MIN_VERSION_CODE = 0L

    // Minimum drawing-manifest (content) version every client must reach. When
    // the local manifest version is below this, sync is forced even if the
    // remote manifest number hasn't advanced — a server-side lever to force a
    // content refresh independent of FCM.
    const val MIN_MANIFEST_VERSION = "min_manifest_version"
    const val DEFAULT_MIN_MANIFEST_VERSION = 0L
}
