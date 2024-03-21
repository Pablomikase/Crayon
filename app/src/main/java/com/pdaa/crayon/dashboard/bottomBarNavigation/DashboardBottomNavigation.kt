package com.pdaa.crayon.dashboard.bottomBarNavigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.R
import com.pdaa.crayon.dashboard.BottomNavigationBarItem
import com.pdaa.crayon.dashboard.DashboardViewModel

@Composable
fun DashboardBottomNavigation(
    screens: List<BottomNavigationBarItem>,
    selectedScreen: BottomNavigationBarItem,
    onSelectDestination: (BottomNavigationBarItem) -> Unit
) {
    NavigationBar {
        screens.forEach { navItem ->
            NavigationBarItem(selected = navItem == selectedScreen,
                onClick = { onSelectDestination(navItem) }, icon = {
                    /*Icon(
                        painter = painterResource(id = navItem.iconId),
                        contentDescription = stringResource(
                            id = navItem.descriptionId
                        )
                    )*/
                    Image(
                        modifier = Modifier.padding(4.dp).size(36.dp),
                        painter = painterResource(id = navItem.iconId), contentDescription = stringResource(
                        id =navItem.descriptionId
                    ))
                })
        }

    }
}

@Preview
@Composable
fun DashboardBottomNavigationPreview() {
    DashboardBottomNavigation(DashboardViewModel.SCREENS, DashboardViewModel.SCREENS.first(), {})
}