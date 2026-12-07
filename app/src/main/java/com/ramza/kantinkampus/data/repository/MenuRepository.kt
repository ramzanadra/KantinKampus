package com.ramza.kantinkampus.data.repository

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.ramza.kantinkampus.KantinKampusApp
import com.ramza.kantinkampus.data.model.MenuItem
import com.ramza.kantinkampus.utils.FirebaseConfigUtils
import com.ramza.kantinkampus.utils.Resource
import java.util.UUID

class MenuRepository {

    private val prefHelper = KantinKampusApp.prefHelper

    private fun getFirestore(): FirebaseFirestore? {
        return try {
            if (KantinKampusApp.isFirebaseAvailable) FirebaseFirestore.getInstance() else null
        } catch (e: Exception) {
            null
        }
    }

    private fun getStorage(): FirebaseStorage? {
        return try {
            if (KantinKampusApp.isFirebaseAvailable) FirebaseStorage.getInstance() else null
        } catch (e: Exception) {
            null
        }
    }

    fun getMenus(
        category: String? = null,
        searchQuery: String? = null,
        minPrice: Double? = null,
        maxPrice: Double? = null,
        sortBy: String? = null,
        callback: (Resource<List<MenuItem>>) -> Unit
    ) {
        val firestore = getFirestore()
        if (firestore != null && !FirebaseConfigUtils.isDummyFirebaseConfig()) {
            firestore.collection("menus").get()
                .addOnSuccessListener { snapshot ->
                    var list = snapshot.documents.mapNotNull { it.toObject(MenuItem::class.java) }
                    if (list.isEmpty()) {
                        list = prefHelper.getMenus()
                    } else {
                        prefHelper.saveMenus(list)
                    }
                    callback(Resource.Success(applyFilters(list, category, searchQuery, minPrice, maxPrice, sortBy)))
                }
                .addOnFailureListener {
                    val localList = prefHelper.getMenus()
                    callback(Resource.Success(applyFilters(localList, category, searchQuery, minPrice, maxPrice, sortBy)))
                }
        } else {
            val localList = prefHelper.getMenus()
            callback(Resource.Success(applyFilters(localList, category, searchQuery, minPrice, maxPrice, sortBy)))
        }
    }

    fun getMenuById(menuId: String, callback: (Resource<MenuItem>) -> Unit) {
        val firestore = getFirestore()
        if (firestore != null && !FirebaseConfigUtils.isDummyFirebaseConfig()) {
            firestore.collection("menus").document(menuId).get()
                .addOnSuccessListener { doc ->
                    val item = doc.toObject(MenuItem::class.java)
                    if (item != null) {
                        callback(Resource.Success(item))
                    } else {
                        val localItem = prefHelper.getMenus().find { it.menuId == menuId }
                        if (localItem != null) callback(Resource.Success(localItem))
                        else callback(Resource.Error("Menu tidak ditemukan"))
                    }
                }
                .addOnFailureListener {
                    val localItem = prefHelper.getMenus().find { it.menuId == menuId }
                    if (localItem != null) callback(Resource.Success(localItem))
                    else callback(Resource.Error("Menu tidak ditemukan"))
                }
        } else {
            val localItem = prefHelper.getMenus().find { it.menuId == menuId }
            if (localItem != null) callback(Resource.Success(localItem))
            else callback(Resource.Error("Menu tidak ditemukan"))
        }
    }

    fun saveMenu(menuItem: MenuItem, callback: (Resource<MenuItem>) -> Unit) {
        val isNew = menuItem.menuId.isEmpty()
        val finalItem = if (isNew) {
            menuItem.copy(
                menuId = "menu_${UUID.randomUUID().toString().take(8)}",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        } else {
            menuItem.copy(updatedAt = System.currentTimeMillis())
        }

        // Save locally
        val list = prefHelper.getMenus()
        val index = list.indexOfFirst { it.menuId == finalItem.menuId }
        if (index >= 0) {
            list[index] = finalItem
        } else {
            list.add(0, finalItem)
        }
        prefHelper.saveMenus(list)

        // Save to Firestore
        val firestore = getFirestore()
        if (firestore != null && !FirebaseConfigUtils.isDummyFirebaseConfig()) {
            firestore.collection("menus").document(finalItem.menuId).set(finalItem)
                .addOnSuccessListener {
                    callback(Resource.Success(finalItem))
                }
                .addOnFailureListener { e ->
                    callback(Resource.Error(e.localizedMessage ?: "Gagal menyimpan menu ke server"))
                }
        } else {
            callback(Resource.Success(finalItem))
        }
    }

    fun deleteMenu(menuId: String, callback: (Resource<Boolean>) -> Unit) {
        val firestore = getFirestore()
        if (firestore != null && !FirebaseConfigUtils.isDummyFirebaseConfig()) {
            firestore.collection("menus").document(menuId).delete()
                .addOnSuccessListener {
                    val list = prefHelper.getMenus()
                    list.removeAll { it.menuId == menuId }
                    prefHelper.saveMenus(list)
                    callback(Resource.Success(true))
                }
                .addOnFailureListener { e ->
                    callback(Resource.Error(e.localizedMessage ?: "Gagal menghapus menu"))
                }
        } else {
            val list = prefHelper.getMenus()
            list.removeAll { it.menuId == menuId }
            prefHelper.saveMenus(list)
            callback(Resource.Success(true))
        }
    }

    fun toggleAvailability(menuId: String, isAvailable: Boolean, callback: (Resource<Boolean>) -> Unit) {
        val list = prefHelper.getMenus()
        val index = list.indexOfFirst { it.menuId == menuId }
        if (index >= 0) {
            val updated = list[index].copy(available = isAvailable, updatedAt = System.currentTimeMillis())
            val firestore = getFirestore()
            if (firestore != null && !FirebaseConfigUtils.isDummyFirebaseConfig()) {
                firestore.collection("menus").document(menuId).update("available", isAvailable)
                    .addOnSuccessListener {
                        list[index] = updated
                        prefHelper.saveMenus(list)
                        callback(Resource.Success(true))
                    }
                    .addOnFailureListener { e ->
                        callback(Resource.Error(e.localizedMessage ?: "Gagal memperbarui ketersediaan menu"))
                    }
            } else {
                list[index] = updated
                prefHelper.saveMenus(list)
                callback(Resource.Success(true))
            }
        } else {
            callback(Resource.Error("Menu tidak ditemukan"))
        }
    }

    fun uploadImage(imageUri: Uri, callback: (Resource<String>) -> Unit) {
        val storage = getStorage()
        if (storage != null) {
            val ref = storage.reference.child("menus/${UUID.randomUUID()}.jpg")
            ref.putFile(imageUri)
                .addOnSuccessListener {
                    ref.downloadUrl.addOnSuccessListener { uri ->
                        callback(Resource.Success(uri.toString()))
                    }.addOnFailureListener {
                        callback(Resource.Success(imageUri.toString()))
                    }
                }
                .addOnFailureListener {
                    // Fallback to local URI
                    callback(Resource.Success(imageUri.toString()))
                }
        } else {
            callback(Resource.Success(imageUri.toString()))
        }
    }

    private fun applyFilters(
        items: List<MenuItem>,
        category: String?,
        searchQuery: String?,
        minPrice: Double?,
        maxPrice: Double?,
        sortBy: String?
    ): List<MenuItem> {
        var result = items

        if (!category.isNullOrEmpty() && category != MenuItem.CATEGORY_ALL) {
            result = result.filter { it.category.equals(category, ignoreCase = true) }
        }

        if (!searchQuery.isNullOrEmpty()) {
            val query = searchQuery.trim().lowercase()
            result = result.filter {
                it.name.lowercase().contains(query) ||
                it.description.lowercase().contains(query) ||
                it.outletName.lowercase().contains(query)
            }
        }

        if (minPrice != null && minPrice > 0) {
            result = result.filter { it.price >= minPrice }
        }

        if (maxPrice != null && maxPrice > 0) {
            result = result.filter { it.price <= maxPrice }
        }

        result = when (sortBy) {
            "CHEAPEST" -> result.sortedBy { it.price }
            "EXPENSIVE" -> result.sortedByDescending { it.price }
            "NAME_AZ" -> result.sortedBy { it.name }
            else -> result.sortedByDescending { it.updatedAt }
        }

        return result
    }
}
