# Data: Network

This module contains the remote data source implementation using Retrofit.

## Purpose

This module handles:
- Remote API communication
- Data Transfer Objects (DTOs)
- DTO to domain entity mapping
- Network error handling

## Architecture

This module is part of the **Data Layer**:
- Implements domain repository interfaces
- Fetches data from backend API
- Maps DTOs to domain entities
- No direct dependency on UI layer

## Files

### API Interface

| File | Purpose |
|------|---------|
| `api/CrayonBackendApi.kt` | Retrofit interface defining API endpoints |

### Data Transfer Objects (DTOs)

| File | Purpose |
|------|---------|
| `dto/ManifestDTO.kt` | Manifest response from backend |
| `dto/DrawingDTO.kt` | Drawing data transfer object |
| `dto/CategoryDTO.kt` | Category data transfer object |

### Mappers

| File | Purpose |
|------|---------|
| `mappers/DtoMappers.kt` | Extension functions to map DTOs → Domain entities |

## API Example

Base URL: `https://crayon-3a0e7.web.app`.

```kotlin
interface CrayonBackendApi {
    @GET("manifest.json")
    suspend fun getManifest(): ManifestDTO

    @Streaming @GET
    suspend fun downloadDrawing(@Url url: String): ResponseBody

    @Streaming @GET
    suspend fun downloadThumbnail(@Url url: String): ResponseBody
}
```

The two download endpoints take a full URL because the manifest provides
absolute URLs per drawing/thumbnail.

## DTO Structure

```kotlin
@JsonClass(generateAdapter = true)
data class ManifestDTO(
    @Json(name = "version") val version: Int,
    @Json(name = "categories") val categories: List<CategoryDTO>
)

@JsonClass(generateAdapter = true)
data class DrawingDTO(
    @Json(name = "id") val id: String,
    @Json(name = "name") val name: String,
    @Json(name = "svg_url") val svgUrl: String
)
```

## Mappers

```kotlin
// DTO → Domain entity
fun ManifestDTO.toDomain(): List<DrawingCategory> {
    return categories.map { it.toDomain() }
}

fun CategoryDTO.toDomain(): DrawingCategory {
    return DrawingCategory(
        id = id,
        name = name,
        drawingIds = drawings.map { it.id }
    )
}
```

## Dependencies

**Project Modules**:
- `:domain:drawing` - Drawing entities
- `:domain:sync` - Sync entities (DrawingCategory, etc.)

**External Libraries**:
- Retrofit — HTTP client
- OkHttp — networking + logging interceptor
- kotlinx.serialization (JSON) — DTO parsing

## Usage

The API is consumed by repositories or sync managers:

```kotlin
class DrawingCatalogRepositoryImpl(
    private val api: CrayonBackendApi
) : DrawingCatalogRepository {
    override suspend fun fetchManifest(): Result<List<DrawingCategory>> {
        return try {
            val manifestDTO = api.fetchManifest()
            Result.success(manifestDTO.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

## Testing

Mock the API for testing:

```kotlin
@Test
fun `fetchManifest maps DTO to domain correctly`() = runTest {
    // Arrange
    val mockApi = mockk<CrayonBackendApi>()
    val manifestDTO = ManifestDTO(version = 1, categories = listOf(...))
    coEvery { mockApi.fetchManifest() } returns manifestDTO

    // Act
    val repository = DrawingCatalogRepositoryImpl(mockApi)
    val result = repository.fetchManifest()

    // Assert
    assertTrue(result.isSuccess)
}
```

## Error Handling

Network errors are wrapped in `Result`:

```kotlin
sealed class NetworkError : Exception() {
    data class ServerError(val code: Int) : NetworkError()
    data class NetworkUnavailable(override val message: String) : NetworkError()
    data class Timeout(override val message: String) : NetworkError()
}
```

## See Also

- [/docs/ARCHITECTURE.md](../../docs/ARCHITECTURE.md) - Data layer
- [/docs/DATA_PERSISTENCE.md](../../docs/DATA_PERSISTENCE.md) - Sync strategy
- [/docs/BUILD_SYSTEM.md](../../docs/BUILD_SYSTEM.md) - Retrofit convention plugin
- [domain/sync/README.md](../../domain/sync/README.md) - Sync domain entities