package org.example.kodeopolis.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.kodeopolis.presentation.CityViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.example.kodeopolis.presentation.CityUiState
import org.example.kodeopolis.presentation.ui.IsometricCanvas

@Composable
fun CityScreen(){
    val viewModel= viewModel { CityViewModel() }
    val state by viewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF1E1E1E))){
        when(val s=state){
            is CityUiState.Loading ->{
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
            is CityUiState.Success ->{
                IsometricCanvas(rootDistrict = s.city,
                    selectedId = s.selectedNode?.id?.value,
                    onSelect = {id->viewModel.onNodeSelected(id)}
                )
                if(s.selectedNode!=null){
                    Card(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                            .fillMaxWidth(0.8f),
                        colors = CardDefaults.cardColors(containerColor = Color.DarkGray)
                    ){
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Class: ${s.selectedNode.name}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                "Complexity Height; ${s.selectedNode.dimensions.height}",
                                color = Color.LightGray
                            )
                        }
                    }
                }
                Text(
                    text = "Kodeopolis v0.1",
                    Modifier.align(Alignment.TopStart)
                )
            }
        }
    }
}