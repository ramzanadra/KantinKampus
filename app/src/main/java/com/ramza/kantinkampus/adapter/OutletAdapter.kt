package com.ramza.kantinkampus.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ramza.kantinkampus.data.model.Outlet
import com.ramza.kantinkampus.databinding.ItemOutletBinding

class OutletAdapter(
    private val outlets: List<Outlet>,
    private val onDirectionsClick: (Outlet) -> Unit
) : RecyclerView.Adapter<OutletAdapter.OutletViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OutletViewHolder {
        val binding = ItemOutletBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OutletViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OutletViewHolder, position: Int) {
        holder.bind(outlets[position])
    }

    override fun getItemCount(): Int = outlets.size

    inner class OutletViewHolder(private val binding: ItemOutletBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(outlet: Outlet) {
            binding.tvOutletName.text = outlet.name
            binding.tvOutletAddress.text = outlet.address
            binding.tvOutletHours.text = outlet.openingHours
            binding.tvOutletDesc.text = outlet.description

            binding.btnDirections.setOnClickListener {
                onDirectionsClick(outlet)
            }
        }
    }
}
