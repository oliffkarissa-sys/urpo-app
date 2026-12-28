package com.example.urpoapp.ui.screens.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.urpoapp.data.local.SessionManager
import com.example.urpoapp.data.repository.AuthRepository
import com.example.urpoapp.data.repository.AuthResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = AuthRepository()
    private val sessionManager = SessionManager(application)

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {

            val session = sessionManager.getSession()

            _uiState.update {
                it.copy(
                    isRestoringSession = false,
                    employee = session?.employee
                )
            }
        }
    }

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                errorMessage = null
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                errorMessage = null
            )
        }
    }

    fun login() {

        val state = _uiState.value

        if (state.isLoading || state.isRestoringSession) return

        if (state.email.isBlank()) {

            _uiState.update {
                it.copy(errorMessage = "Введите электронную почту")
            }

            return
        }

        if (state.password.isBlank()) {

            _uiState.update {
                it.copy(errorMessage = "Введите пароль")
            }

            return
        }

        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {

            when (
                val result = repository.login(
                    email = state.email,
                    password = state.password
                )
            ) {
                is AuthResult.Success -> {

                    try {

                        sessionManager.saveSession(result.data)

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                password = "",
                                employee = result.data.employee
                            )
                        }

                    } catch (e: CancellationException) {
                        throw e

                    } catch (e: Exception) {

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Не удалось сохранить сессию"
                            )
                        }
                    }
                }

                is AuthResult.Error -> {

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun logout() {

        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(isLoading = true)
        }

        viewModelScope.launch {

            try {

                sessionManager.clearSession()

                _uiState.value = LoginUiState(
                    isRestoringSession = false
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Не удалось завершить сессию"
                    )
                }
            }
        }
    }

    fun onErrorShown(message: String) {
        _uiState.update {
            if (it.errorMessage == message) {
                it.copy(errorMessage = null)
            } else {
                it
            }
        }
    }
}