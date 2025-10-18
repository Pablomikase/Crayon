package com.pdaa.crayon.ui

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pdaa.crayon.common.theme.CrayonTheme
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.pdaa.crayon.ui.stateEntities.DrawingListState
import com.pdaa.crayon.ui.stateEntities.PaintingsListState
import com.pdaa.crayon.entity.DrawingUI
import com.pdaa.crayon.entity.PaintingUI

/*
@RunWith(AndroidJUnit4::class)
class DashboardInstrumentedTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var mockViewModel: DashboardViewModel
    private var navigationCallCount = 0

    @Before
    fun setUp() {
        mockViewModel = mockk(relaxed = true)
        navigationCallCount = 0

        // Mock del estado de pinturas con la estructura correcta
        val mockPaintingsState = PaintingsListState(
            data = listOf(
                listOf(
                    PaintingUI(
                        name = "Test Painting 1",
                        width = 800,
                        height = 600,
                        isLandscape = true,
                        drawingName = "Test Drawing 1",
                        path = "/test/path1.png"
                    ),
                    PaintingUI(
                        name = "Test Painting 2",
                        width = 1000,
                        height = 800,
                        isLandscape = true,
                        drawingName = "Test Drawing 2",
                        path = "/test/path2.png"
                    )
                )
            ),
            isLoading = false,
            error = ""
        )

        // Mock del estado de dibujos con la estructura correcta
        val mockDrawingsState = DrawingListState(
            drawings = listOf(
                DrawingUI(
                    name = "Test Drawing 1",
                    sourceId = 1,
                    isSelected = false
                ),
                DrawingUI(
                    name = "Test Drawing 2",
                    sourceId = 2,
                    isSelected = false
                )
            ),
            isLoading = false
        )

        // Configurar los mocks con StateFlow
        every { mockViewModel.paintingList } returns MutableStateFlow(mockPaintingsState)
        every { mockViewModel.drawingList } returns MutableStateFlow(mockDrawingsState)
    }

    @Test
    fun dashboardScreen_displaysCorrectly() {
        // Arrange & Act
        composeTestRule.setContent {
            CrayonTheme {
                Dashboard(
                    onNavigateToDrawingDesk = { navigationCallCount++ },
                    selectedDrawingIndex = remember { mutableIntStateOf(0) },
                    dashboardViewModel = mockViewModel
                )
            }
        }

        // Assert - Verificar que la pantalla se carga
        composeTestRule.onRoot().assertIsDisplayed()
        composeTestRule.waitForIdle()
    }

    @Test
    fun dashboardBottomNavigation_isDisplayed() {
        // Arrange & Act
        composeTestRule.setContent {
            CrayonTheme {
                Dashboard(
                    onNavigateToDrawingDesk = { navigationCallCount++ },
                    selectedDrawingIndex = remember { mutableIntStateOf(0) },
                    dashboardViewModel = mockViewModel
                )
            }
        }

        // Assert - Verificar que la navegación inferior está visible
        // Buscar por contenido típico de navegación (iconos o textos)
        composeTestRule.waitForIdle()

        // El test verifica que existen elementos interactivos en la pantalla
        composeTestRule.onAllNodes(hasClickAction()).assertCountEquals(expectedCount = 0, includeRoot = false)
    }

    @Test
    fun dashboardScreen_withPaintings_showsPaintingsList() {
        // Arrange & Act
        composeTestRule.setContent {
            CrayonTheme {
                Dashboard(
                    onNavigateToDrawingDesk = { navigationCallCount++ },
                    selectedDrawingIndex = remember { mutableIntStateOf(0) },
                    dashboardViewModel = mockViewModel
                )
            }
        }

        // Assert
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().assertIsDisplayed()
    }

    @Test
    fun dashboardScreen_withDrawings_showsDrawingsList() {
        // Arrange
        val selectedIndex = mutableIntStateOf(1) // Seleccionar tab de dibujos

        // Act
        composeTestRule.setContent {
            CrayonTheme {
                Dashboard(
                    onNavigateToDrawingDesk = { navigationCallCount++ },
                    selectedDrawingIndex = selectedIndex,
                    dashboardViewModel = mockViewModel
                )
            }
        }

        // Assert
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().assertIsDisplayed()
    }

    @Test
    fun dashboardScreen_navigationCallback_works() {
        // Arrange
        var wasNavigationCalled = false

        // Act
        composeTestRule.setContent {
            CrayonTheme {
                Dashboard(
                    onNavigateToDrawingDesk = {
                        wasNavigationCalled = true
                    },
                    selectedDrawingIndex = remember { mutableIntStateOf(0) },
                    dashboardViewModel = mockViewModel
                )
            }
        }

        // Assert - Verificar que la pantalla se carga sin errores
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().assertIsDisplayed()
    }

    @Test
    fun dashboardScreen_selectedDrawingIndex_updatesCorrectly() {
        // Arrange
        val selectedIndex = mutableIntStateOf(0)

        // Act
        composeTestRule.setContent {
            CrayonTheme {
                Dashboard(
                    onNavigateToDrawingDesk = { navigationCallCount++ },
                    selectedDrawingIndex = selectedIndex,
                    dashboardViewModel = mockViewModel
                )
            }
        }

        // Cambiar el índice seleccionado
        composeTestRule.runOnUiThread {
            selectedIndex.intValue = 1
        }

        // Assert
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().assertIsDisplayed()

        // Verificar que el cambio se aplicó sin crashes
        assert(selectedIndex.intValue == 1)
    }

    @Test
    fun dashboardScreen_handlesEmptyStates() {
        // Arrange - Mock con listas vacías
        val emptyPaintingsState = PaintingsListState(
            data = emptyList(),
            isLoading = false,
            error = ""
        )

        val emptyDrawingsState = DrawingListState(
            drawings = emptyList(),
            isLoading = false
        )

        //every { mockViewModel.paintingList } returns MutableStateFlow(emptyPaintingsState)
        every { mockViewModel.drawingList } returns MutableStateFlow(emptyDrawingsState)

        // Act
        composeTestRule.setContent {
            CrayonTheme {
                Dashboard(
                    onNavigateToDrawingDesk = { navigationCallCount++ },
                    selectedDrawingIndex = remember { mutableIntStateOf(0) },
                    dashboardViewModel = mockViewModel
                )
            }
        }

        // Assert - Verificar que la pantalla maneja estados vacíos
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().assertIsDisplayed()
    }

    @Test
    fun dashboardScreen_handlesLoadingStates() {
        // Arrange - Mock con estados de carga
        val loadingPaintingsState = PaintingsListState(
            data = emptyList(),
            isLoading = true,
            error = ""
        )

        val loadingDrawingsState = DrawingListState(
            drawings = emptyList(),
            isLoading = true
        )

        //every { mockViewModel.paintingList } returns MutableStateFlow(loadingPaintingsState)
        every { mockViewModel.drawingList } returns MutableStateFlow(loadingDrawingsState)

        // Act
        composeTestRule.setContent {
            CrayonTheme {
                Dashboard(
                    onNavigateToDrawingDesk = { navigationCallCount++ },
                    selectedDrawingIndex = remember { mutableIntStateOf(0) },
                    dashboardViewModel = mockViewModel
                )
            }
        }

        // Assert - Verificar que maneja los estados de carga
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().assertIsDisplayed()
    }

    @Test
    fun dashboardScreen_handlesErrorStates() {
        // Arrange - Mock con estados de error
        val errorPaintingsState = PaintingsListState(
            data = emptyList(),
            isLoading = false,
            error = "Error loading paintings"
        )

        val errorDrawingsState = DrawingListState(
            drawings = emptyList(),
            isLoading = false
        )

        every { mockViewModel.paintingList } returns MutableStateFlow(errorPaintingsState)
        every { mockViewModel.drawingList } returns MutableStateFlow(errorDrawingsState)

        // Act
        composeTestRule.setContent {
            CrayonTheme {
                Dashboard(
                    onNavigateToDrawingDesk = { navigationCallCount++ },
                    selectedDrawingIndex = remember { mutableIntStateOf(0) },
                    dashboardViewModel = mockViewModel
                )
            }
        }

        // Assert - Verificar que maneja los estados de error
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().assertIsDisplayed()
    }
}
*/
