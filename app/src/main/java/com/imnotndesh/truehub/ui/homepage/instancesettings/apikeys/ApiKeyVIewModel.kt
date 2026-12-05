package com.imnotndesh.truehub.ui.homepage.instancesettings.apikeys

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import com.imnotndesh.truehub.data.ApiResult
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.models.System
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ApiKeyListUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val keys: List<System.ApiKeyEntry> = emptyList(),
    val searchQuery: String = "",
    val showMyKeys: Boolean = false,
    val showKey: Boolean = false,
    val filterRevoked: Boolean? = null,
    val filterLocal: Boolean? = null,
    val error: String? = null
) {
    val filteredKeys: List<System.ApiKeyEntry>
        get() {
            var result = keys
            if (searchQuery.isNotBlank()) {
                val q = searchQuery.lowercase()
                result = result.filter {
                    it.name.lowercase().contains(q) ||
                            (it.username?.lowercase()?.contains(q) == true)
                }
            }
            if (filterRevoked != null) result = result.filter { it.revoked == filterRevoked }
            if (filterLocal != null) result = result.filter { it.local == filterLocal }
            return result
        }
}

data class ApiKeyDetailUiState(
    val isLoading: Boolean = false,
    val isDeleting: Boolean = false,
    val isResetting: Boolean = false,
    val key: System.ApiKeyEntry? = null,
    val resetResult: System.ApiKeyEntryWithKey? = null,
    val deleteResult: Boolean? = null,
    val error: String? = null
)

data class ApiKeyCreateUiState(
    val isCreating: Boolean = false,
    val createResult: System.ApiKeyEntryWithKey? = null,
    val users: List<System.UserCreateUpdateResult> = emptyList(),
    val isLoadingUsers: Boolean = false,
    val usersLoaded: Boolean = false,
    val error: String? = null
) {
    /**
     * Accounts that can own an API key. TrueNAS refuses keys for built-in
     * (system) accounts; administrator accounts are allowed.
     */
    val eligibleUsers: List<System.UserCreateUpdateResult>
        get() = users.filter { user -> !user.builtin }
}

@HiltViewModel
class ApiKeyViewModel @Inject constructor(
    private val manager: TrueNASApiManager
) : ViewModel() {

    companion object {
        private const val ALL_KEYS_CACHE_KEY = "instance-settings/api-keys"
        private const val MY_KEYS_CACHE_KEY = "instance-settings/api-keys/mine"

        private fun detailCacheKey(keyId: Int) = "instance-settings/api-key/$keyId"
    }

    private val _listState = MutableStateFlow(ApiKeyListUiState())
    val listState: StateFlow<ApiKeyListUiState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow(ApiKeyDetailUiState())
    val detailState: StateFlow<ApiKeyDetailUiState> = _detailState.asStateFlow()

    private val _createState = MutableStateFlow(ApiKeyCreateUiState())
    val createState: StateFlow<ApiKeyCreateUiState> = _createState.asStateFlow()

    fun loadKeys(forceRefresh: Boolean = false) {
        if (!forceRefresh) {
            manager.contentCache.get<ApiKeyListUiState>(ALL_KEYS_CACHE_KEY)?.let { cached ->
                _listState.value = cached.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = null
                )
                return
            }
        }
        viewModelScope.launch {
            _listState.value = _listState.value.copy(isLoading = true, error = null)
            when (val r = manager.system.queryApiKeysWithResult()) {
                is ApiResult.Success -> {
                    _listState.value = _listState.value.copy(
                        isLoading = false, keys = r.data)
                    manager.contentCache.put(ALL_KEYS_CACHE_KEY, _listState.value)
                }
                is ApiResult.Error -> _listState.value = _listState.value.copy(
                    isLoading = false, error = r.message)
                is ApiResult.Loading -> {}
            }
        }
    }

    fun refreshKeys() = loadKeys(forceRefresh = true)

    fun loadEligibleUsers(forceRefresh: Boolean = false) {
        if (!forceRefresh && _createState.value.usersLoaded) return
        viewModelScope.launch {
            _createState.value = _createState.value.copy(isLoadingUsers = true, error = null)
            when (val r = manager.system.queryUsersWithResult()) {
                is ApiResult.Success -> _createState.value = _createState.value.copy(
                    isLoadingUsers = false,
                    usersLoaded = true,
                    users = r.data
                )
                is ApiResult.Error -> _createState.value = _createState.value.copy(
                    isLoadingUsers = false,
                    usersLoaded = true,
                    error = r.message
                )
                is ApiResult.Loading -> {}
            }
        }
    }

    fun toggleMyKeys() {
        val newVal = !_listState.value.showMyKeys
        _listState.value = _listState.value.copy(showMyKeys = newVal)
        if (newVal) loadMyKeys() else loadKeys()
    }

    private fun loadMyKeys(forceRefresh: Boolean = false) {
        if (!forceRefresh) {
            manager.contentCache.get<ApiKeyListUiState>(MY_KEYS_CACHE_KEY)?.let { cached ->
                _listState.value = cached.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = null
                )
                return
            }
        }
        viewModelScope.launch {
            _listState.value = _listState.value.copy(isLoading = true, error = null)
            when (val r = manager.system.getMyApiKeysWithResult()) {
                is ApiResult.Success -> {
                    _listState.value = _listState.value.copy(
                        isLoading = false, keys = r.data)
                    manager.contentCache.put(MY_KEYS_CACHE_KEY, _listState.value)
                }
                is ApiResult.Error -> _listState.value = _listState.value.copy(
                    isLoading = false, error = r.message)
                is ApiResult.Loading -> {}
            }
        }
    }




    fun setSearchQuery(q: String) { _listState.value = _listState.value.copy(searchQuery = q) }
    fun setFilterRevoked(v: Boolean?) { _listState.value = _listState.value.copy(filterRevoked = v) }
    fun setFilterLocal(v: Boolean?) { _listState.value = _listState.value.copy(filterLocal = v) }
    fun clearListError() { _listState.value = _listState.value.copy(error = null) }

    fun loadDetail(keyId: Int, forceRefresh: Boolean = false) {
        if (!forceRefresh) {
            manager.contentCache.get<ApiKeyDetailUiState>(detailCacheKey(keyId))?.let { cached ->
                _detailState.value = cached.copy(
                    isLoading = false,
                    isDeleting = false,
                    isResetting = false,
                    resetResult = null,
                    deleteResult = null,
                    error = null
                )
                return
            }
        }
        viewModelScope.launch {
            _detailState.value = ApiKeyDetailUiState(isLoading = true)
            when (val r = manager.system.getApiKeyInstanceWithResult(keyId)) {
                is ApiResult.Success -> {
                    _detailState.value = ApiKeyDetailUiState(key = r.data)
                    manager.contentCache.put(detailCacheKey(keyId), _detailState.value)
                }
                is ApiResult.Error -> _detailState.value = ApiKeyDetailUiState(error = r.message)
                is ApiResult.Loading -> {}
            }
        }
    }

    fun deleteKey(keyId: Int) {
        viewModelScope.launch {
            _detailState.value = _detailState.value.copy(isDeleting = true, error = null)
            when (val r = manager.system.deleteApiKeyWithResult(keyId)) {
                is ApiResult.Success -> {
                    _detailState.value = _detailState.value.copy(
                        isDeleting = false, deleteResult = true)
                    manager.contentCache.invalidate(detailCacheKey(keyId))
                    manager.contentCache.invalidate(ALL_KEYS_CACHE_KEY)
                    manager.contentCache.invalidate(MY_KEYS_CACHE_KEY)
                }
                is ApiResult.Error -> _detailState.value = _detailState.value.copy(
                    isDeleting = false, error = r.message)
                is ApiResult.Loading -> {}
            }
        }
    }

    fun resetKey(keyId: Int) {
        viewModelScope.launch {
            _detailState.value = _detailState.value.copy(isResetting = true, error = null)
            val update = System.ApiKeyUpdate(reset = true)
            when (val r = manager.system.updateApiKeyWithResult(keyId, update)) {
                is ApiResult.Success -> {
                    _detailState.value = _detailState.value.copy(
                        isResetting = false, resetResult = r.data)
                    manager.contentCache.invalidate(detailCacheKey(keyId))
                    manager.contentCache.invalidate(ALL_KEYS_CACHE_KEY)
                    manager.contentCache.invalidate(MY_KEYS_CACHE_KEY)
                }
                is ApiResult.Error -> _detailState.value = _detailState.value.copy(
                    isResetting = false, error = r.message)
                is ApiResult.Loading -> {}
            }
        }
    }

    fun createKey(create: System.ApiKeyCreate) {
        viewModelScope.launch {
            _createState.value = _createState.value.copy(isCreating = true, error = null)
            when (val r = manager.system.createApiKeyWithResult(create)) {
                is ApiResult.Success -> {
                    _createState.value = _createState.value.copy(
                        isCreating = false, createResult = r.data)
                    manager.contentCache.invalidate(ALL_KEYS_CACHE_KEY)
                    manager.contentCache.invalidate(MY_KEYS_CACHE_KEY)
                }
                is ApiResult.Error -> _createState.value = _createState.value.copy(
                    isCreating = false, error = r.message)
                is ApiResult.Loading -> {}
            }
        }
    }

    fun clearDetailError() { _detailState.value = _detailState.value.copy(error = null) }
    fun clearResetResult() { _detailState.value = _detailState.value.copy(resetResult = null) }
    fun clearCreateError() { _createState.value = _createState.value.copy(error = null) }
    fun clearCreateResult() { _createState.value = _createState.value.copy(createResult = null) }
}
