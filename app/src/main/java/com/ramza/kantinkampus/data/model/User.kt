package com.ramza.kantinkampus.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = ROLE_USER,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val ROLE_USER = "USER"
        const val ROLE_ADMIN = "ADMIN"
    }

    val isAdmin: Boolean
        get() = role.equals(ROLE_ADMIN, ignoreCase = true)
}
