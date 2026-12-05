package com.imnotndesh.truehub.data.api

import com.imnotndesh.truehub.data.ApiResult
import com.imnotndesh.truehub.data.models.Apps
import com.squareup.moshi.Types
import kotlin.time.Duration.Companion.milliseconds

class AppsService(val manager: TrueNASApiManager) {
    suspend fun getInstalledAppsWithResult(): ApiResult<List<Apps.AppQueryResponse>> {
        val type = Types.newParameterizedType(List::class.java, Apps.AppQueryResponse::class.java)
        return manager.callWithResult(
            method = ApiMethods.Apps.QUERY_APPS,
            params = listOf(),
            resultType = type
        )
    }

    suspend fun getAppInstanceWithResult(id: String): ApiResult<Apps.AppQueryResponse> {
        return manager.callWithResult(
            method = ApiMethods.Apps.APP_INSTANCE,
            params = listOf(id),
            resultType = Apps.AppQueryResponse::class.java
        )
    }

    suspend fun queryImagesWithResult(
        parseTags: Boolean = false,
        offset: Int = 0,
        limit: Int = 0,
        filters: List<Any> = emptyList()
    ): ApiResult<List<Apps.AppImageQueryResultItem>> {
        val type = Types.newParameterizedType(List::class.java, Apps.AppImageQueryResultItem::class.java)
        return manager.callWithResult(
            method = ApiMethods.Apps.IMAGE_QUERY,
            params = listOf(
                filters,
                mapOf(
                    "extra" to mapOf("parse_tags" to parseTags),
                    "offset" to offset,
                    "limit" to limit
                )
            ),
            resultType = type
        )
    }

    suspend fun getImageWithResult(id: String): ApiResult<Apps.AppImageEntry> {
        return manager.callWithResult(
            method = ApiMethods.Apps.IMAGE_GET_INSTANCE,
            params = listOf(id),
            resultType = Apps.AppImageEntry::class.java
        )
    }

    suspend fun pullImageWithResult(image: String, authConfig: Apps.AppImageAuthConfig? = null): ApiResult<Int> {
        return manager.callWithResult(
            method = ApiMethods.Apps.IMAGE_PULL,
            params = listOf(Apps.AppImagePullArgs(image = image, authConfig = authConfig)),
            resultType = Int::class.java
        )
    }

    suspend fun deleteImageWithResult(imageId: String, force: Boolean = false): ApiResult<Boolean> {
        return manager.callWithResult(
            method = ApiMethods.Apps.IMAGE_DELETE,
            params = listOf(imageId, Apps.AppImageDeleteOptions(force = force)),
            resultType = Boolean::class.java
        )
    }

    suspend fun getDockerHubRateLimitWithResult(): ApiResult<Apps.ContainerImagesDockerhubRateLimitResult> {
        return manager.callWithResult(
            method = ApiMethods.Apps.IMAGE_DOCKERHUB_RATE_LIMIT,
            params = listOf(),
            resultType = Apps.ContainerImagesDockerhubRateLimitResult::class.java
        )
    }

    suspend fun ixVolumeExistsWithResult(name: String): ApiResult<Boolean> {
        return manager.callWithResult(
            method = ApiMethods.Apps.IX_VOLUME_EXISTS,
            params = listOf(name),
            resultType = Boolean::class.java
        )
    }

    suspend fun queryIxVolumesWithResult(filters: List<Any> = emptyList()): ApiResult<List<Apps.AppIxVolumeQueryResultItem>> {
        val type = Types.newParameterizedType(List::class.java, Apps.AppIxVolumeQueryResultItem::class.java)
        return manager.callWithResult(
            method = ApiMethods.Apps.IX_VOLUME_QUERY,
            params = listOf(filters),
            resultType = type
        )
    }

    suspend fun startAppWithResult(appName: String): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.Apps.START_APP,
            params = listOf(appName),
            resultType = Any::class.java
        )
    }

    suspend fun stopAppWithResult(appName: String): ApiResult<Any> {
        return manager.callWithResult(
            method = ApiMethods.Apps.STOP_APP,
            params = listOf(appName),
            resultType = Any::class.java
        )
    }

    suspend fun upgradeAppWithResult(
        appName: String,
        version: String? = null,
        backup: Boolean? = null
    ): ApiResult<Int> {
        val options = Apps.UpgradeOptions(
            app_version = version ?: "latest",
            snapshot_hostpaths = backup ?: false
        )

        val result = manager.callWithResult<Int>(
            method = ApiMethods.Apps.UPGRADE_APP,
            params = listOf(appName, options),
            resultType = Int::class.java
        )

        if (result is ApiResult.Error && isStoppedStateError(result)) {
            val startResult = startAppWithResult(appName)
            if (startResult is ApiResult.Error) {
                return startResult.let { ApiResult.Error(it.message, it.throwable) }
            }

            val reachedRunning = waitUntilAppRunning(appName)
            if (!reachedRunning) {
                return ApiResult.Error("App did not reach RUNNING state after start; upgrade not retried.")
            }

            return manager.callWithResult(
                method = ApiMethods.Apps.UPGRADE_APP,
                params = listOf(appName, options),
                resultType = Int::class.java
            )
        }

        return result
    }

    private fun isStoppedStateError(error: ApiResult.Error): Boolean {
        return error.message?.contains("must not be in stopped state", ignoreCase = true) == true
    }

    private suspend fun waitUntilAppRunning(
        appName: String,
        pollIntervalMillis: Long = 1500L,
        maxAttempts: Int = 20
    ): Boolean {
        repeat(maxAttempts) {
            val result = getAppByName(appName)
            if (result is ApiResult.Success && result.data?.state == "RUNNING") {
                return true
            }
            kotlinx.coroutines.delay(pollIntervalMillis.milliseconds)
        }
        return false
    }

    suspend fun getUpgradeSummaryWithResult(
        appName: String,
        appVersion: String? = "latest"
    ): ApiResult<Apps.AppUpgradeSummaryResult> {
        return manager.callWithResult(
            method = ApiMethods.Apps.GET_UPGRADE_SUMMARY,
            params = listOf(appName, Apps.AppUpgradeRequest(appVersion)),
            resultType = Apps.AppUpgradeSummaryResult::class.java
        )
    }

    suspend fun getRollbackVersionsWithResult(appName: String): ApiResult<List<String>> {
        val type = Types.newParameterizedType(List::class.java, String::class.java)
        return manager.callWithResult(
            method = ApiMethods.Apps.APP_ROLLBACK_VERSIONS,
            params = listOf(appName),
            resultType = type
        )
    }

    suspend fun rollbackAppWithResult(appName: String, version: String = "latest", rollbackSnapshot:Boolean = true): ApiResult<Int> {
        return manager.callWithResult(
            method = ApiMethods.Apps.ROLLBACK_APP,
            params = listOf(appName, Apps.RollbackOptions(version, rollbackSnapshot)),
            resultType = Int::class.java
        )
    }

    suspend fun queryApps(
        filters: List<Any> = emptyList(),
        options: Apps.AppQueryOptions = Apps.AppQueryOptions()
    ): ApiResult<List<Apps.AppQueryResponse>> {
        val type = Types.newParameterizedType(List::class.java, Apps.AppQueryResponse::class.java)
        return manager.callWithResult(
            method = ApiMethods.Apps.QUERY_APPS,
            params = listOf(filters, options),
            resultType = type
        )
    }

    suspend fun getAvailableSpaceWithResult(): ApiResult<Long> {
        return manager.callWithResult(
            method = ApiMethods.Apps.APP_AVAILABLE_SPACE,
            params = listOf(),
            resultType = Long::class.java
        )
    }

    suspend fun queryMarketplaceAvailableItems(): ApiResult<List<Apps.AppAvailableItem>>{
        val type = Types.newParameterizedType(List::class.java,Apps.AppAvailableItem::class.java)
        return  manager.callWithResult(
            method = ApiMethods.Apps.QUERY_MARKETPLACE_APPS,
            params = listOf(),
            resultType = type
        )
    }

    suspend fun getAppByName(name: String): ApiResult<Apps.AppQueryResponse?> {
        val filters = listOf(listOf("name", "=", name))
        val options = Apps.AppQueryOptions(get = true)
        return queryApps(filters, options).let { result ->
            when (result) {
                is ApiResult.Success -> ApiResult.Success(result.data.firstOrNull())
                is ApiResult.Error -> ApiResult.Error(result.message, result.throwable)
                is ApiResult.Loading -> ApiResult.Loading
            }
        }
    }
    suspend fun getCatalogAppDetails(
        appName: String,
        train: String = ApiMethods.Apps.STABLE_APPS_TRAIN
    ): ApiResult<Apps.CatalogAppDetails> {
        return manager.callWithResult(
            method = ApiMethods.Apps.GET_CATALOG_APP_DETAILS,
            params = listOf(appName, mapOf("train" to train)),
            resultType = Apps.CatalogAppDetails::class.java
        )
    }

    suspend fun getSimilarApps(
        appName: String,
        train: String = ApiMethods.Apps.STABLE_APPS_TRAIN
    ): ApiResult<List<Apps.AppSimilarResponse>> {
        val type = Types.newParameterizedType(List::class.java, Apps.AppSimilarResponse::class.java)
        return manager.callWithResult(
            method = ApiMethods.Apps.SIMILAR_APPS,
            params = listOf(appName, train),
            resultType = type
        )
    }
    suspend fun removeAppWithResult(
        appName: String,
        options: Apps.DeleteAppOptions = Apps.DeleteAppOptions()
    ): ApiResult<Int>{
      return manager.callWithResult(
          method = ApiMethods.Apps.DELETE_APP,
          params = listOf(appName, options),
          resultType = Int::class.java
      )
    }
    suspend fun createAppWithResult(
        appName: String,
        catalogApp: String,
        train: String,
        version: String,
        values: Map<String, Any?>
    ): ApiResult<Int> {
        val payload = mapOf(
            "app_name" to appName,
            "catalog_app" to catalogApp,
            "train" to train,
            "version" to version,
            "values" to values
        )
        return manager.callWithResult(
            method = ApiMethods.Apps.APP_CREATE,
            params = listOf(payload),
            resultType = Int::class.java
        )
    }
    suspend fun getCertificateChoices(): ApiResult<Apps.CertificateChoiceResponse>{
        val result = Types.newParameterizedType(List::class.java,Apps.CertificateChoiceResponse::class.java)
        return manager.callWithResult(
            method = ApiMethods.Apps.CERTIFICATE_CHOICES,
            params = listOf(),
            resultType = result
        )
    }
    suspend fun getAppPorts(): ApiResult<List<Int>>{
        val result = Types.newParameterizedType(List::class.java, Int::class.javaObjectType)
        return manager.callWithResult(
            method = ApiMethods.Apps.USED_APP_PORTS,
            params = listOf(),
            resultType = result
        )
    }
    suspend fun getAppConfig(appName: String): ApiResult<Map<String,Any>>{
        val result = Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
        return manager.callWithResult(
            method = ApiMethods.Apps.GET_APP_CONFIG,
            params = listOf(appName),
            resultType = result
        )
    }
    suspend fun updateAppConfig(appName: String, configOptions: Apps.UpdateAppConfigOptions): ApiResult<Int> {
        return manager.callWithResult(
            method = ApiMethods.Apps.UPDATE_APP_CONFIG,
            params = listOf(appName, configOptions),
            resultType = Int::class.java
        )
    }

    suspend fun getCategories(): ApiResult<List<String>> {
        val type = Types.newParameterizedType(List::class.java, String::class.java)
        return manager.callWithResult(ApiMethods.Apps.APP_CATEGORIES, listOf(), type)
    }

    suspend fun getGpuChoices(): ApiResult<Map<String, Apps.AppGpu>> {
        val type = Types.newParameterizedType(Map::class.java, String::class.java, Apps.AppGpu::class.java)
        return manager.callWithResult(ApiMethods.Apps.APP_GPU_CHOICES, listOf(), type)
    }

    suspend fun getIpChoices(): ApiResult<Map<String, String>> {
        val type = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
        return manager.callWithResult(ApiMethods.Apps.APP_IP_CHOICES, listOf(), type)
    }

    suspend fun getLatestApps(filters: List<Any> = emptyList()): ApiResult<List<Apps.AppQueryResponse>> {
        val type = Types.newParameterizedType(List::class.java, Apps.AppQueryResponse::class.java)
        return manager.callWithResult(ApiMethods.Apps.APP_LATEST, listOf(filters), type)
    }

    suspend fun getOutdatedDockerImages(appName: String): ApiResult<List<String>> {
        val type = Types.newParameterizedType(List::class.java, String::class.java)
        return manager.callWithResult(ApiMethods.Apps.APP_OUTDATED_DOCKER_IMAGES, listOf(appName), type)
    }

    suspend fun getUsedHostIps(): ApiResult<Map<String, List<String>>> {
        val type = Types.newParameterizedType(
            Map::class.java,
            String::class.java,
            Types.newParameterizedType(List::class.java, String::class.java)
        )
        return manager.callWithResult(ApiMethods.Apps.APP_USED_HOST_IPS, listOf(), type)
    }

    suspend fun getContainerIds(
        appName: String,
        options: Apps.ContainerIdsOptions = Apps.ContainerIdsOptions()
    ): ApiResult<Map<String, Apps.ContainerDetail>> {
        val type = Types.newParameterizedType(Map::class.java, String::class.java, Apps.ContainerDetail::class.java)
        return manager.callWithResult(ApiMethods.Apps.APP_CONTAINER_IDS, listOf(appName, options), type)
    }

    suspend fun getContainerConsoleChoices(appName: String): ApiResult<Map<String, Apps.ContainerDetail>> {
        val type = Types.newParameterizedType(Map::class.java, String::class.java, Apps.ContainerDetail::class.java)
        return manager.callWithResult(ApiMethods.Apps.APP_CONTAINER_CONSOLE_CHOICES, listOf(appName), type)
    }

    suspend fun pullImages(
        appName: String,
        options: Apps.PullImagesOptions = Apps.PullImagesOptions()
    ): ApiResult<Int> {
        return manager.callWithResult(ApiMethods.Apps.APP_PULL_IMAGES, listOf(appName, options), Int::class.java)
    }

    suspend fun redeployApp(appName: String): ApiResult<Int> {
        return manager.callWithResult(ApiMethods.Apps.APP_REDEPLOY, listOf(appName), Int::class.java)
    }

    suspend fun convertToCustomApp(appName: String): ApiResult<Int> {
        return manager.callWithResult(ApiMethods.Apps.APP_CONVERT_TO_CUSTOM, listOf(appName), Int::class.java)
    }

    suspend fun getRegistries(filters: List<Any> = emptyList()): ApiResult<List<Apps.AppRegistryEntry>> {
        val type = Types.newParameterizedType(List::class.java, Apps.AppRegistryEntry::class.java)
        return manager.callWithResult(ApiMethods.Apps.REGISTRY_QUERY, listOf(filters), type)
    }

    suspend fun getRegistry(id: Int): ApiResult<Apps.AppRegistryEntry> {
        return manager.callWithResult(
            ApiMethods.Apps.REGISTRY_GET_INSTANCE,
            listOf(id),
            Apps.AppRegistryEntry::class.java
        )
    }

    suspend fun createRegistry(entry: Apps.AppRegistryUpsert): ApiResult<Apps.AppRegistryEntry> {
        return manager.callWithResult(
            ApiMethods.Apps.REGISTRY_CREATE,
            listOf(entry),
            Apps.AppRegistryEntry::class.java
        )
    }

    suspend fun updateRegistry(id: Int, entry: Apps.AppRegistryUpsert): ApiResult<Apps.AppRegistryEntry> {
        return manager.callWithResult(
            ApiMethods.Apps.REGISTRY_UPDATE,
            listOf(id, entry),
            Apps.AppRegistryEntry::class.java
        )
    }

    suspend fun deleteRegistry(id: Int): ApiResult<Unit> {
        return manager.callWithResult(ApiMethods.Apps.REGISTRY_DELETE, listOf(id), Unit::class.java)
    }

    suspend fun getCatalogTrains(): ApiResult<List<String>> {
        val type = Types.newParameterizedType(List::class.java, String::class.java)
        return manager.callWithResult(ApiMethods.Apps.CATALOG_TRAINS, listOf(), type)
    }

    suspend fun getCatalogConfig(): ApiResult<Apps.CatalogEntry> {
        return manager.callWithResult(ApiMethods.Apps.CATALOG_CONFIG, listOf(), Apps.CatalogEntry::class.java)
    }

    suspend fun updateCatalog(args: Apps.CatalogUpdateArgs): ApiResult<Apps.CatalogEntry> {
        return manager.callWithResult(ApiMethods.Apps.CATALOG_UPDATE, listOf(args), Apps.CatalogEntry::class.java)
    }

    suspend fun syncCatalog(): ApiResult<Int> {
        return manager.callWithResult(ApiMethods.Apps.CATALOG_SYNC, listOf(), Int::class.java)
    }

    suspend fun getCatalogApps(
        options: Map<String, Any?> = emptyMap()
    ): ApiResult<Map<String, Map<String, Apps.CatalogAppDetails>>> {
        val type = Types.newParameterizedType(
            Map::class.java,
            String::class.java,
            Types.newParameterizedType(Map::class.java, String::class.java, Apps.CatalogAppDetails::class.java)
        )
        return manager.callWithResult(ApiMethods.Apps.CATALOG_APPS, listOf(options), type)
    }

}
