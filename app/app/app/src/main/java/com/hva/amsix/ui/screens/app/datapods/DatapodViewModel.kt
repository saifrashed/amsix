package com.hva.amsix.ui.screens.app.datapods

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.hva.amsix.data.api.util.Resource
import com.hva.amsix.data.model.response.datapod.DatapodResponse
import com.hva.amsix.data.model.response.datapod.DatapodUserResponse
import com.hva.amsix.data.model.response.datapod.OneDatapodResponse
import com.hva.amsix.data.model.response.item.ItemResponse
import com.hva.amsix.data.model.response.role.RoleResponse
import com.hva.amsix.data.repository.DatapodRepository
import com.hva.amsix.data.repository.ItemRepository
import kotlinx.coroutines.launch
import java.io.File
import java.util.*

/**
 * View model for Datapod
 */
class DatapodViewModel(application: Application) : AndroidViewModel(application) {
    private val datapodRepository = DatapodRepository(application)
    private val itemRepository = ItemRepository(application)


    /**
     * Live data for create Datapod
     */
    val createdDatapodResource: LiveData<Resource<DatapodResponse>>
        get() = _createdDatapodResource

    fun emptyCreatedDatapodResource(){
        _createdDatapodResource.value = Resource.Empty()
    }

    private val _createdDatapodResource: MutableLiveData<Resource<DatapodResponse>> =
        MutableLiveData(Resource.Empty())

    /**
     * Live data for datapod
     */
    val datapodResource: LiveData<Resource<OneDatapodResponse>>
        get() = _datapodResource

    private val _datapodResource: MutableLiveData<Resource<OneDatapodResponse>> =
        MutableLiveData(Resource.Empty())

    /**
     * Live data for "My Datapods"
     */
    val datapodsResource: LiveData<Resource<List<DatapodResponse>>>
        get() = _datapodsResource

    private val _datapodsResource: MutableLiveData<Resource<List<DatapodResponse>>> =
        MutableLiveData(Resource.Empty())

    /**
     * Live data for "Shared Datapods"
     */
    val sharedDatapodsResource: LiveData<Resource<List<DatapodResponse>>>
        get() = _sharedDatapodsResource

    private val _sharedDatapodsResource: MutableLiveData<Resource<List<DatapodResponse>>> =
        MutableLiveData(Resource.Empty())


    /**
     * Live data for datapod members
     */
    val datapodUsersResponseResource: LiveData<Resource<List<DatapodUserResponse>>>
        get() = _datapodUsersResponseResource

    private val _datapodUsersResponseResource: MutableLiveData<Resource<List<DatapodUserResponse>>> =
        MutableLiveData(Resource.Empty())


    /**
     * Live data for items
     */
    val itemsResource: LiveData<Resource<List<ItemResponse>>>
        get() = _itemsResource

    private val _itemsResource: MutableLiveData<Resource<List<ItemResponse>>> =
        MutableLiveData(Resource.Empty())


    /**
     * Live data for roles
     */
    val rolesResource: LiveData<Resource<List<RoleResponse>>>
        get() = _rolesResource

    private val _rolesResource: MutableLiveData<Resource<List<RoleResponse>>> =
        MutableLiveData(Resource.Empty())

    init {
        viewModelScope.launch {
            getRoles()
        }
    }

    /**
     * createDatapod
     * create a single datapod
     */
    fun createDatapod(title: String, description: String, userId: Int) {
        _createdDatapodResource.value = Resource.Loading()

        viewModelScope.launch {
            val result = datapodRepository.createDatapod(title, description, userId)
            _createdDatapodResource.value = result
        }
    }

    /**
     * getOneDatapod
     * Get a single datapod.
     */
    fun getOneDatapod(datapodId: Int) {
        _datapodResource.value = Resource.Loading()

        viewModelScope.launch {
            val result = datapodRepository.getOneDatapod(datapodId)
            _datapodResource.value = result
        }
    }

    /**
     * getMyDatapods
     * Get the logged users datapods for which he has owner role.
     */
    fun getMyDatapods() {
        _datapodsResource.value = Resource.Loading()

        viewModelScope.launch {
            val result = datapodRepository.getMyDatapods()
            _datapodsResource.value = result
        }
    }

    /**
     * getSharedDatapods
     * Get all the datapods in which the user has a role except owner.
     */
    fun getSharedDatapods() {
        _sharedDatapodsResource.value = Resource.Loading()

        viewModelScope.launch {
            val result = datapodRepository.getSharedDatapods()
            _sharedDatapodsResource.value = result
        }
    }

    /**
     * seachMyDatapods
     * Search the logged users datapods for which he has owner role by string query.
     */
    fun searchMyDatapods(query: String) {
        _datapodsResource.value = Resource.Loading()

        viewModelScope.launch {
            val result = datapodRepository.searchMyDatapods(query)
            _datapodsResource.value = result
        }
    }

    /**
     * searchSharedDatapods
     * Search all the datapods in which the user has a role except owner by string query.
     */
    fun searchSharedDatapods(query: String) {
        _sharedDatapodsResource.value = Resource.Loading()

        viewModelScope.launch {
            val result = datapodRepository.searchSharedDatapods(query)
            _sharedDatapodsResource.value = result
        }
    }


    /**
     * addUser
     * Add a user to a datapod.
     */
    fun addUser(datapodId: Int, email: String) {
        viewModelScope.launch {
            datapodRepository.addUser(datapodId, email)

            val newDatapodList = datapodRepository.getUsers(datapodId)
            _datapodUsersResponseResource.value = newDatapodList
        }
    }

    /**
     * getUsers
     * Gets all the users in a datapod.
     * Is used to see all members of a datapod.
     */
    fun getUsers(datapodId: Int) {
        _datapodUsersResponseResource.value = Resource.Loading()

        viewModelScope.launch {
            val result = datapodRepository.getUsers(datapodId)
            _datapodUsersResponseResource.value = result
        }
    }

    /**
     * updateUser
     * Update users in a datapod.
     * Is used to update a role of member.
     */
    fun updateUser(datapodId: Int, userId: Int, roleName: String, expirationDate: Date?) {
        viewModelScope.launch {
            datapodRepository.updateUser(datapodId, userId, roleName, expirationDate)

            val newDatapodList = datapodRepository.getUsers(datapodId)
            _datapodUsersResponseResource.value = newDatapodList
        }
    }

    /**
     * deleteUser
     * Delete user in a datapod.
     * Is used to delete a user.
     */
    fun deleteUser(datapodId: Int, userId: Int) {
        viewModelScope.launch {
            datapodRepository.deleteUser(datapodId, userId)

            val newDatapodList = datapodRepository.getUsers(datapodId)
            _datapodUsersResponseResource.value = newDatapodList
        }
    }


    fun getItems(datapodId: Int) {
        _itemsResource.value = Resource.Loading()

        viewModelScope.launch {
            itemRepository.getItems(datapodId)
            val result = itemRepository.getItems(datapodId)
            _itemsResource.value = result
        }
    }

    fun uploadItem(filename: String, mimetype: String, datapodId: Int, file: File) {
        _itemsResource.value = Resource.Loading()

        viewModelScope.launch {
            itemRepository.uploadItem(filename, mimetype, datapodId, file)
            val result = itemRepository.getItems(datapodId)
            _itemsResource.value = result
        }
    }

    fun deleteItem(id: Int, datapodId: Int) {
        _itemsResource.value = Resource.Loading()

        viewModelScope.launch {
            itemRepository.deleteItem(id)
            val result = itemRepository.getItems(datapodId)
            _itemsResource.value = result
        }
    }

    fun getRoles() {
        _rolesResource.value = Resource.Loading()

        viewModelScope.launch {
            val result = datapodRepository.getRoles()
            _rolesResource.value = result
        }
    }

    /**
     * uploadBackgroundPhoto
     * Upload background photo for datapod
     */
    fun uploadBackgroundPhoto(datapodId: Int, file: File) {
        _datapodResource.value = Resource.Loading()

        viewModelScope.launch {
            val currentDatapod = datapodRepository.getOneDatapod(datapodId).data?.datapodId

            if (currentDatapod != null) {
                datapodRepository.uploadBackgroundPhoto(datapodId, file)
                _datapodResource.value = datapodRepository.getOneDatapod(datapodId)
            }
        }
    }
}