package com.ramza.kantinkampus.data.repository

import android.os.Handler
import android.os.Looper
import com.google.firebase.firestore.FirebaseFirestore
import com.ramza.kantinkampus.KantinKampusApp
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.data.model.Order
import com.ramza.kantinkampus.utils.FirebaseConfigUtils
import com.ramza.kantinkampus.utils.NetworkUtils
import com.ramza.kantinkampus.utils.Resource
import java.util.concurrent.atomic.AtomicBoolean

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
        val appContext = KantinKampusApp.instance
        if (!NetworkUtils.isNetworkAvailable(appContext)) {
            callback(Resource.Error(appContext.getString(R.string.error_no_internet)))
            return
        }

        val finalOrderId = if (order.orderId.isEmpty()) {
            "KK${System.currentTimeMillis().toString().takeLast(6)}"
        } else order.orderId

        val finalOrder = order.copy(
            orderId = finalOrderId,
            createdAt = System.currentTimeMillis()
        )

        val firestore = getFirestore()
        if (firestore != null && !FirebaseConfigUtils.isDummyFirebaseConfig()) {
            val isCompleted = AtomicBoolean(false)
            val handler = Handler(Looper.getMainLooper())
            val timeoutRunnable = Runnable {
                if (isCompleted.compareAndSet(false, true)) {
                    callback(Resource.Error(appContext.getString(R.string.error_order_timeout)))
                }
            }
            handler.postDelayed(timeoutRunnable, 10_000L)

            firestore.collection("orders").document(finalOrder.orderId).set(finalOrder)
                .addOnSuccessListener {
                    if (isCompleted.compareAndSet(false, true)) {
                        handler.removeCallbacks(timeoutRunnable)
                        saveOrderLocally(finalOrder)
                        callback(Resource.Success(finalOrder))
                    }
                }
                .addOnFailureListener { e ->
                    if (isCompleted.compareAndSet(false, true)) {
                        handler.removeCallbacks(timeoutRunnable)
                        callback(
                            Resource.Error(
                                e.localizedMessage ?: appContext.getString(R.string.error_create_order_failed)
                            )
                        )
                    }
                }
        } else {
            saveOrderLocally(finalOrder)
            callback(Resource.Success(finalOrder))
        }
    }

    private fun saveOrderLocally(order: Order) {
        val orders = prefHelper.getOrders()
        orders.add(0, order)
        prefHelper.saveOrders(orders)
    }

    fun getOrders(userId: String, isAdmin: Boolean, callback: (Resource<List<Order>>) -> Unit) {
        val firestore = getFirestore()
        if (firestore != null && !FirebaseConfigUtils.isDummyFirebaseConfig()) {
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
            if (firestore != null && !FirebaseConfigUtils.isDummyFirebaseConfig()) {
                firestore.collection("orders").document(orderId).update("status", newStatus)
                    .addOnSuccessListener { callback(Resource.Success(true)) }
                    .addOnFailureListener { e ->
                        callback(Resource.Error(e.localizedMessage ?: "Gagal memperbarui status"))
                    }
            } else {
                callback(Resource.Success(true))
            }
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
