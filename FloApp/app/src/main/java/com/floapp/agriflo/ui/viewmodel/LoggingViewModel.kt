package com.floapp.agriflo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.floapp.agriflo.domain.model.*
import com.floapp.agriflo.domain.repository.CropLogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

/** Emitted after logActivity() when the log has been saved and we know the new ID. */
data class LogResult(val logId: String, val isFertilizer: Boolean)

@HiltViewModel
class LoggingViewModel @Inject constructor(
    private val cropLogRepository: CropLogRepository
) : ViewModel() {

    /** Null until a log is saved; screen should react then reset. */
    private val _logResult = MutableStateFlow<LogResult?>(null)
    val logResult: StateFlow<LogResult?> = _logResult.asStateFlow()

    fun logActivity(cropId: String, logType: LogType) {
        viewModelScope.launch {
            val id = UUID.randomUUID().toString()
            val log = CropLog(
                id        = id,
                cropId    = cropId,
                logType   = logType,
                timestamp = System.currentTimeMillis()
            )
            cropLogRepository.addLog(log)
            // Signal back with the new ID and whether it needs a detail screen
            val needsDetail = logType == LogType.FERTILIZER || logType == LogType.PESTICIDE
            _logResult.value = if (needsDetail) LogResult(id, logType == LogType.FERTILIZER) else null
        }
    }

    fun clearLogResult() { _logResult.value = null }
}
