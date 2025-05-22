package com.hva.amsix.ui.screens.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.hva.amsix.data.api.util.Resource
import com.hva.amsix.data.model.response.authentication.UserResponse
import com.hva.amsix.data.repository.UserRepository
import kotlinx.coroutines.launch
import java.io.File

/**
 * View model for User
 */
class UserViewModel(application: Application) : AndroidViewModel(application) {
    private val userRepository = UserRepository(application)

    /**
     * Live data for user
     */
    val userResource: LiveData<Resource<UserResponse>>
        get() = _userResource

    private val _userResource: MutableLiveData<Resource<UserResponse>> =
        MutableLiveData(Resource.Empty())

    /**
     * Live data for other user
     */
    val userByEmailResource: LiveData<Resource<UserResponse>>
        get() = _userByEmailResource

    private val _userByEmailResource: MutableLiveData<Resource<UserResponse>> =
        MutableLiveData(Resource.Empty())

    /**
     * Initialise this view model with fetching the user.
     */
    init {
        viewModelScope.launch {
            getUser()
        }
    }

    /**
     * getUser
     * Gets the current logged in user.
     */
    fun getUser() {
        _userResource.value = Resource.Loading()

        viewModelScope.launch {
            val result = userRepository.getUser()
            _userResource.value = result
        }
    }

    /**
     * getUserByEmail
     * Gets the user by email
     */
    fun getUserByEmail(email: String) {
        _userByEmailResource.value = Resource.Loading()

        viewModelScope.launch {
            val result = userRepository.getUserByEmail(email)
            _userByEmailResource.value = result
        }
    }

    /**
     * uploadProfilePicture
     * Upload profile picture for user
     */
    fun uploadProfilePicture(file: File) {
        _userResource.value = Resource.Loading()

        viewModelScope.launch {
            val currentUser = userRepository.getUser().data?.email

            if (currentUser != null) {
                _userResource.value = userRepository.uploadProfilePicture(file)
            }
        }
    }
}