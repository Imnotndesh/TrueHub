package com.imnotndesh.truehub.ui.homepage.instancesettings.alertservice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import com.imnotndesh.truehub.data.ApiResult
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.Alerts
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AlertServicesListUiState(
    val services: List<Alerts.AlertServiceEntry> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AlertServicesListViewModel @Inject constructor(
    private val manager: TrueNASApiManager
) : ViewModel() {

    companion object {
        private const val CACHE_KEY = "instance-settings/alert-services"
    }

    private val _uiState = MutableStateFlow(AlertServicesListUiState())
    val uiState: StateFlow<AlertServicesListUiState> = _uiState.asStateFlow()

    init {
        loadServices()
    }

    fun refresh() = loadServices(forceRefresh = true)

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun loadServices(forceRefresh: Boolean = false) {
        if (!forceRefresh) {
            manager.contentCache.get<AlertServicesListUiState>(CACHE_KEY)?.let { cached ->
                _uiState.value = cached.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = null
                )
                return
            }
        }
        viewModelScope.launch {
            _uiState.update {
                if (forceRefresh) it.copy(isRefreshing = true, error = null)
                else it.copy(isLoading = true, error = null)
            }
            when (val result = manager.alertsService.listAlertServicesWithResult()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            services = result.data,
                            isLoading = false,
                            isRefreshing = false,
                            error = null
                        )
                    }
                    manager.contentCache.put(CACHE_KEY, _uiState.value)
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = result.message
                        )
                    }
                }
                is ApiResult.Loading -> { }
            }
        }
    }
}
