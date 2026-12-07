package com.ramza.kantinkampus.viewmodel

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.ramza.kantinkampus.data.model.MenuItem
import com.ramza.kantinkampus.data.repository.MenuRepository
import com.ramza.kantinkampus.utils.Resource

class MenuViewModel(private val repository: MenuRepository = MenuRepository()) : ViewModel() {

    private val _menusState = MutableLiveData<Resource<List<MenuItem>>>()
    val menusState: LiveData<Resource<List<MenuItem>>> = _menusState

    private val _popularMenusState = MutableLiveData<Resource<List<MenuItem>>>()
    val popularMenusState: LiveData<Resource<List<MenuItem>>> = _popularMenusState

    private val _detailMenuState = MutableLiveData<Resource<MenuItem>>()
    val detailMenuState: LiveData<Resource<MenuItem>> = _detailMenuState

    private val _saveMenuState = MutableLiveData<Resource<MenuItem>>()
    val saveMenuState: LiveData<Resource<MenuItem>> = _saveMenuState

    private val _deleteMenuState = MutableLiveData<Resource<Boolean>>()
    val deleteMenuState: LiveData<Resource<Boolean>> = _deleteMenuState

    fun loadMenus(
        category: String? = null,
        searchQuery: String? = null,
        minPrice: Double? = null,
        maxPrice: Double? = null,
        sortBy: String? = null
    ) {
        _menusState.value = Resource.Loading()
        repository.getMenus(category, searchQuery, minPrice, maxPrice, sortBy) { result ->
            _menusState.postValue(result)
        }
    }

    fun loadPopularMenus() {
        _popularMenusState.value = Resource.Loading()
        repository.getMenus(null, null, null, null, null) { result ->
            if (result is Resource.Success && result.data != null) {
                _popularMenusState.postValue(Resource.Success(result.data.take(5)))
            } else {
                _popularMenusState.postValue(result)
            }
        }
    }

    fun loadMenuById(menuId: String) {
        _detailMenuState.value = Resource.Loading()
        repository.getMenuById(menuId) { result ->
            _detailMenuState.postValue(result)
        }
    }

    fun saveMenu(menuItem: MenuItem) {
        _saveMenuState.value = Resource.Loading()
        repository.saveMenu(menuItem) { result ->
            _saveMenuState.postValue(result)
        }
    }

    fun deleteMenu(menuId: String) {
        _deleteMenuState.value = Resource.Loading()
        repository.deleteMenu(menuId) { result ->
            _deleteMenuState.postValue(result)
        }
    }

    fun toggleAvailability(menuId: String, isAvailable: Boolean, onDone: (Resource<Boolean>) -> Unit) {
        repository.toggleAvailability(menuId, isAvailable) { result ->
            onDone(result)
        }
    }

    fun uploadImage(imageUri: Uri, callback: (String) -> Unit) {
        repository.uploadImage(imageUri) { res ->
            if (res is Resource.Success && res.data != null) {
                callback(res.data)
            } else {
                callback(imageUri.toString())
            }
        }
    }
}
