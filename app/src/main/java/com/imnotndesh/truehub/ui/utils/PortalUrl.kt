package com.imnotndesh.truehub.ui.utils

import java.net.URI

fun String.withRoutableServerHost(serverBaseHttpUrl: String?): String {
    if (serverBaseHttpUrl.isNullOrBlank()) return this
    return try {
        val portal = URI(this)
        val host = portal.host
        if (host != null && host != "0.0.0.0" && host != "::") return this
        val server = URI(serverBaseHttpUrl).host ?: return this
        val routableHost = if (server.contains(':')) "[$server]" else server
        val scheme = portal.scheme ?: "http"
        val port = if (portal.port != -1) ":${portal.port}" else ""
        val path = portal.rawPath ?: ""
        val query = portal.rawQuery?.let { "?$it" } ?: ""
        "$scheme://$routableHost$port$path$query"
    } catch (_: Exception) {
        this
    }
}
