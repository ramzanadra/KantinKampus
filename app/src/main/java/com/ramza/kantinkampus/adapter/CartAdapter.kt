package com.ramza.kantinkampus.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.data.model.CartItem
import com.ramza.kantinkampus.databinding.ItemCartBinding
import com.ramza.kantinkampus.utils.CurrencyUtils

class CartAdapter(
    private var items: List<CartItem>,
    private val onQuantityChanged: (menuId: String, newQty: Int) -> Unit,
    private val onItemDeleted: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    fun updateData(newItems: List<CartItem>) {
        this.items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class CartViewHolder(private val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CartItem) {
            val context = binding.root.context

            binding.tvCartItemName.text = item.menu.name
            binding.tvCartItemPrice.text = CurrencyUtils.formatRupiah(item.menu.price)
            binding.tvQuantity.text = item.quantity.toString()
            binding.tvCartItemSubtotal.text = "Subtotal: ${CurrencyUtils.formatRupiah(item.subtotal)}"

            Glide.with(context)
                .load(item.menu.imageUrl)
                .placeholder(R.drawable.ic_canteen_logo)
                .error(R.drawable.ic_canteen_logo)
                .centerCrop()
                .into(binding.ivCartItemPhoto)

            binding.btnMinus.setOnClickListener {
                val newQty = item.quantity - 1
                if (newQty <= 0) {
                    onItemDeleted(item)
                } else {
                    onQuantityChanged(item.menu.menuId, newQty)
                }
            }

            binding.btnPlus.setOnClickListener {
                onQuantityChanged(item.menu.menuId, item.quantity + 1)
            }

            binding.btnDeleteCartItem.setOnClickListener {
                onItemDeleted(item)
            }
        }
    }
}
