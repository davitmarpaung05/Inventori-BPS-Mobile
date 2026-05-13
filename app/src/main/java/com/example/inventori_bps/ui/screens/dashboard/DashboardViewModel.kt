package com.example.inventori_bps.ui.screens.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventori_bps.data.api.DashboardStatistik
import com.example.inventori_bps.data.api.TokenManager
import com.example.inventori_bps.data.repository.DashboardRepository
import com.example.inventori_bps.model.Barang
import com.example.inventori_bps.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val user: User = User(),
    val statistik: DashboardStatistik = DashboardStatistik(),
    val barangs: List<Barang> = emptyList(),
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DashboardRepository()
    private val tokenManager = TokenManager(application)

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState = _uiState.asStateFlow()

    init {
        tokenManager.getUser()?.let { user ->
            _uiState.value = _uiState.value.copy(user = user)
        }
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            // Only show loading spinner on first load
            if (_uiState.value.barangs.isEmpty()) {
                _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            }
            val result = repository.getDashboard()
            result.fold(
                onSuccess = { data ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        statistik = data.statistik,
                        barangs = data.barangs.data,
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = it.message,
                    )
                }
            )
        }
    }
}
