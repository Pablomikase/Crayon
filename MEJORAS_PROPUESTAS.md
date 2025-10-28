# Plan de Mejoras para Crayon - Análisis y Priorización

**Fecha de análisis**: 25 de Octubre, 2025
**Versión actual**: Basada en commit e5895a8
**Última actualización**: 28 de Octubre, 2025

---

## ✅ Mejoras Completadas

### Críticas
- ✅ **#1 - Corregir Inmutabilidad en EditorObject.BrushPath** (Commit d527718)
  - EditorObject.BrushPath ahora usa Path inmutable
  - Eliminado MutableState para prevenir memory leaks
  - Mejorada la inmutabilidad y predictibilidad del canvas

- ✅ **#2 - Implementar Persistencia Real en DrawingLocalRepositoryImpl** (Commit f9670e7)
  - Creada entidad DrawingDB para Room
  - DrawingLocalRepositoryImpl ahora usa el DAO correctamente
  - Base de datos actualizada a versión 2
  - Auto-población del catálogo inicial si la BD está vacía

- ✅ **#3 - Eliminar Asignación Directa a ViewModel desde UI** (Commit 04a5cfd)
  - EditorViewModel recibe Drawing por constructor (no lateinit var)
  - CanvasScreen usa `koinViewModel { parametersOf(drawing) }`
  - Módulo Koin actualizado para manejar parámetros dinámicos
  - Tests actualizados correctamente

- ✅ **#4 - Eliminar Operador !! No Seguro** (Commit c32d894)
  - Reemplazado `composableBounds!!` con `composableBounds?.let { }`
  - Manejo seguro de nullables previene crashes
  - Screenshot solo se ejecuta si bounds están disponibles

---

## Resumen Ejecutivo

### Estado Actual del Proyecto

**Crayon** es una aplicación Android de dibujo bien arquitecturada que sigue principios de Clean Architecture con separación modular por features. El proyecto demuestra buenas prácticas en:

- ✅ Arquitectura multi-módulo con separación de capas (Domain, Data, Feature)
- ✅ Single Activity Architecture con Jetpack Compose
- ✅ Patrón MVVM con flujo unidireccional de datos
- ✅ Inyección de dependencias con Koin
- ✅ Convention plugins para configuración estandarizada
- ✅ Room Database con operaciones asíncronas (Flow/suspend)

### Principales Problemas Identificados

Sin embargo, el proyecto presenta **issues críticos** que afectan la calidad, mantenibilidad y estabilidad:

1. **Violaciones de inmutabilidad**: Estado mutable escapando de clases inmutables
2. **Repository pattern incompleto**: DrawingLocalRepositoryImpl no usa el DAO
3. **Testing abandonado**: 50% de tests comentados, tests instrumentados deshabilitados
4. **Código incompleto en producción**: Features parcialmente implementadas (Undo, AddText)
5. **Inconsistencias de estado**: Mezcla de State y StateFlow sin criterio claro
6. **Dependencias inapropiadas**: ViewModels recibiendo Context directamente

### Métricas de Calidad

| Aspecto | Estado | Comentario |
|---------|--------|-----------|
| **Arquitectura** | 🟢 Bueno | Clean Architecture bien implementada |
| **Separación de capas** | 🟢 Bueno | Módulos correctamente separados |
| **Testing** | 🔴 Crítico | 50% tests deshabilitados, sin tests de integración |
| **Gestión de estado** | 🟡 Regular | Inconsistencias entre State/StateFlow |
| **Persistencia** | 🔴 Crítico | Repository de Drawings no funciona |
| **Manejo de errores** | 🟡 Regular | Básico pero sin recuperación ni retry |
| **Performance** | 🟡 Regular | Posibles memory leaks con paths mutables |
| **Calidad de código** | 🟡 Regular | Código comentado, debug code en producción |

---

## Mejoras Propuestas por Prioridad

---

## 🔴 PRIORIDAD CRÍTICA (Bloquea funcionalidad o causa bugs)

### 1. Corregir Inmutabilidad en EditorObject.BrushPath

**Problema**:
```kotlin
data class BrushPath(
    val path: MutableState<Path>,  // ❌ Estado mutable en clase inmutable
    val brushConfiguration: BrushConfiguration
)
```

**Impacto**:
- Posibles memory leaks
- Comportamiento impredecible en canvas
- Violación de principios de inmutabilidad

**Solución**:
```kotlin
data class BrushPath(
    val path: Path,  // ✅ Inmutable
    val brushConfiguration: BrushConfiguration
)
```

**Archivos afectados**:
- `feature/paintingcanvas/data/EditorObject.kt`
- `feature/paintingcanvas/EditorViewModel.kt`
- `feature/paintingcanvas/paintcreator/DrawingArea.kt`

**Estimación**: 2-3 horas

---

### 2. Implementar Persistencia Real en DrawingLocalRepositoryImpl

**Problema**:
```kotlin
class DrawingLocalRepositoryImpl(
    private val crayonDAO: CrayonDAO  // ❌ Parámetro inyectado pero NUNCA usado
): DrawingLocalDataSource {
    override fun getAllDrawing(): Flow<List<DrawingUI>> {
        val drawings = cataloge.mapIndexed { ... }  // ❌ Siempre devuelve datos estáticos
        return flow { emit(drawings) }
    }
}
```

**Impacto**:
- El repositorio no cumple su propósito (no accede a base de datos)
- Datos hardcodeados en lugar de persistentes
- Derrota el patrón repository

**Solución**:
1. Crear entidad `DrawingDB` en Room
2. Añadir queries al DAO:
   ```kotlin
   @Query("SELECT * FROM drawing")
   fun getDrawings(): Flow<List<DrawingDB>>

   @Insert(onConflict = OnConflictStrategy.REPLACE)
   suspend fun saveDrawing(drawing: DrawingDB)
   ```
3. Implementar mapeo correcto en el repositorio

**Archivos afectados**:
- `app/database/repository/DrawingLocalRepositoryImpl.kt`
- `app/database/CrayonDAO.kt`
- `app/database/models/` (nueva entidad DrawingDB)

**Estimación**: 4-6 horas

---

### 3. Eliminar Asignación Directa a ViewModel desde UI

**Problema**:
```kotlin
// CanvasScreen.kt
@Composable
fun CanvasScreen(..., editorViewModel: EditorViewModel = koinViewModel()) {
    editorViewModel.drawing = drawing  // ❌ UI modificando propiedades del ViewModel
}
```

**Impacto**:
- Violación de separación de concerns
- Estado manejado fuera del ViewModel
- Dificulta testing

**Solución**:
```kotlin
// EditorViewModel.kt
class EditorViewModel(
    private val applicationContext: Context,
    private val crayonDataSource: PaintingDataSource,
    initialDrawing: Drawing  // ✅ Recibir en constructor
) : ViewModel() {
    val drawing: Drawing = initialDrawing
}

// CanvasScreen.kt
@Composable
fun CanvasScreen(drawing: Drawing, ...) {
    val editorViewModel: EditorViewModel = koinViewModel {
        parametersOf(drawing)  // ✅ Pasar como parámetro
    }
}
```

**Archivos afectados**:
- `feature/paintingcanvas/EditorViewModel.kt`
- `feature/paintingcanvas/CanvasScreen.kt`
- `app/CrayonApp.kt` (actualizar módulo Koin)

**Estimación**: 1-2 horas

---

### 4. Eliminar Operador !! No Seguro

**Problema**:
```kotlin
// DrawingDesk.kt
viewModel.savePaint(view.screenshot(composableBounds!!))  // ❌ Puede causar crash
```

**Impacto**:
- Crash potencial si composableBounds es null
- Usuario pierde trabajo sin guardar

**Solución**:
```kotlin
composableBounds?.let { bounds ->
    viewModel.savePaint(view.screenshot(bounds))
} ?: run {
    // Mostrar error al usuario
    scope.launch {
        snackbarHostState.showSnackbar("Error: No se pudo guardar el dibujo")
    }
}
```

**Archivos afectados**:
- `feature/paintingcanvas/DrawingDesk.kt`

**Estimación**: 30 minutos

---

### 5. Corregir Uso de suspend en Funciones que Retornan Flow

**Problema**:
```kotlin
// PaintingLocalRepository.kt
override suspend fun getAllPaintings(): Flow<List<PaintingUI>>  // ❌ Flow no necesita suspend
```

**Impacto**:
- Anti-pattern que confunde sobre el comportamiento asíncrono
- Flow ya es asíncrono por naturaleza

**Solución**:
```kotlin
override fun getAllPaintings(): Flow<List<PaintingUI>> {
    return crayonDAO.getPaintings()
        .map { it.map { painting -> painting.asUIModel() } }
}
```

**Archivos afectados**:
- `app/database/repository/PaintingLocalRepository.kt`
- `domain/painting/data/PaintingDataSource.kt` (interfaz)

**Estimación**: 15 minutos

---

## 🟠 PRIORIDAD ALTA (Mejora calidad, testing, mantenibilidad)

### 6. Restaurar y Completar Suite de Tests

**Problema**:
- `EditorViewModelTest.kt`: Líneas 89-203 comentadas (tests de Undo, Brush events)
- `DashboardInstrumentedTest.kt`: Completamente comentado (292 líneas)
- `DashboardFloatingActionButtonTest.kt`: Solo tests básicos activos

**Impacto**:
- Sin cobertura para funcionalidades críticas
- Regresiones no detectadas
- Dificultad para refactorizar con confianza

**Solución**:
1. Descomentar tests uno por uno
2. Actualizar tests para reflejar cambios en el código
3. Añadir tests faltantes:
   - Edge cases (canvas vacío, paths muy largos)
   - Manejo de errores
   - Flujos de navegación completos

**Archivos afectados**:
- `feature/paintingcanvas/src/test/.../EditorViewModelTest.kt`
- `feature/dashboard/src/androidTest/.../DashboardInstrumentedTest.kt`

**Estimación**: 8-12 horas

---

### 7. Unificar Gestión de Estado (State vs StateFlow)

**Problema**:
```kotlin
// DashboardViewModel.kt
private val _paintingList: MutableState<PaintingsListState> = mutableStateOf(...)  // State
private val _drawingList: MutableStateFlow<DrawingListState> = MutableStateFlow(...)  // StateFlow

// Dashboard.kt
val paintingsListState = dashboardViewModel.paintingList.value  // Direct access
val drawingsListState = dashboardViewModel.drawingList.collectAsState().value  // Flow collection
```

**Impacto**:
- Inconsistencia en el codebase
- Confusión para nuevos desarrolladores
- Diferentes patterns de consumo en UI

**Solución**:
**Recomendación**: Usar StateFlow consistentemente en ViewModels

```kotlin
// ✅ Usar StateFlow en todos los ViewModels
private val _paintingList = MutableStateFlow(PaintingsListState())
val paintingList: StateFlow<PaintingsListState> = _paintingList.asStateFlow()

private val _drawingList = MutableStateFlow(DrawingListState())
val drawingList: StateFlow<DrawingListState> = _drawingList.asStateFlow()

// ✅ En Composables, usar collectAsState() consistentemente
val paintingsListState by dashboardViewModel.paintingList.collectAsState()
val drawingsListState by dashboardViewModel.drawingList.collectAsState()
```

**Justificación**:
- StateFlow integra mejor con coroutines y repositorios
- Más testeable con Turbine
- Mejor para operaciones asíncronas

**Archivos afectados**:
- `feature/dashboard/ui/DashboardViewModel.kt`
- `feature/dashboard/ui/Dashboard.kt`

**Estimación**: 2-3 horas

---

### 8. Eliminar Context de ViewModels

**Problema**:
```kotlin
class EditorViewModel(
    private val applicationContext: Context,  // ❌ ViewModel no debería tener Context
    private val crayonDataSource: PaintingDataSource
) : ViewModel()

class DashboardViewModel(
    private val applicationContext: Context,  // ❌ No usado pero inyectado
    private val paintingDataSource: PaintingDataSource,
    private val drawingDataSource: DrawingLocalDataSource
) : ViewModel()
```

**Impacto**:
- Acoplamiento innecesario
- Dificulta testing unitario
- Puede causar memory leaks si no es Application Context

**Solución**:

**Opción 1**: Si realmente se necesita Context (ej: para recursos):
```kotlin
// Inyectar Application directamente
class EditorViewModel(
    application: Application,
    private val crayonDataSource: PaintingDataSource
) : AndroidViewModel(application) {
    private val resources: Resources = application.resources
}
```

**Opción 2**: Mejor - Inyectar solo lo necesario:
```kotlin
// CrayonApp.kt - Crear provider de recursos
single {
    ResourceProvider(androidContext().resources)
}

// EditorViewModel.kt
class EditorViewModel(
    private val resourceProvider: ResourceProvider,
    private val crayonDataSource: PaintingDataSource
) : ViewModel()
```

**Archivos afectados**:
- `feature/paintingcanvas/EditorViewModel.kt`
- `feature/dashboard/ui/DashboardViewModel.kt`
- `app/CrayonApp.kt`

**Estimación**: 3-4 horas

---

### 9. Remover Catálogo Hardcodeado de ViewModels

**Problema**:
```kotlin
// DashboardViewModel.kt - Líneas 109-133
val cataloge = listOf<Drawing>(
    Drawing(name = "Ardilla", sourceId = R.drawable.drawing_animals_ardilla),
    Drawing(name = "Castañas", sourceId = R.drawable.drawing_animals_castanas),
    // ... 22 items más
)
```

**Impacto**:
- ViewModel con responsabilidades de datos
- Difícil añadir/modificar dibujos
- No sigue el patrón repository

**Solución**:
```kotlin
// Crear DrawingCatalogRepository
interface DrawingCatalogRepository {
    fun getAllDrawings(): List<Drawing>
}

class DrawingCatalogRepositoryImpl(
    private val resources: Resources
) : DrawingCatalogRepository {
    override fun getAllDrawings(): List<Drawing> {
        return listOf(
            Drawing("Ardilla", R.drawable.drawing_animals_ardilla),
            // ... resto de catalog
        )
    }
}

// DashboardViewModel.kt
class DashboardViewModel(
    private val paintingDataSource: PaintingDataSource,
    private val drawingDataSource: DrawingLocalDataSource,
    private val catalogRepository: DrawingCatalogRepository  // ✅ Inyectado
) : ViewModel() {
    private val catalog = catalogRepository.getAllDrawings()
}
```

**Archivos afectados**:
- `feature/dashboard/ui/DashboardViewModel.kt` (remover catalog)
- `app/database/repository/` (crear DrawingCatalogRepositoryImpl)
- `domain/drawing/data/` (crear interfaz DrawingCatalogRepository)
- `app/CrayonApp.kt` (inyectar en Koin)

**Estimación**: 2-3 horas

---

### 10. Eliminar Todo el Código Comentado

**Problema**:
- `EditorViewModel.kt`: 94 líneas comentadas (AddText feature, Undo logic)
- `EditorViewModelTest.kt`: 114 líneas de tests comentados
- `DashboardInstrumentedTest.kt`: 292 líneas comentadas
- `DrawingArea.kt`: Datos de testing al final del archivo

**Impacto**:
- Confusión sobre qué está activo
- Dificulta lectura del código
- Aumenta tamaño de archivos innecesariamente

**Solución**:
1. Para código que se quiere recuperar: crear issues en GitHub con el código
2. Para tests: descomentar y arreglar (ver item #6) o eliminar permanentemente
3. Para features abandonadas: eliminar completamente

**Archivos afectados**:
- `feature/paintingcanvas/EditorViewModel.kt`
- `feature/paintingcanvas/src/test/.../EditorViewModelTest.kt`
- `feature/dashboard/src/androidTest/.../DashboardInstrumentedTest.kt`
- `feature/paintingcanvas/paintcreator/DrawingArea.kt`

**Estimación**: 1-2 horas

---

## 🟡 PRIORIDAD MEDIA (Mejoras incrementales)

### 11. Implementar Manejo de Errores Robusto

**Problema actual**:
```kotlin
// EditorViewModel.kt
try {
    // ... screenshot logic
    return ScreenshotImageResult.Success(screenshotBitmap)
} catch (exception: Exception) {  // ❌ Catch genérico
    return ScreenshotImageResult.Error(exception)
}
```

**Mejoras propuestas**:

1. **Definir excepciones específicas**:
```kotlin
sealed class DrawingException(message: String) : Exception(message) {
    class SaveFailed(cause: Throwable) : DrawingException("Failed to save drawing: ${cause.message}")
    class LoadFailed(drawingId: Int) : DrawingException("Failed to load drawing $drawingId")
    class InvalidPath : DrawingException("Invalid drawing path")
}
```

2. **Implementar logging con Firebase Crashlytics**:
```kotlin
private fun logError(error: Throwable, context: String) {
    FirebaseCrashlytics.getInstance().apply {
        setCustomKey("context", context)
        recordException(error)
    }
    Log.e(TAG, "$context: ${error.message}", error)
}
```

3. **Añadir retry logic para operaciones de I/O**:
```kotlin
suspend fun <T> retryIO(
    times: Int = 3,
    initialDelay: Long = 100,
    maxDelay: Long = 1000,
    factor: Double = 2.0,
    block: suspend () -> T
): T {
    var currentDelay = initialDelay
    repeat(times - 1) {
        try {
            return block()
        } catch (e: IOException) {
            delay(currentDelay)
            currentDelay = (currentDelay * factor).toLong().coerceAtMost(maxDelay)
        }
    }
    return block() // last attempt
}
```

**Archivos a crear/modificar**:
- `domain/common/error/DrawingException.kt` (nuevo)
- `app/util/ErrorHandler.kt` (nuevo)
- `feature/paintingcanvas/EditorViewModel.kt`
- `feature/dashboard/ui/DashboardViewModel.kt`

**Estimación**: 4-5 horas

---

### 12. Añadir Paginación a Consultas de Base de Datos

**Problema**:
```kotlin
@Query("SELECT * FROM painting")
fun getPaintings(): Flow<List<PaintingDB>>  // ❌ Carga TODOS los registros
```

**Impacto**:
- Problemas de performance con muchas pinturas
- Alto consumo de memoria
- UI lagueada con listas grandes

**Solución**:

**Opción 1**: Paginación simple con LIMIT/OFFSET:
```kotlin
@Query("SELECT * FROM painting ORDER BY id DESC LIMIT :limit OFFSET :offset")
fun getPaintingsPaginated(limit: Int, offset: Int): Flow<List<PaintingDB>>
```

**Opción 2**: Usar Paging 3 (recomendado):
```kotlin
// CrayonDAO.kt
@Query("SELECT * FROM painting ORDER BY id DESC")
fun getPaintingsPaged(): PagingSource<Int, PaintingDB>

// PaintingLocalRepository.kt
override fun getAllPaintings(): Flow<PagingData<PaintingUI>> {
    return Pager(
        config = PagingConfig(
            pageSize = 20,
            enablePlaceholders = false
        ),
        pagingSourceFactory = { crayonDAO.getPaintingsPaged() }
    ).flow.map { pagingData ->
        pagingData.map { it.asUIModel() }
    }
}

// DashboardViewModel.kt
val paintingsPagingFlow: Flow<PagingData<PaintingUI>> =
    paintingDataSource.getAllPaintings()
        .cachedIn(viewModelScope)
```

**Dependencias a añadir**:
```kotlin
implementation("androidx.paging:paging-runtime:3.2.1")
implementation("androidx.paging:paging-compose:3.2.1")
```

**Archivos afectados**:
- `app/database/CrayonDAO.kt`
- `app/database/repository/PaintingLocalRepository.kt`
- `domain/painting/data/PaintingDataSource.kt`
- `feature/dashboard/ui/DashboardViewModel.kt`
- `feature/dashboard/ui/Dashboard.kt`

**Estimación**: 5-6 horas

---

### 13. Refactorizar Lógica de Screenshot a Servicio Dedicado

**Problema**:
```kotlin
// EditorViewModel.kt - Extension function en ViewModel
fun View.screenshot(bounds: Rect): ScreenshotImageResult {
    // ... 30 líneas de lógica de screenshot
}
```

**Impacto**:
- ViewModel acoplado a Android View
- Difícil de testear
- Lógica no reutilizable

**Solución**:
```kotlin
// Crear servicio dedicado
interface ScreenshotService {
    suspend fun captureView(view: View, bounds: Rect): ScreenshotResult
}

class ScreenshotServiceImpl : ScreenshotService {
    override suspend fun captureView(view: View, bounds: Rect): ScreenshotResult {
        return withContext(Dispatchers.Default) {
            try {
                val bitmap = Bitmap.createBitmap(
                    bounds.width(),
                    bounds.height(),
                    Bitmap.Config.ARGB_8888
                )
                val canvas = Canvas(bitmap)
                canvas.translate(-bounds.left.toFloat(), -bounds.top.toFloat())
                view.draw(canvas)

                ScreenshotResult.Success(bitmap)
            } catch (e: Exception) {
                ScreenshotResult.Error(e)
            }
        }
    }
}

// EditorViewModel.kt
class EditorViewModel(
    private val screenshotService: ScreenshotService,  // ✅ Inyectado
    private val crayonDataSource: PaintingDataSource
) : ViewModel() {

    suspend fun savePaint(view: View, bounds: Rect) {
        when (val result = screenshotService.captureView(view, bounds)) {
            is ScreenshotResult.Success -> {
                saveBitmapImage(result.bitmap, drawing.name)
            }
            is ScreenshotResult.Error -> {
                // Handle error
            }
        }
    }
}
```

**Archivos a crear/modificar**:
- `app/service/ScreenshotService.kt` (nuevo)
- `app/service/ScreenshotServiceImpl.kt` (nuevo)
- `feature/paintingcanvas/EditorViewModel.kt` (refactorizar)
- `app/CrayonApp.kt` (inyectar servicio)

**Estimación**: 3-4 horas

---

### 14. Añadir Validación a Modelos de Datos

**Problema**:
```kotlin
data class PaintingUI(
    val name: String,      // ❌ Puede ser vacío
    val width: Int,        // ❌ Puede ser negativo
    val height: Int,       // ❌ Puede ser negativo
    val isLandscape: Boolean,
    val drawingName: String,
    val path: String       // ❌ Puede ser path inválido
)
```

**Solución**:
```kotlin
// Crear value objects con validación
@JvmInline
value class DrawingName(val value: String) {
    init {
        require(value.isNotBlank()) { "Drawing name cannot be blank" }
        require(value.length <= 50) { "Drawing name too long" }
    }
}

@JvmInline
value class Dimension(val pixels: Int) {
    init {
        require(pixels > 0) { "Dimension must be positive" }
        require(pixels <= 10000) { "Dimension too large" }
    }
}

data class PaintingUI(
    val name: DrawingName,
    val width: Dimension,
    val height: Dimension,
    val isLandscape: Boolean,
    val drawingName: DrawingName,
    val path: String  // Podría ser FilePath value class
) {
    companion object {
        fun create(
            name: String,
            width: Int,
            height: Int,
            isLandscape: Boolean,
            drawingName: String,
            path: String
        ): Result<PaintingUI> {
            return runCatching {
                PaintingUI(
                    name = DrawingName(name),
                    width = Dimension(width),
                    height = Dimension(height),
                    isLandscape = isLandscape,
                    drawingName = DrawingName(drawingName),
                    path = path
                )
            }
        }
    }
}
```

**Archivos afectados**:
- `domain/painting/entity/PaintingUI.kt`
- `domain/drawing/entity/DrawingUI.kt`
- `app/database/repository/PaintingLocalRepository.kt` (manejo de errores de validación)

**Estimación**: 3-4 horas

---

### 15. Implementar Feature Settings

**Problema**:
```kotlin
// Dashboard.kt - Líneas 70-72
NavigationDestination.SETTINGS -> {
    // Settings() // TODO: create Settings screen
}
```

**Propuesta**:
Pantalla de configuración con:
- Tamaño de pincel por defecto
- Colores favoritos
- Resolución de canvas por defecto
- Configuración de guardado automático
- Tema claro/oscuro
- Acerca de / Versión

**Solución**:
```kotlin
// Crear DataStore para preferencias
object SettingsKeys {
    val DEFAULT_BRUSH_SIZE = intPreferencesKey("default_brush_size")
    val DEFAULT_COLOR = stringPreferencesKey("default_color")
    val AUTO_SAVE = booleanPreferencesKey("auto_save")
    val THEME_MODE = stringPreferencesKey("theme_mode")
}

// SettingsRepository
interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun updateBrushSize(size: Int)
    suspend fun updateDefaultColor(color: String)
    suspend fun updateAutoSave(enabled: Boolean)
}

// SettingsScreen composable
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = koinViewModel(),
    onNavigateBack: () -> Unit
) {
    // UI con PreferenceScreen-like items
}
```

**Archivos a crear**:
- `feature/settings/ui/SettingsScreen.kt`
- `feature/settings/ui/SettingsViewModel.kt`
- `app/settings/SettingsRepository.kt`
- `domain/settings/entity/AppSettings.kt`

**Dependencias**:
```kotlin
implementation("androidx.datastore:datastore-preferences:1.0.0")
```

**Estimación**: 6-8 horas

---

### 16. Completar Implementación de Undo/Redo

**Problema**:
```kotlin
// EditorViewModel.kt - Líneas 72-94 comentadas
/*
is EditorEvent.Undo -> {
    if (uiState.value.drawingObjects.isNotEmpty()) {
        // ... lógica comentada
    }
}
*/
```

**Solución**:

**Opción 1**: Stack simple para Undo/Redo:
```kotlin
// EditorState.kt - Añadir historia
data class EditorState(
    val drawingObjects: List<EditorObject> = listOf(),
    val history: List<List<EditorObject>> = listOf(),  // Stack de estados anteriores
    val redoStack: List<List<EditorObject>> = listOf(), // Stack para redo
    // ... resto de propiedades
)

// EditorViewModel.kt
is EditorEvent.Undo -> {
    val current = uiState.value.drawingObjects
    val history = uiState.value.history

    if (history.isNotEmpty()) {
        val previousState = history.last()
        uiState.update {
            it.copy(
                drawingObjects = previousState,
                history = history.dropLast(1),
                redoStack = uiState.value.redoStack + listOf(current)
            )
        }
    }
}

is EditorEvent.Redo -> {
    val redoStack = uiState.value.redoStack

    if (redoStack.isNotEmpty()) {
        val nextState = redoStack.last()
        uiState.update {
            it.copy(
                drawingObjects = nextState,
                history = uiState.value.history + listOf(uiState.value.drawingObjects),
                redoStack = redoStack.dropLast(1)
            )
        }
    }
}

// Guardar en historia al completar cada trazo
is EditorEvent.Touch.Up -> {
    // ... lógica existente de finalizar trazo

    uiState.update {
        it.copy(
            history = (it.history + listOf(it.drawingObjects)).takeLast(MAX_UNDO_STEPS)
        )
    }
}
```

**Opción 2**: Command pattern (más robusto):
```kotlin
sealed interface DrawingCommand {
    fun execute(state: EditorState): EditorState
    fun undo(state: EditorState): EditorState

    data class AddPath(val path: EditorObject.BrushPath) : DrawingCommand {
        override fun execute(state: EditorState) =
            state.copy(drawingObjects = state.drawingObjects + path)

        override fun undo(state: EditorState) =
            state.copy(drawingObjects = state.drawingObjects - path)
    }
}

class CommandHistory {
    private val undoStack = mutableListOf<DrawingCommand>()
    private val redoStack = mutableListOf<DrawingCommand>()

    fun execute(command: DrawingCommand, currentState: EditorState): EditorState {
        undoStack.add(command)
        redoStack.clear()
        return command.execute(currentState)
    }

    fun undo(currentState: EditorState): EditorState? {
        val command = undoStack.removeLastOrNull() ?: return null
        redoStack.add(command)
        return command.undo(currentState)
    }

    fun redo(currentState: EditorState): EditorState? {
        val command = redoStack.removeLastOrNull() ?: return null
        undoStack.add(command)
        return command.execute(currentState)
    }
}
```

**Archivos afectados**:
- `feature/paintingcanvas/data/EditorState.kt`
- `feature/paintingcanvas/data/EditorEvent.kt`
- `feature/paintingcanvas/EditorViewModel.kt`
- `feature/paintingcanvas/DrawingDesk.kt` (UI para botones Undo/Redo)

**Estimación**: 4-6 horas (Opción 1) o 6-8 horas (Opción 2)

---

## 🟢 PRIORIDAD BAJA (Nice to have, optimizaciones)

### 17. Optimizar Renderizado de Canvas

**Problema**:
```kotlin
// DrawingArea.kt
(drawingObjects + currentPath)
    .filterIsInstance<EditorObject.BrushPath>()  // ❌ Crea nueva lista cada frame
    .forEach { brushPath ->
        drawPath(...)
    }
```

**Solución**:
```kotlin
// Opción 1: Cachear paths renderizados
@Composable
fun DrawingArea(drawingObjects: List<EditorObject>, ...) {
    val cachedPicture = remember(drawingObjects) {
        // Renderizar objects estáticos a Picture
        Picture().apply {
            val canvas = beginRecording(width, height)
            drawingObjects.forEach { obj ->
                when (obj) {
                    is EditorObject.BrushPath -> canvas.drawPath(obj.path, ...)
                }
            }
            endRecording()
        }
    }

    Canvas(modifier) {
        // Dibujar picture cacheado
        drawPicture(cachedPicture)

        // Solo dibujar currentPath que cambia
        currentPath?.let { drawPath(it.path, ...) }
    }
}

// Opción 2: Usar DrawScope.drawIntoCanvas con nativeCanvas
Canvas(modifier) {
    drawIntoCanvas { canvas ->
        // Usar hardware acceleration
        val paint = Paint().apply {
            isAntiAlias = true
            isDither = true
        }

        drawingObjects.forEach { obj ->
            when (obj) {
                is EditorObject.BrushPath -> {
                    paint.color = obj.brushConfiguration.color
                    paint.strokeWidth = obj.brushConfiguration.thickness
                    canvas.nativeCanvas.drawPath(obj.path, paint.asFrameworkPaint())
                }
            }
        }
    }
}
```

**Archivos afectados**:
- `feature/paintingcanvas/paintcreator/DrawingArea.kt`

**Estimación**: 3-4 horas

---

### 18. Añadir Indices a Base de Datos

**Problema**:
```kotlin
@Entity(tableName = "painting")
data class PaintingDB(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val width: Int,
    val height: Int,
    val isLandscape: Boolean,
    val drawingName: String,  // ❌ Frecuentemente usado en WHERE pero sin índice
    val path: String
)
```

**Solución**:
```kotlin
@Entity(
    tableName = "painting",
    indices = [
        Index(value = ["drawingName"]),  // Para filtrado por drawing
        Index(value = ["id", "drawingName"])  // Para queries compuestas
    ]
)
data class PaintingDB(...)

// Queries optimizadas
@Query("SELECT * FROM painting WHERE drawingName = :name ORDER BY id DESC")
fun getPaintingsByDrawing(name: String): Flow<List<PaintingDB>>
```

**Archivos afectados**:
- `app/database/models/PaintingDB.kt`
- `app/database/CrayonDAO.kt` (añadir queries específicas)

**Estimación**: 1 hora

---

### 19. Implementar Guardado Automático

**Propuesta**:
Guardar automáticamente el trabajo en progreso cada X segundos o después de Y trazos.

**Solución**:
```kotlin
// EditorViewModel.kt
private var autoSaveJob: Job? = null
private val AUTO_SAVE_INTERVAL = 30_000L // 30 segundos

fun startAutoSave(view: View, bounds: Rect) {
    autoSaveJob?.cancel()
    autoSaveJob = viewModelScope.launch {
        while (isActive) {
            delay(AUTO_SAVE_INTERVAL)
            if (uiState.value.drawingObjects.isNotEmpty()) {
                saveDraft(view, bounds)
            }
        }
    }
}

private suspend fun saveDraft(view: View, bounds: Rect) {
    // Guardar como draft separado
    val draftName = "${drawing.name}_draft_${System.currentTimeMillis()}"
    // ... lógica de guardado sin mostrar snackbar
}

override fun onCleared() {
    autoSaveJob?.cancel()
    super.onCleared()
}
```

**Archivos afectados**:
- `feature/paintingcanvas/EditorViewModel.kt`
- `feature/paintingcanvas/CanvasScreen.kt`

**Estimación**: 2-3 horas

---

### 20. Consolidar Dependencias de Testing

**Problema**:
```kotlin
// build.gradle.kts
testImplementation("org.mockito:mockito-core:5.7.0")
testImplementation("org.mockito.kotlin:mockito-kotlin:5.2.1")
testImplementation("io.mockk:mockk:1.13.8")  // ❌ Mockito Y MockK
```

**Solución**:
**Recomendación**: Usar solo MockK (más idiomático para Kotlin)

```kotlin
// Remover Mockito
// testImplementation("org.mockito:mockito-core:5.7.0")
// testImplementation("org.mockito.kotlin:mockito-kotlin:5.2.1")

// Mantener solo MockK
testImplementation("io.mockk:mockk:1.13.8")
testImplementation("io.mockk:mockk-android:1.13.8")
androidTestImplementation("io.mockk:mockk-android:1.13.8")

// Actualizar tests a usar MockK syntax
```

**Actualizar tests**:
```kotlin
// Antes (Mockito)
val mockDataSource = mock<PaintingDataSource>()
whenever(mockDataSource.getAllPaintings()).thenReturn(flow { emit(emptyList()) })

// Después (MockK)
val mockDataSource = mockk<PaintingDataSource>()
every { mockDataSource.getAllPaintings() } returns flow { emit(emptyList()) }
```

**Archivos afectados**:
- `app/build.gradle.kts`
- Todos los archivos de test que usen Mockito

**Estimación**: 2-3 horas

---

### 21. Remover Dependencias No Usadas

**Problema**:
```kotlin
implementation("com.airbnb.android:lottie-compose:6.3.0")  // ❌ No usado en el proyecto
```

**Solución**:
1. Buscar todas las referencias a Lottie
2. Si no hay ninguna, remover de gradle
3. Ejecutar build para verificar

```bash
# Buscar uso de Lottie
rg "LottieAnimation|rememberLottieComposition" --type kt
```

**Archivos afectados**:
- `build.gradle.kts` (app y/o feature modules)

**Estimación**: 30 minutos

---

### 22. Implementar Feature de Texto

**Problema**:
Feature AddText comentada en EditorViewModel (líneas 58-71)

**Propuesta**:
Permitir añadir texto al canvas con:
- Selector de fuente
- Tamaño de texto
- Color
- Posicionamiento con drag

**Solución** (esquema):
```kotlin
// EditorObject.kt
sealed class EditorObject {
    data class BrushPath(...) : EditorObject()

    data class Text(
        val content: String,
        val position: Offset,
        val textStyle: TextStyle,
        val color: Color
    ) : EditorObject()
}

// EditorEvent.kt
sealed class EditorEvent {
    data class AddText(
        val text: String,
        val position: Offset
    ) : EditorEvent()

    data class UpdateTextPosition(
        val textId: String,
        val newPosition: Offset
    ) : EditorEvent()
}

// DrawingArea.kt - renderizado
when (obj) {
    is EditorObject.BrushPath -> { /* ... */ }
    is EditorObject.Text -> {
        drawContext.canvas.nativeCanvas.drawText(
            obj.content,
            obj.position.x,
            obj.position.y,
            android.graphics.Paint().apply {
                color = obj.color.toArgb()
                textSize = obj.textStyle.fontSize.value
            }
        )
    }
}
```

**Archivos afectados**:
- `feature/paintingcanvas/data/EditorObject.kt`
- `feature/paintingcanvas/data/EditorEvent.kt`
- `feature/paintingcanvas/EditorViewModel.kt`
- `feature/paintingcanvas/DrawingDesk.kt` (UI para añadir texto)
- `feature/paintingcanvas/paintcreator/DrawingArea.kt`

**Estimación**: 8-10 horas

---

### 23. Añadir Tests de Integración

**Propuesta**:
Tests end-to-end que verifiquen flujos completos:

1. **Flujo de creación de dibujo**:
   - Navegar desde dashboard al canvas
   - Dibujar varios trazos
   - Cambiar color y grosor
   - Guardar
   - Verificar que aparece en dashboard

2. **Flujo de edición**:
   - Abrir dibujo existente
   - Modificar
   - Guardar
   - Verificar cambios

3. **Flujo de error**:
   - Simular fallo de guardado
   - Verificar mensaje de error
   - Verificar que datos no se pierden

**Solución**:
```kotlin
@RunWith(AndroidJUnit4::class)
@HiltAndroidTest  // O usar Koin testing
class DrawingFlowIntegrationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun completeDrawingFlow_createSaveAndVerify() {
        // 1. Verify dashboard is shown
        composeTestRule.onNodeWithText("Dashboard").assertIsDisplayed()

        // 2. Click on a drawing template
        composeTestRule.onNodeWithTag("drawing_card_0").performClick()

        // 3. Wait for canvas to load
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithTag("canvas")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // 4. Draw on canvas
        composeTestRule.onNodeWithTag("canvas").performTouchInput {
            val start = Offset(100f, 100f)
            val end = Offset(200f, 200f)
            swipe(start, end, durationMillis = 100)
        }

        // 5. Change color
        composeTestRule.onNodeWithTag("color_red").performClick()

        // 6. Draw again
        composeTestRule.onNodeWithTag("canvas").performTouchInput {
            swipe(Offset(150f, 150f), Offset(250f, 250f))
        }

        // 7. Save
        composeTestRule.onNodeWithTag("save_button").performClick()

        // 8. Verify success message
        composeTestRule.onNodeWithText("Dibujo guardado").assertIsDisplayed()

        // 9. Go back to dashboard
        composeTestRule.onNodeWithContentDescription("Navigate back").performClick()

        // 10. Verify saved drawing appears in gallery
        composeTestRule.onNodeWithTag("painting_card").assertExists()
    }
}
```

**Archivos a crear**:
- `app/src/androidTest/.../integration/DrawingFlowIntegrationTest.kt`
- `app/src/androidTest/.../integration/NavigationIntegrationTest.kt`
- `app/src/androidTest/.../integration/ErrorHandlingIntegrationTest.kt`

**Estimación**: 10-12 horas

---

### 24. Implementar Exportación de Imágenes

**Propuesta**:
Permitir exportar dibujos en diferentes formatos y calidades:
- PNG (actual)
- JPEG con selector de calidad
- Compartir directamente a otras apps

**Solución**:
```kotlin
sealed class ExportFormat {
    data class PNG(val compression: Int = 100) : ExportFormat()
    data class JPEG(val quality: Int = 90) : ExportFormat()
}

interface ImageExportService {
    suspend fun export(
        bitmap: Bitmap,
        format: ExportFormat,
        fileName: String
    ): Result<Uri>

    suspend fun share(uri: Uri, context: Context)
}

class ImageExportServiceImpl : ImageExportService {
    override suspend fun export(
        bitmap: Bitmap,
        format: ExportFormat,
        fileName: String
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val (compressFormat, quality) = when (format) {
                is ExportFormat.PNG -> Bitmap.CompressFormat.PNG to format.compression
                is ExportFormat.JPEG -> Bitmap.CompressFormat.JPEG to format.quality
            }

            val file = File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES
            ), "Crayon/$fileName")

            file.parentFile?.mkdirs()
            FileOutputStream(file).use { out ->
                bitmap.compress(compressFormat, quality, out)
            }

            Uri.fromFile(file)
        }
    }

    override suspend fun share(uri: Uri, context: Context) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Compartir dibujo"))
    }
}
```

**UI en DrawingDesk**:
```kotlin
// Añadir botón de exportar
IconButton(onClick = { showExportDialog = true }) {
    Icon(Icons.Default.Share, "Export")
}

// Dialog de opciones de exportación
if (showExportDialog) {
    ExportDialog(
        onDismiss = { showExportDialog = false },
        onExport = { format ->
            viewModel.exportDrawing(format)
        }
    )
}
```

**Archivos a crear/modificar**:
- `app/service/ImageExportService.kt` (nuevo)
- `feature/paintingcanvas/EditorViewModel.kt`
- `feature/paintingcanvas/DrawingDesk.kt`
- `feature/paintingcanvas/ui/ExportDialog.kt` (nuevo)

**Estimación**: 4-5 horas

---

## 📊 Resumen de Estimaciones

### Por Prioridad

| Prioridad | Cantidad Items | Estimación Total |
|-----------|----------------|------------------|
| 🔴 Crítica | 5 items | 8-13.5 horas |
| 🟠 Alta | 5 items | 18-26 horas |
| 🟡 Media | 6 items | 29-39 horas |
| 🟢 Baja | 8 items | 33-44.5 horas |
| **TOTAL** | **24 items** | **88-123 horas** |

### Recomendación de Implementación

**Sprint 1** (1-2 semanas): Prioridad Crítica
- Items #1-5
- **Objetivo**: Corregir bugs críticos y antipatrones
- **Resultado**: Base de código más estable y mantenible

**Sprint 2** (2-3 semanas): Prioridad Alta
- Items #6-10
- **Objetivo**: Mejorar testing y consistencia del código
- **Resultado**: Proyecto más robusto y listo para escalar

**Sprint 3** (2-3 semanas): Prioridad Media
- Items #11-16
- **Objetivo**: Añadir features y mejorar UX
- **Resultado**: Aplicación más completa y profesional

**Sprint 4+** (Continuo): Prioridad Baja
- Items #17-24
- **Objetivo**: Optimizaciones y features avanzadas
- **Resultado**: App pulida y lista para producción

---

## 🎯 Quick Wins (Implementación rápida, alto impacto)

Si tienes tiempo limitado, prioriza estos items que dan máximo valor con mínimo esfuerzo:

1. **#4 - Eliminar operador !!** (30 min) - Evita crashes
2. **#5 - Corregir suspend en Flow** (15 min) - Corrección conceptual importante
3. **#10 - Eliminar código comentado** (1-2h) - Mejora legibilidad inmediata
4. **#21 - Remover dependencias no usadas** (30 min) - Reduce tamaño de APK
5. **#18 - Añadir índices a DB** (1h) - Mejora performance

**Total Quick Wins**: 3-4.5 horas para mejoras significativas

---

## 📝 Notas Finales

### Puntos Fuertes del Proyecto

1. **Arquitectura sólida**: Clean Architecture bien implementada
2. **Modularización efectiva**: Separación clara de responsabilidades
3. **Tecnologías modernas**: Compose, Room, Koin, Flow
4. **Convenciones claras**: Convention plugins estandarizan configuración
5. **Documentación**: CLAUDE.md excelente guía del proyecto

### Áreas de Atención Continua

1. **Testing**: Mantener cobertura > 80% con tests actualizados
2. **Performance**: Monitorear con Android Profiler regularmente
3. **Code reviews**: Asegurar que nuevos cambios siguen los patrones
4. **Documentación**: Actualizar CLAUDE.md con cada cambio arquitectónico

### Próximos Pasos Sugeridos

1. Crear issues en GitHub para cada item de este documento
2. Etiquetar por prioridad (critical, high, medium, low)
3. Asignar a sprints según roadmap del proyecto
4. Definir Definition of Done para cada item:
   - Código implementado
   - Tests escritos y pasando
   - Code review aprobado
   - Documentación actualizada

---

**Documento generado el**: 25 de Octubre, 2025
**Próxima revisión recomendada**: Después de implementar items críticos

---

## Apéndice: Comandos Útiles

```bash
# Ejecutar solo tests unitarios
./gradlew test

# Ejecutar tests instrumentados
./gradlew connectedAndroidTest

# Generar reporte de cobertura
./gradlew jacocoTestReport
# Ver en: app/build/reports/jacoco/jacocoTestReport/html/index.html

# Limpiar y rebuild
./gradlew clean build

# Analizar dependencias no usadas
./gradlew app:dependencies > dependencies.txt

# Verificar código con lint
./gradlew lint
```
