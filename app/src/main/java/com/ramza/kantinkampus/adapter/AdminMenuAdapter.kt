package com.ramza.kantinkampus.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.data.model.MenuItem
import com.ramza.kantinkampus.databinding.ItemAdminMenuBinding
import com.ramza.kantinkampus.utils.CurrencyUtils

class AdminMenuAdapter(
    private var items: List<MenuItem>,
    private val onEditClick: (MenuItem) -> Unit,
    private val onDeleteClick: (MenuItem) -> Unit,
    private val onAvailabilityToggle: (MenuItem, Boolean) -> Unit
) : RecyclerView.Adapter<AdminMenuAdapter.AdminMenuViewHolder>() {

    fun updateData(newItems: List<MenuItem>) {
        this.items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminMenuViewHolder {
        val binding = ItemAdminMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AdminMenuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AdminMenuViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class AdminMenuViewHolder(private val binding: ItemAdminMenuBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MenuItem) {
            val context = binding.root.context

            binding.tvAdminMenuName.text = item.name
            binding.tvAdminMenuCategory.text = item.category
            binding.tvAdminMenuPrice.text = CurrencyUtils.formatRupiah(item.price)

            // Prevent unwanted triggers during recycling
            binding.switchAdminAvailability.setOnCheckedChangeListener(null)
            binding.switchAdminAvailability.isChecked = item.available
            binding.switchAdminAvailability.setOnCheckedChangeListener { _, isChecked ->
                onAvailabilityToggle(item, isChecked)
            }

            Glide.with(context)
                .load(item.imageUrl)
                .placeholder(R.drawable.ic_canteen_logo)
                .error(R.drawable.ic_canteen_logo)
                .centerCrop()
                .into(binding.ivAdminMenuPhoto)

            binding.btnEditMenu.setOnClickListener { onEditClick(item) }
            binding.btnDeleteMenu.setOnClickListener { onDeleteClick(item) }
        }
    }
}
