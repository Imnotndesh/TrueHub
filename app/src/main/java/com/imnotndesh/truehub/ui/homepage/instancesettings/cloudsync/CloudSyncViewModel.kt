package com.imnotndesh.truehub.ui.homepage.instancesettings.cloudsync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import com.imnotndesh.truehub.data.ApiResult
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.Cloudsync
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CloudSyncUiState(
    val tasks: List<Cloudsync.Entry> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val deleted: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CloudSyncViewModel @Inject constructor(
    private val manager: TrueNASApiManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CloudSyncUiState())
    val uiState: StateFlow<CloudSyncUiState> = _uiState.asStateFlow()

    companion object {
        private const val CACHE_KEY = "instance-settings/cloud-sync"
    }

    fun refresh() = loadTasks(forceRefresh = true)

    fun loadTasks(forceRefresh: Boolean = false) {
        if (!forceRefresh) {
            manager.contentCache.get<CloudSyncUiState>(CACHE_KEY)?.let { cached ->
                _uiState.value = cached.copy(
                    isLoading = false,
                    isSaving = false,
                    saved = false,
                    deleted = false,
                    error = null
                )
                return
            }
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = manager.cloudsync.queryTasks()) {
                is ApiResult.Success -> _uiState.update { it.copy(tasks = result.data) }
                is ApiResult.Error -> _uiState.update { it.copy(error = result.message) }
                else -> Unit
            }
            _uiState.update { it.copy(isLoading = false) }
            if (_uiState.value.error == null) {
                manager.contentCache.put(CACHE_KEY, _uiState.value)
            }
        }
    }

    fun deleteTask(id: Int) {
        viewModelScope.launch {
            when (val result = manager.cloudsync.deleteTask(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(tasks = it.tasks.filterNot { task -> task.id == id }, deleted = true)
                    }
                    manager.contentCache.put(CACHE_KEY, _uiState.value)
                }
                is ApiResult.Error -> _uiState.update { it.copy(error = result.message) }
                else -> Unit
            }
        }
    }

    fun clearDeleted() { _uiState.update { it.copy(deleted = false) } }

    fun createTask(payload: Map<String, Any?>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            when (val result = manager.cloudsync.createTask(payload)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isSaving = false, saved = true) }
                    manager.contentCache.invalidate(CACHE_KEY)
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSaving = false, error = result.message) }
                else -> _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun updateTask(id: Int, payload: Map<String, Any?>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            when (val result = manager.cloudsync.updateTask(id, payload)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isSaving = false, saved = true) }
                    manager.contentCache.invalidate(CACHE_KEY)
                }
                is ApiResult.Error -> _uiState.update { it.copy(isSaving = false, error = result.message) }
                else -> _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }
}
