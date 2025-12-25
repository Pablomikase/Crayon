package com.pdaa.crayon.domain.sync.entity

data class DrawingManifest(
    val version: Int,                      // 14
    val lastUpdated: String,               // "2025-12-22T21:45:56.996840"
    val minAppVersion: String,             // "1.0.0"
    val categories: List<DrawingCategory>,
    val drawings: List<RemoteDrawing>
)
