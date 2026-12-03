package com.example.assignment_3_kyle_siwazalian

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.assignment_3_kyle_siwazalian.databinding.ActivityMainBinding
import com.example.assignment_3_kyle_siwazalian.ui.SharedNavigationViewModel
import com.example.assignment_3_kyle_siwazalian.ui.history.HistoryFragment
import com.example.assignment_3_kyle_siwazalian.ui.menu.MenuFragment
import com.example.assignment_3_kyle_siwazalian.ui.planner.PlannerFragment

/**
 * Entry point hosting the Taco Bell Planner branding header and bottom navigation tabs.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val sharedNavigationViewModel: SharedNavigationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Keep status bar icons light over the dark Taco Bell purple header.
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        applyEdgeToEdgeInsets()
        setupBottomNavigation(savedInstanceState == null)
    }

    /**
     * Applies system bar insets so the purple header extends smoothly beneath the status bar
     * while content and bottom navigation remain clear of system bars.
     */
    private fun applyEdgeToEdgeInsets() {
        val headerTopPadding = binding.headerBanner.paddingTop
        val navBottomPadding = binding.bottomNavigation.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.headerBanner.setPadding(
                binding.headerBanner.paddingLeft,
                headerTopPadding + systemBars.top,
                binding.headerBanner.paddingRight,
                binding.headerBanner.paddingBottom
            )
            binding.bottomNavigation.setPadding(
                systemBars.left,
                binding.bottomNavigation.paddingTop,
                systemBars.right,
                navBottomPadding + systemBars.bottom
            )
            WindowInsetsCompat.CONSUMED
        }
    }

    /**
     * Configures bottom navigation tab switching and loads the initial Planner screen.
     */
    private fun setupBottomNavigation(isInitialLaunch: Boolean) {
        if (isInitialLaunch) {
            showFragment(PlannerFragment())
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val targetFragment: Fragment = when (item.itemId) {
                R.id.nav_planner -> PlannerFragment()
                R.id.nav_history -> HistoryFragment()
                R.id.nav_menu -> MenuFragment()
                else -> return@setOnItemSelectedListener false
            }
            showFragment(targetFragment)
            true
        }
    }

    private fun showFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    /**
     * Requests editing for the specified saved order plan and navigates to the Planner tab.
     */
    fun openPlanInEditor(planId: Long) {
        sharedNavigationViewModel.requestEditPlan(planId)
        binding.bottomNavigation.selectedItemId = R.id.nav_planner
    }
}
