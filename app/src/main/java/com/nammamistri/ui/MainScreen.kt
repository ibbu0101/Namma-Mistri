package com.nammamistri.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.nammamistri.R
import com.nammamistri.ui.tabs.MaterialCalcTab
import com.nammamistri.ui.tabs.PhotosRatesTab
import com.nammamistri.ui.tabs.TeamDiaryTab

@Composable
fun MainScreen(viewModel: MainViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    
    val tabs = listOf(
        R.string.tab_material_calc to Icons.Default.Calculate,
        R.string.tab_team_diary to Icons.Default.Group,
        R.string.tab_photos_rates to Icons.Default.PhotoCamera
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, (titleRes, icon) ->
                    NavigationBarItem(
                        icon = { Icon(icon, contentDescription = stringResource(titleRes)) },
                        label = { Text(stringResource(titleRes)) },
                        selected = selectedTab == index,
                        onClick = { selectedTab = index }
                    )
                }
            }
        }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (selectedTab) {
            0 -> MaterialCalcTab(modifier = modifier, viewModel = viewModel)
            1 -> TeamDiaryTab(modifier = modifier, viewModel = viewModel)
            2 -> PhotosRatesTab(modifier = modifier, viewModel = viewModel)
        }
    }
}
