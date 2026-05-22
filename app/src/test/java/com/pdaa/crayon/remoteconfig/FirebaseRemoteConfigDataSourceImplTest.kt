package com.pdaa.crayon.remoteconfig

import com.google.android.gms.tasks.Tasks
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class FirebaseRemoteConfigDataSourceImplTest {

    private val remoteConfig: FirebaseRemoteConfig = mockk()
    private val dataSource = FirebaseRemoteConfigDataSourceImpl(remoteConfig)

    @Test
    fun `fetchAndActivate returns true on Task success`() = runTest {
        every { remoteConfig.fetchAndActivate() } returns Tasks.forResult(true)

        val result = dataSource.fetchAndActivate()

        assertTrue(result)
    }

    @Test
    fun `fetchAndActivate returns false when Task succeeds with false (no new fetch)`() = runTest {
        every { remoteConfig.fetchAndActivate() } returns Tasks.forResult(false)

        val result = dataSource.fetchAndActivate()

        assertFalse(result)
    }

    @Test
    fun `fetchAndActivate returns false and swallows exception on Task failure`() = runTest {
        every { remoteConfig.fetchAndActivate() } returns Tasks.forException(IOException("offline"))

        val result = dataSource.fetchAndActivate()

        assertFalse(result)
    }

    @Test
    fun `getLong delegates to FirebaseRemoteConfig`() {
        every { remoteConfig.getLong(RemoteConfigKeys.MIN_REQUIRED_VERSION_CODE) } returns 99L

        val result = dataSource.getLong(RemoteConfigKeys.MIN_REQUIRED_VERSION_CODE)

        assertEquals(99L, result)
        verify(exactly = 1) { remoteConfig.getLong(RemoteConfigKeys.MIN_REQUIRED_VERSION_CODE) }
    }
}
