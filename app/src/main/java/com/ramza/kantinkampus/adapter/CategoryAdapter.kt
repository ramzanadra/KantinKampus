package com.ramza.kantinkampus.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.databinding.ItemCategoryBinding

class CategoryAdapter(
    private val categories: List<String>,
    private val onCategorySelected: (String) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    private var selectedIndex = 0

    fun setSelectedCategory(category: String) {
        val index = categories.indexOf(category)
        if (index >= 0 && index != selectedIndex) {
            val prev = selectedIndex
            selectedIndex = index
            notifyItemChanged(prev)
            notifyItemChanged(selectedIndex)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CategoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(categories[position], position == selectedIndex)
    }

    override fun getItemCount(): Int = categories.size

    inner class CategoryViewHolder(private val binding: ItemCategoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(category: String, isSelected: Boolean) {
            binding.tvCategoryName.text = category

            val context = binding.root.context
            if (isSelected) {
                binding.cardCategory.setCardBackgroundColor(ContextCompat.getColor(context, R.color.primary))
                binding.tvCategoryName.setTextColor(ContextCompat.getColor(context, R.color.white))
                binding.cardCategory.strokeColor = ContextCompat.getColor(context, R.color.primary)
            } else {
                binding.cardCategory.setCardBackgroundColor(ContextCompat.getColor(context, R.color.surface))
                binding.tvCategoryName.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                binding.cardCategory.strokeColor = ContextCompat.getColor(context, R.color.outline)
            }

            binding.root.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION && selectedIndex != pos) {
                    val prev = selectedIndex
                    selectedIndex = pos
                    notifyItemChanged(prev)
                    notifyItemChanged(selectedIndex)
                    onCategorySelected(category)
                }
            }
        }
    }
}
