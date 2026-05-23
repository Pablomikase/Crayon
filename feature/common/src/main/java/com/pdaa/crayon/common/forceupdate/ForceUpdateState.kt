package com.pdaa.crayon.common.forceupdate

sealed interface ForceUpdateState {
    data object Idle : ForceUpdateState

    data object Loading : ForceUpdateState

    data object NotRequired : ForceUpdateState

    data object Required : ForceUpdateState

    data object Skipped : ForceUpdateState
}
