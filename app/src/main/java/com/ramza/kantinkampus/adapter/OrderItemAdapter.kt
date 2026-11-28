package com.ramza.kantinkampus.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ramza.kantinkampus.data.model.OrderItem
import com.ramza.kantinkampus.databinding.ItemOrderDetailProductBinding
import com.ramza.kantinkampus.utils.CurrencyUtils

class OrderItemAdapter(
    private val items: List<OrderItem>
) : RecyclerView.Adapter<OrderItemAdapter.OrderItemViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderItemViewHolder {
        val binding = ItemOrderDetailProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderItemViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class OrderItemViewHolder(private val binding: ItemOrderDetailProductBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: OrderItem) {
            binding.tvProductName.text = item.menuName
            binding.tvProductQtyPrice.text = "${item.quantity} x ${CurrencyUtils.formatRupiah(item.priceAtOrder)}"
            binding.tvProductSubtotal.text = CurrencyUtils.formatRupiah(item.subtotal)
        }
    }
}
