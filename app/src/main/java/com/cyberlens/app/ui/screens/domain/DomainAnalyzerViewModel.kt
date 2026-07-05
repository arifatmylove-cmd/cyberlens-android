package com.cyberlens.app.ui.screens.domain

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cyberlens.app.data.repository.DomainAnalysisResult
import com.cyberlens.app.data.repository.DomainRepository
import com.cyberlens.app.data.repository.HistoryRepository
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DomainUiState(
    val domainInput: String = "",
    val consentGiven: Boolean = false,
    val loading: Boolean = false,
    val result: DomainAnalysisResult? = null,
    val error: String? = null
)

@HiltViewModel
class DomainAnalyzerViewModel @Inject constructor(
    private val domainRepository: DomainRepository,
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DomainUiState())
    val state: StateFlow<DomainUiState> = _state.asStateFlow()

    fun onDomainChange(value: String) {
        _state.value = _state.value.copy(domainInput = value)
    }

    fun onConsentChange(value: Boolean) {
        _state.value = _state.value.copy(consentGiven = value)
    }

    fun analyze() {
        val domain = _state.value.domainInput.trim()
        if (domain.isEmpty() || !_state.value.consentGiven) return

        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            domainRepository.analyze(domain).onSuccess { result ->
                _state.value = _state.value.copy(loading = false, result = result, error = null)
                historyRepository.record(
                    scanType = "Domain Analysis",
                    target = result.domain,
                    summary = "Score: ${result.security?.securityScore ?: "N/A"} · ${result.dns.aRecords.size} A records",
                    resultJson = Gson().toJson(result),
                    riskLevel = if ((result.security?.securityScore ?: 0) >= 70) "SAFE" else "SUSPICIOUS"
                )
            }.onFailure { e ->
                _state.value = _state.value.copy(loading = false, error = e.message ?: "Analysis failed")
            }
        }
    }
}
