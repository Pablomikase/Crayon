package com.pdaa.crayon

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pdaa.crayon.canvas.CanvasActivity
import com.pdaa.crayon.dashboard.Dashboard


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController: NavHostController = rememberNavController()
            val startDestination = "dashboard"
            NavHost(
                modifier = Modifier,
                navController = navController,
                startDestination = startDestination
            ) {
                composable("dashboard") {
                    Dashboard(
                        onNavigateToDrawingDesk = {
                            startActivity(Intent(this@MainActivity, CanvasActivity::class.java))
                            //    navController.navigate("drawingDesk")
                        })
                }
                composable("drawingDesk") {

                }
            }
        }

        //Request permission
    }

    
}