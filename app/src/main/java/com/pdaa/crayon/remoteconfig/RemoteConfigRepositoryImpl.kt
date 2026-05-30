package com.pdaa.crayon.remoteconfig

class RemoteConfigRepositoryImpl(private val dataSource: RemoteConfigDataSource) : RemoteConfigRepository {
    override suspend fun loadForceUpdateConfig(): ForceUpdateConfig? {
        val activated = dataSource.fetchAndActivate()
        val raw = dataSource.getLong(RemoteConfigKeys.MIN_REQUIRED_VERSION_CODE)

        return if (!activated && raw == RemoteConfigKeys.DEFAULT_MIN_VERSION_CODE) {
            null
        } else {
            ForceUpdateConfig(minRequiredVersionCode = raw)
        }
    }

    override suspend fun loadMinManifestVersion(): Long {
        // fetchAndActivate already swallows offline errors; getLong falls back to
        // the registered default (0), so this is always safe to read.
        dataSource.fetchAndActivate()
        return dataSource.getLong(RemoteConfigKeys.MIN_MANIFEST_VERSION)
    }
}
