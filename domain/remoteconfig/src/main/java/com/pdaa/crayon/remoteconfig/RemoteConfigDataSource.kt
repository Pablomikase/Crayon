package com.pdaa.crayon.remoteconfig

interface RemoteConfigDataSource {
    suspend fun fetchAndActivate(): Boolean

    fun getLong(key: String): Long
}
