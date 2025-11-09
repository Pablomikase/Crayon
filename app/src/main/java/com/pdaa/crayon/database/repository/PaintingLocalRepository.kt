package com.pdaa.crayon.database.repository

import android.content.Context
import android.util.Log
import com.pdaa.crayon.data.PaintingDataSource
import com.pdaa.crayon.database.CrayonDAO
import com.pdaa.crayon.database.models.asDBModel
import com.pdaa.crayon.database.models.asUIModel
import com.pdaa.crayon.entity.PaintingUI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

class PaintingLocalRepository(
    private val crayonDAO: CrayonDAO,
    private val context: Context
): PaintingDataSource {

    override fun getAllPaintings(): Flow<List<PaintingUI>> {
        return crayonDAO.getPaintings().map { myList -> myList.map { it.asUIModel() } }
    }

    override suspend fun getPaintingById(paintingId: String): PaintingUI? {
        return withContext(Dispatchers.IO) {
            crayonDAO.getPaintingById(paintingId)?.asUIModel()
        }
    }

    override suspend fun savePainting(painting: PaintingUI) {
        crayonDAO.savePainting(painting.asDBModel())
    }

    override suspend fun deletePainting(paintingId: String) {
        withContext(Dispatchers.IO) {
            try {
                // Get painting info first
                val painting = crayonDAO.getPaintingById(paintingId) ?: return@withContext

                // Delete files
                try {
                    File(painting.fullImagePath).delete()
                    if (painting.thumbnailPath.isNotEmpty()) {
                        File(painting.thumbnailPath).delete()
                    }
                    painting.vectorDataPath?.let { File(it).delete() }
                } catch (e: Exception) {
                    Log.e(TAG, "Error deleting files for painting $paintingId", e)
                }

                // Delete from database
                crayonDAO.hardDeletePainting(paintingId)
            } catch (e: Exception) {
                Log.e(TAG, "Error deleting painting $paintingId", e)
                throw e
            }
        }
    }

    override suspend fun deletePaintings(paintingIds: List<String>) {
        withContext(Dispatchers.IO) {
            paintingIds.forEach { paintingId ->
                try {
                    deletePainting(paintingId)
                } catch (e: Exception) {
                    Log.e(TAG, "Error deleting painting $paintingId in batch", e)
                }
            }
        }
    }

    override suspend fun cleanupOldDeletedPaintings(olderThanDays: Int): Int {
        return withContext(Dispatchers.IO) {
            val cutoffTime = System.currentTimeMillis() - (olderThanDays * 24 * 60 * 60 * 1000L)
            crayonDAO.cleanupDeletedPaintings(cutoffTime)
        }
    }

    companion object {
        private const val TAG = "PaintingLocalRepository"
    }
}