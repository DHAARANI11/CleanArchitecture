package com.example.cleanarchitecture.presentation.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cleanarchitecture.domain.model.User
import com.example.cleanarchitecture.domain.usecases.AddUserUseCase
import com.example.cleanarchitecture.domain.usecases.DeleteUserUseCase
import com.example.cleanarchitecture.domain.usecases.GetAllUsersUseCase
import com.example.cleanarchitecture.domain.usecases.UpdateUserUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(
    private val getAllUsersUseCase: GetAllUsersUseCase,
    private val addUserUseCase: AddUserUseCase,
    private val updateUserUseCase: UpdateUserUseCase,
    private val deleteUserUseCase: DeleteUserUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<UserUiState>(UserUiState.Loading)
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()
    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()
    private val _phone = MutableStateFlow("")
    val phone: StateFlow<String> = _phone.asStateFlow()

    private var editingUserId: Long = 0

    init {
        loadUsers()
    }
    private fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = UserUiState.Loading
            getAllUsersUseCase().fold(
                onSuccess = { users ->
                    _uiState.value = UserUiState.Success(users)
                },
                onFailure = { e ->
                    _uiState.value = UserUiState.Error(e.message ?: "Unknown error")
                }
            )
        }
    }
    fun handleFormEvent(event: FormEvent) {
        when (event) {
            is FormEvent.NameChanged -> _name.value = event.name
            is FormEvent.EmailChanged -> _email.value = event.email
            is FormEvent.PhoneChanged -> _phone.value = event.phone
            is FormEvent.Submit -> submitForm()
            is FormEvent.Reset -> resetForm()
        }
    }
    private fun submitForm() {
        viewModelScope.launch {
            val user = User(
                id = editingUserId,
                name = _name.value,
                email = _email.value,
                phone = _phone.value
            )
            val result = if (editingUserId == 0L) {
                addUserUseCase(user)
            } else {
                updateUserUseCase(user)
            }
            result.fold(
                onSuccess = {
                    resetForm()
                    loadUsers()
                },
                onFailure = { error ->
                    _uiState.value = UserUiState.Error(error.message ?: "Operation failed")
                }
            )
        }
    }
    fun editUser(user: User) {
        editingUserId = user.id
        _name.value = user.name
        _email.value = user.email
        _phone.value = user.phone
    }
    fun deleteUser(userId: Long) {
        viewModelScope.launch {
            val result = deleteUserUseCase(userId)
            result.fold(
                onSuccess = { loadUsers() },
                onFailure = { error ->
                    _uiState.value = UserUiState.Error(error.message ?: "Delete failed")
                }
            )
        }
    }
    private fun resetForm() {
        editingUserId = 0
        _name.value = ""
        _email.value = ""
        _phone.value = ""
    }
}
