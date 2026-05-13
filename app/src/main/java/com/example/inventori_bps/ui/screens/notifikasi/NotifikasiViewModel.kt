package com.example.inventori_bps.ui.screens.notifikasi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventori_bps.data.repository.NotifikasiRepository
import com.example.inventori_bps.model.Notifikasi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NotifikasiUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val notifikasis: List<Notifikasi> = emptyList(),
    val unreadCount: Int = 0,
    val badgeCount: Int = 0,
)

class NotifikasiViewModel : ViewModel() {

    private val repository = NotifikasiRepository()

    private val _uiState = MutableStateFlow(NotifikasiUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadNotifikasi()
        loadBadgeCount()
    }

    fun loadNotifikasi() {
        viewModelScope.launch {
            // Only show loading spinner on first load
            if (_uiState.value.notifikasis.isEmpty()) {
                _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            }
            val result = repository.getNotifikasi()
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        notifikasis = it.notifikasi,
                        unreadCount = it.unreadCount,
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = it.message)
                }
            )
        }
    }

    fun loadBadgeCount() {
        viewModelScope.launch {
            val result = repository.getBadgeCount()
            result.onSuccess {
                _uiState.value = _uiState.value.copy(badgeCount = it)
            }
        }
    }
}
