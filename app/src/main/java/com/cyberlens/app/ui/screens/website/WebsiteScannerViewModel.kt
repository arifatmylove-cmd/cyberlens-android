package com.cyberlens.app.ui.screens.website

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cyberlens.app.data.api.HeaderCheckService
import com.cyberlens.app.data.api.WebsiteScanResult
import com.cyberlens.app.data.repository.HistoryRepository
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class WebsiteScannerUiState(
    val urlInput: String = "",
    val consentGiven: Boolean = false,
    val loading: Boolean = false,
    val result: WebsiteScanResult? = null,
    val error: String? = null
)

@HiltViewModel
class WebsiteScannerViewModel @Inject constructor(
    private val headerCheckService: HeaderCheckService,
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _state = MutableStateFlow(WebsiteScannerUiState())
    val state: StateFlow<WebsiteScannerUiState> = _state.asStateFlow()

    fun onUrlChange(value: String) {
        _state.value = _state.value.copy(urlInput = value)
    }

    fun onConsentChange(value: Boolean) {
        _state.value = _state.value.copy(consentGiven = value)
    }

    fun scan() {
        val url = _state.value.urlInput.trim()
        if (url.isEmpty() || !_state.value.consentGiven) return

        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                val result = withContext(Dispatchers.IO) { headerCheckService.scan(url) }
                _state.value = _state.value.copy(loading = false, result = result, error = null)
                historyRepository.record(
                    scanType = "Website Security Scan",
                    target = result.url,
                    summary = "Score ${result.securityScore}/100",
                    resultJson = Gson().toJson(result),
                    riskLevel = if (result.securityScore >= 70) "SAFE" else if (result.securityScore >= 40) "SUSPICIOUS" else "MALICIOUS"
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(loading = false, error = e.message ?: "Scan failed")
            }
        }
    }
}
