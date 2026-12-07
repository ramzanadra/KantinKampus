package com.ramza.kantinkampus.data.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.ramza.kantinkampus.KantinKampusApp
import com.ramza.kantinkampus.data.model.CartItem
import com.ramza.kantinkampus.data.model.MenuItem

class CartRepository {

    private val prefHelper = KantinKampusApp.prefHelper

    companion object {
        private val sharedCartItems = MutableLiveData<List<CartItem>>()
        private var isInitialized = false
    }

    val cartItems: LiveData<List<CartItem>> = sharedCartItems

    init {
        if (!isInitialized) {
            sharedCartItems.value = prefHelper.getCart()
            isInitialized = true
        }
    }

    fun addToCart(menu: MenuItem, quantity: Int = 1) {
        val current = prefHelper.getCart()
        val index = current.indexOfFirst { it.menu.menuId == menu.menuId }
        if (index >= 0) {
            current[index].quantity += quantity
        } else {
            current.add(CartItem(menu = menu, quantity = quantity))
        }
        prefHelper.saveCart(current)
        sharedCartItems.value = current
    }

    fun updateQuantity(menuId: String, newQuantity: Int) {
        val current = prefHelper.getCart()
        val index = current.indexOfFirst { it.menu.menuId == menuId }
        if (index >= 0) {
            if (newQuantity <= 0) {
                current.removeAt(index)
            } else {
                current[index].quantity = newQuantity
            }
            prefHelper.saveCart(current)
            sharedCartItems.value = current
        }
    }

    fun removeFromCart(menuId: String) {
        val current = prefHelper.getCart()
        current.removeAll { it.menu.menuId == menuId }
        prefHelper.saveCart(current)
        sharedCartItems.value = current
    }

    fun clearCart() {
        prefHelper.clearCart()
        sharedCartItems.value = emptyList()
    }

    fun getTotal(): Double {
        return sharedCartItems.value?.sumOf { it.subtotal } ?: 0.0
    }
}
