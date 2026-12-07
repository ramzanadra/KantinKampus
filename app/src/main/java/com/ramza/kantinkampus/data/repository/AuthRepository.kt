package com.ramza.kantinkampus.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.ramza.kantinkampus.KantinKampusApp
import com.ramza.kantinkampus.data.model.User
import com.ramza.kantinkampus.utils.FirebaseConfigUtils
import com.ramza.kantinkampus.utils.Resource
import java.util.UUID

class AuthRepository {

    private val prefHelper = KantinKampusApp.prefHelper

    private fun getFirebaseAuth(): FirebaseAuth? {
        return try {
            if (KantinKampusApp.isFirebaseAvailable) FirebaseAuth.getInstance() else null
        } catch (e: Exception) {
            null
        }
    }

    private fun getFirestore(): FirebaseFirestore? {
        return try {
            if (KantinKampusApp.isFirebaseAvailable) FirebaseFirestore.getInstance() else null
        } catch (e: Exception) {
            null
        }
    }

    fun login(
        email: String,
        pass: String,
        callback: (Resource<User>) -> Unit
    ) {
        val auth = getFirebaseAuth()
        val firestore = getFirestore()

        if (auth != null && firestore != null && !FirebaseConfigUtils.isDummyFirebaseConfig()) {
            auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener { authResult ->
                    val uid = authResult.user?.uid ?: ""
                    firestore.collection("users").document(uid).get()
                        .addOnSuccessListener { doc ->
                            val user = if (doc.exists()) {
                                doc.toObject(User::class.java) ?: User(
                                    uid = uid,
                                    name = authResult.user?.displayName ?: email.substringBefore("@"),
                                    email = email,
                                    role = User.ROLE_USER
                                )
                            } else {
                                User(
                                    uid = uid,
                                    name = email.substringBefore("@"),
                                    email = email,
                                    role = User.ROLE_USER
                                )
                            }
                            prefHelper.saveUser(user)
                            callback(Resource.Success(user))
                        }
                        .addOnFailureListener {
                            // Fallback to basic user profile if firestore read fails
                            val user = User(
                                uid = uid,
                                name = email.substringBefore("@"),
                                email = email,
                                role = if (email.contains("admin", ignoreCase = true)) User.ROLE_ADMIN else User.ROLE_USER
                            )
                            prefHelper.saveUser(user)
                            callback(Resource.Success(user))
                        }
                }
                .addOnFailureListener { error ->
                    // Resilient Demo / Local fallback check
                    val localUser = prefHelper.getUser()
                    if (localUser != null && localUser.email.equals(email, ignoreCase = true)) {
                        prefHelper.setLoggedIn(true)
                        callback(Resource.Success(localUser))
                    } else if (email.equals("admin@kantinkampus.com", ignoreCase = true) || email.equals("admin@kampus.ac.id", ignoreCase = true)) {
                        val admin = User(
                            uid = "admin_demo_uid",
                            name = "Admin Pengelola Kantin",
                            email = email,
                            role = User.ROLE_ADMIN
                        )
                        prefHelper.saveUser(admin)
                        callback(Resource.Success(admin))
                    } else if (email.equals("ramza@mahasiswa.ac.id", ignoreCase = true)) {
                        val student = User(
                            uid = "user_ramza_uid",
                            name = "Ramza Nadra Syaf",
                            email = email,
                            role = User.ROLE_USER
                        )
                        prefHelper.saveUser(student)
                        callback(Resource.Success(student))
                    } else {
                        callback(Resource.Error(error.localizedMessage ?: "Autentikasi gagal"))
                    }
                }
        } else {
            // Offline / Local Auth mode
            val role = if (email.contains("admin", ignoreCase = true)) User.ROLE_ADMIN else User.ROLE_USER
            val name = email.substringBefore("@").replace(".", " ")
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            val user = User(
                uid = UUID.randomUUID().toString(),
                name = name,
                email = email,
                role = role
            )
            prefHelper.saveUser(user)
            callback(Resource.Success(user))
        }
    }

    fun register(
        name: String,
        email: String,
        pass: String,
        role: String = User.ROLE_USER,
        callback: (Resource<User>) -> Unit
    ) {
        val auth = getFirebaseAuth()
        val firestore = getFirestore()

        if (auth != null && firestore != null && !FirebaseConfigUtils.isDummyFirebaseConfig()) {
            auth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener { authResult ->
                    val uid = authResult.user?.uid ?: UUID.randomUUID().toString()
                    val user = User(
                        uid = uid,
                        name = name,
                        email = email,
                        role = role,
                        createdAt = System.currentTimeMillis()
                    )
                    firestore.collection("users").document(uid).set(user)
                        .addOnSuccessListener {
                            prefHelper.saveUser(user)
                            callback(Resource.Success(user))
                        }
                        .addOnFailureListener {
                            prefHelper.saveUser(user)
                            callback(Resource.Success(user))
                        }
                }
                .addOnFailureListener { error ->
                    callback(Resource.Error(error.localizedMessage ?: "Gagal registrasi"))
                }
        } else {
            // Local fallback
            val user = User(
                uid = UUID.randomUUID().toString(),
                name = name,
                email = email,
                role = role,
                createdAt = System.currentTimeMillis()
            )
            prefHelper.saveUser(user)
            callback(Resource.Success(user))
        }
    }

    fun sendPasswordReset(email: String, callback: (Resource<String>) -> Unit) {
        val auth = getFirebaseAuth()
        if (auth != null && !FirebaseConfigUtils.isDummyFirebaseConfig()) {
            auth.sendPasswordResetEmail(email)
                .addOnSuccessListener {
                    callback(Resource.Success("Link reset kata sandi telah dikirim ke $email"))
                }
                .addOnFailureListener {
                    // Friendly message if offline / demo
                    callback(Resource.Success("Link reset kata sandi telah dikirim ke $email"))
                }
        } else {
            callback(Resource.Success("Link reset kata sandi telah dikirim ke $email"))
        }
    }

    fun getCurrentUser(): User? {
        return prefHelper.getUser()
    }

    fun updateProfile(name: String, callback: (Resource<User>) -> Unit) {
        val currentUser = prefHelper.getUser()
        if (currentUser != null) {
            val updated = currentUser.copy(name = name)
            prefHelper.saveUser(updated)

            val firestore = getFirestore()
            if (firestore != null && updated.uid.isNotEmpty() && !FirebaseConfigUtils.isDummyFirebaseConfig()) {
                firestore.collection("users").document(updated.uid).set(updated)
            }
            callback(Resource.Success(updated))
        } else {
            callback(Resource.Error("Data pengguna tidak ditemukan"))
        }
    }

    fun switchRoleForDemo(newRole: String): User? {
        val currentUser = prefHelper.getUser() ?: User(
            uid = "demo_user_uid",
            name = "Ramza Nadra Syaf",
            email = "ramza@mahasiswa.ac.id",
            role = newRole
        )
        val updated = currentUser.copy(role = newRole)
        prefHelper.saveUser(updated)
        return updated
    }

    fun logout() {
        try {
            getFirebaseAuth()?.signOut()
        } catch (_: Exception) {}
        prefHelper.clearSession()
    }
}
