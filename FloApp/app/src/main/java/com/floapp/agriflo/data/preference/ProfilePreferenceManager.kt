package com.floapp.agriflo.data.preference

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persists the user's profile information (name, location, and setup flag).
 */
@Singleton
class ProfilePreferenceManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    val isProfileCreated: Boolean
        get() = prefs.getBoolean(KEY_PROFILE_CREATED, false)

    val farmerName: String
        get() = prefs.getString(KEY_FARMER_NAME, "New Farmer") ?: "New Farmer"

    val farmerLocation: String
        get() = prefs.getString(KEY_FARMER_LOCATION, "Philippines") ?: "Philippines"

    fun saveProfile(name: String, location: String) {
        prefs.edit()
            .putBoolean(KEY_PROFILE_CREATED, true)
            .putString(KEY_FARMER_NAME, name)
            .putString(KEY_FARMER_LOCATION, location)
            .apply()
    }

    fun clearProfile() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "ani_ph_profile_prefs"
        private const val KEY_PROFILE_CREATED = "is_profile_created"
        private const val KEY_FARMER_NAME = "farmer_name"
        private const val KEY_FARMER_LOCATION = "farmer_location"
    }
}
