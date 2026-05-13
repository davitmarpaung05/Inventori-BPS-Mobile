package com.example.inventori_bps.ui.screens.profil

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventori_bps.data.api.ProfilData
import com.example.inventori_bps.data.api.ProfilStatistik
import com.example.inventori_bps.data.api.TokenManager
import com.example.inventori_bps.data.repository.AuthRepository
import com.example.inventori_bps.data.repository.ProfilRepository
import com.example.inventori_bps.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfilUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val profilData: ProfilData = ProfilData(),
    // Update profil
    val isUpdating: Boolean = false,
    val updateSuccess: String? = null,
    val updateError: String? = null,
    // Password
    val isChangingPassword: Boolean = false,
    val passwordSuccess: String? = null,
    val passwordError: String? = null,
    // Logout
    val isLoggedOut: Boolean = false,
)

class ProfilViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)
    private val profilRepository = ProfilRepository(tokenManager)
    private val authRepository = AuthRepository(tokenManager)

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadProfil()
    }

    fun loadProfil() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = profilRepository.getProfil()
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isLoading = false, profilData = it)
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = it.message)
                }
            )
        }
    }

    fun updateProfil(name: String, email: String, nip: String?, noTelp: String?) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUpdating = true, updateError = null, updateSuccess = null)
            val result = profilRepository.updateProfil(name, email, nip, noTelp)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isUpdating = false, updateSuccess = it)
                    loadProfil() // Refresh
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isUpdating = false, updateError = it.message)
                }
            )
        }
    }

    fun updatePassword(currentPassword: String, password: String, passwordConfirmation: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isChangingPassword = true, passwordError = null, passwordSuccess = null)
            val result = profilRepository.updatePassword(currentPassword, password, passwordConfirmation)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isChangingPassword = false, passwordSuccess = it)
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isChangingPassword = false, passwordError = it.message)
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = _uiState.value.copy(isLoggedOut = true)
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(updateSuccess = null, updateError = null, passwordSuccess = null, passwordError = null)
    }
}
