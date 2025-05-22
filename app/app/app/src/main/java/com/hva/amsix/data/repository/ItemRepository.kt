package com.hva.amsix.data.repository

import android.app.Application
import android.util.Log
import com.hva.amsix.data.api.ApiClient
import com.hva.amsix.data.api.util.Resource
import com.hva.amsix.data.model.response.item.ItemResponse
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class ItemRepository(context: Application) {
    private val apiClient = ApiClient().getApiService(context)


    suspend fun getItems(
        datapodId: Int
    ): Resource<List<ItemResponse>> {
        val response = try {
            withTimeout(20_000) {
                apiClient.getItems(datapodId)
            }
        } catch (e: Exception) {
            Log.e("ItemRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }

        return Resource.Success(response)
    }

    suspend fun uploadItem(
        filename: String,
        mimetype: String,
        datapodId: Int,
        file: File
    ): Resource<ItemResponse> {
        val response = try {
            withTimeout(20_000) {
                val filePart: MultipartBody.Part = MultipartBody.Part.createFormData(
                    "file", file.name, file
                        .asRequestBody("image/*".toMediaTypeOrNull())
                )
                apiClient.uploadItem(filename, mimetype, datapodId, filePart)
            }
        } catch (e: Exception) {
            Log.e("ItemRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }

        return Resource.Success(response)
    }

    suspend fun deleteItem(
        id: Int
    ): Resource<ItemResponse> {
        val response = try {
            withTimeout(5_000) {
                apiClient.deleteItem(id)
            }
        } catch (e: Exception) {
            Log.e("ItemRepository", e.message ?: "No exception message available")
            return Resource.Error("An unknown error occured")
        }

        return Resource.Success(response)
    }


}