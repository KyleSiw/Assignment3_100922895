package com.example.assignment_3_kyle_siwazalian.ui.menu

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.assignment_3_kyle_siwazalian.R
import com.example.assignment_3_kyle_siwazalian.TacoBellApplication
import com.example.assignment_3_kyle_siwazalian.data.local.entity.FoodItemEntity
import com.example.assignment_3_kyle_siwazalian.databinding.DialogFoodItemBinding
import com.example.assignment_3_kyle_siwazalian.databinding.FragmentMenuBinding
import com.example.assignment_3_kyle_siwazalian.util.CurrencyFormatter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

/**
 * Screen for viewing, adding, editing, and deleting Taco Bell menu items stored in Room.
 */
class MenuFragment : Fragment() {

    private var _binding: FragmentMenuBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MenuViewModel by viewModels {
        val app = requireActivity().application as TacoBellApplication
        MenuViewModel.Factory(app.repository)
    }

    private lateinit var menuAdapter: MenuAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        menuAdapter = MenuAdapter(
            onEditClick = { item -> showFoodItemDialog(existing = item) },
            onDeleteClick = { item -> confirmDeleteFoodItem(item) }
        )

        binding.rvMenuItems.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = menuAdapter
        }

        binding.fabAddFoodItem.setOnClickListener {
            showFoodItemDialog(existing = null)
        }

        observeMenuItems()
        observeMenuEvents()
    }

    private fun observeMenuItems() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.foodItems.collect { items ->
                    menuAdapter.submitList(items)
                    binding.tvMenuItemCount.text =
                        resources.getQuantityString(R.plurals.menu_item_count, items.size, items.size)
                    binding.tvMenuEmptyState.isVisible = items.isEmpty()
                    binding.rvMenuItems.isVisible = items.isNotEmpty()
                }
            }
        }
    }

    private fun observeMenuEvents() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { event ->
                    val message = when (event) {
                        is MenuEvent.ItemAdded ->
                            getString(R.string.menu_item_added_message, event.name)
                        is MenuEvent.ItemUpdated ->
                            getString(R.string.menu_item_updated_message, event.name)
                        is MenuEvent.ItemDeleted ->
                            getString(R.string.menu_item_deleted_message, event.name)
                    }
                    Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
                }
            }
        }
    }

    /**
     * Displays a Material dialog for creating a new food item or updating an existing one.
     */
    private fun showFoodItemDialog(existing: FoodItemEntity?) {
        val dialogBinding = DialogFoodItemBinding.inflate(layoutInflater)
        val categoryAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            DEFAULT_CATEGORIES
        )
        dialogBinding.actvFoodCategory.setAdapter(categoryAdapter)

        if (existing != null) {
            dialogBinding.etFoodName.setText(existing.name)
            dialogBinding.actvFoodCategory.setText(existing.category, false)
            dialogBinding.etFoodCost.setText(CurrencyFormatter.formatPlainDollars(existing.costCents))
        } else {
            dialogBinding.actvFoodCategory.setText(DEFAULT_CATEGORIES.first(), false)
        }

        val dialogTitle = if (existing == null) {
            R.string.menu_dialog_add_title
        } else {
            R.string.menu_dialog_edit_title
        }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(dialogTitle)
            .setView(dialogBinding.root)
            .setNegativeButton(R.string.menu_dialog_cancel, null)
            .setPositiveButton(R.string.menu_dialog_save, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val name = dialogBinding.etFoodName.text?.toString().orEmpty().trim()
                val category = dialogBinding.actvFoodCategory.text?.toString().orEmpty().trim()
                val costCents = CurrencyFormatter.parseDollarInputToCents(
                    dialogBinding.etFoodCost.text?.toString().orEmpty()
                )

                var isValid = true
                if (name.isEmpty()) {
                    dialogBinding.tilFoodName.error = getString(R.string.menu_error_name_required)
                    isValid = false
                } else {
                    dialogBinding.tilFoodName.error = null
                }

                if (category.isEmpty()) {
                    dialogBinding.tilFoodCategory.error =
                        getString(R.string.menu_error_category_required)
                    isValid = false
                } else {
                    dialogBinding.tilFoodCategory.error = null
                }

                if (costCents == null || costCents <= 0) {
                    dialogBinding.tilFoodCost.error = getString(R.string.menu_error_cost_invalid)
                    isValid = false
                } else {
                    dialogBinding.tilFoodCost.error = null
                }

                if (isValid && costCents != null) {
                    if (existing == null) {
                        viewModel.addFoodItem(name, category, costCents)
                    } else {
                        viewModel.updateFoodItem(existing, name, category, costCents)
                    }
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }

    /**
     * Prompts the user for confirmation before deleting a food item from the menu.
     */
    private fun confirmDeleteFoodItem(item: FoodItemEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.menu_delete_dialog_title)
            .setMessage(getString(R.string.menu_delete_dialog_message, item.name))
            .setNegativeButton(R.string.menu_dialog_cancel, null)
            .setPositiveButton(R.string.menu_delete_confirm) { _, _ ->
                viewModel.deleteFoodItem(item)
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private val DEFAULT_CATEGORIES = listOf(
            "Tacos",
            "Burritos",
            "Specialties",
            "Quesadillas",
            "Sides & Sweets",
            "Drinks"
        )
    }
}
