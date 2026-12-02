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
 * RecyclerView adapter displaying seeded and user-managed Taco Bell menu items.
 */
class MenuAdapter : ListAdapter<FoodItemEntity, MenuAdapter.MenuViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val binding = ItemFoodMenuBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MenuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class MenuViewHolder(
        private val binding: ItemFoodMenuBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FoodItemEntity) {
            binding.tvCategoryBadge.text = item.category
            binding.tvItemName.text = item.name
            binding.tvItemPrice.text = CurrencyFormatter.formatCents(item.costCents)
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<FoodItemEntity>() {
        override fun areItemsTheSame(oldItem: FoodItemEntity, newItem: FoodItemEntity): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: FoodItemEntity, newItem: FoodItemEntity): Boolean =
            oldItem == newItem
    }
}
