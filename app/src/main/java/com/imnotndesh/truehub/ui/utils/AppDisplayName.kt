package com.imnotndesh.truehub.ui.utils

import com.imnotndesh.truehub.data.models.Apps

fun Apps.AppQueryResponse.displayName(): String =
    metadata?.title?.takeUnless {
        it.isBlank() ||
            it.equals("iX App", ignoreCase = true) ||
            it.equals("Custom App", ignoreCase = true)
    } ?: name
