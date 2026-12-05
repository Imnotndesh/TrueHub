package com.imnotndesh.truehub.ui.services.apps

enum class AppRuntimeState {
    RUNNING,
    TRANSITIONING,
    STOPPED,
}

fun String?.appRuntimeState(): AppRuntimeState = when (this?.lowercase()) {
    "running" -> AppRuntimeState.RUNNING
    "starting", "stopping", "deploying" -> AppRuntimeState.TRANSITIONING
    else -> AppRuntimeState.STOPPED
}

fun String?.appRuntimeLabel(): String = when (this?.lowercase()) {
    "starting" -> "Starting"
    "stopping" -> "Stopping"
    "deploying" -> "Deploying"
    else -> this?.replaceFirstChar { it.uppercase() }.orEmpty()
}
