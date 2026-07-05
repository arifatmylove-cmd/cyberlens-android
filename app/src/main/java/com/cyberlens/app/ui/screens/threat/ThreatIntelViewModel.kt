package com.cyberlens.app.ui.screens.threat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cyberlens.app.data.repository.HistoryRepository
import com.cyberlens.app.data.repository.ThreatIntelRepository
import com.cyberlens.app.data.repository.ThreatIntelResult
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ThreatIntelUiState(
    val targetInput: String = "",
    val isIp: Boolean = true,
    val consentGiven: Boolean = false,
    val loading: Boolean = false,
    val result: ThreatIntelResult? = null,
    val error: String? = null
)

@HiltViewModel
class ThreatIntelViewModel @Inject constructor(
    private val threatIntelRepository: ThreatIntelRepository,
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ThreatIntelUiState())
    val state: StateFlow<ThreatIntelUiState> = _state.asStateFlow()

    fun onTargetChange(value: String) {
        _state.value = _state.value.copy(targetInput = value)
    }

    fun onTypeChange(isIp: Boolean) {
        _state.value = _state.value.copy(isIp = isIp)
    }

    fun onConsentChange(value: Boolean) {
        _state.value = _state.value.copy(consentGiven = value)
    }

    fun check() {
        val target = _state.value.targetInput.trim()
        if (target.isEmpty() || !_state.value.consentGiven) return

        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            val result = if (_state.value.isIp) {
                threatIntelRepository.checkIp(target)
            } else {
                threatIntelRepository.checkDomain(target)
            }
            result.onSuccess { intel ->
                _state.value = _state.value.copy(loading = false, result = intel, error = null)
                historyRepository.record(
                    scanType = "Threat Intelligence",
                    target = intel.target,
                    summary = intel.summary,
                    resultJson = Gson().toJson(intel),
                    riskLevel = intel.riskLevel.name
                )
            }.onFailure { e ->
                _state.value = _state.value.copy(loading = false, error = e.message ?: "Lookup failed")
            }
        }
    }
}
