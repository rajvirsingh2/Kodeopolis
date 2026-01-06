package org.example.kodeopolis.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.example.kodeopolis.algorithm.CityLayoutEngine
import org.example.kodeopolis.di.RepositoryProvider
import org.example.kodeopolis.domain.model.CityNode
import org.example.kodeopolis.domain.model.District
import org.example.kodeopolis.ui.CityScreen

sealed interface CityUiState{
    data object Loading: CityUiState
    data class Success(val city: District, val selectedNode: CityNode?=null): CityUiState
}

class CityViewModel: ViewModel(){
    private val _uiState= MutableStateFlow<CityUiState>(CityUiState.Loading)
    val uiState=_uiState
    private val repository= RepositoryProvider.getCodeRepository()
    private var currPath=""
    init {
        loadProject(currPath)
    }
    fun loadProject(path:String){
        currPath=path
        _uiState.value= CityUiState.Loading
        viewModelScope.launch {
            val city= withContext(Dispatchers.Default){
                repository.analyzeProject(path)
            }
            _uiState.value=CityUiState.Success(city)
        }
    }

    fun refresh(){
        loadProject(currPath)
    }

    fun onNodeSelected(nodeId:String?){
        _uiState.update {
            if(it is CityUiState.Success){
                val node = if(nodeId==null) null else findNode(it.city,nodeId)
                it.copy(selectedNode = node)
            }else{
                it
            }
        }
    }

    private fun findNode(root: District, id:String):CityNode?{
        if(root.id.value==id) return root
        for(i in root.children){
            if(i.id.value==id) return i
            if(i is District){
                val found=findNode(i,id)
                if(found!=null) return found
            }
        }
        return null
    }
}