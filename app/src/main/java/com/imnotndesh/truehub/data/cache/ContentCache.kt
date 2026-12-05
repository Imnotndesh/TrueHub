package com.imnotndesh.truehub.data.cache

import java.util.concurrent.ConcurrentHashMap

class ContentCache(
    private val ttlMillis: Long = DEFAULT_TTL_MILLIS
) {
    private class Entry(val value: Any, val storedAt: Long)

    private val entries = ConcurrentHashMap<String, Entry>()

    @Suppress("UNCHECKED_CAST")
    fun <T : Any> get(key: String): T? {
        val entry = entries[key] ?: return null
        if (System.currentTimeMillis() - entry.storedAt > ttlMillis) {
            entries.remove(key, entry)
            return null
        }
        return entry.value as? T
    }

    fun put(key: String, value: Any) {
        entries[key] = Entry(value, System.currentTimeMillis())
    }

    fun invalidate(key: String) {
        entries.remove(key)
    }

    fun clear() {
        entries.clear()
    }

    companion object {
        const val DEFAULT_TTL_MILLIS = 5 * 60 * 1000L
    }
}
