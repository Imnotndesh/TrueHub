package com.imnotndesh.truehub.ui.topbar

import androidx.navigation.NavController
import com.imnotndesh.truehub.ui.Screen
import com.imnotndesh.truehub.ui.homepage.details.ShareType
import com.imnotndesh.truehub.ui.homepage.pools.PoolDataHolder
import com.imnotndesh.truehub.ui.services.apps.details.appdetails.AppDataHolder
import com.imnotndesh.truehub.ui.services.vm.details.VmDataHolder

object SearchResultNavigation {

    fun navigate(result: SearchResult, navController: NavController) {
        when (result) {
            is SearchResult.NavigationResult -> {
                navController.navigate(result.destinationRoute) {
                    launchSingleTop = true
                }
            }

            is SearchResult.PoolResult -> {
                PoolDataHolder.currentPool = result.pool
                navController.navigate(Screen.PoolDetails.route) {
                    launchSingleTop = true
                }
            }

            is SearchResult.DiskResult -> {
                AppDataHolder.disks = listOf(result.disk)
                navController.navigate(Screen.DiskInfo.route) {
                    launchSingleTop = true
                }
            }

            is SearchResult.NfsShareResult -> {
                AppDataHolder.selectedShareType = ShareType.Nfs(result.share)
                navController.navigate(Screen.ShareInfo.route) {
                    launchSingleTop = true
                }
            }

            is SearchResult.ShareResult -> {
                AppDataHolder.selectedShareType = ShareType.Smb(result.share)
                navController.navigate(Screen.ShareInfo.route) {
                    launchSingleTop = true
                }
            }

            is SearchResult.ServiceResult -> {
                AppDataHolder.selectedService = result.service
                navController.navigate(Screen.ServicesDetailScreen.route) {
                    launchSingleTop = true
                }
            }

            is SearchResult.SystemInfoResult -> {
                navController.navigate(Screen.SystemInformationScreen.route) {
                    launchSingleTop = true
                }
            }

            is SearchResult.InstalledAppResult -> {
                AppDataHolder.selectedApp = result.app
                navController.navigate(Screen.AppDetailsScreen.route) {
                    launchSingleTop = true
                }
            }

            is SearchResult.MarketplaceAppResult -> {
                AppDataHolder.selectedMarketplaceApp = result.app
                navController.navigate(Screen.MarketplaceAppDetails.route) {
                    launchSingleTop = true
                }
            }

            is SearchResult.ContainerResult -> {
                navController.navigate(Screen.ContainerInfo.createRoute(result.container.id)) {
                    launchSingleTop = true
                }
            }

            is SearchResult.VmResult -> {
                VmDataHolder.selectedVm = result.vm
                navController.navigate(Screen.VmDetails.route) {
                    launchSingleTop = true
                }
            }

            is SearchResult.InstanceSettingsResult -> {
                navController.navigate(result.route) {
                    launchSingleTop = true
                }
            }

            is SearchResult.ActionResult -> {
            }
        }
    }
}
