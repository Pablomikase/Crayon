package com.pdaa.crayon.remoteconfig

interface RemoteConfigRepository {
    suspend fun loadForceUpdateConfig(): ForceUpdateConfig?

    /**
     * Minimum drawing-manifest version every client should be on. Returns the
     * default (0) when offline / never fetched, so callers can treat 0 as
     * "no minimum enforced".
     */
    suspend fun loadMinManifestVersion(): Long
}
