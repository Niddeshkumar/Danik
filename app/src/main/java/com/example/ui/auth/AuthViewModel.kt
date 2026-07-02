package com.example.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.models.LoginResponse
import com.example.repository.CommerceRepository
import com.example.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CommerceRepository(application)

    private val _authState = MutableStateFlow<Resource<LoginResponse>?>(null)
    val authState: StateFlow<Resource<LoginResponse>?> = _authState.asStateFlow()

    private val _otpSent = MutableStateFlow(false)
    val otpSent: StateFlow<Boolean> = _otpSent.asStateFlow()

    private val _passwordResetSuccess = MutableStateFlow(false)
    val passwordResetSuccess: StateFlow<Boolean> = _passwordResetSuccess.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            repository.login(email, password).collect {
                _authState.value = it
            }
        }
    }

    fun register(username: String, email: String, password: String, bizName: String) {
        viewModelScope.launch {
            repository.register(username, email, password, bizName).collect {
                _authState.value = it
            }
        }
    }

    fun forgotPassword(email: String) {
        viewModelScope.launch {
            _otpSent.value = false
            kotlinx.coroutines.delay(1000)
            _otpSent.value = true
        }
    }

    fun verifyOtp(otp: String): Boolean {
        return otp == "1234" || otp.length == 4
    }

    fun resetPassword(password: String) {
        viewModelScope.launch {
            _passwordResetSuccess.value = false
            kotlinx.coroutines.delay(1000)
            _passwordResetSuccess.value = true
        }
    }

    fun resetState() {
        _authState.value = null
        _otpSent.value = false
        _passwordResetSuccess.value = false
    }
}
