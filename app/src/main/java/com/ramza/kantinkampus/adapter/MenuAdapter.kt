package com.ramza.kantinkampus.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.data.model.MenuItem
import com.ramza.kantinkampus.databinding.ItemMenuBinding
import com.ramza.kantinkampus.utils.CurrencyUtils

class MenuAdapter(
    private val onItemClick: (MenuItem) -> Unit,
    private val onQuickAddClick: (MenuItem) -> Unit
) : ListAdapter<MenuItem, MenuAdapter.MenuViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<MenuItem>() {
            override fun areItemsTheSame(oldItem: MenuItem, newItem: MenuItem): Boolean {
                return oldItem.menuId == newItem.menuId
            }

            override fun areContentsTheSame(oldItem: MenuItem, newItem: MenuItem): Boolean {
                return oldItem == newItem
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val binding = ItemMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MenuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MenuViewHolder(private val binding: ItemMenuBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MenuItem) {
            val context = binding.root.context

            binding.tvMenuName.text = item.name
            binding.tvCategoryTag.text = item.category
            binding.tvOutletName.text = item.outletName.ifEmpty { "Kantin Kampus" }
            binding.tvMenuPrice.text = CurrencyUtils.formatRupiah(item.price)

            // Availability
            if (item.available) {
                binding.tvAvailability.text = context.getString(R.string.status_available)
                binding.tvAvailability.setTextColor(ContextCompat.getColor(context, R.color.primary))
                binding.btnQuickAdd.isEnabled = true
                binding.btnQuickAdd.alpha = 1.0f
                binding.cardMenu.alpha = 1.0f
            } else {
                binding.tvAvailability.text = context.getString(R.string.status_unavailable)
                binding.tvAvailability.setTextColor(ContextCompat.getColor(context, R.color.error))
                binding.btnQuickAdd.isEnabled = false
                binding.btnQuickAdd.alpha = 0.4f
                binding.cardMenu.alpha = 0.7f
            }

            // Image
            Glide.with(context)
                .load(item.imageUrl)
                .placeholder(R.drawable.ic_canteen_logo)
                .error(R.drawable.ic_canteen_logo)
                .centerCrop()
                .into(binding.ivMenuPhoto)

            // Clicks
            binding.root.setOnClickListener { onItemClick(item) }
            binding.btnQuickAdd.setOnClickListener {
                if (item.available) {
                    onQuickAddClick(item)
                }
            }
        }
    }
}
