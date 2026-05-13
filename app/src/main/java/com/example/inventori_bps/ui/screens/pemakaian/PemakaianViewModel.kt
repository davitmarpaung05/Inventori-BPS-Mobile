package com.example.inventori_bps.ui.screens.pemakaian

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventori_bps.data.api.TokenManager
import com.example.inventori_bps.data.repository.PemakaianRepository
import com.example.inventori_bps.model.Barang
import com.example.inventori_bps.model.Pemakaian
import com.example.inventori_bps.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PemakaianUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val pemakaians: List<Pemakaian> = emptyList(),
    val user: User = User(),
    // Form state
    val barangList: List<Barang> = emptyList(),
    val isLoadingBarang: Boolean = false,
    val isSubmitting: Boolean = false,
    val submitSuccess: Boolean = false,
    val submitError: String? = null,
)

class PemakaianViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PemakaianRepository()
    private val tokenManager = TokenManager(application)

    private val _uiState = MutableStateFlow(PemakaianUiState())
    val uiState = _uiState.asStateFlow()

    init {
        tokenManager.getUser()?.let { user ->
            _uiState.value = _uiState.value.copy(user = user)
        }
        loadRiwayat()
    }

    fun loadRiwayat() {
        viewModelScope.launch {
            // Only show loading spinner on first load
            if (_uiState.value.pemakaians.isEmpty()) {
                _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            }
            val result = repository.getRiwayat()
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isLoading = false, pemakaians = it)
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = it.message)
                }
            )
        }
    }

    fun loadBarangTersedia() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingBarang = true)
            val result = repository.getBarangTersedia()
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isLoadingBarang = false, barangList = it)
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isLoadingBarang = false)
                }
            )
        }
    }

    fun submitPemakaian(items: List<Map<String, Any>>) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, submitError = null)
            val result = repository.store(items)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isSubmitting = false, submitSuccess = true)
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isSubmitting = false, submitError = it.message)
                }
            )
        }
    }

    fun resetSubmitState() {
        _uiState.value = _uiState.value.copy(submitSuccess = false, submitError = null)
    }
}
