package com.ramza.kantinkampus.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.ramza.kantinkampus.data.model.Outlet
import com.ramza.kantinkampus.data.repository.OutletRepository
import com.ramza.kantinkampus.utils.Resource

class OutletViewModel(private val repository: OutletRepository = OutletRepository()) : ViewModel() {

    private val _outletsState = MutableLiveData<Resource<List<Outlet>>>()
    val outletsState: LiveData<Resource<List<Outlet>>> = _outletsState

    fun loadOutlets() {
        _outletsState.value = Resource.Loading()
        repository.getOutlets { result ->
            _outletsState.postValue(result)
        }
    }
}
