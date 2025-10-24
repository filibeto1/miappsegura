package com.example.miappsegura.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.miappsegura.data.api.ApiClient
import com.example.miappsegura.data.model.LoginRequest
import com.example.miappsegura.data.model.RegisterRequest
import com.example.miappsegura.utils.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val sessionManager: SessionManager) : ViewModel() {

    private val _loginState = MutableStateFlow<AuthState>(AuthState.Idle)
    val loginState: StateFlow<AuthState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<AuthState>(AuthState.Idle)
    val registerState: StateFlow<AuthState> = _registerState.asStateFlow()

    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        data class Success(val message: String) : AuthState()
        data class Error(val message: String) : AuthState()
    }

    fun login(email: String, password: String) {
        _loginState.value = AuthState.Loading

        viewModelScope.launch {
            try {
                val response = ApiClient.apiService.login(LoginRequest(email, password))

                if (response.isSuccessful && response.body()?.success == true) {
                    val authData = response.body()!!.data!!

                    // Guardar token y información del usuario
                    sessionManager.saveAuthToken(authData.token)
                    sessionManager.saveUserInfo(authData.user)

                    _loginState.value = AuthState.Success("Login exitoso")
                } else {
                    val errorMessage = response.body()?.message ?: "Error en el login"
                    _loginState.value = AuthState.Error(errorMessage)
                }
            } catch (e: Exception) {
                _loginState.value = AuthState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        _registerState.value = AuthState.Loading

        viewModelScope.launch {
            try {
                val response = ApiClient.apiService.register(RegisterRequest(name, email, password))

                if (response.isSuccessful && response.body()?.success == true) {
                    val authData = response.body()!!.data!!

                    // Guardar token y información del usuario
                    sessionManager.saveAuthToken(authData.token)
                    sessionManager.saveUserInfo(authData.user)

                    _registerState.value = AuthState.Success("Registro exitoso")
                } else {
                    val errorMessage = response.body()?.message ?: "Error en el registro"
                    _registerState.value = AuthState.Error(errorMessage)
                }
            } catch (e: Exception) {
                _registerState.value = AuthState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    fun resetLoginState() {
        _loginState.value = AuthState.Idle
    }

    fun resetRegisterState() {
        _registerState.value = AuthState.Idle
    }
}