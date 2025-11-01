# Plan: Refactor Profundo del Sistema de Almacenamiento de Dibujos

**Fecha de creación**: 28 de Octubre, 2025
**Estimación total**: 36-47 horas
**Estado**: Planificación aprobada
**Prioridad del usuario**: Funcionalidad (borrar, editar, exportar)

---

## 🎯 Objetivos del Refactor

### Objetivo Principal
Transformar el sistema de almacenamiento actual en una solución robusta, escalable y con funcionalidad completa.

### Requisitos del Usuario
- ✅ **Privacidad**: Mantener almacenamiento privado dentro de la app
- ✅ **Funcionalidad completa**: Borrar, editar, exportar dibujos
- ✅ **Almacenamiento vectorial**: Permitir edición post-guardado
- ✅ **Base para cloud premium**: Preparar infraestructura para sync opcional
- ✅ **Performance**: Thumbnails, caché, lazy loading
- ✅ **Backup**: Preservar datos en cambios de dispositivo

---

## 📊 Análisis del Sistema Actual

### Problemas Críticos Identificados

#### 🔴 CRÍTICO #1: Memory Leak en Bitmap
**Ubicación**: `EditorViewModel.kt:237-277`
```kotlin
fun View.screenshot(bounds: Rect): ScreenshotImageResult {
    val screenshotBitmap = Bitmap.createBitmap(...)
    return ScreenshotImageResult.Success(screenshotBitmap)  // ❌ NUNCA SE RECICLA!
}
```
**Impacto**: OutOfMemoryError después de ~10 guardados en dispositivos con <2GB RAM

#### 🔴 CRÍTICO #2: Destructive Database Migration
**Ubicación**: `CrayonDataBase.kt:24`
```kotlin
.fallbackToDestructiveMigration(dropAllTables = true)  // ❌ BORRA TODO!
```
**Impacto**: Pérdida total de datos del usuario en cada actualización de versión

#### 🔴 CRÍTICO #3: No Hay Funcionalidad Delete
**Ubicación**: `CrayonDAO.kt` - Falta método `@Delete`
**Impacto**:
- Usuarios no pueden borrar dibujos
- Archivos huérfanos se acumulan
- Fuga de almacenamiento continua

#### 🟠 ALTA #4: No Hay Thumbnails
**Impacto**: Dashboard carga imágenes completas (5-10MB cada una) → scrolling lento

#### 🟠 ALTA #5: No Hay Sistema de Backup
**Impacto**: Dibujos se pierden al cambiar de dispositivo o reinstalar app

### Arquitectura Actual
```
Flujo de guardado:
1. Screenshot (View → Bitmap ~8MB)
2. Compress (Bitmap → PNG ByteArray ~5MB)
3. Save to disk (internal storage)
4. Save metadata (Room DB)

Storage:
- Archivos: /data/data/com.pdaa.crayon/files/UUID.png
- Base de datos: crayon.db (metadatos + path absoluto)
```

---

## 🏗️ Nueva Arquitectura Propuesta

### Modelo de Datos Mejorado

```kotlin
@Entity(
    tableName = "painting",
    indices = [
        Index(value = ["drawingName"]),
        Index(value = ["createdAt"]),
        Index(value = ["version"]),
        Index(value = ["parentId"])
    ]
)
data class PaintingDB(
    @PrimaryKey val id: String,                // UUID
    val name: String,                          // Filename base (UUID)
    val displayName: String,                   // User-visible name
    val thumbnailPath: String,                 // thumb_UUID.png
    val fullImagePath: String,                 // painting_UUID.png
    val vectorDataPath: String?,               // vector_UUID.json (editable)
    val version: Int,                          // Version number
    val parentId: String?,                     // Parent painting ID (for versions)
    val width: Int,
    val height: Int,
    val fileSize: Long,                        // For storage management
    val drawingName: String,                   // Category
    val createdAt: Long,
    val modifiedAt: Long,
    val syncStatus: String,                    // LOCAL_ONLY, SYNCED, PENDING
    val cloudUrl: String?,                     // Firebase URL (premium)
    val isDeleted: Boolean = false,            // Soft delete
    val deletedAt: Long? = null
)
```

### Estructura de Almacenamiento

```
/data/data/com.pdaa.crayon/files/
├── paintings/
│   ├── painting_<uuid>.png          (Full resolution preview)
│   └── thumb_<uuid>.png             (200x200 thumbnail)
├── vectors/
│   └── vector_<uuid>.json           (Editable path data)
├── cache/
│   └── temp_*.png                   (Temporary files)
└── exports/
    └── export_*.png                 (Pre-export staging)
```

### Nuevos Módulos de Servicio

```kotlin
// app/service/StorageService.kt
interface StorageService {
    suspend fun savePainting(bitmap: Bitmap, vectorData: SerializedDrawing?): Result<PaintingMetadata>
    suspend fun loadPainting(id: String): Result<PaintingData>
    suspend fun deletePainting(id: String): Result<Unit>
    suspend fun generateThumbnail(bitmap: Bitmap, maxSize: Int = 200): Bitmap
    suspend fun cleanupOrphanedFiles(): Result<Int>
}

// app/service/ExportService.kt
interface ExportService {
    suspend fun exportToGallery(paintingId: String): Result<Uri>
    suspend fun shareToOtherApps(paintingId: String): Result<Intent>
    suspend fun exportMultiple(paintingIds: List<String>): Result<List<Uri>>
}

// app/service/sync/SyncService.kt
interface SyncService {
    suspend fun syncPainting(paintingId: String): Result<SyncStatus>
    suspend fun syncAll(): Flow<SyncProgress>
    suspend fun isPremiumEnabled(): Boolean
}

// app/service/sync/LocalOnlySyncService.kt (default)
class LocalOnlySyncService : SyncService {
    override suspend fun isPremiumEnabled() = false
    // No-op implementations
}

// app/service/sync/FirebaseSyncService.kt (premium - future)
class FirebaseSyncService : SyncService {
    override suspend fun isPremiumEnabled() = true
    // Real cloud sync implementation
}
```

---

## 📋 Plan de Implementación Detallado

### **FASE 1: Arreglar Críticos** (4-6 horas) ⚠️ OBLIGATORIO

#### Tarea 1.1: Fix Memory Leak de Bitmap (2-3h)

**Archivos a modificar:**
- `feature/paintingcanvas/EditorViewModel.kt`

**Cambios:**
```kotlin
// ANTES (MALO):
fun View.screenshot(bounds: Rect): ScreenshotImageResult {
    val screenshotBitmap = Bitmap.createBitmap(...)
    // ... operations ...
    return ScreenshotImageResult.Success(screenshotBitmap)  // ❌ LEAK!
}

// DESPUÉS (BUENO):
fun View.screenshot(bounds: Rect): ScreenshotImageResult {
    var bitmap: Bitmap? = null
    try {
        bitmap = Bitmap.createBitmap(
            bounds.width.toInt(),
            bounds.height.toInt(),
            Bitmap.Config.ARGB_8888
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // PixelCopy logic...
        } else {
            val canvas = Canvas(bitmap)
            this.draw(canvas)
        }

        // Compress immediately to ByteArray
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
        val imageData = outputStream.toByteArray()

        return ScreenshotImageResult.Success(imageData)

    } catch (e: Exception) {
        return ScreenshotImageResult.Error(e)
    } finally {
        bitmap?.recycle()  // ✅ ALWAYS recycle!
    }
}

// Update sealed class:
sealed class ScreenshotImageResult {
    data class Success(val imageData: ByteArray) : ScreenshotImageResult()
    data class Error(val exception: Exception) : ScreenshotImageResult()
}
```

**Tests a crear:**
```kotlin
@Test
fun `screenshot recycles bitmap after success`() {
    // Verify bitmap.recycle() is called
}

@Test
fun `screenshot recycles bitmap after error`() {
    // Verify bitmap.recycle() is called even on exception
}
```

---

#### Tarea 1.2: Implementar Migraciones DB Seguras (1-2h)

**Archivos a modificar:**
- `app/database/CrayonDataBase.kt`
- Crear: `app/database/migrations/Migrations.kt`

**Cambios:**
```kotlin
// app/database/CrayonDataBase.kt
@Database(
    entities = [PaintingDB::class, DrawingDB::class],
    version = 3,  // Incrementar
    exportSchema = true
)
abstract class CrayonDataBase : RoomDatabase() {
    abstract fun crayonDAO(): CrayonDAO
}

// app/database/migrations/Migrations.kt
object DatabaseMigrations {

    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS drawing (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    name TEXT NOT NULL,
                    sourceId INTEGER NOT NULL,
                    isSelected INTEGER NOT NULL DEFAULT 0
                )
            """)
        }
    }

    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Add new columns to painting table
            database.execSQL("""
                ALTER TABLE painting ADD COLUMN displayName TEXT DEFAULT ''
            """)
            database.execSQL("""
                ALTER TABLE painting ADD COLUMN thumbnailPath TEXT DEFAULT ''
            """)
            database.execSQL("""
                ALTER TABLE painting ADD COLUMN vectorDataPath TEXT
            """)
            database.execSQL("""
                ALTER TABLE painting ADD COLUMN version INTEGER DEFAULT 1
            """)
            database.execSQL("""
                ALTER TABLE painting ADD COLUMN parentId TEXT
            """)
            database.execSQL("""
                ALTER TABLE painting ADD COLUMN fileSize INTEGER DEFAULT 0
            """)
            database.execSQL("""
                ALTER TABLE painting ADD COLUMN modifiedAt INTEGER DEFAULT 0
            """)
            database.execSQL("""
                ALTER TABLE painting ADD COLUMN syncStatus TEXT DEFAULT 'LOCAL_ONLY'
            """)
            database.execSQL("""
                ALTER TABLE painting ADD COLUMN cloudUrl TEXT
            """)

            // Create indices
            database.execSQL("""
                CREATE INDEX IF NOT EXISTS index_painting_version ON painting(version)
            """)
            database.execSQL("""
                CREATE INDEX IF NOT EXISTS index_painting_parentId ON painting(parentId)
            """)
        }
    }
}

// In getDataBase function:
fun getDataBase(context: Context): CrayonDataBase {
    synchronized(CrayonDataBase::class.java) {
        if (!::INSTANCE.isInitialized) {
            INSTANCE = Room.databaseBuilder(...)
                .addMigrations(
                    DatabaseMigrations.MIGRATION_1_2,
                    DatabaseMigrations.MIGRATION_2_3
                )
                // ❌ REMOVE: .fallbackToDestructiveMigration()
                .build()
        }
    }
    return INSTANCE
}
```

**Tests a crear:**
```kotlin
@Test
fun `migration from 1 to 2 adds drawing table`()

@Test
fun `migration from 2 to 3 adds new painting columns`()

@Test
fun `migration preserves existing painting data`()
```

---

#### Tarea 1.3: Añadir Funcionalidad Delete (1h)

**Archivos a modificar:**
- `domain/painting/data/PaintingDataSource.kt`
- `app/database/CrayonDAO.kt`
- `app/database/repository/PaintingLocalRepository.kt`

**Cambios:**
```kotlin
// domain/painting/data/PaintingDataSource.kt
interface PaintingDataSource {
    fun getAllPaintings(): Flow<List<PaintingUI>>
    suspend fun savePainting(painting: PaintingUI)
    suspend fun deletePainting(paintingId: String)  // ✅ NEW
    suspend fun deletePaintings(paintingIds: List<String>)  // ✅ NEW (batch)
}

// app/database/CrayonDAO.kt
@Dao
interface CrayonDAO {
    @Query("SELECT * FROM painting WHERE isDeleted = 0")
    fun getPaintings(): Flow<List<PaintingDB>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePainting(painting: PaintingDB)

    @Query("UPDATE painting SET isDeleted = 1, deletedAt = :timestamp WHERE id = :paintingId")
    suspend fun softDeletePainting(paintingId: String, timestamp: Long)  // ✅ NEW

    @Query("DELETE FROM painting WHERE id = :paintingId")
    suspend fun hardDeletePainting(paintingId: String)  // ✅ NEW

    @Query("DELETE FROM painting WHERE isDeleted = 1 AND deletedAt < :cutoffTime")
    suspend fun cleanupDeletedPaintings(cutoffTime: Long)  // ✅ NEW
}

// app/database/repository/PaintingLocalRepository.kt
class PaintingLocalRepository(
    private val crayonDAO: CrayonDAO,
    private val context: Context
) : PaintingDataSource {

    override suspend fun deletePainting(paintingId: String) {
        withContext(Dispatchers.IO) {
            // Get painting info first
            val painting = crayonDAO.getPaintingById(paintingId) ?: return@withContext

            // Delete files
            try {
                File(painting.fullImagePath).delete()
                File(painting.thumbnailPath).delete()
                painting.vectorDataPath?.let { File(it).delete() }
            } catch (e: Exception) {
                Log.e("PaintingRepo", "Error deleting files", e)
            }

            // Delete from database
            crayonDAO.hardDeletePainting(paintingId)
        }
    }

    override suspend fun deletePaintings(paintingIds: List<String>) {
        withContext(Dispatchers.IO) {
            paintingIds.forEach { deletePainting(it) }
        }
    }
}
```

**Tests a crear:**
```kotlin
@Test
fun `deletePainting removes file and database entry`()

@Test
fun `deletePainting handles missing files gracefully`()

@Test
fun `deletePaintings batch deletes multiple paintings`()
```

---

### **FASE 2: Storage Vectorial + Edición** (10-12 horas)

#### Tarea 2.1: Implementar Serialización de Paths (4-5h)

**Archivos a crear:**
- `domain/painting/serialization/PathSerializer.kt`
- `domain/painting/serialization/SerializedDrawing.kt`

**Implementación:**
```kotlin
// domain/painting/serialization/SerializedDrawing.kt
@Serializable
data class SerializedDrawing(
    val version: Int = 1,
    val width: Int,
    val height: Int,
    val drawingName: String,
    val objects: List<SerializedObject>,
    val createdAt: Long,
    val modifiedAt: Long
)

@Serializable
sealed class SerializedObject {
    @Serializable
    @SerialName("brush_path")
    data class BrushPath(
        val id: String,
        val points: List<SerializedPoint>,
        val color: String,  // ARGB hex: "#AARRGGBB"
        val thickness: Float,
        val blendMode: String
    ) : SerializedObject()

    @Serializable
    @SerialName("text")
    data class Text(
        val id: String,
        val content: String,
        val x: Float,
        val y: Float,
        val fontSize: Float,
        val color: String
    ) : SerializedObject()
}

@Serializable
data class SerializedPoint(
    val x: Float,
    val y: Float
)

// domain/painting/serialization/PathSerializer.kt
object PathSerializer {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun serialize(editorState: EditorState, drawingName: String): SerializedDrawing {
        return SerializedDrawing(
            version = 1,
            width = editorState.canvasWidth,
            height = editorState.canvasHeight,
            drawingName = drawingName,
            objects = editorState.drawingObjects.map { serializeObject(it) },
            createdAt = System.currentTimeMillis(),
            modifiedAt = System.currentTimeMillis()
        )
    }

    private fun serializeObject(obj: EditorObject): SerializedObject {
        return when (obj) {
            is EditorObject.BrushPath -> {
                val points = extractPointsFromPath(obj.path)
                SerializedObject.BrushPath(
                    id = UUID.randomUUID().toString(),
                    points = points.map { SerializedPoint(it.x, it.y) },
                    color = obj.brushConfiguration.color.toArgbHex(),
                    thickness = obj.brushConfiguration.thickness,
                    blendMode = obj.brushConfiguration.blendMode.name
                )
            }
            // Handle other object types...
        }
    }

    fun deserialize(json: String): SerializedDrawing {
        return json.decodeFromString<SerializedDrawing>(json)
    }

    fun toEditorState(serialized: SerializedDrawing): EditorState {
        val objects = serialized.objects.map { deserializeObject(it) }
        return EditorState(
            drawingObjects = objects,
            canvasWidth = serialized.width,
            canvasHeight = serialized.height
        )
    }

    private fun deserializeObject(obj: SerializedObject): EditorObject {
        return when (obj) {
            is SerializedObject.BrushPath -> {
                val path = Path().apply {
                    obj.points.forEachIndexed { index, point ->
                        if (index == 0) {
                            moveTo(point.x, point.y)
                        } else {
                            lineTo(point.x, point.y)
                        }
                    }
                }
                EditorObject.BrushPath(
                    path = path,
                    brushConfiguration = BrushConfiguration(
                        color = Color(obj.color.toLong(16)),
                        thickness = obj.thickness
                    )
                )
            }
            // Handle other types...
        }
    }

    private fun extractPointsFromPath(path: Path): List<PointF> {
        // Use PathMeasure to extract points
        val points = mutableListOf<PointF>()
        val pathMeasure = PathMeasure(path, false)
        val length = pathMeasure.length
        val interval = 2f  // Sample every 2 pixels

        var distance = 0f
        while (distance < length) {
            val point = FloatArray(2)
            pathMeasure.getPosTan(distance, point, null)
            points.add(PointF(point[0], point[1]))
            distance += interval
        }

        return points
    }
}

// Extension functions
fun Color.toArgbHex(): String {
    return "#%08X".format(this.toArgb())
}
```

**Dependencias a añadir:**
```kotlin
// build.gradle.kts
implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
```

**Tests a crear:**
```kotlin
@Test
fun `serialize and deserialize preserves drawing data`()

@Test
fun `extractPointsFromPath samples path correctly`()

@Test
fun `color hex conversion is reversible`()
```

---

#### Tarea 2.2: Sistema de Versiones (3-4h)

**Archivos a modificar:**
- `app/database/repository/PaintingLocalRepository.kt`
- `feature/paintingcanvas/EditorViewModel.kt`

**Implementación:**
```kotlin
// app/database/repository/PaintingLocalRepository.kt
class PaintingLocalRepository(...) {

    suspend fun savePaintingVersion(
        originalId: String?,
        editorState: EditorState,
        bitmap: Bitmap,
        drawingName: String
    ): Result<PaintingUI> {
        return withContext(Dispatchers.IO) {
            try {
                val paintingId = UUID.randomUUID().toString()
                val timestamp = System.currentTimeMillis()

                // Determine version
                val version = if (originalId != null) {
                    val original = crayonDAO.getPaintingById(originalId)
                    (original?.version ?: 0) + 1
                } else {
                    1
                }

                // Save files
                val filename = "painting_${paintingId}.png"
                val thumbFilename = "thumb_${paintingId}.png"
                val vectorFilename = "vector_${paintingId}.json"

                // Save PNG
                saveBitmapToFile(bitmap, filename)

                // Save thumbnail
                val thumbnail = generateThumbnail(bitmap)
                saveBitmapToFile(thumbnail, thumbFilename)
                thumbnail.recycle()

                // Save vector data
                val serialized = PathSerializer.serialize(editorState, drawingName)
                val vectorJson = Json.encodeToString(serialized)
                saveJsonToFile(vectorJson, vectorFilename)

                // Save to database
                val painting = PaintingDB(
                    id = paintingId,
                    name = filename,
                    displayName = generateDisplayName(drawingName, version),
                    thumbnailPath = getFilePath(thumbFilename),
                    fullImagePath = getFilePath(filename),
                    vectorDataPath = getFilePath(vectorFilename),
                    version = version,
                    parentId = originalId,
                    width = bitmap.width,
                    height = bitmap.height,
                    fileSize = getFileSize(filename),
                    drawingName = drawingName,
                    createdAt = timestamp,
                    modifiedAt = timestamp,
                    syncStatus = "LOCAL_ONLY",
                    cloudUrl = null
                )

                crayonDAO.savePainting(painting)

                Result.success(painting.asUIModel())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun loadPaintingForEdit(paintingId: String): Result<EditorState> {
        return withContext(Dispatchers.IO) {
            try {
                val painting = crayonDAO.getPaintingById(paintingId)
                    ?: return@withContext Result.failure(Exception("Painting not found"))

                val vectorPath = painting.vectorDataPath
                    ?: return@withContext Result.failure(Exception("No vector data"))

                val jsonString = File(vectorPath).readText()
                val serialized = PathSerializer.deserialize(jsonString)
                val editorState = PathSerializer.toEditorState(serialized)

                Result.success(editorState)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    private fun generateDisplayName(drawingName: String, version: Int): String {
        return if (version == 1) {
            drawingName
        } else {
            "$drawingName (v$version)"
        }
    }
}
```

**Tests a crear:**
```kotlin
@Test
fun `savePaintingVersion increments version number`()

@Test
fun `loadPaintingForEdit reconstructs EditorState`()

@Test
fun `saving version 2 keeps parentId reference`()
```

---

#### Tarea 2.3: Feature Editar Dibujo Guardado (3h)

**Archivos a modificar:**
- `feature/paintingcanvas/CanvasScreen.kt`
- `feature/paintingcanvas/EditorViewModel.kt`
- `feature/dashboard/ui/Dashboard.kt`

**Implementación:**
```kotlin
// feature/paintingcanvas/EditorViewModel.kt
class EditorViewModel(
    private val applicationContext: Context,
    private val crayonDataSource: PaintingDataSource,
    val drawing: Drawing,
    private val editingPaintingId: String? = null  // ✅ NEW parameter
) : ViewModel() {

    init {
        if (editingPaintingId != null) {
            loadPaintingForEdit(editingPaintingId)
        }
    }

    private fun loadPaintingForEdit(paintingId: String) {
        viewModelScope.launch {
            when (val result = crayonDataSource.loadPaintingForEdit(paintingId)) {
                is Result.Success -> {
                    uiState.value = result.data
                }
                is Result.Failure -> {
                    // Show error
                }
            }
        }
    }

    fun savePaint(imageResult: ScreenshotImageResult, isNewVersion: Boolean = false) {
        viewModelScope.launch {
            when (imageResult) {
                is ScreenshotImageResult.Success -> {
                    val originalId = if (isNewVersion) editingPaintingId else null

                    crayonDataSource.savePaintingVersion(
                        originalId = originalId,
                        editorState = uiState.value,
                        imageData = imageResult.imageData,
                        drawingName = drawing.name
                    )
                }
            }
        }
    }
}

// feature/dashboard/ui/Dashboard.kt - Add edit action
@Composable
fun PaintingItemMenu(
    painting: PaintingUI,
    onEdit: (PaintingUI) -> Unit,
    onDelete: (PaintingUI) -> Unit,
    onExport: (PaintingUI) -> Unit,
    onShare: (PaintingUI) -> Unit
) {
    DropdownMenu(...) {
        DropdownMenuItem(
            text = { Text("Editar") },
            onClick = { onEdit(painting) },
            leadingIcon = { Icon(Icons.Default.Edit, null) }
        )
        DropdownMenuItem(
            text = { Text("Borrar") },
            onClick = { onDelete(painting) },
            leadingIcon = { Icon(Icons.Default.Delete, null) }
        )
        // ... more items
    }
}
```

**Navigation changes:**
```kotlin
// In MainActivity
composable("canvas/{drawingIndex}?editPaintingId={editPaintingId}") {
    val drawingIndex = it.arguments?.getInt("drawingIndex") ?: 0
    val editPaintingId = it.arguments?.getString("editPaintingId")

    val drawing = drawings[drawingIndex]

    CanvasScreen(
        drawing = drawing,
        editingPaintingId = editPaintingId,
        onNavigateBack = { navController.popBackStack() }
    )
}
```

---

### **FASE 3: Sistema de Thumbnails + Caché** (5-6 horas)

#### Tarea 3.1: Generación de Thumbnails (2-3h)

**Archivos a crear:**
- `app/service/ThumbnailService.kt`

**Implementación:**
```kotlin
// app/service/ThumbnailService.kt
interface ThumbnailService {
    suspend fun generateThumbnail(
        bitmap: Bitmap,
        maxSize: Int = 200,
        quality: Int = 85
    ): Bitmap

    suspend fun saveThumbnail(
        thumbnail: Bitmap,
        filename: String
    ): Result<String>
}

class ThumbnailServiceImpl(
    private val context: Context
) : ThumbnailService {

    override suspend fun generateThumbnail(
        bitmap: Bitmap,
        maxSize: Int,
        quality: Int
    ): Bitmap = withContext(Dispatchers.Default) {
        val ratio = min(
            maxSize.toFloat() / bitmap.width,
            maxSize.toFloat() / bitmap.height
        )

        if (ratio >= 1.0f) {
            // Already smaller than maxSize
            return@withContext bitmap.copy(bitmap.config, false)
        }

        val width = (bitmap.width * ratio).toInt()
        val height = (bitmap.height * ratio).toInt()

        Bitmap.createScaledBitmap(bitmap, width, height, true)
    }

    override suspend fun saveThumbnail(
        thumbnail: Bitmap,
        filename: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val outputStream = context.openFileOutput(filename, Context.MODE_PRIVATE)
            thumbnail.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
            outputStream.close()

            Result.success(context.filesDir.absolutePath + "/" + filename)
        } catch (e: IOException) {
            Result.failure(e)
        }
    }
}
```

**Tests:**
```kotlin
@Test
fun `generateThumbnail scales down large image`()

@Test
fun `generateThumbnail preserves aspect ratio`()

@Test
fun `generateThumbnail doesnt upscale small images`()
```

---

#### Tarea 3.2: Implementar Image Caching con Coil (2-3h)

**Archivos a modificar:**
- `feature/dashboard/ui/paintings/PaintingsScreen.kt`
- `app/build.gradle.kts` (si Coil no está)

**Implementación:**
```kotlin
// Ensure Coil is in dependencies
implementation("io.coil-kt:coil-compose:2.7.0")

// feature/dashboard/ui/paintings/PaintingCard.kt
@Composable
fun PaintingCard(
    painting: PaintingUI,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box {
            // Use AsyncImage for efficient loading
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(File(painting.thumbnailPath))
                    .crossfade(true)
                    .memoryCacheKey("thumb_${painting.id}")
                    .diskCacheKey("thumb_${painting.id}")
                    .placeholder(R.drawable.placeholder_drawing)
                    .error(R.drawable.error_image)
                    .build(),
                contentDescription = painting.displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )

            // Overlay with painting info
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                        )
                    )
                    .padding(8.dp)
            ) {
                Text(
                    text = painting.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                if (painting.version > 1) {
                    Text(
                        text = "Versión ${painting.version}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}
```

**Configure Coil:**
```kotlin
// app/CrayonApp.kt
class CrayonApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // Configure Coil image loader
        val imageLoader = ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)  // 25% of app memory
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(50 * 1024 * 1024)  // 50MB
                    .build()
            }
            .respectCacheHeaders(false)
            .build()

        Coil.setImageLoader(imageLoader)

        // ... rest of setup
    }
}
```

---

#### Tarea 3.3: Lazy Loading con Paging 3 (1h)

**Implementación:**
```kotlin
// app/database/CrayonDAO.kt
@Query("SELECT * FROM painting WHERE isDeleted = 0 ORDER BY createdAt DESC")
fun getPaintingsPaged(): PagingSource<Int, PaintingDB>

// app/database/repository/PaintingLocalRepository.kt
override fun getAllPaintingsPaged(): Flow<PagingData<PaintingUI>> {
    return Pager(
        config = PagingConfig(
            pageSize = 20,
            enablePlaceholders = false,
            prefetchDistance = 5
        ),
        pagingSourceFactory = { crayonDAO.getPaintingsPaged() }
    ).flow
        .map { pagingData ->
            pagingData.map { it.asUIModel() }
        }
}

// feature/dashboard/ui/DashboardViewModel.kt
val paintingsPager: Flow<PagingData<PaintingUI>> =
    paintingDataSource.getAllPaintingsPaged()
        .cachedIn(viewModelScope)

// feature/dashboard/ui/paintings/PaintingsScreen.kt
@Composable
fun PaintingsScreen(viewModel: DashboardViewModel = koinViewModel()) {
    val paintings = viewModel.paintingsPager.collectAsLazyPagingItems()

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(
            count = paintings.itemCount,
            key = { index -> paintings[index]?.id ?: index }
        ) { index ->
            paintings[index]?.let { painting ->
                PaintingCard(
                    painting = painting,
                    onClick = { /* ... */ },
                    onLongClick = { /* ... */ }
                )
            }
        }
    }
}
```

---

### **FASE 4: Exportar & Compartir** (4-5 horas)

#### Tarea 4.1: Exportar a Galería con MediaStore (2-3h)

**Archivos a crear:**
- `app/service/ExportService.kt`
- `app/service/ExportServiceImpl.kt`

**Implementación:**
```kotlin
// app/service/ExportService.kt
interface ExportService {
    suspend fun exportToGallery(paintingId: String): Result<Uri>
    suspend fun exportMultipleToGallery(paintingIds: List<String>): Result<List<Uri>>
}

// app/service/ExportServiceImpl.kt
class ExportServiceImpl(
    private val context: Context,
    private val paintingRepository: PaintingDataSource
) : ExportService {

    override suspend fun exportToGallery(paintingId: String): Result<Uri> {
        return withContext(Dispatchers.IO) {
            try {
                val painting = paintingRepository.getPaintingById(paintingId)
                    ?: return@withContext Result.failure(Exception("Painting not found"))

                val bitmap = BitmapFactory.decodeFile(painting.fullImagePath)

                val contentValues = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, painting.displayName + ".png")
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH,
                        "${Environment.DIRECTORY_PICTURES}/Crayon")
                    put(MediaStore.Images.Media.DATE_ADDED, System.currentTimeMillis() / 1000)
                    put(MediaStore.Images.Media.DATE_TAKEN, painting.createdAt)
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }

                val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                } else {
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                }

                val imageUri = context.contentResolver.insert(collection, contentValues)
                    ?: return@withContext Result.failure(Exception("Failed to create MediaStore entry"))

                context.contentResolver.openOutputStream(imageUri)?.use { outputStream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                }

                bitmap.recycle()

                // Mark as not pending
                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                context.contentResolver.update(imageUri, contentValues, null, null)

                Result.success(imageUri)

            } catch (e: Exception) {
                Log.e("ExportService", "Error exporting to gallery", e)
                Result.failure(e)
            }
        }
    }

    override suspend fun exportMultipleToGallery(paintingIds: List<String>): Result<List<Uri>> {
        return withContext(Dispatchers.IO) {
            val uris = mutableListOf<Uri>()
            val errors = mutableListOf<Exception>()

            paintingIds.forEach { id ->
                when (val result = exportToGallery(id)) {
                    is Result.Success -> uris.add(result.data)
                    is Result.Failure -> errors.add(result.exception)
                }
            }

            if (errors.isNotEmpty()) {
                Result.failure(Exception("${errors.size} exports failed"))
            } else {
                Result.success(uris)
            }
        }
    }
}
```

**UI para export:**
```kotlin
// feature/dashboard/ui/paintings/ExportDialog.kt
@Composable
fun ExportDialog(
    painting: PaintingUI,
    onDismiss: () -> Unit,
    onExport: (PaintingUI) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Exportar a Galería") },
        text = {
            Column {
                Text("¿Exportar '${painting.displayName}' a la galería del dispositivo?")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "El dibujo aparecerá en Pictures/Crayon",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onExport(painting) }) {
                Text("Exportar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
```

---

#### Tarea 4.2: Share Intent (1-2h)

**Implementación:**
```kotlin
// app/service/ExportServiceImpl.kt
suspend fun shareToOtherApps(paintingId: String): Result<Intent> {
    return withContext(Dispatchers.IO) {
        try {
            val painting = paintingRepository.getPaintingById(paintingId)
                ?: return@withContext Result.failure(Exception("Painting not found"))

            val file = File(painting.fullImagePath)

            // Use FileProvider for secure sharing
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, painting.displayName)
                putExtra(Intent.EXTRA_TEXT, "Compartido desde Crayon")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooserIntent = Intent.createChooser(shareIntent, "Compartir dibujo")

            Result.success(chooserIntent)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

**Add FileProvider:**
```xml
<!-- AndroidManifest.xml -->
<provider
    android:name="androidx.core.content.FileProvider"
    android:authorities="${applicationId}.fileprovider"
    android:exported="false"
    android:grantUriPermissions="true">
    <meta-data
        android:name="android.support.FILE_PROVIDER_PATHS"
        android:resource="@xml/file_provider_paths" />
</provider>

<!-- res/xml/file_provider_paths.xml -->
<paths>
    <files-path name="paintings" path="paintings/" />
    <files-path name="thumbnails" path="." />
</paths>
```

---

#### Tarea 4.3: Batch Operations (1h)

**Implementación:**
```kotlin
// feature/dashboard/ui/DashboardViewModel.kt
class DashboardViewModel(...) {

    private val _selectionMode = MutableStateFlow(false)
    val selectionMode: StateFlow<Boolean> = _selectionMode.asStateFlow()

    private val _selectedPaintings = MutableStateFlow<Set<String>>(emptySet())
    val selectedPaintings: StateFlow<Set<String>> = _selectedPaintings.asStateFlow()

    fun toggleSelectionMode() {
        _selectionMode.value = !_selectionMode.value
        if (!_selectionMode.value) {
            _selectedPaintings.value = emptySet()
        }
    }

    fun togglePaintingSelection(paintingId: String) {
        _selectedPaintings.value = if (paintingId in _selectedPaintings.value) {
            _selectedPaintings.value - paintingId
        } else {
            _selectedPaintings.value + paintingId
        }
    }

    fun deleteSelected() {
        viewModelScope.launch {
            paintingDataSource.deletePaintings(_selectedPaintings.value.toList())
            _selectedPaintings.value = emptySet()
            _selectionMode.value = false
        }
    }

    fun exportSelected() {
        viewModelScope.launch {
            exportService.exportMultipleToGallery(_selectedPaintings.value.toList())
            _selectedPaintings.value = emptySet()
            _selectionMode.value = false
        }
    }
}

// UI
@Composable
fun PaintingsScreen(viewModel: DashboardViewModel) {
    val selectionMode by viewModel.selectionMode.collectAsState()
    val selectedPaintings by viewModel.selectedPaintings.collectAsState()

    Scaffold(
        topBar = {
            if (selectionMode) {
                SelectionTopBar(
                    selectedCount = selectedPaintings.size,
                    onCancelSelection = { viewModel.toggleSelectionMode() },
                    onDeleteSelected = { viewModel.deleteSelected() },
                    onExportSelected = { viewModel.exportSelected() }
                )
            }
        }
    ) { padding ->
        // Grid with selection checkboxes
    }
}
```

---

### **FASE 5: Backup & Cloud Sync Base** (6-8 horas)

#### Tarea 5.1: Configurar Auto Backup (1-2h)

**Archivos a modificar:**
- `app/src/main/res/xml/backup_rules.xml`
- `app/src/main/res/xml/data_extraction_rules.xml`

**Implementación:**
```xml
<!-- backup_rules.xml -->
<full-backup-content>
    <!-- Database -->
    <include domain="database" path="crayon.db"/>
    <include domain="database" path="crayon.db-shm"/>
    <include domain="database" path="crayon.db-wal"/>

    <!-- Painting files -->
    <include domain="file" path="paintings/"/>
    <include domain="file" path="vectors/"/>
    <include domain="file" path="thumbnails/"/>

    <!-- Exclude cache -->
    <exclude domain="file" path="cache/"/>
    <exclude domain="sharedpref" path="temp_prefs.xml"/>
</full-backup-content>

<!-- data_extraction_rules.xml -->
<data-extraction-rules>
    <cloud-backup>
        <include domain="database" path="crayon.db"/>
        <include domain="file" path="paintings/"/>
        <include domain="file" path="vectors/"/>
    </cloud-backup>

    <device-transfer>
        <include domain="database" path="crayon.db"/>
        <include domain="file" path="paintings/"/>
        <include domain="file" path="vectors/"/>
        <include domain="file" path="thumbnails/"/>
    </device-transfer>
</data-extraction-rules>
```

**Test backup:**
```bash
# Trigger backup
adb shell bmgr backupnow com.pdaa.crayon

# List backups
adb shell bmgr list transports

# Restore
adb shell bmgr restore com.pdaa.crayon
```

---

#### Tarea 5.2: Preparar Infraestructura Cloud (3-4h)

**Archivos a crear:**
- `domain/sync/CloudSyncRepository.kt`
- `app/service/sync/SyncService.kt`
- `app/service/sync/LocalOnlySyncService.kt`
- `app/service/sync/FirebaseSyncService.kt` (stub)

**Implementación:**
```kotlin
// domain/sync/CloudSyncRepository.kt
interface CloudSyncRepository {
    suspend fun syncPainting(paintingId: String): Result<SyncStatus>
    suspend fun syncAll(): Flow<SyncProgress>
    suspend fun isPremiumEnabled(): Boolean
    fun getSyncStatus(paintingId: String): Flow<SyncStatus>
}

sealed class SyncStatus {
    object NotSynced : SyncStatus()
    object Syncing : SyncStatus()
    data class Synced(val cloudUrl: String, val syncedAt: Long) : SyncStatus()
    data class Failed(val error: String) : SyncStatus()
}

data class SyncProgress(
    val total: Int,
    val synced: Int,
    val failed: Int,
    val currentPaintingId: String?
)

// app/service/sync/LocalOnlySyncService.kt (default)
class LocalOnlySyncService : CloudSyncRepository {
    override suspend fun isPremiumEnabled() = false

    override suspend fun syncPainting(paintingId: String): Result<SyncStatus> {
        return Result.success(SyncStatus.NotSynced)
    }

    override suspend fun syncAll(): Flow<SyncProgress> = flow {
        emit(SyncProgress(0, 0, 0, null))
    }

    override fun getSyncStatus(paintingId: String): Flow<SyncStatus> = flow {
        emit(SyncStatus.NotSynced)
    }
}

// app/service/sync/FirebaseSyncService.kt (stub for future)
class FirebaseSyncService(
    private val firebaseStorage: FirebaseStorage,
    private val firebaseAuth: FirebaseAuth,
    private val paintingRepository: PaintingDataSource
) : CloudSyncRepository {

    override suspend fun isPremiumEnabled(): Boolean {
        // Check user's premium status
        return firebaseAuth.currentUser != null
    }

    override suspend fun syncPainting(paintingId: String): Result<SyncStatus> {
        // TODO: Implement Firebase upload
        return Result.failure(Exception("Not implemented - Premium feature"))
    }

    override suspend fun syncAll(): Flow<SyncProgress> = flow {
        // TODO: Implement batch sync
        emit(SyncProgress(0, 0, 0, null))
    }

    override fun getSyncStatus(paintingId: String): Flow<SyncStatus> = flow {
        emit(SyncStatus.NotSynced)
    }
}

// Koin module
val syncModule = module {
    // Default to local-only
    single<CloudSyncRepository> { LocalOnlySyncService() }

    // Can be swapped to Firebase when premium is enabled:
    // single<CloudSyncRepository> { FirebaseSyncService(get(), get(), get()) }
}
```

---

#### Tarea 5.3: Feature Flag System (2h)

**Implementación:**
```kotlin
// app/features/FeatureFlags.kt
object FeatureFlags {
    var cloudSyncEnabled: Boolean = false
        private set

    fun enableCloudSync(enabled: Boolean) {
        cloudSyncEnabled = enabled
        // Could persist to DataStore
    }

    fun isPremium(): Boolean {
        return cloudSyncEnabled
        // In future: check actual premium status
    }
}

// UI
@Composable
fun SettingsScreen() {
    Column {
        // ... other settings

        PremiumFeatureCard(
            title = "Sincronización en la Nube",
            description = "Sincroniza tus dibujos entre dispositivos",
            isPremium = true,
            isEnabled = FeatureFlags.cloudSyncEnabled,
            onUpgrade = {
                // Show upgrade dialog or navigate to purchase
            }
        )
    }
}

@Composable
fun PremiumFeatureCard(
    title: String,
    description: String,
    isPremium: Boolean,
    isEnabled: Boolean,
    onUpgrade: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    if (isPremium) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Badge { Text("PREMIUM") }
                    }
                }
                Text(description, style = MaterialTheme.typography.bodySmall)
            }

            if (!isEnabled) {
                Button(onClick = onUpgrade) {
                    Text("Actualizar")
                }
            } else {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Activo",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
```

---

### **FASE 6: Validación & Testing** (4-6 horas)

#### Tarea 6.1: Unit Tests (2-3h)

**Tests a crear:**
```kotlin
// PathSerializerTest.kt
class PathSerializerTest {
    @Test
    fun `serialize and deserialize preserves path data`()

    @Test
    fun `serialize handles empty drawing`()

    @Test
    fun `deserialize handles malformed JSON gracefully`()

    @Test
    fun `color conversion is bidirectional`()
}

// ThumbnailServiceTest.kt
class ThumbnailServiceTest {
    @Test
    fun `generateThumbnail scales large bitmap`()

    @Test
    fun `generateThumbnail preserves aspect ratio`()

    @Test
    fun `generateThumbnail returns copy for small images`()
}

// PaintingRepositoryTest.kt
class PaintingRepositoryTest {
    @Test
    fun `deletePainting removes files and database entry`()

    @Test
    fun `savePaintingVersion increments version correctly`()

    @Test
    fun `loadPaintingForEdit reconstructs EditorState`()
}

// ExportServiceTest.kt
class ExportServiceTest {
    @Test
    fun `exportToGallery creates MediaStore entry`()

    @Test
    fun `shareToOtherApps creates valid intent`()

    @Test
    fun `exportMultiple handles partial failures`()
}
```

---

#### Tarea 6.2: Integration Tests (2-3h)

**Tests a crear:**
```kotlin
// DrawingFlowIntegrationTest.kt
@RunWith(AndroidJUnit4::class)
class DrawingFlowIntegrationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `complete flow - draw, save, edit, save version 2`() {
        // 1. Navigate to canvas
        // 2. Draw on canvas
        // 3. Save
        // 4. Navigate back
        // 5. Find saved painting
        // 6. Long-press → Edit
        // 7. Draw more
        // 8. Save as new version
        // 9. Verify version 2 exists
    }

    @Test
    fun `delete painting removes files`() {
        // 1. Create painting
        // 2. Verify files exist
        // 3. Delete painting
        // 4. Verify files are gone
    }

    @Test
    fun `export to gallery works`() {
        // 1. Create painting
        // 2. Export to gallery
        // 3. Query MediaStore
        // 4. Verify entry exists
    }
}

// BackupRestoreTest.kt
@RunWith(AndroidJUnit4::class)
class BackupRestoreTest {

    @Test
    fun `backup and restore preserves paintings`() {
        // 1. Create several paintings
        // 2. Trigger backup (via adb)
        // 3. Clear app data
        // 4. Trigger restore
        // 5. Verify all paintings restored
    }
}
```

---

### **FASE 7: UI/UX Improvements** (3-4 horas)

#### Tarea 7.1: Diálogo de Opciones al Long-Press (1-2h)

**Implementación:**
```kotlin
// feature/dashboard/ui/paintings/PaintingContextMenu.kt
@Composable
fun PaintingContextMenu(
    painting: PaintingUI,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onExport: () -> Unit,
    onShare: () -> Unit,
    onViewVersions: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = painting.displayName,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            ListItem(
                headlineContent = { Text("Editar") },
                leadingContent = { Icon(Icons.Default.Edit, null) },
                modifier = Modifier.clickable { onEdit(); onDismiss() }
            )

            if (painting.version > 1 || painting.hasChildVersions) {
                ListItem(
                    headlineContent = { Text("Ver versiones") },
                    leadingContent = { Icon(Icons.Default.History, null) },
                    supportingContent = {
                        Text("${painting.version} versiones")
                    },
                    modifier = Modifier.clickable { onViewVersions(); onDismiss() }
                )
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            ListItem(
                headlineContent = { Text("Exportar a Galería") },
                leadingContent = { Icon(Icons.Default.FileDownload, null) },
                modifier = Modifier.clickable { onExport(); onDismiss() }
            )

            ListItem(
                headlineContent = { Text("Compartir") },
                leadingContent = { Icon(Icons.Default.Share, null) },
                modifier = Modifier.clickable { onShare(); onDismiss() }
            )

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            ListItem(
                headlineContent = { Text("Eliminar") },
                leadingContent = {
                    Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                },
                modifier = Modifier.clickable { onDelete(); onDismiss() },
                colors = ListItemDefaults.colors(
                    headlineColor = MaterialTheme.colorScheme.error
                )
            )
        }
    }
}

// Delete confirmation dialog
@Composable
fun DeleteConfirmationDialog(
    painting: PaintingUI,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Warning, null) },
        title = { Text("¿Eliminar dibujo?") },
        text = {
            Text("¿Estás seguro de que quieres eliminar '${painting.displayName}'? Esta acción no se puede deshacer.")
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
```

---

#### Tarea 7.2: Gestión de Almacenamiento (1-2h)

**Implementación:**
```kotlin
// app/service/StorageManager.kt
class StorageManager(private val context: Context) {

    suspend fun getStorageInfo(): StorageInfo = withContext(Dispatchers.IO) {
        val filesDir = context.filesDir
        val totalSpace = filesDir.totalSpace
        val freeSpace = filesDir.freeSpace
        val usedSpace = totalSpace - freeSpace

        val paintingsSize = calculateDirectorySize(File(filesDir, "paintings"))
        val thumbnailsSize = calculateDirectorySize(File(filesDir, "thumbnails"))
        val vectorsSize = calculateDirectorySize(File(filesDir, "vectors"))
        val cacheSize = calculateDirectorySize(context.cacheDir)

        StorageInfo(
            totalSpace = totalSpace,
            freeSpace = freeSpace,
            usedSpace = usedSpace,
            paintingsSize = paintingsSize,
            thumbnailsSize = thumbnailsSize,
            vectorsSize = vectorsSize,
            cacheSize = cacheSize
        )
    }

    suspend fun clearCache(): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val cacheDir = context.cacheDir
            val sizeFreed = calculateDirectorySize(cacheDir)
            cacheDir.deleteRecursively()
            cacheDir.mkdir()
            Result.success(sizeFreed)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun calculateDirectorySize(directory: File): Long {
        if (!directory.exists()) return 0L
        return directory.walkTopDown()
            .filter { it.isFile }
            .map { it.length() }
            .sum()
    }
}

data class StorageInfo(
    val totalSpace: Long,
    val freeSpace: Long,
    val usedSpace: Long,
    val paintingsSize: Long,
    val thumbnailsSize: Long,
    val vectorsSize: Long,
    val cacheSize: Long
) {
    val usedPercentage: Float
        get() = (usedSpace.toFloat() / totalSpace) * 100
}

// UI
@Composable
fun StorageManagementScreen(viewModel: SettingsViewModel) {
    val storageInfo by viewModel.storageInfo.collectAsState()

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Almacenamiento", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        // Storage bar
        LinearProgressIndicator(
            progress = storageInfo.usedPercentage / 100f,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            "${formatBytes(storageInfo.usedSpace)} de ${formatBytes(storageInfo.totalSpace)} usado",
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Breakdown
        StorageItem("Dibujos", storageInfo.paintingsSize)
        StorageItem("Miniaturas", storageInfo.thumbnailsSize)
        StorageItem("Datos vectoriales", storageInfo.vectorsSize)
        StorageItem("Caché", storageInfo.cacheSize)

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.clearCache() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Limpiar caché (${formatBytes(storageInfo.cacheSize)})")
        }
    }
}

fun formatBytes(bytes: Long): String {
    return when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "${bytes / 1024} KB"
        bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)} MB"
        else -> "${bytes / (1024 * 1024 * 1024)} GB"
    }
}
```

---

#### Tarea 7.3: Estados de Error Mejorados (1h)

**Implementación:**
```kotlin
// app/util/RetryPolicy.kt
suspend fun <T> retryWithExponentialBackoff(
    maxRetries: Int = 3,
    initialDelay: Long = 100,
    maxDelay: Long = 1000,
    factor: Double = 2.0,
    block: suspend () -> Result<T>
): Result<T> {
    var currentDelay = initialDelay
    repeat(maxRetries - 1) { attempt ->
        when (val result = block()) {
            is Result.Success -> return result
            is Result.Failure -> {
                delay(currentDelay)
                currentDelay = (currentDelay * factor).toLong().coerceAtMost(maxDelay)
            }
        }
    }
    return block() // Last attempt
}

// Usage in ViewModel
fun savePaint(imageResult: ScreenshotImageResult) {
    viewModelScope.launch {
        _saveState.value = SaveState.Saving

        val result = retryWithExponentialBackoff {
            crayonDataSource.savePaintingVersion(...)
        }

        _saveState.value = when (result) {
            is Result.Success -> SaveState.Success(result.data)
            is Result.Failure -> SaveState.Error(result.exception.message ?: "Error desconocido")
        }
    }
}

sealed class SaveState {
    object Idle : SaveState()
    object Saving : SaveState()
    data class Success(val painting: PaintingUI) : SaveState()
    data class Error(val message: String, val isRetryable: Boolean = true) : SaveState()
}

// UI with error states
@Composable
fun SaveButton(saveState: SaveState, onSave: () -> Unit, onRetry: () -> Unit) {
    when (saveState) {
        SaveState.Idle -> {
            Button(onClick = onSave) {
                Text("Guardar")
            }
        }
        SaveState.Saving -> {
            Button(onClick = {}, enabled = false) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Guardando...")
            }
        }
        is SaveState.Success -> {
            // Show success briefly, then reset
        }
        is SaveState.Error -> {
            Column {
                Text(
                    saveState.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
                if (saveState.isRetryable) {
                    Button(onClick = onRetry) {
                        Icon(Icons.Default.Refresh, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reintentar")
                    }
                }
            }
        }
    }
}
```

---

## 📊 Resumen de Estimaciones

| Fase | Tareas | Horas | Prioridad |
|------|--------|-------|-----------|
| 1. Críticos | 3 tareas | 4-6h | ⚠️ MÁXIMA |
| 2. Vectorial + Edición | 3 tareas | 10-12h | Alta |
| 3. Thumbnails + Caché | 3 tareas | 5-6h | Media |
| 4. Export & Share | 3 tareas | 4-5h | Alta |
| 5. Backup + Cloud | 3 tareas | 6-8h | Media |
| 6. Testing | 2 tareas | 4-6h | Alta |
| 7. UI/UX | 3 tareas | 3-4h | Media |
| **TOTAL** | **20 tareas** | **36-47h** | |

---

## 🎯 Hitos del Proyecto

### Hito 1: Estabilidad (Semana 1)
- ✅ Fase 1 completa
- ✅ Proyecto no crashea
- ✅ Datos no se pierden en updates

### Hito 2: Funcionalidad Core (Semana 2-3)
- ✅ Fase 2 completa
- ✅ Fase 4 completa
- ✅ Usuarios pueden editar, borrar, exportar

### Hito 3: Performance (Semana 4)
- ✅ Fase 3 completa
- ✅ Fase 7 completa
- ✅ App es rápida y responsive

### Hito 4: Premium Ready (Semana 5-6)
- ✅ Fase 5 completa
- ✅ Fase 6 completa
- ✅ Infraestructura lista para monetización

---

## 🔄 Orden de Implementación Recomendado

1. **Semana 1**: Fase 1 (Críticos) → Commit y desplegar a testing
2. **Semana 2**: Fase 2.1 + 2.2 (Serialización + Versiones)
3. **Semana 3**: Fase 2.3 + Fase 4 (Editar + Export)
4. **Semana 4**: Fase 3 (Thumbnails + Caché)
5. **Semana 5**: Fase 7 (UI/UX) + Fase 6.1 (Unit Tests)
6. **Semana 6**: Fase 5 (Cloud base) + Fase 6.2 (Integration Tests)

---

## 📦 Dependencias Nuevas

```kotlin
// build.gradle.kts (app level)
dependencies {
    // Serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")

    // Paging
    implementation("androidx.paging:paging-runtime:3.2.1")
    implementation("androidx.paging:paging-compose:3.2.1")

    // Image loading (ya existe)
    implementation("io.coil-kt:coil-compose:2.7.0")

    // Firebase (para cloud sync - futuro)
    implementation(platform("com.google.firebase:firebase-bom:32.7.0"))
    implementation("com.google.firebase:firebase-storage-ktx")
    implementation("com.google.firebase:firebase-auth-ktx")

    // Testing
    testImplementation("app.cash.turbine:turbine:1.0.0")
    testImplementation("io.mockk:mockk:1.13.8")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}

// build.gradle.kts (project level)
plugins {
    id("org.jetbrains.kotlin.plugin.serialization") version "1.9.20" apply false
}
```

---

## ✅ Checklist de Completitud

### Fase 1: Críticos
- [ ] Bitmap memory leak arreglado
- [ ] Migraciones DB seguras implementadas
- [ ] Funcionalidad delete añadida
- [ ] Tests unitarios para críticos
- [ ] Commit y merge a main

### Fase 2: Vectorial
- [ ] PathSerializer implementado
- [ ] Sistema de versiones funcionando
- [ ] Editar dibujo guardado funciona
- [ ] Tests para serialización
- [ ] Commit separado

### Fase 3: Performance
- [ ] Thumbnails se generan automáticamente
- [ ] Coil configurado correctamente
- [ ] Paging 3 implementado
- [ ] Dashboard carga rápido
- [ ] Commit separado

### Fase 4: Export
- [ ] Export a galería funciona
- [ ] Share intent funciona
- [ ] Batch operations implementadas
- [ ] FileProvider configurado
- [ ] Tests para export
- [ ] Commit separado

### Fase 5: Cloud Base
- [ ] Backup rules configurados
- [ ] SyncService interfaces creadas
- [ ] LocalOnlySyncService funciona
- [ ] Feature flags implementados
- [ ] UI premium lista
- [ ] Commit separado

### Fase 6: Testing
- [ ] >80% coverage en unit tests
- [ ] Integration tests pasan
- [ ] Backup/restore probado manualmente
- [ ] Commit de tests

### Fase 7: UI/UX
- [ ] Context menu long-press funciona
- [ ] Storage management UI completa
- [ ] Error states con retry
- [ ] Loading states suaves
- [ ] Commit final

---

## 📝 Notas de Implementación

### Compatibilidad Android
- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 36 (Android 14)
- **MediaStore**: Requiere manejo especial para Android Q+ (scoped storage)
- **FileProvider**: Requerido para share en Android N+

### Consideraciones de Performance
- Usar `Dispatchers.IO` para todas las operaciones de archivo
- Reciclar bitmaps inmediatamente después de uso
- Generar thumbnails en background
- Limitar tamaño de caché de Coil
- Usar paginación para listas grandes

### Seguridad
- Archivos en internal storage (MODE_PRIVATE)
- FileProvider para sharing seguro
- No almacenar paths absolutos en DB (usar relativos)
- Considerar encriptación para premium

### Escalabilidad
- Arquitectura lista para cloud sync
- Sistema de versiones soporta historial ilimitado
- Paging 3 maneja miles de dibujos
- Modular: fácil añadir nuevos storage backends

---

## 🎉 Beneficios al Usuario Final

1. ✅ **No más crashes** por falta de memoria
2. ✅ **Datos seguros** en actualizaciones
3. ✅ **Editar dibujos** guardados
4. ✅ **Exportar y compartir** fácilmente
5. ✅ **Versiones** de cada dibujo
6. ✅ **Galería rápida** con thumbnails
7. ✅ **Backup automático** de dibujos
8. ✅ **Gestión de espacio** visible
9. ✅ **Preparado para premium** (cloud sync)

---

**Creado**: 28 de Octubre, 2025
**Autor**: Análisis de Claude Code
**Estado**: Planificación aprobada - Listo para implementación
**Próxima revisión**: Después de Fase 1 (críticos)
