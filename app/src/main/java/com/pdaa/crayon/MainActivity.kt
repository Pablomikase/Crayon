package com.pdaa.crayon

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pdaa.crayon.canvas.CanvasActivity
import com.pdaa.crayon.dashboard.Dashboard
import com.pdaa.crayon.ui.models.DrawingsLibrary
import com.pdaa.crayon.utils.Constants


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController: NavHostController = rememberNavController()
            val startDestination = "dashboard"
            NavHost(
                modifier = Modifier,
                navController = navController,
                startDestination = startDestination
            ) {
                composable("dashboard") {

                    val selectedDrawingIndex = rememberSaveable { mutableIntStateOf(0) }

                    Dashboard(
                        onNavigateToDrawingDesk = {
                            startActivity(Intent(this@MainActivity, CanvasActivity::class.java).apply {
                                putExtra(Constants.EXTRA_SELECTED_DRAWING, DrawingsLibrary.cataloge[selectedDrawingIndex.intValue])
                            })
                        },
                        selectedDrawingIndex = selectedDrawingIndex
                        )
                }
                composable("drawingDesk") {}
            }
        }
    }

}