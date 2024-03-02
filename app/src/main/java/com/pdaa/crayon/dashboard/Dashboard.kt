package com.pdaa.crayon.dashboard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.pdaa.crayon.R
import com.pdaa.crayon.dashboard.bottomBarNavigation.DashboardBottomNavigation
import com.pdaa.crayon.dashboard.fab.FloatingActBut
import com.pdaa.crayon.ui.theme.CrayonTheme
import org.koin.androidx.compose.getViewModel

@Composable
fun Dashboard(
    modifier: Modifier = Modifier,
    onNavigateToDrawingDesk: () -> Unit
) {

    val paintingsList = getViewModel<DashboardViewModel>().paintingList.value

    CrayonTheme {
        Scaffold(
            bottomBar = { DashboardBottomNavigation() },
            floatingActionButton = {
                FloatingActBut(
                    modifier = Modifier,
                    onClick = {onNavigateToDrawingDesk()}
                )
            }
        ) { paddingValues ->
            Surface(
                modifier = modifier.padding(paddingValues),
            ) {
                Column {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = stringResource(id = R.string.go_back_button_description)
                    )
                    Text(text = "Dibujo predefinido aquí")

                    if (paintingsList.data.isNotEmpty()){
                        LazyColumn{
                            items(count = paintingsList.data.size){
                                Text(text = paintingsList.data[it].name)
                            }
                        }
                    }


                }
            }
        }
    }
}

@Preview
@Composable
fun DashboardPreview() {
    Dashboard(
        onNavigateToDrawingDesk = {}
    )
}