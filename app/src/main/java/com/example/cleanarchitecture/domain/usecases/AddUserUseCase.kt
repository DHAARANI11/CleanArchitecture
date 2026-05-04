package com.example.cleanarchitecture.domain.usecases

import com.example.cleanarchitecture.domain.model.User
import com.example.cleanarchitecture.domain.repository.UserRespository

class AddUserUseCase(val repository: UserRespository.UserRepository) {
    suspend operator fun invoke(user: User): Result<Unit> {
        if (user.name.isBlank()) {
            return Result.failure(IllegalArgumentException("Name cannot be empty"))
        }
        if (user.email.isBlank()) {
            return Result.failure(IllegalArgumentException("Email cannot be empty"))
        }
        if (user.phone.isBlank()) {
            return Result.failure(IllegalArgumentException("Phone cannot be empty"))
        }
        return try {
            repository.addUser(user)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}