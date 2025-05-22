package com.hva.amsix.data.repository

import android.app.Application
import android.util.Log
import com.hva.amsix.data.api.ApiClient
import com.hva.amsix.data.api.util.Resource
import com.hva.amsix.data.model.request.datapod.AddDatapodMemberRequest
import com.hva.amsix.data.model.request.datapod.CreateDatapodRequest
import com.hva.amsix.data.model.request.datapod.DeleteDatapodUserRequest
import com.hva.amsix.data.model.request.datapod.UpdateDatapodUserRequest
import com.hva.amsix.data.model.response.authentication.UserResponse
import com.hva.amsix.data.model.response.datapod.*
import com.hva.amsix.data.model.response.role.RoleResponse
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.util.*

class DatapodRepository(context: Application) {
    private val apiClient = ApiClient().getApiService(context)


    suspend fun createDatapod(
        title: String,
        description: String,
        userId: Int
    ): Resource<DatapodResponse> {
        val response = try {
            withTimeout(5_000) {
                apiClient.createDatapod(CreateDatapodRequest(title, description, userId))
            }
        } catch (e: Exception) {
            Log.e("DatapodRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }

        return Resource.Success(response)
    }

    suspend fun getOneDatapod(id: Int): Resource<OneDatapodResponse> {
        val response = try {
            withTimeout(5_000) {
                apiClient.getOneDatapod(id)
            }
        } catch (e: Exception) {
            Log.e("DatapodRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }


        return Resource.Success(response)
    }

    suspend fun getMyDatapods(): Resource<List<DatapodResponse>> {
        val response = try {
            withTimeout(5_000) {
                apiClient.getMyDatapods()
            }
        } catch (e: Exception) {
            Log.e("DatapodRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }

        return Resource.Success(response)
    }

    suspend fun getSharedDatapods(): Resource<List<DatapodResponse>> {
        val response = try {
            withTimeout(5_000) {
                apiClient.getSharedDatapods()
            }
        } catch (e: Exception) {
            Log.e("DatapodRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }

        return Resource.Success(response)
    }

    suspend fun searchMyDatapods(query: String): Resource<List<DatapodResponse>> {
        val response = try {
            withTimeout(5_000) {
                apiClient.searchMyDatapods(query)
            }
        } catch (e: Exception) {
            Log.e("DatapodRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }

        return Resource.Success(response)
    }

    suspend fun searchSharedDatapods(query: String): Resource<List<DatapodResponse>> {
        val response = try {
            withTimeout(5_000) {
                apiClient.searchSharedDatapods(query)
            }
        } catch (e: Exception) {
            Log.e("DatapodRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }

        return Resource.Success(response)
    }

    suspend fun addUser(
        datapodId: Int,
        email: String,
    ): Resource<AddDatapodUserResponse> {
        val response = try {
            withTimeout(5_000) {
                apiClient.addUser(datapodId, AddDatapodMemberRequest(email))
            }
        } catch (e: Exception) {
            Log.e("DatapodRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }

        return Resource.Success(response)
    }


    suspend fun getUsers(datapodId: Int): Resource<List<DatapodUserResponse>> {
        val response = try {
            withTimeout(5_000) {
                apiClient.getUsers(datapodId)
            }
        } catch (e: Exception) {
            Log.e("DatapodRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }

        return Resource.Success(response)
    }

    suspend fun updateUser(
        datapodId: Int,
        userId: Int,
        roleName: String,
        expirationDate: Date?
    ): Resource<UpdateDatapodUserResponse> {
        val response = try {
            withTimeout(5_000) {
                apiClient.updateUser(
                    datapodId,
                    UpdateDatapodUserRequest(userId, roleName, expirationDate)
                )
            }
        } catch (e: Exception) {
            Log.e("DatapodRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }
        return Resource.Success(response)
    }

    suspend fun deleteUser(datapodId: Int, userId: Int): Resource<UserResponse> {
        val response = try {
            withTimeout(5_000) {
                apiClient.deleteUser(datapodId, DeleteDatapodUserRequest(userId))
            }
        } catch (e: Exception) {
            Log.e("DatapodRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }
        return Resource.Success(response)
    }


    suspend fun getRoles(): Resource<List<RoleResponse>> {
        val response = try {
            withTimeout(5_000) {
                apiClient.getRoles()
            }
        } catch (e: Exception) {
            Log.e("DatapodRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }

        return Resource.Success(response)
    }

    suspend fun uploadBackgroundPhoto(
        datapodId: Int,
        file: File
    ): Resource<OneDatapodResponse> {
        val response = try {
            withTimeout(5_000) {
                val filePart: MultipartBody.Part = MultipartBody.Part.createFormData(
                    "file", file.name, file
                        .asRequestBody("image/*".toMediaTypeOrNull())
                )
                apiClient.uploadBackgroundPhoto(datapodId, filePart)
            }
        } catch (e: Exception) {
            Log.e("Upload Datapod Background Picture", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }
        Log.e("uploadBackgroundPhoto", response.toString())

        return Resource.Success(response)
    }
}