package com.pdaa.crayon.database.repository

import com.pdaa.crayon.data.DrawingCatalogRepository
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.data.RemoteDrawingChecksum
import com.pdaa.crayon.database.CrayonDAO
import com.pdaa.crayon.database.models.asDBModel
import com.pdaa.crayon.database.models.asDomainModel
import com.pdaa.crayon.database.models.asUIModel
import com.pdaa.crayon.domain.sync.entity.DrawingCategory
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.DrawingUI
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeout
import timber.log.Timber
import kotlin.time.Duration.Companion.seconds

class DrawingLocalRepositoryImpl(
    private val crayonDAO: CrayonDAO,
    private val catalogRepository: DrawingCatalogRepository
): DrawingLocalDataSource {
    override fun getAllDrawings(): Flow<List<DrawingUI>> {
        // Simply emit all drawings from database (local + remote)
        // The Flow will automatically emit updates when database changes
        return crayonDAO.getDrawings().map { drawingList ->
            drawingList.mapIndexed { index, drawingDB ->
                drawingDB.asUIModel(isSelected = index == 0)
            }
        }
    }

    override suspend fun saveDrawing(drawing: Drawing) {
        val drawingDB = drawing.asDBModel()
        crayonDAO.saveDrawing(drawingDB)
    }

    override suspend fun saveDrawings(drawings: List<Drawing>) {
        val drawingsDB = drawings.map { it.asDBModel() }
        crayonDAO.upsertDrawings(drawingsDB)
    }

    override suspend fun getAllRemoteDrawingIds(): Set<String> {
        return try {
            // Use new non-blocking query instead of Flow.first()
            crayonDAO.getRemoteDrawingIds().toSet()
        } catch (e: Exception) {
            Timber.e(e, "Error fetching remote drawing IDs, returning empty set")
            emptySet()
        }
    }

    override suspend fun getRemoteDrawingChecksums(): Map<String, RemoteDrawingChecksum> {
        return try {
            crayonDAO.getRemoteDrawingChecksums().associate {
                it.drawingId to RemoteDrawingChecksum(checksum = it.checksum, category = it.category)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error fetching remote drawing checksums, returning empty map")
            emptyMap()
        }
    }

    override suspend fun deleteRemoteDrawings(drawingIds: List<String>) {
        if (drawingIds.isEmpty()) return
        try {
            val removed = crayonDAO.deleteRemoteDrawingsByIds(drawingIds)
            Timber.d("Removed $removed orphan remote drawings: $drawingIds")
        } catch (e: Exception) {
            Timber.e(e, "Failed to delete orphan remote drawings: $drawingIds")
        }
    }

    override fun getDrawingsByCategory(category: String): Flow<List<DrawingUI>> {
        return crayonDAO.getDrawings().map { drawingList ->
            drawingList
                .filter { it.category == category }
                .mapIndexed { index, drawingDB ->
                    drawingDB.asUIModel(isSelected = index == 0)
                }
        }
    }

    override suspend fun saveCategories(categories: List<DrawingCategory>) {
        val categoriesDB = categories.map { it.asDBModel() }
        crayonDAO.upsertCategories(categoriesDB)
    }

    override fun getCategories(): Flow<List<DrawingCategory>> {
        return crayonDAO.getCategories().map { categoryDBs ->
            categoryDBs.map { it.asDomainModel() }
        }
    }
}