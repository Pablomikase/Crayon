package com.pdaa.crayon.dashboard.bottomBarNavigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.pdaa.crayon.R

@Composable
fun DashboardBottomNavigation() {
    NavigationBar {
        //Dashboard
        NavigationBarItem(selected = true,
            onClick = { /*TODO*/ },
            icon = {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = stringResource(id = R.string.bottom_navigation_dashboard_button_description)
                )
            })
        //galeria
        NavigationBarItem(selected = false,
            onClick = { /*TODO*/ },
            icon = {
            Icon(
                imageVector = Icons.Default.Email,
                contentDescription = stringResource(R.string.bottom_navigation_dalery_button_description)
            )
        })

        //opciones
        NavigationBarItem(selected = false, onClick = { /*TODO*/ }, icon = {
            Icon(imageVector = Icons.Default.Build, contentDescription = stringResource(id = R.string.bottom_navigation_options_button_description))
        })

    }
}

@Preview
@Composable
fun DashboardBottomNavigationPreview() {
    DashboardBottomNavigation()
}