package com.ramza.kantinkampus.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.data.model.Order
import com.ramza.kantinkampus.databinding.ItemOrderBinding
import com.ramza.kantinkampus.utils.CurrencyUtils
import com.ramza.kantinkampus.utils.DateUtils

class OrderAdapter(
    private var orders: List<Order>,
    private val onOrderClick: (Order) -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    fun updateData(newOrders: List<Order>) {
        this.orders = newOrders
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(orders[position])
    }

    override fun getItemCount(): Int = orders.size

    inner class OrderViewHolder(private val binding: ItemOrderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(order: Order) {
            val context = binding.root.context

            binding.tvOrderId.text = "${context.getString(R.string.order_id_prefix)}${order.orderId}"
            binding.tvOrderDate.text = DateUtils.formatDateTime(order.createdAt)
            binding.tvOrderStatus.text = order.status
            binding.tvOrderTotalPrice.text = CurrencyUtils.formatRupiah(order.totalPrice)

            // Items summary
            val summary = order.items.joinToString(", ") { "${it.menuName} (x${it.quantity})" }
            binding.tvOrderItemsSummary.text = summary.ifEmpty { "Pesanan Kantin" }

            // Status Badge Colors
            when (order.status) {
                Order.STATUS_MENUNGGU -> {
                    binding.tvOrderStatus.backgroundTintList =
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_menunggu_bg))
                    binding.tvOrderStatus.setTextColor(ContextCompat.getColor(context, R.color.status_menunggu_text))
                }
                Order.STATUS_DIPROSES -> {
                    binding.tvOrderStatus.backgroundTintList =
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_diproses_bg))
                    binding.tvOrderStatus.setTextColor(ContextCompat.getColor(context, R.color.status_diproses_text))
                }
                Order.STATUS_SIAP -> {
                    binding.tvOrderStatus.backgroundTintList =
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_siap_bg))
                    binding.tvOrderStatus.setTextColor(ContextCompat.getColor(context, R.color.status_siap_text))
                }
                Order.STATUS_SELESAI -> {
                    binding.tvOrderStatus.backgroundTintList =
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_selesai_bg))
                    binding.tvOrderStatus.setTextColor(ContextCompat.getColor(context, R.color.status_selesai_text))
                }
                Order.STATUS_DIBATALKAN -> {
                    binding.tvOrderStatus.backgroundTintList =
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_dibatalkan_bg))
                    binding.tvOrderStatus.setTextColor(ContextCompat.getColor(context, R.color.status_dibatalkan_text))
                }
                else -> {
                    binding.tvOrderStatus.backgroundTintList =
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.surface_variant))
                    binding.tvOrderStatus.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                }
            }

            binding.root.setOnClickListener { onOrderClick(order) }
        }
    }
}
