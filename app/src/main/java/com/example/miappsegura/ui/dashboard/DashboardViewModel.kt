package com.example.miappsegura.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.miappsegura.data.api.ApiClient
import com.example.miappsegura.data.model.User
import com.example.miappsegura.utils.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(private val sessionManager: SessionManager) : ViewModel() {

    private val _userProfile = MutableStateFlow<User?>(null)
    val userProfile: StateFlow<User?> = _userProfile.asStateFlow()

    private val _loadingState = MutableStateFlow(false)
    val loadingState: StateFlow<Boolean> = _loadingState.asStateFlow()

    private val _errorState = MutableStateFlow<String?>(null)
    val errorState: StateFlow<String?> = _errorState.asStateFlow()

    init {
        loadUserProfile()
    }

    private fun loadUserProfile() {
        _loadingState.value = true

        viewModelScope.launch {
            try {
                val response = ApiClient.apiService.getProfile()

                if (response.isSuccessful && response.body()?.success == true) {
                    _userProfile.value = response.body()!!.data!!.user
                    _errorState.value = null
                } else {
                    _errorState.value = response.body()?.message ?: "Error al cargar perfil"
                }
            } catch (e: Exception) {
                _errorState.value = "Error de conexión: ${e.message}"
            } finally {
                _loadingState.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                ApiClient.apiService.logout()
            } catch (e: Exception) {
                // Ignorar errores en logout
            } finally {
                sessionManager.logout()
            }
        }
    }

    fun clearError() {
        _errorState.value = null
    }
}