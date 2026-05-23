# Testing Strategy

This document describes the testing strategy and tools used in Crayon.

## TDD Workflow

All new features MUST follow Test-Driven Development:

1. **Red**: Write tests that define the desired behavior. Tests must fail.
2. **Green**: Write the minimum production code to make tests pass.
3. **Refactor**: Clean up while keeping tests green.

Use the `/feature` skill to guide TDD workflow automatically.

### Test Ratio Target

- **70% Unit Tests**: ViewModels, repositories, domain logic, use cases
- **20% Integration Tests**: Cross-component, Room queries with in-memory DB
- **10% UI Tests**: Compose component tests for critical user interactions

### Bug Fix Testing

Bug fixes follow a regression-first approach:
1. Write a test that reproduces the bug (must fail)
2. Apply the fix (test passes)
3. The test prevents recurrence in future releases

Use the `/bugfix` skill to guide this workflow.

---

## Overview

Crayon uses a comprehensive testing strategy covering:
- **Unit tests** for ViewModels, repositories, and domain logic
- **Instrumented tests** for Compose UI and integration tests
- **Code coverage** reporting with Jacoco

---

## Test Structure

```
module/
├── src/
│   ├── main/          # Production code
│   ├── test/          # Unit tests (JVM)
│   └── androidTest/   # Instrumented tests (Android device/emulator)
```

---

## Unit Tests

### Location

`module/src/test/`

### What to Test

- ✅ **ViewModels**: Business logic, state updates
- ✅ **Repositories**: Data mapping, error handling
- ✅ **Domain entities**: Validation, transformations
- ✅ **Use cases**: Business rules

### Tools

| Tool | Purpose |
|------|---------|
| **JUnit** | Test framework |
| **MockK** | Mocking library for Kotlin |
| **Turbine** | Testing Kotlin Flow |
| **Kotlinx Coroutines Test** | Testing coroutines |

### Example: ViewModel Test

**Location**: `feature/paintingcanvas/src/test/.../EditorViewModelTest.kt`

```kotlin
@Test
fun `when color selected, state updates with new color`() = runTest {
    // Arrange
    val viewModel = EditorViewModel(mockDrawingDataSource, mockAnalytics)
    val expectedColor = Color.Red

    // Act
    viewModel.onEvent(EditorEvent.ColorSelected(expectedColor))

    // Assert
    assertEquals(expectedColor, viewModel.editorState.value.selectedColor)
}
```

### Example: Flow Testing with Turbine

```kotlin
@Test
fun `getAllPaintings emits paintings from DAO`() = runTest {
    // Arrange
    val mockPaintings = listOf(/* mock data */)
    coEvery { dao.getPaintings() } returns flowOf(mockPaintings)

    // Act & Assert
    repository.getAllPaintings().test {
        val paintings = awaitItem()
        assertEquals(mockPaintings.size, paintings.size)
        awaitComplete()
    }
}
```

### Running Unit Tests

```bash
# Run all unit tests
./gradlew test

# Run tests for specific module
./gradlew :feature:paintingcanvas:test

# Run specific test class
./gradlew test --tests "com.pdaa.crayon.paintingcanvas.EditorViewModelTest"
```

---

## Instrumented Tests

### Location

`module/src/androidTest/`

### What to Test

- ✅ **Compose UI**: Component rendering, user interactions
- ✅ **Navigation**: Screen transitions, argument passing
- ✅ **Integration**: Feature flows end-to-end
- ✅ **Database**: Room queries, migrations

### Tools

| Tool | Purpose |
|------|---------|
| **Compose UI Testing** | Testing Compose components |
| **Espresso** | Android UI testing (if needed) |
| **AndroidX Test** | Android testing utilities |

### Example: Compose UI Test

**Location**: `app/src/androidTest/.../DashboardInstrumentedTest.kt`

```kotlin
@Test
fun dashboard_displaysBottomNavigation() {
    composeTestRule.setContent {
        CrayonTheme {
            Dashboard(
                onNavigateToDrawingDesk = {},
                onNavigateToPaintingDetail = {},
                selectedDrawingIndex = mutableIntStateOf(0),
                dashboardViewModel = mockViewModel
            )
        }
    }

    // Assert bottom navigation is visible
    composeTestRule.onNodeWithText("Drawings").assertIsDisplayed()
    composeTestRule.onNodeWithText("Paintings").assertIsDisplayed()
}
```

### Example: Navigation Test

```kotlin
@Test
fun clickDrawing_navigatesToCanvas() {
    // Arrange
    composeTestRule.setContent {
        val navController = rememberNavController()
        NavHost(navController, startDestination = "dashboard") {
            /* navigation graph */
        }
    }

    // Act
    composeTestRule.onNodeWithTag("drawing_0").performClick()

    // Assert
    composeTestRule.waitUntil {
        navController.currentBackStackEntry?.destination?.route == "canvas/0"
    }
}
```

### Running Instrumented Tests

```bash
# Run all instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Run instrumented test for specific class
./gradlew connectedAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.pdaa.crayon.ui.DashboardInstrumentedTest
```

---

## Code Coverage

### Configuration

**Tool**: Jacoco

**Command**:
```bash
./gradlew jacocoTestReport
```

**Report Location**:
`app/build/reports/jacoco/jacocoTestReport/html/index.html`

### Coverage Includes

- ✅ Unit test coverage
- ✅ Instrumented test coverage
- ✅ Coverage from all modules

### Coverage Goals

| Layer | Target Coverage |
|-------|----------------|
| **Domain** | 90%+ (pure logic) |
| **ViewModels** | 80%+ |
| **Repositories** | 70%+ |
| **UI (Composables)** | 50%+ (focus on logic, not layout) |

**Note**: Coverage is a metric, not a goal. Focus on testing critical paths and business logic.

---

## Testing by Layer

### Domain Layer Testing

Test pure Kotlin logic without Android dependencies:

```kotlin
@Test
fun `PaintingUI validation fails when imagePath is empty`() {
    // Arrange
    val painting = PaintingUI(
        id = "1",
        imagePath = "",  // Invalid
        drawingType = "cat",
        createdAt = LocalDateTime.now()
    )

    // Act & Assert
    assertFalse(painting.isValid())
}
```

### Data Layer Testing

Test repositories and DAOs:

```kotlin
@Test
fun `repository maps entity to UI model correctly`() = runTest {
    // Arrange
    val entity = PaintingEntity(id = "1", imagePath = "/path", ...)
    coEvery { dao.getPaintings() } returns flowOf(listOf(entity))

    // Act
    val result = repository.getAllPaintings().first()

    // Assert
    assertEquals(entity.id, result.first().id)
    assertEquals(entity.imagePath, result.first().imagePath)
}
```

### Presentation Layer Testing

Test ViewModels with mocked dependencies:

```kotlin
@Test
fun `savePainting shows success state`() = runTest {
    // Arrange
    val viewModel = EditorViewModel(mockRepository, mockAnalytics)
    coEvery { mockRepository.savePainting(any()) } returns Unit

    // Act
    viewModel.savePainting()

    // Assert
    assertTrue(viewModel.uiState.value is UiState.Success)
}
```

---

## Animation Testing

### Manual Testing Checklist

Since animations are hard to test automatically, use this manual checklist:

#### Lottie Animations
- [ ] Lottie animation displays correctly on save success
- [ ] Lottie auto-dismisses after 2.5 seconds
- [ ] No memory leaks from Lottie animations

#### Button Animations
- [ ] Save button shows all animation states (scale, rotation, color, icon change)
- [ ] Button disabled during save (prevents multiple taps)

#### Error Feedback
- [ ] Error overlay displays with emoji
- [ ] Error auto-dismisses after 3 seconds

#### Performance
- [ ] Animations perform smoothly on API 24 (minSdk) devices
- [ ] No frame drops during animations

---

## CI/CD Integration

### Future: GitHub Actions

```yaml
# .github/workflows/test.yml
name: Run Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Run unit tests
        run: ./gradlew test
      - name: Generate coverage report
        run: ./gradlew jacocoTestReport
      - name: Upload coverage
        uses: codecov/codecov-action@v2
```

---

## Best Practices

### 1. Follow AAA Pattern

```kotlin
@Test
fun testName() {
    // Arrange - Set up test data
    val input = "test"

    // Act - Execute the function
    val result = functionUnderTest(input)

    // Assert - Verify the result
    assertEquals(expected, result)
}
```

### 2. Use Descriptive Test Names

```kotlin
// ✅ GOOD - Clear what's being tested
@Test
fun `when user selects red color, editor state updates with red`()

// ❌ BAD - Unclear
@Test
fun testColor()
```

### 3. Test One Thing Per Test

```kotlin
// ✅ GOOD - One assertion
@Test
fun `savePainting updates isLoading to false`() {
    // Test only isLoading
}

@Test
fun `savePainting updates error to empty`() {
    // Test only error
}

// ❌ BAD - Multiple unrelated assertions
@Test
fun `savePainting works`() {
    // Tests loading, error, success, analytics...
}
```

### 4. Mock External Dependencies

```kotlin
// ✅ GOOD - Mocked DAO
val mockDao = mockk<CrayonDAO>()
coEvery { mockDao.getPaintings() } returns flowOf(emptyList())

// ❌ BAD - Real database in unit test
val realDao = Room.inMemoryDatabaseBuilder(context, CrayonDatabase::class.java).build().crayonDAO()
```

### 5. Use runTest for Coroutines

```kotlin
// ✅ GOOD - Proper coroutine testing
@Test
fun testSuspendFunction() = runTest {
    val result = suspendFunction()
    assertEquals(expected, result)
}

// ❌ BAD - Blocking
@Test
fun testSuspendFunction() {
    runBlocking {
        val result = suspendFunction()
    }
}
```

---

## Coverage Goals by Module

| Module | Coverage Target | Priority |
|--------|----------------|----------|
| `:domain:*` | 90%+ | HIGH - Pure logic |
| `:feature:paintingcanvas` | 70%+ | HIGH - Complex feature |
| `:feature:dashboard` | 60%+ | MEDIUM |
| `:feature:paintings` | 60%+ | MEDIUM |
| `:app` | 50%+ | MEDIUM - Integration |

---

## See Also

- [BUILD_SYSTEM.md](BUILD_SYSTEM.md) - Running tests
- [DATA_PERSISTENCE.md](DATA_PERSISTENCE.md) - Testing repositories
- [NAVIGATION_AND_STATE.md](NAVIGATION_AND_STATE.md) - Testing ViewModels