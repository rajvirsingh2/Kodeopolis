package org.example.kodeopolis.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.kodeopolis.presentation.CityViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import compose.icons.AllIcons
import compose.icons.FeatherIcons
import compose.icons.SimpleIcons
import compose.icons.feathericons.FilePlus
import compose.icons.feathericons.RefreshCcw
import compose.icons.feathericons.RefreshCw
import org.example.kodeopolis.domain.model.Building
import org.example.kodeopolis.presentation.CityUiState
import org.example.kodeopolis.presentation.ui.IsometricCanvas
import org.example.kodeopolis.ui.components.CityMap
import org.example.kodeopolis.ui.components.CityOverlay
import org.example.kodeopolis.ui.components.HudOverlay
import org.example.kodeopolis.ui.components.SearchBar
import org.example.kodeopolis.ui.theme.CityColor
import org.example.kodeopolis.ui.theme.CyberpunkColors
import org.example.kodeopolis.ui.theme.KodeopolisTheme

//Platform Specific
@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect class FilePickerFactory {
    fun pickDirectory(onPathSelected: (String) -> Unit)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityScreen(filePicker: FilePickerFactory){
    val viewModel= viewModel { CityViewModel() }
    val state by viewModel.uiState.collectAsState()
    val query by viewModel.searchQuery.collectAsState()
    KodeopolisTheme{
        Scaffold(
            containerColor = CyberpunkColors.Background,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        filePicker.pickDirectory { viewModel.loadProject(it) }
                    },
                    containerColor = CyberpunkColors.NeonBlue,
                    contentColor = CyberpunkColors.Background
                ) {
                    Icon(FeatherIcons.FilePlus, "Load Project")
                }
            }
        ) {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                when (val s = state) {
                    is CityUiState.Loading -> {
                        CircularProgressIndicator(
                            color = CyberpunkColors.NeonBlue,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    is CityUiState.Success -> {
                        CityMap(
                            rootDistrict = s.city,
                            selectedId = s.selectedNode?.id,
                            onSelect = { id -> viewModel.onNodeSelected(id.toString()) }
                        )
                        Column(Modifier.padding(16.dp)) {
                            SearchBar(
                                query = query,
                                onQueryChange = { viewModel.onSearchQueryChanged(it) }
                            )
                        }
                        if(s.selectedNode is Building){
                            val b = s.selectedNode
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                                    .width(300.dp),
                                color = Color.Black.copy(0.8f),
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, CyberpunkColors.NeonBlue)
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(b.name, color = Color.White, style = MaterialTheme.typography.titleMedium)
                                    Text(b.metrics, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}