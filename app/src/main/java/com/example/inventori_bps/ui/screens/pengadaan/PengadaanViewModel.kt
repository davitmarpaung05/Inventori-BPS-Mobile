package com.example.inventori_bps.ui.screens.pengadaan

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventori_bps.data.api.TokenManager
import com.example.inventori_bps.data.repository.PemakaianRepository
import com.example.inventori_bps.data.repository.PengadaanRepository
import com.example.inventori_bps.model.Barang
import com.example.inventori_bps.model.Pengadaan
import com.example.inventori_bps.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PengadaanUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val pengadaans: List<Pengadaan> = emptyList(),
    val user: User = User(),
    // Form state
    val barangList: List<Barang> = emptyList(),
    val isLoadingBarang: Boolean = false,
    val isSubmitting: Boolean = false,
    val submitSuccess: Boolean = false,
    val submitError: String? = null,
)

class PengadaanViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PengadaanRepository()
    private val pemakaianRepository = PemakaianRepository() // for barang list
    private val tokenManager = TokenManager(application)

    private val _uiState = MutableStateFlow(PengadaanUiState())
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
            if (_uiState.value.pengadaans.isEmpty()) {
                _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            }
            val result = repository.getRiwayat()
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isLoading = false, pengadaans = it)
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = it.message)
                }
            )
        }
    }

    fun loadBarangList() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingBarang = true)
            val result = pemakaianRepository.getBarangTersedia()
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

    fun submitPengadaan(body: Map<String, Any>) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, submitError = null)
            val result = repository.store(body)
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
