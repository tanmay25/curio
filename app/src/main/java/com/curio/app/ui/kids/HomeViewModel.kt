package com.curio.app.ui.kids

import androidx.lifecycle.ViewModel
import com.curio.app.data.repository.SettingsRepository
import com.curio.app.domain.didyouknow.DidYouKnow
import com.curio.app.domain.model.AppSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings

    private val _funFact = MutableStateFlow(DidYouKnow.random())
    val funFact: StateFlow<String> = _funFact.asStateFlow()
}
