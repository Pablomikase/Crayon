package com.pdaa.crayon.sync.storage

import android.content.Context
import java.io.File

/**
 * Manages file paths and storage for downloaded drawings and thumbnails.
 * All files are stored in the app's internal storage for privacy.
 *
 * Directory structure:
 * /data/data/com.pdaa.crayon/files/
 *   └── drawings/
 *       ├── animals/
 *       │   ├── horse.svg
 *       │   └── cat.svg
 *       └── shapes/
 *           └── circle.svg
 *   └── thumbnails/
 *       ├── animals/
 *       │   ├── horse.png
 *       │   └── cat.png
 *       └── shapes/
 *           └── circle.png
 */
class FileStorage(private val context: Context) {

    private val drawingsDir: File
        get() = File(context.filesDir, "drawings").apply { mkdirs() }

    private val thumbnailsDir: File
        get() = File(context.filesDir, "thumbnails").apply { mkdirs() }

    /**
     * Gets the local file path for a drawing SVG.
     * Creates the category directory if it doesn't exist.
     *
     * @param drawingId Unique drawing ID (e.g., "animals_horse")
     * @param category Drawing category (e.g., "animals", "shapes")
     * @return File object pointing to the SVG file location
     */
    fun getDrawingFile(drawingId: String, category: String): File {
        val categoryDir = File(drawingsDir, category).apply { mkdirs() }
        // Extract filename from ID: "animals_horse" → "horse.svg"
        val filename = drawingId.substringAfter("${category}_") + ".svg"
        return File(categoryDir, filename)
    }

    /**
     * Gets the local file path for a drawing thumbnail.
     * Creates the category directory if it doesn't exist.
     *
     * @param drawingId Unique drawing ID (e.g., "animals_horse")
     * @param category Drawing category (e.g., "animals", "shapes")
     * @return File object pointing to the thumbnail file location
     */
    fun getThumbnailFile(drawingId: String, category: String): File {
        val categoryDir = File(thumbnailsDir, category).apply { mkdirs() }
        // Extract filename from ID: "animals_horse" → "horse.png"
        val filename = drawingId.substringAfter("${category}_") + ".png"
        return File(categoryDir, filename)
    }

    /**
     * Checks if a drawing SVG file exists locally.
     *
     * @param drawingId Unique drawing ID
     * @param category Drawing category
     * @return true if the file exists and is not empty
     */
    fun drawingExists(drawingId: String, category: String): Boolean {
        val file = getDrawingFile(drawingId, category)
        return file.exists() && file.length() > 0
    }

    /**
     * Checks if a thumbnail file exists locally.
     *
     * @param drawingId Unique drawing ID
     * @param category Drawing category
     * @return true if the file exists and is not empty
     */
    fun thumbnailExists(drawingId: String, category: String): Boolean {
        val file = getThumbnailFile(drawingId, category)
        return file.exists() && file.length() > 0
    }

    /**
     * Deletes a drawing file and its thumbnail.
     * Used for cleaning up corrupted or outdated files.
     *
     * @param drawingId Unique drawing ID
     * @param category Drawing category
     * @return true if both files were deleted or didn't exist
     */
    fun deleteDrawing(drawingId: String, category: String): Boolean {
        val drawingFile = getDrawingFile(drawingId, category)
        val thumbnailFile = getThumbnailFile(drawingId, category)

        val drawingDeleted = !drawingFile.exists() || drawingFile.delete()
        val thumbnailDeleted = !thumbnailFile.exists() || thumbnailFile.delete()

        return drawingDeleted && thumbnailDeleted
    }

    /**
     * Deletes only the SVG file for a drawing, leaving its thumbnail intact.
     * Used when an SVG download fails validation: the on-disk thumbnail was
     * downloaded by a separate, successful pipeline and may still be the
     * correct asset for the dashboard, so removing it punishes the cell for
     * a problem that only affects the painting screen.
     */
    fun deleteDrawingSvg(drawingId: String, category: String): Boolean {
        val drawingFile = getDrawingFile(drawingId, category)
        return !drawingFile.exists() || drawingFile.delete()
    }

    /**
     * Gets the total size of all downloaded drawings in bytes.
     *
     * @return Total size in bytes
     */
    fun getTotalStorageUsed(): Long {
        return (drawingsDir.walkTopDown().filter { it.isFile }.sumOf { it.length() } +
                thumbnailsDir.walkTopDown().filter { it.isFile }.sumOf { it.length() })
    }

    /**
     * Clears all downloaded drawings and thumbnails.
     * Use with caution - this will delete all remote drawings.
     *
     * @return true if all files were deleted successfully
     */
    fun clearAllDownloads(): Boolean {
        return drawingsDir.deleteRecursively() && thumbnailsDir.deleteRecursively()
    }

    /**
     * Clears every cached thumbnail. Used by the one-time migration that
     * recovers users stuck with stale thumbnail bytes after a backend
     * content swap under the same drawing id.
     */
    fun clearAllThumbnails(): Boolean = thumbnailsDir.deleteRecursively()
}
