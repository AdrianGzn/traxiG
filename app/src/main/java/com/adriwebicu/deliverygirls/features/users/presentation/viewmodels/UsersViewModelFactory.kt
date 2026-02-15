package com.adriwebicu.deliverygirls.features.users.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.adriwebicu.deliverygirls.features.users.domain.usecases.GetCurrentUserUseCase
import com.adriwebicu.deliverygirls.features.users.domain.usecases.UpdateCurrentUserUseCase
import com.adriwebicu.deliverygirls.features.users.domain.usecases.DeactivateCurrentUserUseCase
import com.adriwebicu.deliverygirls.features.users.domain.usecases.GetAllDriversUseCase
import com.adriwebicu.deliverygirls.features.users.domain.usecases.GetUserByIdUseCase


class UserProfileViewModelFactory(
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val updateCurrentUserUseCase: UpdateCurrentUserUseCase,
    private val deactivateCurrentUserUseCase: DeactivateCurrentUserUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UserProfileViewModel(
                getCurrentUserUseCase,
                updateCurrentUserUseCase,
                deactivateCurrentUserUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}


class UserDetailViewModelFactory(
    private val getUserByIdUseCase: GetUserByIdUseCase,
    private val savedStateHandle: SavedStateHandle? = null  // Agregar SavedStateHandle como parámetro opcional
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UserDetailViewModel(
                getUserByIdUseCase,
                savedStateHandle ?: SavedStateHandle()  // Pasar SavedStateHandle
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}


class DriversViewModelFactory(
    private val getAllDriversUseCase: GetAllDriversUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DriversViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DriversViewModel(getAllDriversUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}