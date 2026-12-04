package com.imnotndesh.truehub.data.helpers

import com.imnotndesh.truehub.ui.Screen

enum class NavbarDestination(
    val title: String,
    val route: String,
    val isRequired: Boolean = false
) {
    HOME("Home", Screen.Home.route, isRequired = true),
    APPS("Apps", Screen.Apps.route),
    CONTAINERS("Containers", Screen.Containers.route),
    VMS("VMs", Screen.Vms.route),
    INSTANCE_SETTINGS("Instance Settings", Screen.InstanceConfigScreen.route),
    UPDATES("Updates", Screen.SystemUpdateScreen.route),
    MARKETPLACE("Marketplace", Screen.Marketplace.route);

    companion object {
        val required get() = entries.filter { it.isRequired }
        val optional get() = entries.filter { !it.isRequired }

        val defaults: List<NavbarDestination>
            get() = listOf(HOME, APPS, INSTANCE_SETTINGS)
    }
}
