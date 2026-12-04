package com.imnotndesh.truehub.ui.homepage.dataset

import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import com.imnotndesh.truehub.data.ApiResult
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.Storage
import com.imnotndesh.truehub.ui.components.ToastManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class DatasetExplorerViewModel @Inject constructor(
    private val manager: TrueNASApiManager
) : ViewModel() {

    sealed class UiState {
        object Loading : UiState()
        data class LoadingWithCache(val rootNode: Storage.ZfsDataset?) : UiState()
        data class Success(val rootNode: Storage.ZfsDataset?) : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private var _cache: Storage.ZfsDataset? = null

    private val _selectedDataset = MutableStateFlow<Storage.ZfsDataset?>(null)
    val selectedDataset: StateFlow<Storage.ZfsDataset?> = _selectedDataset.asStateFlow()

    val expandedNodeIds = mutableStateListOf<String>()

    fun loadDatasets(poolName: String) {
        if (_cache != null) {
            _uiState.value = UiState.LoadingWithCache(_cache)
            refreshDatasets(poolName, updateIfCached = true)
        } else {
            _uiState.value = UiState.Loading
            refreshDatasets(poolName)
        }
    }

    fun refreshDatasets(poolName: String, updateIfCached: Boolean = false) {
        viewModelScope.launch {
            if (!updateIfCached) {
                _uiState.value = UiState.Loading
            }

            try {
                val result = manager.storage.getAllDatasets()
                when(result){
                    is ApiResult.Loading -> {}
                    is ApiResult.Error -> {
                        val message = result.message
                        if (_cache == null || !updateIfCached) {
                            _uiState.value = UiState.Error(message)
                        } else {
                            println("Background refresh failed: $message")
                            _uiState.value = UiState.Success(_cache)
                        }
                    }
                    is ApiResult.Success<*> -> {
                        val flatList = result.data as List<Storage.ZfsDataset>
                        val root = buildTree(poolName, flatList)

                        if (root != null) {
                            _cache = root
                            if (!expandedNodeIds.contains(root.id)) {
                                expandedNodeIds.add(root.id)
                            }
                        }

                        _uiState.value = UiState.Success(root)
                    }
                }
            } catch (e: Exception) {
                val message = e.localizedMessage ?: "Failed to refresh datasets"
                if (_cache == null || !updateIfCached) {
                    _uiState.value = UiState.Error(message)
                } else {
                    println("Background refresh failed: $message")
                    _uiState.value = UiState.Success(_cache)
                }
            }
        }
    }

    fun createDataset(path: String, datasetOption: Storage.DatasetOptions, poolName: String) {
        _uiState.value = UiState.Loading

        viewModelScope.launch {
            try {
                val result = manager.storage.createDataset(path,datasetOption)
                when(result){
                    is ApiResult.Loading -> {}
                    is ApiResult.Error ->{
                        _uiState.value = UiState.Error(result.message)
                    }
                    is ApiResult.Success<*> -> {
                        refreshDatasets(poolName)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.localizedMessage ?: "Failed to create dataset")
            }
        }
    }
    fun deleteDataset(path: String, poolName: String) {
        _uiState.value = UiState.Loading

        viewModelScope.launch {
            try {
                val result = manager.storage.deleteDataset(path, recursive = true)
                when(result){
                    is ApiResult.Loading -> {}
                    is ApiResult.Error ->{
                        _uiState.value = UiState.Error(result.message)
                    }
                    is ApiResult.Success -> {
                        ToastManager.showSuccess("Successfully deleted dataset")
                        refreshDatasets(poolName)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.localizedMessage ?: "Failed to create dataset")
            }
        }
    }

    private fun buildTree(rootName: String, allDatasets: List<Storage.ZfsDataset>): Storage.ZfsDataset? {
        val root = allDatasets.find { it.name == rootName } ?: return null
        val prefix = "$rootName/"
        val directChildren = allDatasets.filter {
            it.name.startsWith(prefix) &&
                    !it.name.substringAfter(prefix).contains("/")
        }

        val populatedChildren = directChildren.mapNotNull { child ->
            buildTree(child.name, allDatasets)
        }
        return root.copy(children = populatedChildren)
    }

    fun toggleExpansion(nodeId: String) {
        if (expandedNodeIds.contains(nodeId)) {
            expandedNodeIds.remove(nodeId)
        } else {
            expandedNodeIds.add(nodeId)
        }
    }

    fun selectNode(dataset: Storage.ZfsDataset) {
        _selectedDataset.value = dataset
    }
}