package com.example.cleanarchitecture.domain.repository

import com.example.cleanarchitecture.domain.model.User

class UserRespository {
    interface UserRepository {
        suspend fun getAllUsers(): List<User>
        suspend fun addUser(user: User)
        suspend fun updateUser(user: User)
        suspend fun deleteUser(userId: Long)
    }

}