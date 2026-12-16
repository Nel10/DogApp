package com.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogapp.repository.AuthRepository
import com.dogapp.utils.Evento
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ErrorAuth {
    LOGIN,
    REGISTRO
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginExitoso = MutableLiveData<Evento<Boolean>>()
    val loginExitoso: LiveData<Evento<Boolean>> get() = _loginExitoso

    private val _registroExitoso = MutableLiveData<Evento<Boolean>>()
    val registroExitoso: LiveData<Evento<Boolean>> get() = _registroExitoso

    private val _mensajeError = MutableLiveData<Evento<ErrorAuth>>()
    val mensajeError: LiveData<Evento<ErrorAuth>> get() = _mensajeError

    private val _progressState = MutableLiveData(false)
    val progressState: LiveData<Boolean> = _progressState

    fun camposValidos(email: String, password: String): Boolean {
        return email.trim().isNotEmpty() && password.trim().isNotEmpty()
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _progressState.value = true
            val exito = authRepository.login(email.trim(), password)
            _progressState.value = false
            if (exito) {
                _loginExitoso.value = Evento(true)
            } else {
                _mensajeError.value = Evento(ErrorAuth.LOGIN)
            }
        }
    }

    fun registrar(email: String, password: String) {
        viewModelScope.launch {
            _progressState.value = true
            val exito = authRepository.registrar(email.trim(), password)
            _progressState.value = false
            if (exito) {
                _registroExitoso.value = Evento(true)
            } else {
                _mensajeError.value = Evento(ErrorAuth.REGISTRO)
            }
        }
    }
}
