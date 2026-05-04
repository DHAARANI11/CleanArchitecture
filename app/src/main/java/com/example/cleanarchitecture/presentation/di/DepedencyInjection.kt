package com.example.cleanarchitecture.presentation.di

import android.content.Context
import com.example.cleanarchitecture.data.local.UserDatabase
import com.example.cleanarchitecture.data.mapper.UserMapper
import com.example.cleanarchitecture.data.repository.UserRepositoryImpl
import com.example.cleanarchitecture.domain.repository.UserRespository
import com.example.cleanarchitecture.domain.usecases.AddUserUseCase
import com.example.cleanarchitecture.domain.usecases.DeleteUserUseCase
import com.example.cleanarchitecture.domain.usecases.GetAllUsersUseCase
import com.example.cleanarchitecture.domain.usecases.UpdateUserUseCase
import com.example.cleanarchitecture.presentation.ui.MainViewModel

object DependencyInjection {

    fun provideUserRepository(context: Context): UserRespository.UserRepository {
        val database = UserDatabase.getInstance(context)
        val dao = database.userDao()
        val mapper = UserMapper()
        return UserRepositoryImpl(dao, mapper)
    }

    fun provideAddUserUseCase(repository: UserRespository.UserRepository): AddUserUseCase {
        return AddUserUseCase(repository)
    }

    fun provideGetAllUsersUseCase(repository: UserRespository.UserRepository): GetAllUsersUseCase {
        return GetAllUsersUseCase(repository)
    }

    fun provideUpdateUserUseCase(repository: UserRespository.UserRepository): UpdateUserUseCase {
        return UpdateUserUseCase(repository)
    }

    fun provideDeleteUserUseCase(repository: UserRespository.UserRepository): DeleteUserUseCase {
        return DeleteUserUseCase(repository)
    }

    fun provideMainViewModel(context: Context): MainViewModel {
        val repository = provideUserRepository(context)
        return MainViewModel(
            getAllUsersUseCase = provideGetAllUsersUseCase(repository),
            addUserUseCase = provideAddUserUseCase(repository),
            updateUserUseCase = provideUpdateUserUseCase(repository),
            deleteUserUseCase = provideDeleteUserUseCase(repository)
        )
    }
}