package com.ksp.adhdplanner.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.adhdplanner.data.preferences.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val prefs: PreferencesManager
) : ViewModel() {

    fun complete(name: String) = viewModelScope.launch {
        if (name.isNotBlank()) prefs.setUserName(name.trim())
        prefs.setOnboarded(true)
    }
}
