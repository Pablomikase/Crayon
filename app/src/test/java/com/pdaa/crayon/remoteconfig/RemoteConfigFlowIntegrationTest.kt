package com.pdaa.crayon.remoteconfig

import app.cash.turbine.test
import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.common.forceupdate.ForceUpdateState
import com.pdaa.crayon.common.forceupdate.ForceUpdateViewModel
import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Integration tests for the full force-update data flow:
 * RemoteConfigDataSource (fake) -> RemoteConfigRepositoryImpl (real) ->
 * ForceUpdateViewModel (real) -> StateFlow<ForceUpdateState>.
 *
 * The Firebase boundary is replaced by [FakeRemoteConfigDataSource] so we can simulate
 * online/offline + cached states without network.
 */
@ExperimentalCoroutinesApi
class RemoteConfigFlowIntegrationTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var analytics: AnalyticsManager

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        analytics = mockk(relaxed = true)
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `online flow with min above current shows Required`() = runTest {
        val fake = FakeRemoteConfigDataSource(fetchSucceeds = true, remoteValue = 99L)
        val viewModel = buildViewModel(fake, currentVersionCode = 19L)

        viewModel.state.test {
            assertTrue(expectMostRecentItem() is ForceUpdateState.Required)
            cancelAndIgnoreRemainingEvents()
        }

        verify(exactly = 1) {
            analytics.logForceUpdateShown(currentVersionCode = 19L, minRequiredVersionCode = 99L)
        }
    }

    @Test
    fun `online flow with min below current shows NotRequired`() = runTest {
        val fake = FakeRemoteConfigDataSource(fetchSucceeds = true, remoteValue = 5L)
        val viewModel = buildViewModel(fake, currentVersionCode = 19L)

        viewModel.state.test {
            assertTrue(expectMostRecentItem() is ForceUpdateState.NotRequired)
            cancelAndIgnoreRemainingEvents()
        }

        verify(exactly = 0) { analytics.logForceUpdateShown(any(), any()) }
    }

    @Test
    fun `offline first-launch shows Skipped`() = runTest {
        val fake = FakeRemoteConfigDataSource(fetchSucceeds = false, remoteValue = 0L)
        val viewModel = buildViewModel(fake, currentVersionCode = 19L)

        viewModel.state.test {
            assertTrue(expectMostRecentItem() is ForceUpdateState.Skipped)
            cancelAndIgnoreRemainingEvents()
        }

        verify(exactly = 0) { analytics.logForceUpdateShown(any(), any()) }
    }

    @Test
    fun `offline with cached non-zero value still enforces update`() = runTest {
        // Simulates a device that was previously online and received minVersion=99,
        // now offline (fetch fails) but Firebase RC's cache still returns 99.
        val fake = FakeRemoteConfigDataSource(fetchSucceeds = false, remoteValue = 99L)
        val viewModel = buildViewModel(fake, currentVersionCode = 19L)

        viewModel.state.test {
            assertTrue(expectMostRecentItem() is ForceUpdateState.Required)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `remote config change between launches updates decision`() = runTest {
        val fake = FakeRemoteConfigDataSource(fetchSucceeds = true, remoteValue = 5L)
        val firstVm = buildViewModel(fake, currentVersionCode = 19L)

        firstVm.state.test {
            assertTrue(expectMostRecentItem() is ForceUpdateState.NotRequired)
            cancelAndIgnoreRemainingEvents()
        }

        fake.setRemoteValue(99L)
        val secondVm = buildViewModel(fake, currentVersionCode = 19L)

        secondVm.state.test {
            assertTrue(expectMostRecentItem() is ForceUpdateState.Required)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun buildViewModel(
        dataSource: RemoteConfigDataSource,
        currentVersionCode: Long,
    ): ForceUpdateViewModel {
        val repository = RemoteConfigRepositoryImpl(dataSource)
        return ForceUpdateViewModel(
            repository = repository,
            currentVersionCode = currentVersionCode,
            analytics = analytics,
        )
    }
}

/**
 * In-memory fake replacing Firebase Remote Config for integration tests.
 *
 * @param fetchSucceeds whether [fetchAndActivate] reports a successful fetch.
 * @param remoteValue the value [getLong] returns for [RemoteConfigKeys.MIN_REQUIRED_VERSION_CODE].
 */
private class FakeRemoteConfigDataSource(
    private val fetchSucceeds: Boolean,
    private var remoteValue: Long,
) : RemoteConfigDataSource {

    fun setRemoteValue(newValue: Long) {
        remoteValue = newValue
    }

    override suspend fun fetchAndActivate(): Boolean = fetchSucceeds

    override fun getLong(key: String): Long = when (key) {
        RemoteConfigKeys.MIN_REQUIRED_VERSION_CODE -> remoteValue
        else -> 0L
    }
}
