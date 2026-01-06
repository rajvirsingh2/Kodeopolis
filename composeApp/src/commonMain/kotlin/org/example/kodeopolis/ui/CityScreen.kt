package org.example.kodeopolis.ui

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
import org.example.kodeopolis.ui.components.CityOverlay
import org.example.kodeopolis.ui.components.HudOverlay
import org.example.kodeopolis.ui.theme.CityColor
import org.example.kodeopolis.ui.theme.CyberpunkColors
import org.example.kodeopolis.ui.theme.KodeopolisTheme

//Platform Specific
expect class FilePickerFactory {
    fun pickDirectory(onPathSelected: (String) -> Unit)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityScreen(filePicker: FilePickerFactory){
    val viewModel= viewModel { CityViewModel() }
    val state by viewModel.uiState.collectAsState()
    KodeopolisTheme{
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        filePicker.pickDirectory { viewModel.loadProject(it) }
                    },
                    containerColor = CyberpunkColors.NeonBlue,
                    contentColor = CyberpunkColors.Background
                ) {
                    Icon(FeatherIcons.FilePlus, "Add Folder")
                }
            }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(it)
            ) {
                when (val s = state) {
                    is CityUiState.Loading -> {
                        CircularProgressIndicator(
                            color = CyberpunkColors.NeonBlue,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    is CityUiState.Success -> {
                        IsometricCanvas(
                            rootDistrict = s.city,
                            selectedId = s.selectedNode?.id?.value,
                            onSelect = { id -> viewModel.onNodeSelected(id) }
                        )
                        HudOverlay(
                            selectedBuilding = s.selectedNode as? Building,
                            modifier = Modifier.align(Alignment.BottomStart).padding(20.dp)
                        )
                    }
                }
            }
        }
    }
}