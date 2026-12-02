package com.example.oneplay

import android.content.Context
import android.content.SharedPreferences

object SessionPreferences {
    private const val PREF_NAME = "oneplay_session_preferences"

    // Default Fallback Values
    const val DEFAULT_USER_ID = "5e334db4-45ce-4bfa-93f0-3e7071fb0d2f"
    const val DEFAULT_TOKEN = "NWUzMzRkYjQtNDVjZS00YmZhLTkzZjAtM2U3MDcxZmIwZDJmOjliMWYyZGI0LWI2ODctNGJjYi04NWU4LTA4NTA3YzAyN2EwNQ=="
    const val DEFAULT_PARTNER_ID = " "
    const val DEFAULT_GAME_ID = "1f940464ed30dd36e0030005a15481a5dffcdbf0ae9f39497560ac55b5931b91"
    const val DEFAULT_OPLAY_ID = "1f940464ed30dd36e0030005a15481a5dffcdbf0ae9f39497560ac55b5931b91"
    const val DEFAULT_STORE = "Steam"
    val DEFAULT_MOCK_DEVICE = MockDeviceType.AUTO

    private const val KEY_USER_ID = "user_id"
    private const val KEY_TOKEN = "token"
    private const val KEY_PARTNER_ID = "partner_id"
    private const val KEY_GAME_ID = "game_id"
    private const val KEY_OPLAY_ID = "oplay_id"
    private const val KEY_STORE = "selected_store"
    private const val KEY_MOCK_DEVICE = "mock_device"
    private const val KEY_GAMING_SDK = "gaming_sdk"
    private const val KEY_VDI_SDK = "vdi_sdk"
    private const val KEY_ONEPLAY_AUTH = "oneplay_auth"
    private const val KEY_OWN_AUTH = "own_auth"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    // --- User ID ---
    fun getUserId(context: Context): String =
        getPrefs(context).getString(KEY_USER_ID, DEFAULT_USER_ID) ?: DEFAULT_USER_ID

    fun setUserId(context: Context, value: String) {
        getPrefs(context).edit().putString(KEY_USER_ID, value).apply()
    }

    // --- Token ---
    fun getToken(context: Context): String =
        getPrefs(context).getString(KEY_TOKEN, DEFAULT_TOKEN) ?: DEFAULT_TOKEN

    fun setToken(context: Context, value: String) {
        getPrefs(context).edit().putString(KEY_TOKEN, value).apply()
    }

    // --- Partner ID ---
    fun getPartnerId(context: Context): String =
        getPrefs(context).getString(KEY_PARTNER_ID, DEFAULT_PARTNER_ID) ?: DEFAULT_PARTNER_ID

    fun setPartnerId(context: Context, value: String) {
        getPrefs(context).edit().putString(KEY_PARTNER_ID, value).apply()
    }

    // --- Game ID ---
    fun getGameId(context: Context): String =
        getPrefs(context).getString(KEY_GAME_ID, DEFAULT_GAME_ID) ?: DEFAULT_GAME_ID

    fun setGameId(context: Context, value: String) {
        getPrefs(context).edit().putString(KEY_GAME_ID, value).apply()
    }

    // --- OPlay ID ---
    fun getOPlayId(context: Context): String =
        getPrefs(context).getString(KEY_OPLAY_ID, DEFAULT_OPLAY_ID) ?: DEFAULT_OPLAY_ID

    fun setOPlayId(context: Context, value: String) {
        getPrefs(context).edit().putString(KEY_OPLAY_ID, value).apply()
    }

    // --- Store ---
    fun getStore(context: Context): String =
        getPrefs(context).getString(KEY_STORE, DEFAULT_STORE) ?: DEFAULT_STORE

    fun setStore(context: Context, value: String) {
        getPrefs(context).edit().putString(KEY_STORE, value).apply()
    }

    // --- Mock Device Type ---
    fun getMockDevice(context: Context): MockDeviceType {
        val name = getPrefs(context).getString(KEY_MOCK_DEVICE, DEFAULT_MOCK_DEVICE.name)
        return try {
            MockDeviceType.valueOf(name ?: DEFAULT_MOCK_DEVICE.name)
        } catch (_: Exception) {
            DEFAULT_MOCK_DEVICE
        }
    }

    fun setMockDevice(context: Context, type: MockDeviceType) {
        getPrefs(context).edit().putString(KEY_MOCK_DEVICE, type.name).apply()
    }

    // --- SDK Type: Gaming ---
    fun isGamingSdk(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_GAMING_SDK, true)

    fun setGamingSdk(context: Context, value: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_GAMING_SDK, value).apply()
    }

    // --- SDK Type: VDI / Game List ---
    fun isVdiSdk(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_VDI_SDK, false)

    fun setVdiSdk(context: Context, value: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_VDI_SDK, value).apply()
    }

    // --- Authentication: Oneplay Auth ---
    fun isOneplayAuth(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_ONEPLAY_AUTH, true)

    fun setOneplayAuth(context: Context, value: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_ONEPLAY_AUTH, value).apply()
    }

    // --- Authentication: Own/Partner Auth ---
    fun isOwnAuth(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_OWN_AUTH, false)

    fun setOwnAuth(context: Context, value: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_OWN_AUTH, value).apply()
    }

    // --- Save All at Once ---
    fun saveAll(
        context: Context,
        userId: String,
        token: String,
        partnerId: String,
        gameId: String,
        oplayId: String,
        store: String,
        mockDevice: MockDeviceType,
        gamingSdk: Boolean,
        vdiSdk: Boolean,
        oneplayAuth: Boolean,
        ownAuth: Boolean
    ) {
        getPrefs(context).edit()
            .putString(KEY_USER_ID, userId)
            .putString(KEY_TOKEN, token)
            .putString(KEY_PARTNER_ID, partnerId)
            .putString(KEY_GAME_ID, gameId)
            .putString(KEY_OPLAY_ID, oplayId)
            .putString(KEY_STORE, store)
            .putString(KEY_MOCK_DEVICE, mockDevice.name)
            .putBoolean(KEY_GAMING_SDK, gamingSdk)
            .putBoolean(KEY_VDI_SDK, vdiSdk)
            .putBoolean(KEY_ONEPLAY_AUTH, oneplayAuth)
            .putBoolean(KEY_OWN_AUTH, ownAuth)
            .apply()
    }

    // --- Reset to Default Values ---
    fun resetToDefaults(context: Context) {
        getPrefs(context).edit().clear().apply()
    }
}
