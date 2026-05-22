package com.pdaa.crayon.remoteconfig

import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RemoteConfigRepositoryImplTest {

    private val dataSource: RemoteConfigDataSource = mockk()
    private val repository = RemoteConfigRepositoryImpl(dataSource)

    @Test
    fun `loadForceUpdateConfig returns null when fetch failed and value is default 0`() = runTest {
        coEvery { dataSource.fetchAndActivate() } returns false
        every { dataSource.getLong(RemoteConfigKeys.MIN_REQUIRED_VERSION_CODE) } returns 0L

        val result = repository.loadForceUpdateConfig()

        assertNull(result)
    }

    @Test
    fun `loadForceUpdateConfig returns config when fetch failed but cached value exists`() = runTest {
        coEvery { dataSource.fetchAndActivate() } returns false
        every { dataSource.getLong(RemoteConfigKeys.MIN_REQUIRED_VERSION_CODE) } returns 42L

        val result = repository.loadForceUpdateConfig()

        assertEquals(ForceUpdateConfig(minRequiredVersionCode = 42L), result)
    }

    @Test
    fun `loadForceUpdateConfig returns config when fetch succeeds with non-zero value`() = runTest {
        coEvery { dataSource.fetchAndActivate() } returns true
        every { dataSource.getLong(RemoteConfigKeys.MIN_REQUIRED_VERSION_CODE) } returns 20L

        val result = repository.loadForceUpdateConfig()

        assertEquals(ForceUpdateConfig(minRequiredVersionCode = 20L), result)
    }

    @Test
    fun `loadForceUpdateConfig returns config with zero when fetch succeeds with explicit zero`() = runTest {
        coEvery { dataSource.fetchAndActivate() } returns true
        every { dataSource.getLong(RemoteConfigKeys.MIN_REQUIRED_VERSION_CODE) } returns 0L

        val result = repository.loadForceUpdateConfig()

        assertEquals(ForceUpdateConfig(minRequiredVersionCode = 0L), result)
    }
}
