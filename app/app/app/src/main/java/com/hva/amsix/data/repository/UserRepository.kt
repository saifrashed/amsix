package com.hva.amsix.data.repository

import android.app.Application
import android.util.Log
import com.hva.amsix.data.api.ApiClient
import com.hva.amsix.data.api.util.Resource
import com.hva.amsix.data.model.request.user.EditUserRequest
import com.hva.amsix.data.model.response.authentication.UserResponse
import com.hva.amsix.data.model.response.user.EditUserResponse
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class UserRepository(context: Application) {
    private val apiClient = ApiClient().getApiService(context)

    suspend fun getUser(): Resource<UserResponse> {
        val response = try {
            withTimeout(5_000) {
                apiClient.getUser()
            }
        } catch (e: Exception) {
            Log.e("UserRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }
        return Resource.Success(response)
    }

    suspend fun getUserByEmail(email: String): Resource<UserResponse> {
        val response = try {
            withTimeout(5_000) {
                apiClient.getUserByEmail(email)
            }
        } catch (e: Exception) {
            Log.e("UserRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }
        return Resource.Success(response)
    }

    suspend fun editUser(
        firstName: String,
        lastName: String,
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

    suspend fun uploadProfilePicture(
        file: File
    ): Resource<UserResponse> {
        val response = try {
            withTimeout(5_000) {
                val filePart: MultipartBody.Part = MultipartBody.Part.createFormData(
                    "file", file.name, file
                        .asRequestBody("image/*".toMediaTypeOrNull())
                )
                apiClient.uploadProfilePicture(filePart)
            }
        } catch (e: Exception) {
            Log.e("Upload Profile Picture", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }

        return Resource.Success(response)
    }
}