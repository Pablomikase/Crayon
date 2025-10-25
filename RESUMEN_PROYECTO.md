# Crayon - Resumen de Proyecto para Sesiones Futuras

**Última actualización**: 25 de Octubre, 2025

---

## 📋 Descripción del Proyecto

**Crayon** es una aplicación Android de dibujo/pintura construida con Jetpack Compose que sigue principios de Clean Architecture. Permite a usuarios crear dibujos usando diversas herramientas (pincel, borrador) y gestionar su galería de obras.

### Información Básica

- **Lenguaje**: Kotlin
- **UI Framework**: Jetpack Compose + Material3
- **Arquitectura**: Clean Architecture + MVVM
- **Navegación**: Single Activity con Compose Navigation
- **DI**: Koin
- **Base de datos**: Room (async con Flow/suspend)
- **Min SDK**: 24 | **Target SDK**: 36
- **JVM Target**: 11

---

## 🏗️ Estructura de Módulos

```
Crayon/
├── app/                          # Orquestación + Database
│   ├── database/                 # Room DB, DAOs, Repositories
│   │   ├── CrayonDataBase.kt
│   │   ├── CrayonDAO.kt
│   │   ├── models/               # PaintingDB, DrawingDB
│   │   └── repository/           # Implementaciones
│   ├── CrayonApp.kt              # Koin setup
│   └── MainActivity.kt           # NavHost
│
├── feature/                      # UI + Presentation
│   ├── dashboard/                # Galería de dibujos
│   │   └── ui/
│   │       ├── Dashboard.kt
│   │       └── DashboardViewModel.kt
│   ├── paintingcanvas/           # Canvas de dibujo
│   │   ├── CanvasScreen.kt
│   │   ├── DrawingDesk.kt
│   │   ├── EditorViewModel.kt
│   │   └── data/                 # EditorState, EditorEvent, EditorObject
│   └── common/                   # Theme, componentes compartidos
│
├── domain/                       # Business logic (Pure Kotlin)
│   ├── painting/
│   │   ├── entity/PaintingUI.kt
│   │   └── data/PaintingDataSource.kt  # Interface
│   └── drawing/
│       ├── entity/DrawingUI.kt
│       └── data/DrawingLocalDataSource.kt
│
└── build-logic/convention/       # Gradle Convention Plugins
    └── src/main/java/
        ├── AndroidApplicationConventionPlugin.kt
        ├── AndroidFeatureConventionPlugin.kt
        └── ...
```

---

## 🎯 Patrones y Convenciones

### Clean Architecture Layers

| Layer | Módulos | Responsabilidad | Dependencias |
|-------|---------|-----------------|--------------|
| **Domain** | `:domain:*` | Entidades, interfaces | Ninguna (Pure Kotlin) |
| **Data** | `app/database/` | Room, Repositorios | Domain (interfaces) |
| **Presentation** | `:feature:*` | UI (Compose), ViewModels | Domain |
| **App** | `:app` | DI, Navigation, Orchestration | Feature + Domain |

### Reglas de Dependencias

```
✅ PERMITIDO:
- feature → domain
- feature → feature:common
- app → feature
- app → domain

❌ PROHIBIDO:
- domain → feature
- domain → app
- feature → app
- feature → data (usar interfaces de domain)
```

### Convention Plugins

| Plugin | Uso |
|--------|-----|
| `pdaa.android.feature` | Módulos de features (incluye Compose + Navigation) |
| `pdaa.android.library.compose` | Librerías con UI Compose |
| `pdaa.android.library` | Librerías Android sin UI |
| `pdaa.android.application.compose` | Módulo app principal |

---

## 🔑 Componentes Clave

### ViewModels

**EditorViewModel** (`feature/paintingcanvas/`)
- Gestiona estado del canvas de dibujo
- Maneja eventos de touch (Down, Move, Up)
- Selección de herramientas (Brush, Eraser)
- Screenshot y guardado de imágenes
- **Estado**: `MutableStateFlow<EditorState>`

**DashboardViewModel** (`feature/dashboard/`)
- Lista de paintings guardados
- Lista de drawings disponibles (templates)
- **Estados**: `MutableState<PaintingsListState>`, `MutableStateFlow<DrawingListState>`

### Gestión de Estado

**Patrón actual**: Inmutabilidad con `copy()`
```kotlin
data class EditorState(
    val drawingObjects: List<EditorObject> = listOf(),
    val selectedTool: EditorTool? = null,
    val bottomBarState: Boolean = true,
    // ... todas las propiedades val
)

// Actualización
uiState.update { it.copy(selectedTool = newTool) }
```

**Eventos**: Sealed classes
```kotlin
sealed class EditorEvent {
    data class SelectTool(val tool: EditorTool) : EditorEvent()
    data class UpdateColor(val color: Color) : EditorEvent()
    sealed class Touch : EditorEvent() {
        data class Down(val position: Offset) : Touch()
        data class Move(val position: Offset) : Touch()
        object Up : Touch()
    }
}
```

### Navegación

**Rutas**:
- `"dashboard"` - Pantalla principal (galería)
- `"canvas/{drawingIndex}"` - Canvas de dibujo con argumento

```kotlin
// MainActivity.kt
NavHost(navController, startDestination = "dashboard") {
    composable("dashboard") { Dashboard(...) }
    composable("canvas/{drawingIndex}") { CanvasScreen(...) }
}
```

---

## 🐛 Problemas Conocidos (Estado Actual)

### 🔴 Críticos

1. **Estado mutable en clase inmutable**
   - `EditorObject.BrushPath` tiene `MutableState<Path>`
   - Ubicación: `feature/paintingcanvas/data/EditorObject.kt`

2. **Repository sin implementación real**
   - `DrawingLocalRepositoryImpl` no usa el DAO inyectado
   - Siempre retorna datos hardcodeados
   - Ubicación: `app/database/repository/DrawingLocalRepositoryImpl.kt`

3. **Asignación directa desde UI**
   - `editorViewModel.drawing = drawing` en `CanvasScreen.kt`
   - Violación de separación de concerns

4. **Operador !! peligroso**
   - `composableBounds!!` puede causar crash
   - Ubicación: `feature/paintingcanvas/DrawingDesk.kt`

5. **Uso incorrecto de suspend**
   - `suspend fun getAllPaintings(): Flow<...>` (Flow no necesita suspend)
   - Ubicación: `PaintingDataSource.kt` y `PaintingLocalRepository.kt`

### 🟠 Altos

1. **50% de tests deshabilitados**
   - Tests comentados en `EditorViewModelTest.kt` (líneas 89-203)
   - `DashboardInstrumentedTest.kt` completamente comentado (292 líneas)

2. **Inconsistencia State vs StateFlow**
   - `DashboardViewModel` usa ambos sin criterio claro

3. **Context en ViewModels**
   - `EditorViewModel` y `DashboardViewModel` reciben `Context` directamente

4. **Catálogo hardcodeado**
   - Lista de 23 drawings en `DashboardViewModel` (líneas 109-133)
   - Debería estar en repository

5. **Código comentado en producción**
   - Features incompletas (AddText, Undo) comentadas
   - Debug code (test paths, logging)

---

## ✅ Buenas Prácticas Implementadas

1. **Room sin main thread queries**: Todas las operaciones son async
2. **Inmutabilidad (mayormente)**: Data classes con `val` y `copy()`
3. **Inyección de dependencias**: Koin con interfaces
4. **Separation of concerns**: Capas bien definidas
5. **Reactive UI**: Flow para datos de repositories
6. **Modularización**: Features independientes
7. **Convention plugins**: Configuración estandarizada

---

## 📊 Comandos Útiles

```bash
# Build completo
./gradlew clean build

# Tests unitarios
./gradlew test

# Tests instrumentados
./gradlew connectedAndroidTest

# Cobertura de tests
./gradlew jacocoTestReport
# → app/build/reports/jacoco/jacocoTestReport/html/index.html

# Lint
./gradlew lint

# Instalar debug APK
./gradlew installDebug

# Análisis de dependencias
./gradlew app:dependencies
```

---

## 📁 Archivos Importantes

| Archivo | Propósito |
|---------|-----------|
| `CLAUDE.md` | Guía detallada de arquitectura y convenciones |
| `MEJORAS_PROPUESTAS.md` | Plan de mejoras priorizado (24 items) |
| `RESUMEN_PROYECTO.md` | Este documento (referencia rápida) |
| `settings.gradle.kts` | Configuración de módulos |
| `app/CrayonApp.kt` | Setup de Koin (DI) |
| `app/MainActivity.kt` | Navigation setup |

---

## 🎨 Features Principales

### Implementadas

- ✅ Dashboard con galería de dibujos guardados
- ✅ Lista de plantillas de dibujo (23 drawings)
- ✅ Canvas de dibujo con touch events
- ✅ Herramienta Brush (pincel) con:
  - Selector de color (16 colores predefinidos)
  - Control de grosor (0-100)
- ✅ Herramienta Eraser (borrador)
- ✅ Guardado de dibujos como PNG
- ✅ Persistencia en Room database
- ✅ Firebase Analytics + Crashlytics
- ✅ Navigation entre screens

### Incompletas/Comentadas

- ⏸️ Undo/Redo (código comentado)
- ⏸️ Herramienta Text (AddText comentada)
- ⏸️ Settings screen (stub vacío)
- ⏸️ Tests instrumentados (mayoría comentados)

---

## 🔄 Estado de Testing

| Tipo | Archivo | Estado | Cobertura |
|------|---------|--------|-----------|
| **Unit** | `EditorViewModelTest.kt` | ⚠️ Parcial | ~50% (muchos comentados) |
| **Unit** | Otros ViewModels | ❌ No existen | 0% |
| **Instrumented** | `DashboardInstrumentedTest.kt` | ❌ Comentado | 0% |
| **Instrumented** | `DashboardFloatingActionButtonTest.kt` | ✅ Activo | Básico |
| **Integration** | - | ❌ No existen | 0% |

**Herramientas de testing**:
- JUnit 4
- Kotlin Coroutines Test
- Turbine (para Flow testing)
- MockK (mocking)
- Compose UI Testing
- JaCoCo (cobertura)

---

## 🚀 Roadmap de Mejoras

### Sprint 1 - Crítico (1-2 semanas)
1. Corregir inmutabilidad en `EditorObject.BrushPath`
2. Implementar persistencia real en `DrawingLocalRepositoryImpl`
3. Eliminar asignación directa a ViewModel desde UI
4. Eliminar operador `!!` no seguro
5. Corregir uso de `suspend` en funciones que retornan Flow

**Estimación**: 8-13.5 horas

### Sprint 2 - Alto (2-3 semanas)
6. Restaurar y completar suite de tests
7. Unificar gestión de estado (State vs StateFlow)
8. Eliminar Context de ViewModels
9. Remover catálogo hardcodeado
10. Eliminar código comentado

**Estimación**: 18-26 horas

### Sprints 3+ - Ver `MEJORAS_PROPUESTAS.md`
- 14 items adicionales de prioridad Media y Baja
- Incluye: Features nuevas, optimizaciones, tests de integración

**Total items pendientes**: 24
**Estimación total**: 88-123 horas

---

## 🔍 Para Nueva Sesión

### Contexto Rápido

**Al iniciar nueva sesión, Claude debe saber**:

1. **Arquitectura**: Clean Architecture multi-módulo
2. **Problemas críticos conocidos**: Ver sección "Problemas Conocidos"
3. **Convenciones**:
   - Inmutabilidad (data classes con `val`, actualizar con `copy()`)
   - No `lateinit var` en data classes
   - Repositories implementan interfaces de domain
   - ViewModels usan `StateFlow` y `viewModelScope`
   - No `.allowMainThreadQueries()` en Room

4. **Antes de hacer cambios grandes**:
   - Revisar `CLAUDE.md` para guidelines
   - Verificar módulo de dependencias correcto
   - Asegurarse de no violar reglas de dependencias
   - Escribir/actualizar tests correspondientes

### Comandos de Referencia Rápida

```bash
# Verificar que builds
./gradlew build

# Ejecutar tests antes de commit
./gradlew test

# Ver estructura de módulos
ls -la {app,feature,domain}/*/
```

---

## 📞 Recursos

- **Documentación principal**: `CLAUDE.md`
- **Plan de mejoras**: `MEJORAS_PROPUESTAS.md`
- **Issues**: (Crear en GitHub para trackear)
- **Git branch principal**: `main`

---

**Última revisión**: 25/10/2025
**Próxima revisión sugerida**: Después de implementar Sprint 1 (fixes críticos)
