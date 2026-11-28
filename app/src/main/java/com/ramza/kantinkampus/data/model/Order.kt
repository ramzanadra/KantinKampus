package com.ramza.kantinkampus.data.model

data class Order(
    val orderId: String = "",
    val userId: String = "",
    val userName: String = "",
    val items: List<OrderItem> = emptyList(),
    val totalPrice: Double = 0.0,
    val paymentMethod: String = PAYMENT_CASH,
    val note: String = "",
    val status: String = STATUS_MENUNGGU,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val PAYMENT_CASH = "Tunai di Kantin"

        const val STATUS_MENUNGGU = "MENUNGGU"
        const val STATUS_DIPROSES = "DIPROSES"
        const val STATUS_SIAP = "SIAP DIAMBIL"
        const val STATUS_SELESAI = "SELESAI"
        const val STATUS_DIBATALKAN = "DIBATALKAN"

        val ALL_STATUSES = listOf(
            STATUS_MENUNGGU,
            STATUS_DIPROSES,
            STATUS_SIAP,
            STATUS_SELESAI,
            STATUS_DIBATALKAN
        )
    }
}
