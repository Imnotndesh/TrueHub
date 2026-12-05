package com.imnotndesh.truehub.data.api

import com.imnotndesh.truehub.data.ApiResult
import com.imnotndesh.truehub.data.api.ApiMethods.System.GET_GRAPH_DATA
import com.imnotndesh.truehub.data.api.ApiMethods.System.GET_POOL_DETAILS
import com.imnotndesh.truehub.data.models.System
import com.squareup.moshi.Types

class SystemService(val manager: TrueNASApiManager){
    suspend fun getSystemInfoWithResult(): ApiResult<System.SystemInfo> {
        return manager.callWithResult(
            method = ApiMethods.System.SYSTEM_INFO,
            params = listOf(),
            resultType = System.SystemInfo::class.java
        )
    }

    suspend fun getBootId(): ApiResult<String> {
        return manager.callWithResult(
            method = ApiMethods.System.SYSTEM_BOOT_ID,
            params = emptyList(),
            resultType = String::class.java
        )
    }

    suspend fun getHostId(): ApiResult<String> {
        return manager.callWithResult(
            method = ApiMethods.System.SYSTEM_HOST_ID,
            params = emptyList(),
            resultType = String::class.java
        )
    }

    suspend fun getSystemState(): ApiResult<String> {
        return manager.callWithResult(
            method = ApiMethods.System.SYSTEM_STATE,
            params = emptyList(),
            resultType = String::class.java
        )
    }

    suspend fun isSystemReady(): ApiResult<Boolean> {
        return manager.callWithResult(
            method = ApiMethods.System.SYSTEM_READY,
            params = emptyList(),
            resultType = Boolean::class.java
        )
    }

    suspend fun getSystemVersion(): ApiResult<String> {
        return manager.callWithResult(
            method = ApiMethods.System.SYSTEM_VERSION,
            params = emptyList(),
            resultType = String::class.java
        )
    }

    suspend fun getSystemVersionShort(): ApiResult<String> {
        return manager.callWithResult(
            method = ApiMethods.System.SYSTEM_VERSION_SHORT,
            params = emptyList(),
            resultType = String::class.java
        )
    }

    suspend fun getProductType(): ApiResult<String> {
        return manager.callWithResult(
            method = ApiMethods.System.SYSTEM_PRODUCT_TYPE,
            params = emptyList(),
            resultType = String::class.java
        )
    }

    suspend fun isFeatureEnabled(feature: String): ApiResult<Boolean> {
        return manager.callWithResult(
            method = ApiMethods.System.SYSTEM_FEATURE_ENABLED,
            params = listOf(feature),
            resultType = Boolean::class.java
        )
    }

    suspend fun getReleaseNotesUrl(versionStr: String? = null): ApiResult<String> {
        return manager.callWithResult(
            method = ApiMethods.System.SYSTEM_RELEASE_NOTES_URL,
            params = listOf(versionStr),
            resultType = String::class.java
        )
    }

    suspend fun updateLicense(license: String): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.System.SYSTEM_LICENSE_UPDATE,
            params = listOf(System.LicenseUpdateArgs(license = license)),
            resultType = Any::class.java
        )
    }

    suspend fun downloadDebug(): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.System.SYSTEM_DEBUG,
            params = emptyList(),
            resultType = Any::class.java
        )
    }

    suspend fun rebootSystem(reason: String = ""): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.System.SYSTEM_REBOOT,
            params = listOf(reason),
            resultType = Any::class.java
        )
    }

    suspend fun rebootInfo(): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.System.SYSTEM_REBOOT_INFO,
            params = emptyList(),
            resultType = Any::class.java
        )
    }

    suspend fun shutdownSystemWithResult(reason: String): ApiResult<Any>{
        return manager.callWithResult(
            method = ApiMethods.System.SHUTDOWN,
            params = listOf(reason),
            resultType = Any::class.java
        )
    }
    suspend fun getPoolsWithResult(): ApiResult<List<System.Pool>> {
        return manager.callWithResult(
            method = GET_POOL_DETAILS,
            params = listOf(),
            resultType = Types.newParameterizedType(List::class.java, System.Pool::class.java)
        )
    }

    suspend fun getDisksWithResult(): ApiResult<List<System.DiskDetails>> {
        return manager.callWithResult(
            method = ApiMethods.System.GET_DISK_DETAILS,
            params = listOf(),
            resultType = Types.newParameterizedType(List::class.java, System.DiskDetails::class.java)
        )
    }

    suspend fun getPossibleGraphsWithResult(): ApiResult<System.GraphResult>{
        return manager.callWithResult(
            method = ApiMethods.System.GET_GRAPHS,
            params = listOf(),
            resultType = System.GraphResult::class.java
        )
    }

    suspend fun getReportingDataWithResult(
        graphs: List<System.ReportingGraphRequest>,
        query: System.ReportingGraphQuery? = null): ApiResult<List<System.ReportingGraphResponse>> {
        return manager.callWithResult(
            method = GET_GRAPH_DATA,
            params = listOf(graphs, query),
            resultType = Types.newParameterizedType(
                List::class.java,
                System.ReportingGraphResponse::class.java
            )
        )
    }

    suspend fun getJobInfoJobWithResult(jobId: Int): ApiResult<System.Job> {
        val filters = listOf(listOf("id", "=", jobId))
        val arrayResult = manager.callWithResult<Array<System.Job>>(
            method = ApiMethods.System.GET_JOB_STATUS,
            params = listOf(filters),
            resultType = Array<System.Job>::class.java
        )
        return when (arrayResult) {
            is ApiResult.Success -> {
                val job = arrayResult.data.firstOrNull()
                if (job != null) {
                    ApiResult.Success(job)
                } else {
                    ApiResult.Error("Job with ID $jobId not found.")
                }
            }
            is ApiResult.Error -> {
                arrayResult
            }
            is ApiResult.Loading -> {
                arrayResult
            }
        }
    }
    suspend fun getActiveJobsWithResult(state: String = "RUNNING"): ApiResult<List<System.Job>> {
        val filters = listOf(listOf("state", "=", state))

        val arrayResult = manager.callWithResult<Array<System.Job>>(
            method = ApiMethods.System.GET_JOB_STATUS,
            params = listOf(filters),
            resultType = Array<System.Job>::class.java
        )

        return when (arrayResult) {
            is ApiResult.Success -> {
                ApiResult.Success(arrayResult.data.toList())
            }

            is ApiResult.Error -> {
                ApiResult.Error(arrayResult.message)
            }

            is ApiResult.Loading -> {
                ApiResult.Loading
            }
        }
    }

    suspend fun dismissAlertWithResult(uuid: String): ApiResult<Any>{
        return manager.callWithResult(
            method = ApiMethods.System.DISMISS_ALERT,
            params = listOf(uuid),
            resultType = Any::class.java
        )
    }

    suspend fun listAlertsWithResult(): ApiResult<List<System.AlertResponse>>{
        val type = Types.newParameterizedType(List::class.java, System.AlertResponse::class.java)
        return manager.callWithResult(
            method = ApiMethods.System.LIST_ALERTS,
            params = listOf(),
            resultType = type
        )
    }

    suspend fun listCategoriesWithResult(): ApiResult<List<System.AlertCategoriesResponse>>{
        val type = Types.newParameterizedType(List::class.java, System.AlertCategoriesResponse::class.java)
        return manager.callWithResult(
            method = ApiMethods.System.LIST_CATEGORIES,
            params = listOf(),
            resultType = type
        )
    }

    suspend fun listAlertPoliciesWithResult(): ApiResult<List<String>>{
        val type  = Types.newParameterizedType(List::class.java,String::class.java)
        return manager.callWithResult(
            method = ApiMethods.System.LIST_POLICIES,
            params = listOf(),
            resultType = type
        )
    }
    suspend fun restoreAlertWithResult(uuid:String): ApiResult<Any>{
        return manager.callWithResult(
            method = ApiMethods.System.RESTORE_ALERTS,
            params = listOf(uuid),
            resultType = Any::class.java
        )
    }
        suspend fun getSystemUpdateVersions(): ApiResult<List<System.UpdateAvailableVersionsResponse>>{
            val result = Types.newParameterizedType(List::class.java, System.UpdateAvailableVersionsResponse::class.java)
            return manager.callWithResult(
                method = ApiMethods.System.GET_SYSTEM_UPDATE_VERSIONS,
                params = emptyList(),
                resultType = result
            )
        }

        suspend fun getSystemUpdatesConfig(): ApiResult<System.UpdateConfigResponse>{
            return manager.callWithResult(
                method = ApiMethods.System.GET_SYSTEM_UPDATE_CONFIG,
                params = emptyList(),
                resultType = System.UpdateConfigResponse::class.java
            )
        }

        suspend fun downloadUpdate(train: String ?= "null", version: String ?= "null"): ApiResult<Boolean>{
            return manager.callWithResult(
                method = ApiMethods.System.DOWNLOAD_SYSTEM_UPDATE_VERSION,
                params = listOf(train,version),
                resultType = Boolean::class.java
            )
        }
        suspend fun getUpdateProfiles(): ApiResult<System.UpdateProfileChoicesResponse>{
            return manager.callWithResult(
                method = ApiMethods.System.GET_UPDATE_PROFILES,
                params = emptyList(),
                resultType = System.UpdateProfileChoicesResponse::class.java
            )
        }
        suspend fun runSystemUpdate(options: System.UpdateRunDefaults ?= System.UpdateRunDefaults()): ApiResult<Int>{
            return manager.callWithResult(
                method = ApiMethods.System.RUN_SYSTEM_UPDATES,
                params = listOf(options),
                resultType = Int::class.java
            )
        }

        suspend fun getUpdateStatus(): ApiResult<System.UpdateStatusResponse>{
            return manager.callWithResult(
                method = ApiMethods.System.GET_UPDATE_STATUS,
                params = emptyList(),
                resultType = System.UpdateStatusResponse::class.java
            )
        }

        suspend fun updateSystemUpdateProfileConfig(autoCheck : Boolean ?= false, profile : String): ApiResult<System.ProfileUpdateResult>{
            return manager.callWithResult(
                method = ApiMethods.System.UPDATE_SYSTEM_UPDATE_CONFIGURATION,
                params = listOf(autoCheck,profile),
                resultType = System.ProfileUpdateResult::class.java
            )

        }
    suspend fun cancelJob(id: Int): ApiResult<Unit>{
        return manager.callWithResult(
            method = ApiMethods.System.STOP_JOB,
            params = listOf(id),
            resultType = Unit::class.java
        )
    }

    suspend fun getInstanceServices(): ApiResult<List<System.ServiceQueryResponse>>{
        val result = Types.newParameterizedType(List::class.java, System.ServiceQueryResponse::class.java)
        return manager.callWithResult(
            ApiMethods.System.GET_SERVICES,
            emptyList(),
            result
        )
    }

    suspend fun getInstanceServiceInstance(id : Int) : ApiResult<System.ServiceQueryResponse>{
        return manager.callWithResult(
            ApiMethods.System.GET_SERVICE_INSTANCE,
            listOf(id),
            System.ServiceQueryResponse::class.java
        )
    }
    suspend fun controlService(action : System.ServiceControlOptions,service : String, options: System.ServiceControlCallOptions): ApiResult<Double>{
        return manager.callWithResult(
            ApiMethods.System.CONTROL_SERVICE,
            listOf(action,service,options),
            Double::class.java
        )
    }

    suspend fun isServiceStarted(service:String): ApiResult<Boolean>{
        return manager.callWithResult(
            ApiMethods.System.IS_SERVICE_STARTED,
            listOf(service),
            Boolean::class.java
        )
    }

    suspend fun isServiceStartedOrEnabled(service:String): ApiResult<Boolean>{
        return manager.callWithResult(
            ApiMethods.System.IS_SERVICE_STARTED_OR_ENABLED,
            listOf(service),
            Boolean::class.java
        )
    }

    suspend inline fun <reified T> updateService(
        serviceIdentifier: T,
        startOnBoot: Boolean
    ): ApiResult<Int> {
        val parameter = when (T::class) {
            String::class -> serviceIdentifier as String
            Int::class -> serviceIdentifier as Int
            else -> throw IllegalArgumentException("Unsupported type: ${T::class.simpleName}")
        }

        return manager.callWithResult(
            ApiMethods.System.UPDATE_SERVICE,
            listOf(parameter, System.ServiceUpdate(startOnBoot)),
            Int::class.java
        )
    }

    suspend fun createUserWithResult(create: System.UserCreate): ApiResult<System.UserCreateUpdateResult> {
        return manager.callWithResult(
            method = ApiMethods.System.USER_CREATE,
            params = listOf(create),
            resultType = System.UserCreateUpdateResult::class.java
        )
    }

    suspend fun deleteUserWithResult(id: Int, options: System.UserDeleteOptions = System.UserDeleteOptions()): ApiResult<Int> {
        return manager.callWithResult(
            method = ApiMethods.System.USER_DELETE,
            params = listOf(id, options),
            resultType = Int::class.java
        )
    }

    suspend fun getUserInstanceWithResult(id: Int): ApiResult<System.UserCreateUpdateResult> {
        return manager.callWithResult(
            method = ApiMethods.System.USER_GET_INSTANCE,
            params = listOf(id),
            resultType = System.UserCreateUpdateResult::class.java
        )
    }

    suspend fun getNextUidWithResult(): ApiResult<Int> {
        return manager.callWithResult(
            method = ApiMethods.System.USER_GET_NEXT_UID,
            params = emptyList(),
            resultType = Int::class.java
        )
    }

    suspend fun getUserObjWithResult(args: System.UserGetUserObjArgs): ApiResult<System.UserGetUserObj> {
        return manager.callWithResult(
            method = ApiMethods.System.USER_GET_USER_OBJ,
            params = listOf(args),
            resultType = System.UserGetUserObj::class.java
        )
    }

    suspend fun hasLocalAdministratorSetUpWithResult(): ApiResult<Boolean> {
        return manager.callWithResult(
            method = ApiMethods.System.USER_HAS_LOCAL_ADMINISTRATOR_SET_UP,
            params = emptyList(),
            resultType = Boolean::class.java
        )
    }

    suspend fun queryUsersWithResult(
        filters: List<Any> = emptyList(),
        options: System.UserQueryOptions = System.UserQueryOptions()
    ): ApiResult<List<System.UserCreateUpdateResult>> {
        val resultType = Types.newParameterizedType(List::class.java, System.UserCreateUpdateResult::class.java)
        return manager.callWithResult(
            method = ApiMethods.System.USER_QUERY,
            params = listOf(filters, options),
            resultType = resultType
        )
    }

    suspend fun renewUser2faSecretWithResult(args: System.UserRenew2faSecretArgs): ApiResult<System.UserRenew2faSecretResult> {
        return manager.callWithResult(
            method = ApiMethods.System.USER_RENEW_2FA_SECRET,
            params = listOf(args.username, args.twofactor_options),
            resultType = System.UserRenew2faSecretResult::class.java
        )
    }

    suspend fun setUserPasswordWithResult(args: System.UserSetPasswordArgs): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.System.USER_SET_PASSWORD,
            params = listOf(args),
            resultType = Any::class.java
        )
    }

    suspend fun setupLocalAdministratorWithResult(args: System.UserSetupLocalAdministratorArgs): ApiResult<Any> {
        val params = if (args.options != null) {
            listOf(args.username, args.password, args.options)
        } else {
            listOf(args.username, args.password)
        }
        return manager.callWithResult(
            method = ApiMethods.System.USER_SETUP_LOCAL_ADMINISTRATOR,
            params = params,
            resultType = Any::class.java
        )
    }

    suspend fun getShellChoicesWithResult(groupIds: List<Int> = emptyList()): ApiResult<Map<String, String>> {
        val resultType = Types.newParameterizedType(
            Map::class.java,
            String::class.java,
            String::class.java
        )
        return manager.callWithResult(
            method = ApiMethods.System.USER_SHELL_CHOICES,
            params = listOf(groupIds),
            resultType = resultType
        )
    }

    suspend fun unsetUser2faSecretWithResult(username: String): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.System.USER_UNSET_2FA_SECRET,
            params = listOf(username),
            resultType = Any::class.java
        )
    }

    suspend fun updateUserWithResult(id: Int, update: System.UserUpdate): ApiResult<System.UserCreateUpdateResult> {
        return manager.callWithResult(
            method = ApiMethods.System.USER_UPDATE,
            params = listOf(id, update),
            resultType = System.UserCreateUpdateResult::class.java
        )
    }

    suspend fun createApiKeyWithResult(create: System.ApiKeyCreate): ApiResult<System.ApiKeyEntryWithKey> {
        return manager.callWithResult(
            method = ApiMethods.System.API_KEY_CREATE,
            params = listOf(create),
            resultType = System.ApiKeyEntryWithKey::class.java
        )
    }

    suspend fun deleteApiKeyWithResult(id: Int): ApiResult<Boolean> {
        return manager.callWithResult(
            method = ApiMethods.System.API_KEY_DELETE,
            params = listOf(id),
            resultType = Boolean::class.java
        )
    }

    suspend fun getApiKeyInstanceWithResult(id: Int): ApiResult<System.ApiKeyEntry> {
        return manager.callWithResult(
            method = ApiMethods.System.API_KEY_GET_INSTANCE,
            params = listOf(id),
            resultType = System.ApiKeyEntry::class.java
        )
    }

    suspend fun getMyApiKeysWithResult(): ApiResult<List<System.ApiKeyEntry>> {
        val resultType = Types.newParameterizedType(List::class.java, System.ApiKeyEntry::class.java)
        return manager.callWithResult(
            method = ApiMethods.System.API_KEY_MY_KEYS,
            params = emptyList(),
            resultType = resultType
        )
    }

    suspend fun queryApiKeysWithResult(
        filters: List<Any> = emptyList(),
        options: System.UserQueryOptions = System.UserQueryOptions()
    ): ApiResult<List<System.ApiKeyEntry>> {
        val resultType = Types.newParameterizedType(List::class.java, System.ApiKeyEntry::class.java)
        return manager.callWithResult(
            method = ApiMethods.System.API_KEY_QUERY,
            params = listOf(filters, options),
            resultType = resultType
        )
    }

    suspend fun generalCheckin(): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.System.GENERAL_CHECKIN,
            params = listOf(),
            resultType = Any::class.java
        )
    }

    suspend fun generalCheckinWaiting(): ApiResult<Int?> {
        return try {
            manager.callWithResult<Int>(
                method = ApiMethods.System.GENERAL_CHECKIN_WAITING,
                params = listOf(),
                resultType = Int::class.java
            ).let { result ->
                @Suppress("UNCHECKED_CAST")
                result as ApiResult<Int?>
            }
        } catch (e: Exception) {
            val msg = e.message ?: ""
            if (msg.contains("null result", ignoreCase = true)) {
                ApiResult.Success(null)
            } else {
                ApiResult.Error(msg, e)
            }
        }
    }

    suspend fun generalConfig(): ApiResult<System.SystemGeneralEntry> {
        return manager.callWithResult(
            method = ApiMethods.System.GENERAL_CONFIG,
            params = listOf(),
            resultType = System.SystemGeneralEntry::class.java
        )
    }

    suspend fun generalCountryChoices(): ApiResult<Map<String, String>> {
        val type = Types.newParameterizedType(
            Map::class.java,
            String::class.java,
            String::class.java
        )
        return manager.callWithResult(
            method = ApiMethods.System.GENERAL_COUNTRY_CHOICES,
            params = listOf(),
            resultType = type
        )
    }

    suspend fun generalKbdmapChoices(): ApiResult<Map<String, String>> {
        val type = Types.newParameterizedType(
            Map::class.java,
            String::class.java,
            String::class.java
        )
        return manager.callWithResult(
            method = ApiMethods.System.GENERAL_KBDMAP_CHOICES,
            params = listOf(),
            resultType = type
        )
    }

    suspend fun generalLocalUrl(): ApiResult<String> {
        return manager.callWithResult(
            method = ApiMethods.System.GENERAL_LOCAL_URL,
            params = listOf(),
            resultType = String::class.java
        )
    }

    suspend fun generalTimezoneChoices(): ApiResult<Map<String, String>> {
        val type = Types.newParameterizedType(
            Map::class.java,
            String::class.java,
            String::class.java
        )
        return manager.callWithResult(
            method = ApiMethods.System.GENERAL_TIMEZONE_CHOICES,
            params = listOf(),
            resultType = type
        )
    }

    suspend fun generalUiAddressChoices(): ApiResult<Map<String, String>> {
        val type = Types.newParameterizedType(
            Map::class.java,
            String::class.java,
            String::class.java
        )
        return manager.callWithResult(
            method = ApiMethods.System.GENERAL_UI_ADDRESS_CHOICES,
            params = listOf(),
            resultType = type
        )
    }

    suspend fun generalUiCertificateChoices(): ApiResult<Map<String, String>> {
        val type = Types.newParameterizedType(
            Map::class.java,
            String::class.java,
            String::class.java
        )
        return manager.callWithResult(
            method = ApiMethods.System.GENERAL_UI_CERTIFICATE_CHOICES,
            params = listOf(),
            resultType = type
        )
    }

    suspend fun generalUiHttpsProtocolsChoices(): ApiResult<Map<String, String>> {
        val type = Types.newParameterizedType(
            Map::class.java,
            String::class.java,
            String::class.java
        )
        return manager.callWithResult(
            method = ApiMethods.System.GENERAL_UI_HTTPSPROTOCOLS_CHOICES,
            params = listOf(),
            resultType = type
        )
    }

    suspend fun generalUiRestart(delay: Int = 3): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.System.GENERAL_UI_RESTART,
            params = listOf(delay),
            resultType = Any::class.java
        )
    }

    suspend fun generalUiV6AddressChoices(): ApiResult<Map<String, String>> {
        val type = Types.newParameterizedType(
            Map::class.java,
            String::class.java,
            String::class.java
        )
        return manager.callWithResult(
            method = ApiMethods.System.GENERAL_UI_V6ADDRESS_CHOICES,
            params = listOf(),
            resultType = type
        )
    }

    suspend fun generalUpdate(
        settings: System.SystemGeneralUpdateArgs
    ): ApiResult<System.SystemGeneralEntry> {
        return manager.callWithResult(
            method = ApiMethods.System.GENERAL_UPDATE,
            params = listOf(settings),
            resultType = System.SystemGeneralEntry::class.java
        )
    }

    suspend fun updateApiKeyWithResult(
        id: Int,
        update: System.ApiKeyUpdate
    ): ApiResult<System.ApiKeyEntryWithKey> {
        return manager.callWithResult(
            method = ApiMethods.System.API_KEY_UPDATE,
            params = listOf(id, update),
            resultType = System.ApiKeyEntryWithKey::class.java
        )
    }

    suspend fun advancedConfig(): ApiResult<System.SystemAdvancedEntry> {
        return manager.callWithResult(
            method = ApiMethods.System.GET_ADVANCED_CONFIG,
            params = emptyList(),
            resultType = System.SystemAdvancedEntry::class.java
        )
    }

    suspend fun advancedGpuPciChoices(): ApiResult<Map<String, String>> {
        val result = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
        return manager.callWithResult(
            method = ApiMethods.System.GET_GPU_PCI_CHOICES,
            params = emptyList(),
            resultType = result
        )
    }

    suspend fun advancedLoginBanner(): ApiResult<String> {
        return manager.callWithResult(
            method = ApiMethods.System.GET_LOGIN_BANNER,
            params = emptyList(),
            resultType = String::class.java
        )
    }

    suspend fun advancedSedGlobalPassword(): ApiResult<String> {
        return manager.callWithResult(
            method = ApiMethods.System.GET_SED_GLOBAL_PASSWORD,
            params = emptyList(),
            resultType = String::class.java
        )
    }

    suspend fun advancedSedGlobalPasswordIsSet(): ApiResult<Boolean> {
        return manager.callWithResult(
            method = ApiMethods.System.GET_SED_GLOBAL_PASSWORD_IS_SET,
            params = emptyList(),
            resultType = Boolean::class.java
        )
    }

    suspend fun advancedSerialPortChoices(): ApiResult<Map<String, String>> {
        val result = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
        return manager.callWithResult(
            method = ApiMethods.System.GET_SERIAL_PORT_CHOICES,
            params = emptyList(),
            resultType = result
        )
    }

    suspend fun advancedSyslogCertificateAuthorityChoices(): ApiResult<Map<String, String>> {
        val result = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
        return manager.callWithResult(
            method = ApiMethods.System.GET_SYSLOG_CERTIFICATE_AUTHORITY_CHOICES,
            params = emptyList(),
            resultType = result
        )
    }

    suspend fun advancedSyslogCertificateChoices(): ApiResult<Map<String, String>> {
        val result = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
        return manager.callWithResult(
            method = ApiMethods.System.GET_SYSLOG_CERTIFICATE_CHOICES,
            params = emptyList(),
            resultType = result
        )
    }

    suspend fun advancedUpdate(data: System.SystemAdvancedUpdateArgs): ApiResult<System.SystemAdvancedEntry> {
        return manager.callWithResult(
            method = ApiMethods.System.UPDATE_ADVANCED_CONFIG,
            params = listOf(data),
            resultType = System.SystemAdvancedEntry::class.java
        )
    }

    suspend fun auditConfig(): ApiResult<System.AuditEntry> {
        return manager.callWithResult(
            method = ApiMethods.Audit.CONFIG,
            params = emptyList(),
            resultType = System.AuditEntry::class.java
        )
    }

    suspend fun auditUpdate(data: System.AuditUpdateArgs): ApiResult<System.AuditEntry> {
        return manager.callWithResult(
            method = ApiMethods.Audit.UPDATE,
            params = listOf(data),
            resultType = System.AuditEntry::class.java
        )
    }

    suspend fun auditQuery(data: System.AuditQueryArgs): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.Audit.QUERY,
            params = listOf(data),
            resultType = Any::class.java
        )
    }

    suspend fun auditExport(data: System.AuditExportArgs): ApiResult<Int> {
        return manager.callWithResult(
            method = ApiMethods.Audit.EXPORT,
            params = listOf(data),
            resultType = Int::class.java
        )
    }

    suspend fun auditDownloadReport(data: System.AuditDownloadReportArgs): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.Audit.DOWNLOAD_REPORT,
            params = listOf(data),
            resultType = Any::class.java
        )
    }

    suspend fun coreDownload(data: System.CoreDownloadArgs): ApiResult<System.CoreDownloadResult> {
        val params = mutableListOf<Any>(data.method, data.args)
        data.filename?.let { params.add(it) }
        params.add(data.buffered)

        val type = Types.newParameterizedType(List::class.java, Any::class.java)
        return when (val result = manager.callWithResult<Any>(
            method = ApiMethods.Audit.CORE_DOWNLOAD,
            params = params,
            resultType = type
        )) {
            is ApiResult.Success -> parseCoreDownloadResult(result.data)
            is ApiResult.Error -> result
            is ApiResult.Loading -> ApiResult.Loading
        }
    }

    private fun parseCoreDownloadResult(data: Any?): ApiResult<System.CoreDownloadResult> {
        return try {
            val list = data as? List<*> ?: return ApiResult.Error("Unexpected response")
            if (list.size < 2) return ApiResult.Error("Invalid response format")
            val jobId = (list[0] as? Number)?.toInt() ?: return ApiResult.Error("Invalid job ID")
            val downloadUrl = list[1] as? String ?: return ApiResult.Error("Invalid download URL")
            ApiResult.Success(System.CoreDownloadResult(jobId, downloadUrl))
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Parse error")
        }
    }

    suspend fun advancedUpdateGpuPciIds(pciIds: List<String>): ApiResult<Unit> {
        return manager.callWithResult(
            method = ApiMethods.System.UPDATE_GPU_PCI_IDS,
            params = listOf(pciIds),
            resultType = Unit::class.java
        )
    }

    suspend fun networkGeneralSummary(): ApiResult<System.NetworkGeneralSummaryResult> {
        return manager.callWithResult(
            method = ApiMethods.System.NETWORK_GENERAL_SUMMARY,
            params = emptyList(),
            resultType = System.NetworkGeneralSummaryResult::class.java
        )
    }

    suspend fun networkConfigurationActivityChoices(): ApiResult<List<List<String>>> {
        val type = Types.newParameterizedType(
            List::class.java,
            Types.newParameterizedType(List::class.java, String::class.java)
        )
        return manager.callWithResult(
            method = ApiMethods.System.NETWORK_CONFIGURATION_ACTIVITY_CHOICES,
            params = emptyList(),
            resultType = type
        )
    }

    suspend fun networkConfigurationConfig(): ApiResult<System.NetworkConfigurationEntry> {
        return manager.callWithResult(
            method = ApiMethods.System.NETWORK_CONFIGURATION_CONFIG,
            params = emptyList(),
            resultType = System.NetworkConfigurationEntry::class.java
        )
    }

    suspend fun networkConfigurationUpdate(data: System.NetworkConfigurationUpdateArgs): ApiResult<System.NetworkConfigurationEntry> {
        return manager.callWithResult(
            method = ApiMethods.System.NETWORK_CONFIGURATION_UPDATE,
            params = listOf(data),
            resultType = System.NetworkConfigurationEntry::class.java
        )
    }

    suspend fun attachBootDisk(dev: String, expand: Boolean = false): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.System.BOOT_ATTACH,
            params = listOf(dev, System.BootAttachOptions(expand = expand)),
            resultType = Any::class.java
        )
    }

    suspend fun detachBootDisk(dev: String): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.System.BOOT_DETACH,
            params = listOf(dev),
            resultType = Any::class.java
        )
    }

    suspend fun getBootDisks(): ApiResult<List<String>> {
        val resultType = Types.newParameterizedType(List::class.java, String::class.java)
        return manager.callWithResult(
            method = ApiMethods.System.BOOT_GET_DISKS,
            params = emptyList(),
            resultType = resultType
        )
    }

    suspend fun getBootState(): ApiResult<System.BootGetState> {
        return manager.callWithResult(
            method = ApiMethods.System.BOOT_GET_STATE,
            params = emptyList(),
            resultType = System.BootGetState::class.java
        )
    }

    suspend fun replaceBootDisk(label: String, dev: String): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.System.BOOT_REPLACE,
            params = listOf(label, dev),
            resultType = Any::class.java
        )
    }

    suspend fun scrubBootPool(): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.System.BOOT_SCRUB,
            params = emptyList(),
            resultType = Any::class.java
        )
    }

    suspend fun setBootScrubInterval(interval: Int): ApiResult<Int> {
        return manager.callWithResult(
            method = ApiMethods.System.BOOT_SET_SCRUB_INTERVAL,
            params = listOf(interval),
            resultType = Int::class.java
        )
    }

    suspend fun activateBootEnvironment(id: String): ApiResult<System.BootEnvironmentEntry> {
        return manager.callWithResult(
            method = ApiMethods.System.BOOT_ENV_ACTIVATE,
            params = listOf(System.BootEnvironmentActivateArgs(id = id)),
            resultType = System.BootEnvironmentEntry::class.java
        )
    }

    suspend fun cloneBootEnvironment(id: String, target: String): ApiResult<System.BootEnvironmentEntry> {
        return manager.callWithResult(
            method = ApiMethods.System.BOOT_ENV_CLONE,
            params = listOf(System.BootEnvironmentCloneArgs(id = id, target = target)),
            resultType = System.BootEnvironmentEntry::class.java
        )
    }

    suspend fun destroyBootEnvironment(id: String): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.System.BOOT_ENV_DESTROY,
            params = listOf(System.BootEnvironmentDestroyArgs(id = id)),
            resultType = Any::class.java
        )
    }

    suspend fun keepBootEnvironment(id: String, value: Boolean): ApiResult<System.BootEnvironmentEntry> {
        return manager.callWithResult(
            method = ApiMethods.System.BOOT_ENV_KEEP,
            params = listOf(System.BootEnvironmentKeepArgs(id = id, value = value)),
            resultType = System.BootEnvironmentEntry::class.java
        )
    }

    suspend fun queryBootEnvironments(
        filters: List<Any> = emptyList(),
        options: System.BootEnvironmentQueryOptions = System.BootEnvironmentQueryOptions()
    ): ApiResult<List<System.BootEnvironmentQueryResultItem>> {
        val resultType = Types.newParameterizedType(
            List::class.java,
            System.BootEnvironmentQueryResultItem::class.java
        )
        return manager.callWithResult(
            method = ApiMethods.System.BOOT_ENV_QUERY,
            params = listOf(filters, options),
            resultType = resultType
        )
    }

    suspend fun getTnConnectConfig(): ApiResult<System.TNCEntry> {
        return manager.callWithResult(
            method = ApiMethods.System.TN_CONNECT_CONFIG,
            params = emptyList(),
            resultType = System.TNCEntry::class.java
        )
    }

    suspend fun generateTnConnectClaimToken(): ApiResult<String> {
        return manager.callWithResult(
            method = ApiMethods.System.TN_CONNECT_GENERATE_CLAIM_TOKEN,
            params = emptyList(),
            resultType = String::class.java
        )
    }

    suspend fun getTnConnectRegistrationUri(): ApiResult<String> {
        return manager.callWithResult(
            method = ApiMethods.System.TN_CONNECT_GET_REGISTRATION_URI,
            params = emptyList(),
            resultType = String::class.java
        )
    }

    suspend fun getTnConnectIpChoices(): ApiResult<Map<String, String>> {
        val resultType = Types.newParameterizedType(
            Map::class.java, String::class.java, String::class.java
        )
        return manager.callWithResult(
            method = ApiMethods.System.TN_CONNECT_IP_CHOICES,
            params = emptyList(),
            resultType = resultType
        )
    }

    suspend fun updateTnConnect(data: System.TNConnectUpdateArgs): ApiResult<System.TNCEntry> {
        return manager.callWithResult(
            method = ApiMethods.System.TN_CONNECT_UPDATE,
            params = listOf(data),
            resultType = System.TNCEntry::class.java
        )
    }

    suspend fun getTruecommandConfig(): ApiResult<System.TruecommandEntry> {
        return manager.callWithResult(
            method = ApiMethods.System.TRUECOMMAND_CONFIG,
            params = emptyList(),
            resultType = System.TruecommandEntry::class.java
        )
    }

    suspend fun updateTruecommand(data: System.TruecommandUpdateArgs): ApiResult<System.TruecommandEntry> {
        return manager.callWithResult(
            method = ApiMethods.System.TRUECOMMAND_UPDATE,
            params = listOf(data),
            resultType = System.TruecommandEntry::class.java
        )
    }

    suspend fun acceptEula(): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.System.TRUENAS_ACCEPT_EULA,
            params = emptyList(),
            resultType = Any::class.java
        )
    }

    suspend fun getChassisHardware(): ApiResult<String> {
        return manager.callWithResult(
            method = ApiMethods.System.TRUENAS_GET_CHASSIS_HARDWARE,
            params = emptyList(),
            resultType = String::class.java
        )
    }

    suspend fun getEula(): ApiResult<String?> {
        return try {
            @Suppress("UNCHECKED_CAST")
            manager.callWithResult<String>(
                method = ApiMethods.System.TRUENAS_GET_EULA,
                params = emptyList(),
                resultType = String::class.java
            ) as ApiResult<String?>
        } catch (e: Exception) {
            val msg = e.message ?: ""
            if (msg.contains("null result", ignoreCase = true)) {
                ApiResult.Success(null)
            } else {
                ApiResult.Error(msg, e)
            }
        }
    }

    suspend fun isEulaAccepted(): ApiResult<Boolean> {
        return manager.callWithResult(
            method = ApiMethods.System.TRUENAS_IS_EULA_ACCEPTED,
            params = emptyList(),
            resultType = Boolean::class.java
        )
    }

    suspend fun isIxHardware(): ApiResult<Boolean> {
        return manager.callWithResult(
            method = ApiMethods.System.TRUENAS_IS_IX_HARDWARE,
            params = emptyList(),
            resultType = Boolean::class.java
        )
    }

    suspend fun isProduction(): ApiResult<Boolean> {
        return manager.callWithResult(
            method = ApiMethods.System.TRUENAS_IS_PRODUCTION,
            params = emptyList(),
            resultType = Boolean::class.java
        )
    }

    suspend fun isManagedByTruecommand(): ApiResult<Boolean> {
        return manager.callWithResult(
            method = ApiMethods.System.TRUENAS_MANAGED_BY_TRUECOMMAND,
            params = emptyList(),
            resultType = Boolean::class.java
        )
    }

    suspend fun setProduction(production: Boolean, attachDebug: Boolean = false): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.System.TRUENAS_SET_PRODUCTION,
            params = listOf(production, attachDebug),
            resultType = Any::class.java
        )
    }


    private suspend fun serviceCall(method: String, service: String, options: Map<String, Any?> = emptyMap()): ApiResult<Any?> =
        manager.callWithResult(method, listOf(service, options), Any::class.java)

    suspend fun serviceReloadWithResult(service: String, options: Map<String, Any?> = emptyMap()): ApiResult<Any?> =
        serviceCall(ApiMethods.System.SERVICE_RELOAD, service, options)

    suspend fun serviceRestartWithResult(service: String, options: Map<String, Any?> = emptyMap()): ApiResult<Any?> =
        serviceCall(ApiMethods.System.SERVICE_RESTART, service, options)

    suspend fun serviceStartWithResult(service: String, options: Map<String, Any?> = emptyMap()): ApiResult<Any?> =
        serviceCall(ApiMethods.System.SERVICE_START, service, options)

    suspend fun serviceStopWithResult(service: String, options: Map<String, Any?> = emptyMap()): ApiResult<Any?> =
        serviceCall(ApiMethods.System.SERVICE_STOP, service, options)


    suspend fun globalIdWithResult(): ApiResult<Any?> =
        manager.callWithResult(ApiMethods.System.SYSTEM_GLOBAL_ID, listOf(), Any::class.java)

    suspend fun ntpserverCreateWithResult(ntpServerCreate: Any?): ApiResult<Any?> =
        manager.callWithResult(ApiMethods.System.SYSTEM_NTPSERVER_CREATE, listOf(ntpServerCreate), Any::class.java)

    suspend fun ntpserverDeleteWithResult(id: Any?): ApiResult<Unit> =
        manager.callWithResult(ApiMethods.System.SYSTEM_NTPSERVER_DELETE, listOf(id), Unit::class.java)

    suspend fun ntpserverGetInstanceWithResult(id: Any?, options: Map<String, Any?> = emptyMap()): ApiResult<Any?> =
        manager.callWithResult(ApiMethods.System.SYSTEM_NTPSERVER_GET_INSTANCE, listOf(id, options), Any::class.java)

    suspend fun ntpserverQueryWithResult(filters: List<Any> = emptyList(), options: Map<String, Any?> = emptyMap()): ApiResult<List<Any?>> =
        manager.callWithResult(ApiMethods.System.SYSTEM_NTPSERVER_QUERY, listOf(filters, options), Types.newParameterizedType(List::class.java, Any::class.java))

    suspend fun ntpserverUpdateWithResult(id: Any?, ntpServerUpdate: Any?): ApiResult<Any?> =
        manager.callWithResult(ApiMethods.System.SYSTEM_NTPSERVER_UPDATE, listOf(id, ntpServerUpdate), Any::class.java)

    suspend fun securityConfigWithResult(): ApiResult<Any?> =
        manager.callWithResult(ApiMethods.System.SYSTEM_SECURITY_CONFIG, listOf(), Any::class.java)

    suspend fun securityInfoFipsAvailableWithResult(): ApiResult<Any?> =
        manager.callWithResult(ApiMethods.System.SYSTEM_SECURITY_INFO_FIPS_AVAILABLE, listOf(), Any::class.java)

    suspend fun securityInfoFipsEnabledWithResult(): ApiResult<Any?> =
        manager.callWithResult(ApiMethods.System.SYSTEM_SECURITY_INFO_FIPS_ENABLED, listOf(), Any::class.java)

    suspend fun securityUpdateWithResult(systemSecurityUpdate: Any?): ApiResult<Any?> =
        manager.callWithResult(ApiMethods.System.SYSTEM_SECURITY_UPDATE, listOf(systemSecurityUpdate), Any::class.java)

}
