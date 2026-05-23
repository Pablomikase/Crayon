package com.pdaa.crayon.common.forceupdate

import app.cash.turbine.test
import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.remoteconfig.ForceUpdateConfig
import com.pdaa.crayon.remoteconfig.RemoteConfigRepository
import io.mockk.coEvery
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
import org.junit.Before
import org.junit.Test

@ExperimentalCoroutinesApi
class ForceUpdateViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var repository: RemoteConfigRepository
    private lateinit var analytics: AnalyticsManager

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        analytics = mockk(relaxed = true)
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `emits Required and logs analytics when currentVersion is below min`() = runTest {
        coEvery { repository.loadForceUpdateConfig() } returns ForceUpdateConfig(50L)

        val viewModel =
            ForceUpdateViewModel(
                repository = repository,
                currentVersionCode = 19L,
                analytics = analytics,
            )

        viewModel.state.test {
            // Init kicks off the coroutine; with UnconfinedTestDispatcher it completes immediately.
            // We assert the final state.
            val finalState = expectMostRecentItem()
            assert(finalState is ForceUpdateState.Required) {
                "expected Required, got $finalState"
            }
            cancelAndIgnoreRemainingEvents()
        }

        verify(exactly = 1) {
            analytics.logForceUpdateShown(
                currentVersionCode = 19L,
                minRequiredVersionCode = 50L,
            )
        }
    }

    @Test
    fun `emits NotRequired when currentVersion equals min`() = runTest {
        coEvery { repository.loadForceUpdateConfig() } returns ForceUpdateConfig(19L)

        val viewModel =
            ForceUpdateViewModel(
                repository = repository,
                currentVersionCode = 19L,
                analytics = analytics,
            )

        viewModel.state.test {
            val finalState = expectMostRecentItem()
            assert(finalState is ForceUpdateState.NotRequired) {
                "expected NotRequired, got $finalState"
            }
            cancelAndIgnoreRemainingEvents()
        }

        verify(exactly = 0) { analytics.logForceUpdateShown(any(), any()) }
    }

    @Test
    fun `emits NotRequired when currentVersion is above min`() = runTest {
        coEvery { repository.loadForceUpdateConfig() } returns ForceUpdateConfig(10L)

        val viewModel =
            ForceUpdateViewModel(
                repository = repository,
                currentVersionCode = 19L,
                analytics = analytics,
            )

        viewModel.state.test {
            val finalState = expectMostRecentItem()
            assert(finalState is ForceUpdateState.NotRequired) {
                "expected NotRequired, got $finalState"
            }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `emits Skipped when repository returns null (offline first launch)`() = runTest {
        coEvery { repository.loadForceUpdateConfig() } returns null

        val viewModel =
            ForceUpdateViewModel(
                repository = repository,
                currentVersionCode = 19L,
                analytics = analytics,
            )

        viewModel.state.test {
            val finalState = expectMostRecentItem()
            assert(finalState is ForceUpdateState.Skipped) {
                "expected Skipped, got $finalState"
            }
            cancelAndIgnoreRemainingEvents()
        }

        verify(exactly = 0) { analytics.logForceUpdateShown(any(), any()) }
    }

    @Test
    fun `onUpdateClicked logs analytics event`() = runTest {
        coEvery { repository.loadForceUpdateConfig() } returns ForceUpdateConfig(50L)

        val viewModel =
            ForceUpdateViewModel(
                repository = repository,
                currentVersionCode = 19L,
                analytics = analytics,
            )

        viewModel.onUpdateClicked()

        verify(exactly = 1) { analytics.logForceUpdateClicked() }
    }
}
