package com.ramza.kantinkampus.data.model

data class MenuItem(
    val menuId: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val category: String = CATEGORY_MAKANAN,
    val imageUrl: String = "",
    val outletId: String = "",
    val outletName: String = "",
    val available: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val CATEGORY_ALL = "Semua"
        const val CATEGORY_MAKANAN = "Makanan"
        const val CATEGORY_MINUMAN = "Minuman"
        const val CATEGORY_SNACK = "Camilan"
        const val CATEGORY_PAKET = "Paket Hemat"

        val ALL_CATEGORIES = listOf(
            CATEGORY_ALL,
            CATEGORY_MAKANAN,
            CATEGORY_MINUMAN,
            CATEGORY_SNACK,
            CATEGORY_PAKET
        )
    }
}
