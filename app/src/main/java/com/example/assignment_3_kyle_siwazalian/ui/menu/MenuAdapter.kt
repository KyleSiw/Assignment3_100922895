package com.example.assignment_3_kyle_siwazalian.ui.menu

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.assignment_3_kyle_siwazalian.data.local.entity.FoodItemEntity
import com.example.assignment_3_kyle_siwazalian.databinding.ItemFoodMenuBinding
import com.example.assignment_3_kyle_siwazalian.util.CurrencyFormatter

/**
 * RecyclerView adapter displaying Taco Bell menu items with Edit and Delete controls.
 */
class MenuAdapter(
    private val onEditClick: (FoodItemEntity) -> Unit,
    private val onDeleteClick: (FoodItemEntity) -> Unit
) : ListAdapter<FoodItemEntity, MenuAdapter.MenuViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val binding = ItemFoodMenuBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MenuViewHolder(binding, onEditClick, onDeleteClick)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class MenuViewHolder(
        private val binding: ItemFoodMenuBinding,
        private val onEditClick: (FoodItemEntity) -> Unit,
        private val onDeleteClick: (FoodItemEntity) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FoodItemEntity) {
            binding.tvCategoryBadge.text = item.category
            binding.tvItemName.text = item.name
            binding.tvItemPrice.text = CurrencyFormatter.formatCents(item.costCents)
            binding.btnEditFood.setOnClickListener { onEditClick(item) }
            binding.btnDeleteFood.setOnClickListener { onDeleteClick(item) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<FoodItemEntity>() {
        override fun areItemsTheSame(oldItem: FoodItemEntity, newItem: FoodItemEntity): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: FoodItemEntity, newItem: FoodItemEntity): Boolean =
            oldItem == newItem
    }
}
