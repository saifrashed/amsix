package com.hva.amsix.ui.screens.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.hva.amsix.data.api.util.Resource
import com.hva.amsix.data.model.response.user.EditUserResponse
import com.hva.amsix.data.repository.UserRepository
import kotlinx.coroutines.launch


/**
 * Live data for Authentication
 */
class UserProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val userProfileRepository = UserRepository(application)

    /**
     * Live data for edit User
     */
    val editUserResource: LiveData<Resource<EditUserResponse>>
        get() = _editUserResource

    private val _editUserResource: MutableLiveData<Resource<EditUserResponse>> =
        MutableLiveData(Resource.Empty())

    /**
     * Edit User
     */
    fun editUser(
        firstName: String,
        lastName: String,
        zip: String,
        city: String,
        state: String
    ) {
        _editUserResource.value = Resource.Loading()

        viewModelScope.launch {
            val result = userProfileRepository.editUser(firstName, lastName, zip, city, state)
            _editUserResource.value = result
        }
    }
}