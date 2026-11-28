package com.ramza.kantinkampus.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ramza.kantinkampus.data.model.CartItem
import com.ramza.kantinkampus.data.model.MenuItem
import com.ramza.kantinkampus.data.model.Order
import com.ramza.kantinkampus.data.model.User

class PreferenceHelper(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val PREF_NAME = "kantinkampus_preferences"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_DATA = "user_data"
        private const val KEY_CART_ITEMS = "cart_items"
        private const val KEY_MENUS_CACHE = "menus_cache"
        private const val KEY_ORDERS_CACHE = "orders_cache"
        private const val KEY_INITIALIZED = "is_data_initialized"
    }

    init {
        // Initialize default seed data if first launch
        if (!prefs.getBoolean(KEY_INITIALIZED, false)) {
            saveMenus(SeedData.initialMenus)
            prefs.edit().putBoolean(KEY_INITIALIZED, true).apply()
        }
    }

    // --- User Session ---
    fun setLoggedIn(isLoggedIn: Boolean) {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, isLoggedIn).apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    fun saveUser(user: User) {
        val json = gson.toJson(user)
        prefs.edit()
            .putString(KEY_USER_DATA, json)
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .apply()
    }

    fun getUser(): User? {
        val json = prefs.getString(KEY_USER_DATA, null) ?: return null
        return try {
            gson.fromJson(json, User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_IS_LOGGED_IN)
            .remove(KEY_USER_DATA)
            .apply()
    }

    // --- Cart Management ---
    fun saveCart(items: List<CartItem>) {
        val json = gson.toJson(items)
        prefs.edit().putString(KEY_CART_ITEMS, json).apply()
    }

    fun getCart(): MutableList<CartItem> {
        val json = prefs.getString(KEY_CART_ITEMS, null) ?: return mutableListOf()
        return try {
            val type = object : TypeToken<MutableList<CartItem>>() {}.type
            gson.fromJson(json, type) ?: mutableListOf()
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    fun clearCart() {
        prefs.edit().remove(KEY_CART_ITEMS).apply()
    }

    // --- Menus Cache (for offline & demo reliability) ---
    fun saveMenus(menus: List<MenuItem>) {
        val json = gson.toJson(menus)
        prefs.edit().putString(KEY_MENUS_CACHE, json).apply()
    }

    fun getMenus(): MutableList<MenuItem> {
        val json = prefs.getString(KEY_MENUS_CACHE, null)
        if (json.isNullOrEmpty()) {
            return SeedData.initialMenus.toMutableList()
        }
        return try {
            val type = object : TypeToken<MutableList<MenuItem>>() {}.type
            gson.fromJson(json, type) ?: SeedData.initialMenus.toMutableList()
        } catch (e: Exception) {
            SeedData.initialMenus.toMutableList()
        }
    }

    // --- Orders Cache ---
    fun saveOrders(orders: List<Order>) {
        val json = gson.toJson(orders)
        prefs.edit().putString(KEY_ORDERS_CACHE, json).apply()
    }

    fun getOrders(): MutableList<Order> {
        val json = prefs.getString(KEY_ORDERS_CACHE, null) ?: return mutableListOf()
        return try {
            val type = object : TypeToken<MutableList<Order>>() {}.type
            gson.fromJson(json, type) ?: mutableListOf()
        } catch (e: Exception) {
            mutableListOf()
        }
    }
}
