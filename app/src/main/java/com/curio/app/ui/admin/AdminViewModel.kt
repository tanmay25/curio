package com.curio.app.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.curio.app.data.local.db.dao.ConversationDao
import com.curio.app.data.local.db.entity.ConversationEntity
import com.curio.app.data.repository.SettingsRepository
import com.curio.app.domain.model.AppSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val conversationDao: ConversationDao
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings

    val conversationLog: StateFlow<List<ConversationEntity>> =
        conversationDao.getRecentConversations()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _saveStatus = MutableStateFlow<String?>(null)
    val saveStatus: StateFlow<String?> = _saveStatus.asStateFlow()

    private val _todayUsageMinutes = MutableStateFlow(0)
    val todayUsageMinutes: StateFlow<Int> = _todayUsageMinutes.asStateFlow()

    init {
        viewModelScope.launch {
            val startOfDay = startOfDayMs()
            val seconds = conversationDao.getTodayUsageSeconds(startOfDay) ?: 0
            _todayUsageMinutes.value = seconds / 60
        }
    }

    private fun startOfDayMs(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun saveSettings(settings: AppSettings) {
        settingsRepository.saveSettings(settings)
        _saveStatus.value = "saved"
    }

    fun clearSaveStatus() {
        _saveStatus.value = null
    }

    fun clearConversationLog() {
        viewModelScope.launch {
            conversationDao.deleteAll()
        }
    }

    fun factoryReset() {
        viewModelScope.launch {
            conversationDao.deleteAll()
            settingsRepository.factoryReset()
        }
    }
}
