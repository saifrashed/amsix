package com.hva.amsix.ui.screens.auth

import android.app.Application
import android.text.TextUtils
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.hva.amsix.data.api.util.Resource
import com.hva.amsix.data.model.response.authentication.LoginResponse
import com.hva.amsix.data.model.response.authentication.RegisterResponse
import com.hva.amsix.data.model.response.authentication.UserResponse
import com.hva.amsix.data.model.response.user.EditUserResponse
import com.hva.amsix.data.repository.AuthRepository
import com.hva.amsix.data.repository.UserRepository
import com.hva.amsix.util.SessionManager
import kotlinx.coroutines.launch


/**
 * Live data for Authentication
 */
class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val authRepository = AuthRepository(application)
    private val userRepository = UserRepository(application)
    private val sessionManager = SessionManager(application)


    /**
     * Live data for User
     */
    val userResource: LiveData<Resource<UserResponse>>
        get() = _userResource

    private val _userResource: MutableLiveData<Resource<UserResponse>> =
        MutableLiveData(Resource.Empty())


    /**
     * Live data for login
     */
    val loginResource: LiveData<Resource<LoginResponse>>
        get() = _loginResource

    private val _loginResource: MutableLiveData<Resource<LoginResponse>> =
        MutableLiveData(Resource.Empty())

    /**
     * Live data for registration
     */
    val registerResource: LiveData<Resource<RegisterResponse>>
        get() = _registerResource

    private val _registerResource: MutableLiveData<Resource<RegisterResponse>> =
        MutableLiveData(Resource.Empty())

    /**
     * Live data for edit User
     */
    val editUserResource: LiveData<Resource<EditUserResponse>>
        get() = _editUserResource

    private val _editUserResource: MutableLiveData<Resource<EditUserResponse>> =
        MutableLiveData(Resource.Empty())


    /**
     * User Sign in
     */
    fun login(email: String, password: String) {
        //set resource type to loading
        _loginResource.value = Resource.Loading()

        viewModelScope.launch {
            val result = authRepository.login(email, password)
            _loginResource.value = result
            // TODO: Fix this
            sessionManager.saveAuthToken(result.data?.accessToken ?: "")
        }
    }

    /**
     * User Register
     */
    fun register(email: String, password: String, confirmPassword: String) {
        _registerResource.value = Resource.Loading()


        if (!isValidEmail(email)) {
            _registerResource.value = Resource.Error("Not a valid email adress")
            return
        }

        if (password != confirmPassword) {
            _registerResource.value = Resource.Error("Passwords do not match")
            return
        }

        if (!isValidPassword(password)) {
            _registerResource.value = Resource.Error("Not a valid password")
            return
        }


        viewModelScope.launch {
            val result = authRepository.register(email, password, confirmPassword)
            _registerResource.value = result

            val resultLogin = authRepository.login(email, password)
            _loginResource.value = resultLogin
            sessionManager.saveAuthToken(resultLogin.data?.accessToken ?: "")
        }
    }

    /**
     * User Sign Off
     */
    fun logout() {
        viewModelScope.launch {
            _loginResource.value = Resource.Empty()
            _userResource.value = Resource.Empty()
            sessionManager.deleteAuthToken()
        }
    }


    fun checkUserLogin() {
        viewModelScope.launch {
            val result = userRepository.getUser()
            _userResource.value = result
        }
    }

    private fun isValidEmail(target: CharSequence?): Boolean {
        return !TextUtils.isEmpty(target) && Patterns.EMAIL_ADDRESS.matcher(target).matches()
    }

    private fun isValidPassword(password: String): Boolean {
        if (password.length < 8) return false
        if (password.lowercase() === password) return false

        return true
    }


}