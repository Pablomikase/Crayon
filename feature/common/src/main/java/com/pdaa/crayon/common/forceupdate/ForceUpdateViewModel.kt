package com.pdaa.crayon.common.forceupdate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.remoteconfig.RemoteConfigRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ForceUpdateViewModel(
    private val repository: RemoteConfigRepository,
    private val currentVersionCode: Long,
    private val analytics: AnalyticsManager,
) : ViewModel() {
    private val _state = MutableStateFlow<ForceUpdateState>(ForceUpdateState.Idle)
    val state: StateFlow<ForceUpdateState> = _state.asStateFlow()

    init {
        checkForceUpdate()
    }

    private fun checkForceUpdate() {
        viewModelScope.launch {
            _state.value = ForceUpdateState.Loading
            val config = repository.loadForceUpdateConfig()
            _state.value =
                when {
                    config == null -> ForceUpdateState.Skipped
                    currentVersionCode < config.minRequiredVersionCode -> {
                        analytics.logForceUpdateShown(
                            currentVersionCode = currentVersionCode,
                            minRequiredVersionCode = config.minRequiredVersionCode,
                        )
                        ForceUpdateState.Required
                    }
                    else -> ForceUpdateState.NotRequired
                }
        }
    }

    fun onUpdateClicked() {
        analytics.logForceUpdateClicked()
    }
}
