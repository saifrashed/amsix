package com.hva.amsix.data.repository

import android.app.Application
import android.util.Log
import com.hva.amsix.data.api.ApiClient
import com.hva.amsix.data.api.util.Resource
import com.hva.amsix.data.model.request.authentication.LoginRequest
import com.hva.amsix.data.model.request.authentication.RegisterRequest
import com.hva.amsix.data.model.request.user.EditUserRequest
import com.hva.amsix.data.model.response.authentication.LoginResponse
import com.hva.amsix.data.model.response.authentication.RegisterResponse
import com.hva.amsix.data.model.response.user.EditUserResponse
import kotlinx.coroutines.withTimeout

class AuthRepository(context: Application) {
    private val apiClient = ApiClient().getApiService(context)

    suspend fun login(email: String, password: String): Resource<LoginResponse> {
        val response = try {
            withTimeout(5_000) {
                apiClient.login(LoginRequest(email, password))
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }

        return Resource.Success(response)
    }

    suspend fun register(
        email: String,
        password: String,
        confirmPassword: String
    ): Resource<RegisterResponse> {
        val response = try {
            withTimeout(5_000) {
                apiClient.register(RegisterRequest(email, password, confirmPassword))
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }

        return Resource.Success(response)
    }

    suspend fun editUser(
        firstName: String,
        lastName: String,
        displayName: String,
        zip: String,
        city: String,
        state: String
    ): Resource<EditUserResponse> {
        val response = try {
            withTimeout(5_000) {
                apiClient.editUser(EditUserRequest(firstName, lastName, zip, city, state))
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }

        return Resource.Success(response)
    }
}