package com.pdaa.crayon.domain.sync.entity

enum class SyncStatus {
    NOT_SYNCED,      // Remote drawing not downloaded yet
    DOWNLOADING,     // Currently downloading
    SYNCED,          // Downloaded and verified
    FAILED,          // Download/verification failed
    LOCAL_ONLY       // Hardcoded local drawing (never synced)
}
