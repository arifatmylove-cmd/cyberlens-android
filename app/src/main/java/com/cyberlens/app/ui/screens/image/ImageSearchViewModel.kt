package com.cyberlens.app.ui.screens.image

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cyberlens.app.data.repository.HistoryRepository
import com.cyberlens.app.data.repository.ImageSearchRepository
import com.cyberlens.app.data.repository.ImageSearchResult
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ImageSearchUiState(
    val selectedImage: Uri? = null,
    val consentGiven: Boolean = false,
    val loading: Boolean = false,
    val result: ImageSearchResult? = null,
    val error: String? = null
)

@HiltViewModel
class ImageSearchViewModel @Inject constructor(
    private val imageSearchRepository: ImageSearchRepository,
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ImageSearchUiState())
    val state: StateFlow<ImageSearchUiState> = _state.asStateFlow()

    fun onImageSelected(uri: Uri?) {
        _state.value = _state.value.copy(selectedImage = uri, result = null, error = null)
    }

    fun onConsentChange(value: Boolean) {
        _state.value = _state.value.copy(consentGiven = value)
    }

    fun search() {
        val uri = _state.value.selectedImage ?: return
        if (!_state.value.consentGiven) return

        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            imageSearchRepository.search(uri).onSuccess { result ->
                _state.value = _state.value.copy(loading = false, result = result, error = null)
                historyRepository.record(
                    scanType = "Image Reverse Search",
                    target = uri.toString(),
                    summary = "${result.matches.size} similar images found",
                    resultJson = Gson().toJson(result),
                    riskLevel = "UNKNOWN"
                )
            }.onFailure { e ->
                _state.value = _state.value.copy(loading = false, error = e.message ?: "Search failed")
            }
        }
    }
}
