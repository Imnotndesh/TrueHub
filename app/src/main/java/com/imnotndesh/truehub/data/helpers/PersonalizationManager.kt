package com.imnotndesh.truehub.data.helpers

import android.content.Context
import androidx.core.content.edit
import com.imnotndesh.truehub.ui.theme.AppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PersonalizationState(
    val theme: AppTheme = AppTheme.MONOCHROME,
    val blackMode: Boolean = false,
    val compactNav: Boolean = false,
    val navbarDestinations: List<NavbarDestination> = NavbarDestination.defaults,
    val searchBarBottom: Boolean = false
)

object PersonalizationManager {

    private val _state = MutableStateFlow(PersonalizationState())
    val state: StateFlow<PersonalizationState> = _state.asStateFlow()

    private const val PREFS_NAME = "truehub_personalization"

    const val DEFAULT_USER_KEY = "default"

    const val MAX_NAVBAR_ITEMS = 4

    fun currentUserKey(context: Context): String {
        return DEFAULT_USER_KEY
    }

    fun loadForUser(context: Context, userKey: String) {
        currentActiveKey = userKey
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val theme = runCatching {
            AppTheme.valueOf(prefs.getString(key(userKey, "theme"), AppTheme.MONOCHROME.name) ?: AppTheme.MONOCHROME.name)
        }.getOrDefault(AppTheme.MONOCHROME)

        val blackMode = prefs.getBoolean(key(userKey, "black_mode"), false)
        val compactNav = prefs.getBoolean(key(userKey, "compact_nav"), false)
        val searchBarBottom = prefs.getBoolean(key(userKey, "search_bar_bottom"), false)

        val navbar = loadNavbar(prefs, userKey)

        _state.value = PersonalizationState(
            theme = theme,
            blackMode = blackMode,
            compactNav = compactNav,
            navbarDestinations = navbar,
            searchBarBottom = searchBarBottom
        )
    }

    fun saveTheme(context: Context, userKey: String, theme: AppTheme) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit { putString(key(userKey, "theme"), theme.name) }
        _state.value = _state.value.copy(theme = theme)
    }

    fun saveBlackMode(context: Context, userKey: String, enabled: Boolean) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit { putBoolean(key(userKey, "black_mode"), enabled) }
        _state.value = _state.value.copy(blackMode = enabled)
    }

    fun saveCompactNav(context: Context, userKey: String, compact: Boolean) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit { putBoolean(key(userKey, "compact_nav"), compact) }
        _state.value = _state.value.copy(compactNav = compact)
    }

    fun saveNavbar(context: Context, userKey: String, destinations: List<NavbarDestination>) {
        val effective = effectiveDestinations(destinations)
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit {
                putString(key(userKey, "navbar"), effective.joinToString(",") { it.name })
            }
        _state.value = _state.value.copy(navbarDestinations = effective)
    }

    fun saveSearchBarBottom(context: Context, userKey: String, bottom: Boolean) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit { putBoolean(key(userKey, "search_bar_bottom"), bottom) }
        _state.value = _state.value.copy(searchBarBottom = bottom)
    }

    fun deleteForUser(context: Context, userKey: String) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        prefs.all.keys
            .filter { it.startsWith("${userKey}_") }
            .forEach { editor.remove(it) }
        editor.apply()

        if (userKey == currentActiveKey) {
            _state.value = PersonalizationState()
        }
    }

    @Volatile
    private var currentActiveKey: String = DEFAULT_USER_KEY

    fun getActiveKey(): String = currentActiveKey

    val availableDestinations: List<NavbarDestination>
        get() = listOf(
            NavbarDestination.HOME,
            NavbarDestination.APPS,
            NavbarDestination.CONTAINERS,
            NavbarDestination.VMS,
            NavbarDestination.INSTANCE_SETTINGS,
            NavbarDestination.UPDATES,
            NavbarDestination.MARKETPLACE
        )

    fun effectiveDestinations(selected: List<NavbarDestination>): List<NavbarDestination> {
        val ordered = mutableListOf(NavbarDestination.HOME)
        for (dest in selected) {
            if (ordered.size >= MAX_NAVBAR_ITEMS) break
            if (dest.isRequired || dest in ordered) continue
            ordered.add(dest)
        }
        return ordered
    }

    private fun loadNavbar(
        prefs: android.content.SharedPreferences,
        userKey: String
    ): List<NavbarDestination> {
        val raw = prefs.getString(key(userKey, "navbar"), null)
        if (raw.isNullOrBlank()) {
            return NavbarDestination.defaults
        }
        val parsed = raw.split(",").mapNotNull { name ->
            runCatching { NavbarDestination.valueOf(name.trim()) }.getOrNull()
        }
        return effectiveDestinations(parsed)
    }

    private fun key(userKey: String, field: String) = "${userKey}_${field}"
}
