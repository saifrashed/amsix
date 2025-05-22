package com.hva.amsix.data.api

import com.hva.amsix.data.model.request.authentication.LoginRequest
import com.hva.amsix.data.model.request.authentication.RegisterRequest
import com.hva.amsix.data.model.request.datapod.AddDatapodMemberRequest
import com.hva.amsix.data.model.request.datapod.CreateDatapodRequest
import com.hva.amsix.data.model.request.datapod.DeleteDatapodUserRequest
import com.hva.amsix.data.model.request.datapod.UpdateDatapodUserRequest
import com.hva.amsix.data.model.request.user.EditUserRequest
import com.hva.amsix.data.model.response.authentication.LoginResponse
import com.hva.amsix.data.model.response.authentication.RegisterResponse
import com.hva.amsix.data.model.response.authentication.UserResponse
import com.hva.amsix.data.model.response.datapod.*
import com.hva.amsix.data.model.response.item.ItemResponse
import com.hva.amsix.data.model.response.role.RoleResponse
import com.hva.amsix.data.model.response.user.EditUserResponse
import okhttp3.MultipartBody
import retrofit2.http.*

interface ApiService {
    // Auth
    @POST("/auth/login")
    suspend fun login(
        @Body loginRequest: LoginRequest,
    ): LoginResponse

    @POST("/auth/register")
    suspend fun register(
        @Body registerRequest: RegisterRequest,
    ): RegisterResponse

    // User
    @GET("/user/get-user")
    suspend fun getUser(): UserResponse

    @GET("/user/get-user-by-email/{email}")
    suspend fun getUserByEmail(@Path("email") email: String): UserResponse

    @POST("/user/edit-user")
    suspend fun editUser(
        @Body editUserRequest: EditUserRequest,
    ): EditUserResponse

    @Multipart
    @POST("/user/upload-profile-picture/")
    suspend fun uploadProfilePicture(
        @Part filePart: MultipartBody.Part
    ): UserResponse

    // Datapod
    @POST("/datapod/create-datapod")
    suspend fun createDatapod(@Body body: CreateDatapodRequest): DatapodResponse

    @GET("/datapod/get-one-datapod/{id}")
    suspend fun getOneDatapod(@Path("id") id: Int): OneDatapodResponse

    @GET("/datapod/get-my-datapods")
    suspend fun getMyDatapods(): List<DatapodResponse>

    @GET("/datapod/get-shared-datapods")
    suspend fun getSharedDatapods(): List<DatapodResponse>

    @GET("/datapod/search-my-datapods")
    suspend fun searchMyDatapods(@Query("query") query: String): List<DatapodResponse>

    @GET("/datapod/search-shared-datapods")
    suspend fun searchSharedDatapods(@Query("query") query: String): List<DatapodResponse>

    @POST("/datapod/add-user/{datapodId}")
    suspend fun addUser(
        @Path("datapodId") datapodId: Int,
        @Body body: AddDatapodMemberRequest
    ): AddDatapodUserResponse

    @GET("/datapod/get-users/{datapodId}")
    suspend fun getUsers(@Path("datapodId") datapodId: Int): List<DatapodUserResponse>

    @PUT("/datapod/update-user/{datapodId}")
    suspend fun updateUser(
        @Path("datapodId") datapodId: Int,
        @Body updateDatapodUserRequest: UpdateDatapodUserRequest
    ): UpdateDatapodUserResponse

    @HTTP(method = "DELETE", path = "/datapod/delete-user/{datapodId}", hasBody = true)
    suspend fun deleteUser(
        @Path("datapodId") datapodId: Int,
        @Body DeleteDatapodUserRequest: DeleteDatapodUserRequest
    ): UserResponse

    @GET("/role/get-roles")
    suspend fun getRoles(): List<RoleResponse>

    @Multipart
    @POST("/datapod/upload-background-photo/{datapodId}")
    suspend fun uploadBackgroundPhoto(
        @Path("datapodId") datapodId: Int,
        @Part filePart: MultipartBody.Part
    ): OneDatapodResponse

    // Items
    @GET("/item/get-items/{datapodId}")
    suspend fun getItems(@Path("datapodId") datapodId: Int): List<ItemResponse>

    @Multipart
    @POST("/item/upload-item")
    suspend fun uploadItem(
        @Query("filename") filename: String,
        @Query("mimetype") mimeType: String,
        @Query("datapodId") datapodId: Int,
        @Part filePart: MultipartBody.Part
    ): ItemResponse

    @DELETE("/item/delete-item/{id}")
    suspend fun deleteItem(@Path("id") id: Int): ItemResponse
}