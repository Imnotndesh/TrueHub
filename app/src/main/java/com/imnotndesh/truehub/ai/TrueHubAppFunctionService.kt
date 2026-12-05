package com.imnotndesh.truehub.ai

import android.annotation.SuppressLint
import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunction
import androidx.appfunctions.AppFunctionAppUnknownException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import androidx.appfunctions.AppFunctionSerializable
import com.imnotndesh.truehub.data.ApiResult
import com.imnotndesh.truehub.data.TrueNASClient
import com.imnotndesh.truehub.data.api.AuthService
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import com.imnotndesh.truehub.data.helpers.MultiAccountPrefs
import com.imnotndesh.truehub.data.helpers.SessionProvider
import com.imnotndesh.truehub.data.models.Config
import com.imnotndesh.truehub.data.models.LoginMethod
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@RequiresApi(36)
@AppFunctionServiceEntryPoint(
    serviceName = "TrueHubAppFunctionService",
    appFunctionXmlFileName = "truehub_app_function_service",
)
@SuppressLint("LongLogTag")
abstract class BaseTrueHubAppFunctionService : AppFunctionService() {

    @AppFunction(isDescribedByKDoc = true)
    suspend fun getTruenasVersion(): TruenasServerInfo = withContext(Dispatchers.IO) {
        val ctx = applicationContext
        try {
            val (serverId, accountId) = MultiAccountPrefs.getLastUsedProfile(ctx)
                ?: throw AppFunctionAppUnknownException(
                    "No TrueNAS server found. Open the TrueHub app and connect one first."
                )

            val server = MultiAccountPrefs.getServer(ctx, serverId)
                ?: throw AppFunctionAppUnknownException("Saved TrueNAS server no longer exists.")

            val client = connectClient(serverId, accountId) ?: run {
                throw AppFunctionAppUnknownException(
                    "Could not authenticate with the TrueNAS server. Re-login in the app."
                )
            }

            try {
                val version = client.system.getSystemVersion()
                val versionShort = client.system.getSystemVersionShort()
                val product = client.system.getProductType()

                TruenasServerInfo(
                    name = server.nickname ?: server.serverUrl,
                    serverUrl = server.serverUrl,
                    version = (version as? ApiResult.Success)?.data,
                    versionShort = (versionShort as? ApiResult.Success)?.data,
                    productType = (product as? ApiResult.Success)?.data,
                )
            } finally {
                client.disconnect()
            }
        } catch (e: AppFunctionAppUnknownException) {
            throw e
        } catch (e: Exception) {
            throw AppFunctionAppUnknownException("Failed to read TrueNAS version: ${e.message}")
        }
    }

    @AppFunction(isDescribedByKDoc = true)
    suspend fun getAppUpdateStatus(
        appName: String,
    ): AppUpdateStatus = withContext(Dispatchers.IO) {
        if (appName.isBlank()) {
            throw AppFunctionInvalidArgumentException("appName must not be blank")
        }
        val ctx = applicationContext
        try {
            val (serverId, accountId) = MultiAccountPrefs.getLastUsedProfile(ctx)
                ?: throw AppFunctionAppUnknownException("No TrueNAS server connected.")
            val client = connectClient(serverId, accountId)
                ?: throw AppFunctionAppUnknownException("Could not authenticate with the TrueNAS server.")

            try {
                val appResult = client.apps.getAppByName(appName)
                val app = (appResult as? ApiResult.Success)?.data
                    ?: throw AppFunctionAppUnknownException("App '$appName' was not found on the server.")

                AppUpdateStatus(
                    appName = app.name,
                    state = app.state,
                    installedVersion = app.humanVersion ?: app.version,
                    upgradeAvailable = app.upgrade_available,
                    targetVersion = app.latestVersion,
                )
            } finally {
                client.disconnect()
            }
        } catch (e: AppFunctionAppUnknownException) {
            throw e
        } catch (e: Exception) {
            throw AppFunctionAppUnknownException("Failed to read app update status: ${e.message}")
        }
    }

    @AppFunction(isDescribedByKDoc = true)
    suspend fun upgradeApp(
        appName: String,
    ): AppUpgradeResult = withContext(Dispatchers.IO) {
        if (appName.isBlank()) {
            throw AppFunctionInvalidArgumentException("appName must not be blank")
        }
        val ctx = applicationContext
        try {
            val (serverId, accountId) = MultiAccountPrefs.getLastUsedProfile(ctx)
                ?: throw AppFunctionAppUnknownException("No TrueNAS server connected.")
            val client = connectClient(serverId, accountId)
                ?: throw AppFunctionAppUnknownException("Could not authenticate with the TrueNAS server.")

            try {
                val result = client.apps.upgradeAppWithResult(appName)
                when (result) {
                    is ApiResult.Success -> {
                        AppUpgradeResult(
                            appName = appName,
                            success = true,
                            jobId = result.data,
                        )
                    }
                    is ApiResult.Error -> {
                        throw AppFunctionAppUnknownException(
                            "Failed to upgrade '$appName': ${result.message}"
                        )
                    }
                    is ApiResult.Loading -> {
                        AppUpgradeResult(
                            appName = appName,
                            success = true,
                            jobId = null,
                        )
                    }
                }
            } finally {
                client.disconnect()
            }
        } catch (e: AppFunctionAppUnknownException) {
            throw e
        } catch (e: Exception) {
            throw AppFunctionAppUnknownException("Failed to upgrade app: ${e.message}")
        }
    }

    private suspend fun connectClient(
        serverId: String,
        accountId: String,
    ): TrueNASApiManager? {
        val ctx = applicationContext
        val server = MultiAccountPrefs.getServer(ctx, serverId) ?: return null
        val account = MultiAccountPrefs.getAccount(ctx, accountId) ?: return null

        return when (val outcome = SessionProvider.open(
                ctx,
                server,
                account,
                allowCredentialRecovery = account.autoLoginEnabled
            )) {
            is SessionProvider.OpenResult.Ready -> outcome.manager
            is SessionProvider.OpenResult.TemporaryAuthenticated -> outcome.manager
            else -> null
        }
    }
}

@AppFunctionSerializable(isDescribedByKDoc = true)
data class TruenasServerInfo(
    val name: String,
    val serverUrl: String,
    val version: String?,
    val versionShort: String?,
    val productType: String?,
)

@AppFunctionSerializable(isDescribedByKDoc = true)
data class AppUpdateStatus(
    val appName: String,
    val state: String?,
    val installedVersion: String?,
    val upgradeAvailable: Boolean,
    val targetVersion: String?,
)

@AppFunctionSerializable(isDescribedByKDoc = true)
data class AppUpgradeResult(
    val appName: String,
    val success: Boolean,
    val jobId: Int?,
)
