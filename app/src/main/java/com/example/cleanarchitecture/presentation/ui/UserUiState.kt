package com.example.cleanarchitecture.presentation.ui

import com.example.cleanarchitecture.domain.model.User

sealed class UserUiState {
    object Loading : UserUiState()
    data class Success(val users: List<User>) : UserUiState()
    data class Error(val message: String) : UserUiState()
}
sealed class FormEvent {
    data class NameChanged(val name: String) : FormEvent()
    data class EmailChanged(val email: String) : FormEvent()
    data class PhoneChanged(val phone: String) : FormEvent()
    object Submit : FormEvent()
    object Reset : FormEvent()
}