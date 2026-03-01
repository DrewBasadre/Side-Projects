package com.floapp.agriflo.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.floapp.agriflo.data.preference.ProfilePreferenceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val profilePrefs: ProfilePreferenceManager
) : ViewModel() {

    fun saveProfile(name: String, location: String) {
        profilePrefs.saveProfile(name, location)
    }
}
