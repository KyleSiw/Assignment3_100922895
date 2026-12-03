package com.example.assignment_3_kyle_siwazalian.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.assignment_3_kyle_siwazalian.R
import com.example.assignment_3_kyle_siwazalian.data.local.entity.OrderPlanWithItems
import com.example.assignment_3_kyle_siwazalian.databinding.ItemOrderPlanBinding
import com.example.assignment_3_kyle_siwazalian.util.CurrencyFormatter
import com.example.assignment_3_kyle_siwazalian.util.DateUtils

/**
 * RecyclerView adapter displaying saved Taco Bell order plans with Edit and Delete actions.
 */
class OrderPlanAdapter(
    private val onEditPlan: (OrderPlanWithItems) -> Unit,
    private val onDeletePlan: (OrderPlanWithItems) -> Unit
) : ListAdapter<OrderPlanWithItems, OrderPlanAdapter.OrderPlanViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderPlanViewHolder {
        val binding = ItemOrderPlanBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OrderPlanViewHolder(binding, onEditPlan, onDeletePlan)
    }

    override fun onBindViewHolder(holder: OrderPlanViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class OrderPlanViewHolder(
        private val binding: ItemOrderPlanBinding,
        private val onEditPlan: (OrderPlanWithItems) -> Unit,
        private val onDeletePlan: (OrderPlanWithItems) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(planWithItems: OrderPlanWithItems) {
            val context = binding.root.context
            val plan = planWithItems.orderPlan

            binding.tvPlanDate.text = DateUtils.formatDisplayDate(plan.dateKey)
            binding.tvPlanBudgetBadge.text = context.getString(
                R.string.history_budget_summary,
                CurrencyFormatter.formatCents(plan.totalCostCents),
                CurrencyFormatter.formatCents(plan.targetBudgetCents)
            )

            val linesText = planWithItems.items.joinToString(separator = "\n") { lineItem ->
                val lineSubtotal = lineItem.unitCostCents * lineItem.quantity
                context.getString(
                    R.string.history_item_line_format,
                    lineItem.quantity,
                    lineItem.itemName,
                    CurrencyFormatter.formatCents(lineSubtotal)
                )
            }
            binding.tvPlanItemsBreakdown.text = linesText

            binding.btnEditPlan.setOnClickListener { onEditPlan(planWithItems) }
            binding.btnDeletePlan.setOnClickListener { onDeletePlan(planWithItems) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<OrderPlanWithItems>() {
        override fun areItemsTheSame(
            oldItem: OrderPlanWithItems,
            newItem: OrderPlanWithItems
        ): Boolean = oldItem.orderPlan.id == newItem.orderPlan.id

        override fun areContentsTheSame(
            oldItem: OrderPlanWithItems,
            newItem: OrderPlanWithItems
        ): Boolean = oldItem == newItem
    }
}
