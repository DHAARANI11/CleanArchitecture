package com.example.cleanarchitecture.domain.usecases

import com.example.cleanarchitecture.domain.repository.UserRespository

class DeleteUserUseCase(val repository: UserRespository.UserRepository) {
    suspend operator fun invoke(userId: Long): Result<Unit> {
        if (userId == 0L) {
            return Result.failure(IllegalArgumentException("Invalid user ID"))
        }
        return try {
            repository.deleteUser(userId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}