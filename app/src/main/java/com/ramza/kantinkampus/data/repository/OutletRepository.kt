package com.ramza.kantinkampus.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.ramza.kantinkampus.KantinKampusApp
import com.ramza.kantinkampus.data.model.Outlet
import com.ramza.kantinkampus.utils.FirebaseConfigUtils
import com.ramza.kantinkampus.utils.Resource
import com.ramza.kantinkampus.utils.SeedData

class OutletRepository {

    private fun getFirestore(): FirebaseFirestore? {
        return try {
            if (KantinKampusApp.isFirebaseAvailable) FirebaseFirestore.getInstance() else null
        } catch (e: Exception) {
            null
        }
    }

    fun getOutlets(callback: (Resource<List<Outlet>>) -> Unit) {
        val firestore = getFirestore()
        if (firestore != null && !FirebaseConfigUtils.isDummyFirebaseConfig()) {
            firestore.collection("outlets").get()
                .addOnSuccessListener { snapshot ->
                    val list = snapshot.documents.mapNotNull { it.toObject(Outlet::class.java) }
                    if (list.isEmpty()) {
                        callback(Resource.Success(SeedData.outlets))
                    } else {
                        callback(Resource.Success(list))
                    }
                }
                .addOnFailureListener {
                    callback(Resource.Success(SeedData.outlets))
                }
        } else {
            callback(Resource.Success(SeedData.outlets))
        }
    }
}
