package com.example.cleanarchitecture.data.repository

import com.example.cleanarchitecture.data.local.UserDao
import com.example.cleanarchitecture.data.mapper.UserMapper
import com.example.cleanarchitecture.domain.model.User
import com.example.cleanarchitecture.domain.repository.UserRespository

class UserRepositoryImpl(
    private val userDao: UserDao,
    private val mapper: UserMapper
) : UserRespository.UserRepository {
    override suspend fun getAllUsers(): List<User> {
        val entities = userDao.getAllUsers()
        return mapper.mapToDomainList(entities)
    }
    override suspend fun addUser(user: User) {
        val entity = mapper.mapToEntity(user)
        userDao.insertUser(entity)
    }
    override suspend fun updateUser(user: User) {
        val entity = mapper.mapToEntity(user)
        userDao.updateUser(entity)
    }
    override suspend fun deleteUser(userId: Long) {
        val user = userDao.getUserById(userId)
        user?.let {
            userDao.deleteUser(it)
        }
    }
}