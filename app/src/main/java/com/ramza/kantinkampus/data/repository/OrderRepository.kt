package com.ramza.kantinkampus.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.ramza.kantinkampus.KantinKampusApp
import com.ramza.kantinkampus.data.model.Order
import com.ramza.kantinkampus.utils.Resource
import java.util.UUID

class OrderRepository {

    private val prefHelper = KantinKampusApp.prefHelper

    private fun getFirestore(): FirebaseFirestore? {
        return try {
            if (KantinKampusApp.isFirebaseAvailable) FirebaseFirestore.getInstance() else null
        } catch (e: Exception) {
            null
        }
    }

    fun createOrder(order: Order, callback: (Resource<Order>) -> Unit) {
        val finalOrderId = if (order.orderId.isEmpty()) {
            "KK${System.currentTimeMillis().toString().takeLast(6)}"
        } else order.orderId

        val finalOrder = order.copy(
            orderId = finalOrderId,
            createdAt = System.currentTimeMillis()
        )

        // Save locally
        val orders = prefHelper.getOrders()
        orders.add(0, finalOrder)
        prefHelper.saveOrders(orders)
        prefHelper.clearCart()

        // Save to Firestore
        val firestore = getFirestore()
        if (firestore != null) {
            firestore.collection("orders").document(finalOrder.orderId).set(finalOrder)
                .addOnSuccessListener {
                    callback(Resource.Success(finalOrder))
                }
                .addOnFailureListener {
                    // Local saved is sufficient for resilient demo
                    callback(Resource.Success(finalOrder))
                }
        } else {
            callback(Resource.Success(finalOrder))
        }
    }

    fun getOrders(userId: String, isAdmin: Boolean, callback: (Resource<List<Order>>) -> Unit) {
        val firestore = getFirestore()
        if (firestore != null) {
            val query = if (isAdmin) {
                firestore.collection("orders")
            } else {
                firestore.collection("orders").whereEqualTo("userId", userId)
            }

            query.get()
                .addOnSuccessListener { snapshot ->
                    var list = snapshot.documents.mapNotNull { it.toObject(Order::class.java) }
                    if (list.isEmpty()) {
                        list = filterLocalOrders(userId, isAdmin)
                    } else {
                        prefHelper.saveOrders(list)
                    }
                    callback(Resource.Success(list.sortedByDescending { it.createdAt }))
                }
                .addOnFailureListener {
                    val list = filterLocalOrders(userId, isAdmin)
                    callback(Resource.Success(list.sortedByDescending { it.createdAt }))
                }
        } else {
            val list = filterLocalOrders(userId, isAdmin)
            callback(Resource.Success(list.sortedByDescending { it.createdAt }))
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String, callback: (Resource<Boolean>) -> Unit) {
        val orders = prefHelper.getOrders()
        val index = orders.indexOfFirst { it.orderId == orderId }
        if (index >= 0) {
            orders[index] = orders[index].copy(status = newStatus)
            prefHelper.saveOrders(orders)

            val firestore = getFirestore()
            if (firestore != null) {
                firestore.collection("orders").document(orderId).update("status", newStatus)
            }
            callback(Resource.Success(true))
        } else {
            callback(Resource.Error("Pesanan tidak ditemukan"))
        }
    }

    private fun filterLocalOrders(userId: String, isAdmin: Boolean): List<Order> {
        val all = prefHelper.getOrders()
        return if (isAdmin) {
            all
        } else {
            all.filter { it.userId == userId || it.userId.isEmpty() }
        }
    }
}
