package com.imnotndesh.truehub.data.helpers

import android.content.Context

object TrueHubLogger {

    var isLoggingEnabled: Boolean
        get() = InternalLogger.isLoggingEnabled()
        set(value) { }

    fun initialize(context: Context) = InternalLogger.initialize(context)

    fun setLoggingEnabled(context: Context, enabled: Boolean) =
        InternalLogger.setLoggingEnabled(context, enabled)

    fun d(tag: String = APP_TAG, message: String) = InternalLogger.d(tag, message)
    fun i(tag: String = APP_TAG, message: String) = InternalLogger.i(tag, message)
    fun w(tag: String = APP_TAG, message: String) = InternalLogger.w(tag, message)
    fun e(tag: String = APP_TAG, message: String, throwable: Throwable? = null) =
        InternalLogger.e(tag, message, throwable)

    private const val APP_TAG = "TrueHub"
}
