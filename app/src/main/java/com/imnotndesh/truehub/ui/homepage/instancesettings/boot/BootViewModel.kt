package com.imnotndesh.truehub.ui.homepage.instancesettings.boot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import com.imnotndesh.truehub.data.ApiResult
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.System
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BootUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isActing: Boolean = false,
    val bootState: System.BootGetState? = null,
    val disks: List<String> = emptyList(),
    val environments: List<System.BootEnvironmentQueryResultItem> = emptyList(),
    val error: String? = null,
    val actionMessage: String? = null
)

@HiltViewModel
class BootViewModel @Inject constructor(
    private val manager: TrueNASApiManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(BootUiState())
    val uiState: StateFlow<BootUiState> = _uiState.asStateFlow()

    init { loadAll() }

    fun loadAll(forceRefresh: Boolean = false) {
        if (!forceRefresh) {
            manager.contentCache.get<BootUiState>(CACHE_KEY)?.let { cached ->
                _uiState.value = cached.copy(
                    isLoading = false,
                    isRefreshing = false,
                    isActing = false,
                    error = null,
                    actionMessage = null
                )
                return
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update {
                if (forceRefresh) it.copy(isRefreshing = true, error = null)
                else it.copy(isLoading = true, error = null)
            }

            val bootStateResult = if (forceRefresh || cachedBootState == null) manager.system.getBootState() else null
            if (bootStateResult != null) {
                cachedBootState = (bootStateResult as? ApiResult.Success)?.data
            }
            val loadError = (bootStateResult as? ApiResult.Error)?.message
            if (forceRefresh || cachedDisks == null) {
                cachedDisks = (manager.system.getBootDisks() as? ApiResult.Success)?.data
            }
            if (forceRefresh || cachedEnvironments == null) {
                cachedEnvironments =
                    (manager.system.queryBootEnvironments() as? ApiResult.Success)?.data
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = loadError,
                    bootState = cachedBootState,
                    disks = cachedDisks ?: emptyList(),
                    environments = cachedEnvironments ?: emptyList()
                )
            }
            if (loadError == null) {
                manager.contentCache.put(CACHE_KEY, _uiState.value)
            }
        }
    }

    fun scrubBootPool() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isActing = true) }
            when (val result = manager.system.scrubBootPool()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isActing = false, actionMessage = "Scrub started on boot pool")
                    }
                    manager.contentCache.invalidate(CACHE_KEY)
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isActing = false, error = result.message) }
                }
                is ApiResult.Loading -> {}
            }
        }
    }

    fun setScrubInterval(interval: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isActing = true) }
            when (val result = manager.system.setBootScrubInterval(interval)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isActing = false,
                            actionMessage = "Scrub interval set to ${result.data} days"
                        )
                    }
                    manager.contentCache.invalidate(CACHE_KEY)
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isActing = false, error = result.message) }
                }
                is ApiResult.Loading -> {}
            }
        }
    }

    fun attachDisk(dev: String, expand: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isActing = true) }
            when (val result = manager.system.attachBootDisk(dev, expand)) {
                is ApiResult.Success -> {
                    cachedDisks = null
                    _uiState.update { it.copy(isActing = false, actionMessage = "Disk attached") }
                    loadAll(forceRefresh = true)
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isActing = false, error = result.message) }
                }
                is ApiResult.Loading -> {}
            }
        }
    }

    fun replaceDisk(label: String, dev: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isActing = true) }
            when (val result = manager.system.replaceBootDisk(label, dev)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isActing = false, actionMessage = "Disk replacement initiated")
                    }
                    cachedDisks = null
                    loadAll(forceRefresh = true)
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isActing = false, error = result.message) }
                }
                is ApiResult.Loading -> {}
            }
        }
    }

    fun detachDisk(dev: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isActing = true) }
            when (val result = manager.system.detachBootDisk(dev)) {
                is ApiResult.Success -> {
                    cachedDisks = null
                    _uiState.update { it.copy(isActing = false, actionMessage = "Disk detached") }
                    loadAll(forceRefresh = true)
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isActing = false, error = result.message) }
                }
                is ApiResult.Loading -> {}
            }
        }
    }

    fun refresh() = loadAll(forceRefresh = true)

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun clearActionMessage() {
        _uiState.update { it.copy(actionMessage = null) }
    }

    companion object {
        private const val CACHE_KEY = "instance-settings/boot"

        private var cachedBootState: System.BootGetState? = null
        private var cachedDisks: List<String>? = null
        private var cachedEnvironments: List<System.BootEnvironmentQueryResultItem>? = null

        fun clearBootCache() {
            cachedBootState = null
            cachedDisks = null
            cachedEnvironments = null
        }
    }
}
