package org.example.kodeopolis.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.example.kodeopolis.di.RepositoryProvider
import org.example.kodeopolis.domain.model.CityNode
import org.example.kodeopolis.domain.model.District

sealed interface CityUiState{
    data object Loading: CityUiState
    data class Success(val city: District, val selectedNode: CityNode?=null): CityUiState
}

class CityViewModel: ViewModel(){
    private val _uiState= MutableStateFlow<CityUiState>(CityUiState.Loading)
    val uiState=_uiState.asStateFlow()
    private val repository= RepositoryProvider.getCodeRepository()
    private var fullCity: District? = null
    private var currPath=""
    private val _searchQuery=MutableStateFlow("")
    val searchQuery=_searchQuery.asStateFlow()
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
            fullCity=city
            _uiState.value=CityUiState.Success(city)
        }
    }

    fun refresh(){
        fullCity?.let { loadProject(it.id.value) }
    }

    fun onNodeSelected(nodeId:String?){
        val currCity=fullCity?:return
        val node=if(nodeId==null) null else findNode(currCity,nodeId)
        _uiState.value= CityUiState.Success(currCity,node)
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

    //Filter City based on search query
    fun onSearchQueryChanged(query: String){
        _searchQuery.value=query
        val currCity=fullCity?:return
        if(query.isBlank()){
            _uiState.value= CityUiState.Success(currCity, null)
            return
        }
        val matches=findMatch(currCity, query.lowercase())
        val firstMatch=matches.firstOrNull()
        _uiState.value= CityUiState.Success(currCity, firstMatch)
    }

    private fun findMatch(node: CityNode, query: String): List<CityNode>{
        val res=mutableListOf<CityNode>()
        if(node.name.lowercase().contains(query)){
            res.add(node)
        }
        if(node is District){
            node.children.forEach { res.addAll(findMatch(it,query)) }
        }
        return res
    }
}