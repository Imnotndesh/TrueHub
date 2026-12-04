package com.imnotndesh.truehub.ui.homepage

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import com.imnotndesh.truehub.data.ApiResult
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.helpers.EncryptedPrefs
import com.imnotndesh.truehub.data.helpers.SessionProvider
import com.imnotndesh.truehub.data.models.Shares
import com.imnotndesh.truehub.data.models.System
import com.imnotndesh.truehub.ui.components.ToastManager
import com.imnotndesh.truehub.ui.utils.AppCache
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(
        val systemInfo: System.SystemInfo,
        val systemVersionShort: String? = null,
        val poolDetails: List<System.Pool>,
        val diskDetails: List<System.DiskDetails>,
        val nfsShares : List<Shares.NfsShare>,
        val cpuData: List<System.ReportingGraphResponse>?,
        val memoryData: List<System.ReportingGraphResponse>?,
        val temperatureData: List<System.ReportingGraphResponse>? = null,
        val smbShares: List<Shares.SmbShare> = emptyList(),
        val isRefreshing: Boolean = false,
        val systemUpdateVersions: List<System.UpdateAvailableVersionsResponse> = emptyList()
    ) : HomeUiState()

    data class Error(
        val message: String,
        val canRetry: Boolean = true
    ) : HomeUiState()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val apiManager: TrueNASApiManager,
    @ApplicationContext private val applicationContext: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    init {
        startConnectivityMonitoring()
        loadDashboardData()
        loadUserData()
        observeShareCache()
    }

    private fun observeShareCache() {
        viewModelScope.launch {
            combine(AppCache.cachedSmbShares, AppCache.cachedNfsShares) { smbShares, nfsShares ->
                smbShares to nfsShares
            }.collect { (smbShares, nfsShares) ->
                _uiState.update { currentState ->
                    if (currentState is HomeUiState.Success) {
                        currentState.copy(smbShares = smbShares, nfsShares = nfsShares)
                    } else {
                        currentState
                    }
                }
            }
        }
    }

    private fun startConnectivityMonitoring() {
        viewModelScope.launch {
            while (true) {
                checkConnectivity()
                delay(30_000)
            }
        }
    }

    private suspend fun checkConnectivity() {
        try {
            val result = apiManager.system.getSystemInfoWithResult()
            if (result is ApiResult.Success) {
                _isConnected.value = true
            } else if (result is ApiResult.Error) {
                _isConnected.value = false
            }
        } catch (e: Exception) {
            _isConnected.value = false
        }
    }

    fun refresh() {
        val currentState = _uiState.value
        if (currentState is HomeUiState.Success) {
            _uiState.value = currentState.copy(isRefreshing = true)
        } else {
            _uiState.value = HomeUiState.Loading
        }
        loadDashboardData(recoverSession = !apiManager.isConnected() || currentState is HomeUiState.Error)
    }

    fun retryLoad() {
        _uiState.value = HomeUiState.Loading
        loadDashboardData(recoverSession = true)
    }

    fun clearError() {
        if (_uiState.value is HomeUiState.Error) {
            _uiState.value = HomeUiState.Loading
            loadDashboardData(recoverSession = true)
        }
    }

    private suspend fun recoverBeforeLoad(): Boolean {
        return SessionProvider.allowsRefreshAfterRecovery(apiManager.recoverAfterDisconnect())
    }

    private fun loadDashboardData(recoverSession: Boolean = false) {
        viewModelScope.launch {
            val cachedSystemInfo = AppCache.cachedSystemInfo.value
            if (cachedSystemInfo != null && _uiState.value !is HomeUiState.Success) {
                _uiState.value = HomeUiState.Success(
                    systemInfo = cachedSystemInfo,
                    systemVersionShort = null,
                    poolDetails = AppCache.cachedPools.value,
                    diskDetails = AppCache.cachedDisks.value,
                    cpuData = null,
                    memoryData = null,
                    temperatureData = null,
                    smbShares = AppCache.cachedSmbShares.value,
                    nfsShares = AppCache.cachedNfsShares.value,
                    systemUpdateVersions = AppCache.cachedUpdateVersions.value,
                    isRefreshing = true
                )
            }
            try {
                if (recoverSession && !recoverBeforeLoad()) {
                    _uiState.value = HomeUiState.Error("Failed to reconnect")
                    _isConnected.value = false
                    return@launch
                }

                val systemInfoResult = apiManager.system.getSystemInfoWithResult()
                if (systemInfoResult !is ApiResult.Success) {
                    _uiState.value = HomeUiState.Error("Failed to load system information")
                    _isConnected.value = false
                    return@launch
                }

                _isConnected.value = true
                val systemInfo = systemInfoResult.data
                AppCache.updateSystemInfo(systemInfo)

                val poolsResult = async { apiManager.system.getPoolsWithResult() }
                val disksResult = async { apiManager.system.getDisksWithResult() }
                val smbSharesResult = async { apiManager.sharing.getSmbSharesWithResult() }
                val nfsSharesResult = async { apiManager.sharing.getNfsSharesWithResult() }
                val updateVersionsResult = async { apiManager.system.getSystemUpdateVersions() }
                val versionShortResult = async { apiManager.system.getSystemVersionShort() }

                val graphResult = async {
                    apiManager.system.getReportingDataWithResult(
                        listOf(
                            System.ReportingGraphRequest(System.ReportingGraphName.CPU),
                            System.ReportingGraphRequest(System.ReportingGraphName.MEMORY),
                            System.ReportingGraphRequest(System.ReportingGraphName.CPUTEMP)
                        ),
                        System.ReportingGraphQuery(unit = System.ReportingUnit.HOUR, aggregate = true)
                    )
                }

                val poolsResultValue = poolsResult.await()
                val disksResultValue = disksResult.await()
                val smbSharesResultValue = smbSharesResult.await()
                val nfsSharesResultValue = nfsSharesResult.await()
                val updateVersionsResultValue = updateVersionsResult.await()
                val versionShort = (versionShortResult.await() as? ApiResult.Success)?.data

                val graphData = (graphResult.await() as? ApiResult.Success)?.data
                val cpuData = graphData?.find { it.name == System.ReportingGraphName.CPU.name.lowercase() }
                val memoryData = graphData?.find { it.name == System.ReportingGraphName.MEMORY.name.lowercase() }
                val tempData = graphData?.find { it.name == System.ReportingGraphName.CPUTEMP.name.lowercase() }

                val pools = (poolsResultValue as? ApiResult.Success)?.data ?: AppCache.cachedPools.value
                val disks = (disksResultValue as? ApiResult.Success)?.data ?: AppCache.cachedDisks.value
                val smbShares = (smbSharesResultValue as? ApiResult.Success)?.data ?: AppCache.cachedSmbShares.value
                val nfsShares = (nfsSharesResultValue as? ApiResult.Success)?.data ?: AppCache.cachedNfsShares.value
                val updateVersions = (updateVersionsResultValue as? ApiResult.Success)?.data ?: AppCache.cachedUpdateVersions.value

                if (poolsResultValue is ApiResult.Success) AppCache.updatePools(poolsResultValue.data)
                if (disksResultValue is ApiResult.Success) AppCache.updateDisks(disksResultValue.data)
                if (smbSharesResultValue is ApiResult.Success) AppCache.updateSmbShares(smbSharesResultValue.data)
                if (nfsSharesResultValue is ApiResult.Success) AppCache.updateNfsShares(nfsSharesResultValue.data)
                if (updateVersionsResultValue is ApiResult.Success) {
                    AppCache.updateSystemUpdateVersions(updateVersionsResultValue.data)
                }

                _uiState.value = HomeUiState.Success(
                    systemInfo = systemInfo,
                    systemVersionShort = versionShort,
                    poolDetails = pools,
                    diskDetails = disks,
                    cpuData = if (cpuData != null) listOf(cpuData) else null,
                    memoryData = if (memoryData != null) listOf(memoryData) else null,
                    temperatureData = if (tempData != null) listOf(tempData) else null,
                    smbShares = smbShares,
                    nfsShares = nfsShares,
                    systemUpdateVersions = updateVersions,
                    isRefreshing = false
                )

            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(
                    message = e.message ?: "Unknown error occurred",
                    canRetry = true
                )
                _isConnected.value = false
            }
        }
    }

    fun shutdownSystem(reason: String) {
        viewModelScope.launch {
            try {
                ToastManager.showInfo("Initiating system shutdown...")
                val result = apiManager.system.shutdownSystemWithResult(reason)
                when (result) {
                    is ApiResult.Success -> ToastManager.showSuccess("System shutdown initiated successfully")
                    is ApiResult.Error -> ToastManager.showError(result.message)
                    is ApiResult.Loading -> { }
                }
            } catch (_: Exception) { }
        }
    }

    fun rebootSystem(reason: String = "") {
        viewModelScope.launch {
            try {
                ToastManager.showInfo("Initiating system restart...")
                val result = apiManager.system.rebootSystem(reason)
                when (result) {
                    is ApiResult.Success -> ToastManager.showSuccess("System restart initiated successfully")
                    is ApiResult.Error -> ToastManager.showError(result.message)
                    is ApiResult.Loading -> { }
                }
            } catch (_: Exception) { }
        }
    }

    fun loadUserData() {
        viewModelScope.launch {
            try {
                when (val res = apiManager.auth.getUserDetailsWithResult()) {
                    is ApiResult.Success -> {
                        EncryptedPrefs.saveUsername(applicationContext, res.data.pw_name.toString())
                    }
                    is ApiResult.Error -> { }
                    is ApiResult.Loading -> { }
                }
            } catch (_: Exception) { }
        }
    }
}
