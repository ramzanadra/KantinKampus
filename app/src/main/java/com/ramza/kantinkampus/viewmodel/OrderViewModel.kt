package com.ramza.kantinkampus.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.ramza.kantinkampus.data.model.Order
import com.ramza.kantinkampus.data.repository.OrderRepository
import com.ramza.kantinkampus.utils.Resource

class OrderViewModel(private val repository: OrderRepository = OrderRepository()) : ViewModel() {

    private val _ordersState = MutableLiveData<Resource<List<Order>>>()
    val ordersState: LiveData<Resource<List<Order>>> = _ordersState

    private val _createOrderState = MutableLiveData<Resource<Order>?>()
    val createOrderState: LiveData<Resource<Order>?> = _createOrderState

    private val _updateStatusState = MutableLiveData<Resource<Boolean>>()
    val updateStatusState: LiveData<Resource<Boolean>> = _updateStatusState

    fun loadOrders(userId: String, isAdmin: Boolean) {
        _ordersState.value = Resource.Loading()
        repository.getOrders(userId, isAdmin) { result ->
            _ordersState.postValue(result)
        }
    }

    fun createOrder(order: Order) {
        if (_createOrderState.value is Resource.Loading) return
        _createOrderState.value = Resource.Loading()
        repository.createOrder(order) { result ->
            _createOrderState.postValue(result)
        }
    }

    fun clearCreateOrderState() {
        _createOrderState.value = null
    }

    fun updateStatus(orderId: String, newStatus: String, onDone: (Resource<Boolean>) -> Unit) {
        if (_updateStatusState.value is Resource.Loading) return
        _updateStatusState.value = Resource.Loading()
        repository.updateOrderStatus(orderId, newStatus) { result ->
            _updateStatusState.postValue(result)
            onDone(result)
        }
    }
}
