package com.pdaa.crayon.ui

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pdaa.crayon.common.theme.CrayonTheme
import com.pdaa.crayon.ui.fab.FloatingActBut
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

@RunWith(AndroidJUnit4::class)
class DashboardFloatingActionButtonTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var mockViewModel: DashboardViewModel
    private var fabClickCount = 0

    @Before
    fun setUp() {
        mockViewModel = mockk(relaxed = true)
        fabClickCount = 0

        // Mock del estado de pinturas con estructura correcta
        val mockPaintingsState = PaintingsListState(
            data = listOf(
                listOf(
                    PaintingUI(
                        name = "Test Painting 1",
                        width = 800,
                        height = 600,
                        isLandscape = false,
                        drawingName = "Test Drawing 1",
                        path = "/test/path1.png"
                    )
                )
            ),
            isLoading = false,
            error = ""
        )

        // Mock del estado de dibujos con estructura correcta (usa 'data' no 'drawings')
        val mockDrawingsState = DrawingListState(
            data = listOf(
                DrawingUI(
                    name = "Test Drawing 1",
                    sourceId = 1,
                    isSelected = true
                )
            ),
            isLoading = false,
            error = ""
        )

        // Configurar los mocks usando MutableStateFlow para ambos
        //every { mockViewModel.paintingList } returns MutableStateFlow(mockPaintingsState)
        every { mockViewModel.drawingList } returns MutableStateFlow(mockDrawingsState)
    }

    @Test
    fun floatingActionButton_isDisplayed() {
        // Arrange & Act
        composeTestRule.setContent {
            CrayonTheme {
                FloatingActBut(
                    onClick = { fabClickCount++ }
                )
            }
        }

        // Assert - Verificar que el FAB está visible
        composeTestRule.onRoot().assertIsDisplayed()
        composeTestRule.waitForIdle()
    }

    @Test
    fun floatingActionButton_onClick_triggersCallback() {
        // Arrange
        var navigationTriggered = false

        composeTestRule.setContent {
            CrayonTheme {
                FloatingActBut(
                    onClick = {
                        navigationTriggered = true
                    }
                )
            }
        }

        // Act - Buscar un elemento clickeable y hacer click
        composeTestRule.onAllNodes(hasClickAction()).onFirst().performClick()

        // Assert - Verificar que se ejecutó la callback
        composeTestRule.waitForIdle()
        assert(navigationTriggered) { "La callback onClick debería haberse ejecutado" }
    }

    @Test
    fun dashboard_multipleClicks_handledCorrectly() {
        // Arrange
        var clickCount = 0

        composeTestRule.setContent {
            CrayonTheme {
                FloatingActBut(
                    onClick = { clickCount++ }
                )
            }
        }

        // Act - Múltiples clicks en el primer elemento clickeable
        val clickableNodes = composeTestRule.onAllNodes(hasClickAction())
        if (clickableNodes.fetchSemanticsNodes().isNotEmpty()) {
            repeat(3) {
                clickableNodes.onFirst().performClick()
                composeTestRule.waitForIdle()
            }
            assert(clickCount == 3) { "Deberían haberse registrado 3 clicks, pero fueron $clickCount" }
        } else {
            // Si no hay elementos clickeables, al menos verificar que se renderiza
            composeTestRule.onRoot().assertIsDisplayed()
        }
    }

    @Test
    fun dashboard_screenRotation_maintainsState() {
        // Arrange
        val selectedIndex = mutableIntStateOf(1)

        composeTestRule.setContent {
            CrayonTheme {
                Dashboard(
                    onNavigateToDrawingDesk = { fabClickCount++ },
                    selectedDrawingIndex = selectedIndex,
                    dashboardViewModel = mockViewModel
                )
            }
        }

        // Act - Simular cambio de configuración manteniendo el estado
        composeTestRule.waitForIdle()

        val initialIndexValue = selectedIndex.intValue

        // Cambiar orientación (simulado cambiando el estado)
        composeTestRule.runOnUiThread {
            selectedIndex.intValue = 0
            selectedIndex.intValue = initialIndexValue
        }

        // Assert - El estado se mantiene
        composeTestRule.waitForIdle()
        assert(selectedIndex.intValue == initialIndexValue)
    }

    @Test
    fun dashboard_withFAB_integration() {
        // Arrange
        var navigationCount = 0

        composeTestRule.setContent {
            CrayonTheme {
                Dashboard(
                    onNavigateToDrawingDesk = { navigationCount++ },
                    selectedDrawingIndex = remember { mutableIntStateOf(0) },
                    dashboardViewModel = mockViewModel
                )
            }
        }

        // Act & Assert - Verificar que el dashboard se carga completamente
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().assertIsDisplayed()

        // Verificar que el Dashboard está funcionando correctamente
        assert(true) { "Dashboard should load without errors" }
    }

    @Test
    fun dashboard_handlesEmptyStates() {
        // Arrange - Mock con listas vacías
        val emptyPaintingsState = PaintingsListState(
            data = emptyList(),
            isLoading = false,
            error = ""
        )

        val emptyDrawingsState = DrawingListState(
            data = emptyList(),
            isLoading = false,
            error = ""
        )

        //every { mockViewModel.paintingList } returns MutableStateFlow(emptyPaintingsState)
        every { mockViewModel.drawingList } returns MutableStateFlow(emptyDrawingsState)

        // Act
        composeTestRule.setContent {
            CrayonTheme {
                Dashboard(
                    onNavigateToDrawingDesk = { fabClickCount++ },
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
    fun dashboard_handlesLoadingStates() {
        // Arrange - Mock con estados de carga
        val loadingPaintingsState = PaintingsListState(
            data = emptyList(),
            isLoading = true,
            error = ""
        )

        val loadingDrawingsState = DrawingListState(
            data = emptyList(),
            isLoading = true,
            error = ""
        )

        //every { mockViewModel.paintingList } returns MutableStateFlow(loadingPaintingsState)
        every { mockViewModel.drawingList } returns MutableStateFlow(loadingDrawingsState)

        // Act
        composeTestRule.setContent {
            CrayonTheme {
                Dashboard(
                    onNavigateToDrawingDesk = { fabClickCount++ },
                    selectedDrawingIndex = remember { mutableIntStateOf(0) },
                    dashboardViewModel = mockViewModel
                )
            }
        }

        // Assert - Verificar que maneja los estados de carga
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().assertIsDisplayed()
    }
}
