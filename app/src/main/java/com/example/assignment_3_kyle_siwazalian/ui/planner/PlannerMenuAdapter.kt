package com.example.assignment_3_kyle_siwazalian.ui.planner

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.assignment_3_kyle_siwazalian.R
import com.example.assignment_3_kyle_siwazalian.data.local.entity.FoodItemEntity
import com.example.assignment_3_kyle_siwazalian.databinding.ItemPlannerFoodBinding
import com.example.assignment_3_kyle_siwazalian.util.CurrencyFormatter
import com.google.android.material.color.MaterialColors

/**
 * RecyclerView adapter for selecting Taco Bell food items and quantities within the daily budget.
 */
class PlannerMenuAdapter(
    private val onIncrement: (FoodItemEntity) -> Unit,
    private val onDecrement: (FoodItemEntity) -> Unit
) : ListAdapter<PlannerFoodRow, PlannerMenuAdapter.PlannerViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlannerViewHolder {
        val binding = ItemPlannerFoodBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PlannerViewHolder(binding, onIncrement, onDecrement)
    }

    override fun onBindViewHolder(holder: PlannerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class PlannerViewHolder(
        private val binding: ItemPlannerFoodBinding,
        private val onIncrement: (FoodItemEntity) -> Unit,
        private val onDecrement: (FoodItemEntity) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(row: PlannerFoodRow) {
            val context = binding.root.context
            val item = row.item

            binding.tvCategoryBadge.text = item.category
            binding.tvItemName.text = item.name
            binding.tvItemPrice.text = CurrencyFormatter.formatCents(item.costCents)
            binding.tvQuantity.text = row.quantity.toString()

            val isSelected = row.quantity > 0
            val defaultStroke = MaterialColors.getColor(
                binding.root,
                com.google.android.material.R.attr.colorSurfaceVariant
            )
            val selectedStroke = ContextCompat.getColor(context, R.color.tb_purple)
            binding.cardFoodRow.strokeColor = if (isSelected) selectedStroke else defaultStroke
            binding.cardFoodRow.strokeWidth = if (isSelected) {
                (2 * context.resources.displayMetrics.density).toInt()
            } else {
                (1 * context.resources.displayMetrics.density).toInt()
            }

            binding.btnDecrement.isEnabled = isSelected
            binding.btnDecrement.alpha = if (isSelected) 1f else 0.4f
            binding.btnIncrement.alpha = if (row.canAddWithinBudget) 1f else 0.45f

            binding.btnIncrement.setOnClickListener { onIncrement(item) }
            binding.btnDecrement.setOnClickListener { onDecrement(item) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<PlannerFoodRow>() {
        override fun areItemsTheSame(oldItem: PlannerFoodRow, newItem: PlannerFoodRow): Boolean =
            oldItem.item.id == newItem.item.id

        override fun areContentsTheSame(oldItem: PlannerFoodRow, newItem: PlannerFoodRow): Boolean =
            oldItem == newItem
    }
}
