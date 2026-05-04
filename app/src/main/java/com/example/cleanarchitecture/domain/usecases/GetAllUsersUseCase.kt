package com.example.cleanarchitecture.domain.usecases

import com.example.cleanarchitecture.domain.model.User
import com.example.cleanarchitecture.domain.repository.UserRespository

class GetAllUsersUseCase(val repository: UserRespository.UserRepository) {
    suspend operator fun invoke(): Result<List<User>> {
        return try {
            val users = repository.getAllUsers()
            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}