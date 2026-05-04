package com.example.cleanarchitecture.data.mapper

import com.example.cleanarchitecture.data.local.UserEntity
import com.example.cleanarchitecture.domain.model.User

class UserMapper {
    fun mapToDomain(entity: UserEntity): User {
        return User(
            id = entity.id,
            name = entity.name,
            email = entity.email,
            phone = entity.phone
        )
    }
    fun mapToEntity(domain: User): UserEntity {
        return UserEntity(
            id = domain.id,
            name = domain.name,
            email = domain.email,
            phone = domain.phone
        )
    }
    fun mapToDomainList(entities: List<UserEntity>): List<User> {
        return entities.map { mapToDomain(it) }
    }
}