package com.pdaa.crayon.remoteconfig

interface RemoteConfigRepository {
    suspend fun loadForceUpdateConfig(): ForceUpdateConfig?
}
