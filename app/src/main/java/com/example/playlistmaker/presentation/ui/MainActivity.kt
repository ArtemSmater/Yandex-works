package com.example.playlistmaker.presentation.ui

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.ActivityMainBinding
import com.example.playlistmaker.presentation.utils.extensions.FragmentTheme
import com.example.playlistmaker.presentation.utils.extensions.checkTheme

class MainActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }

    private var isImeVisible = false
    private var shouldShowBottomNavigation = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        setupWindowInsets()
        checkTheme(FragmentTheme(lightSB = false, darkSB = true, lightNB = false, darkNB = true))
        setupNavigationBar()
    }

    private fun setupWindowInsets() {
        window.isNavigationBarContrastEnforced = false
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val statusBars = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            isImeVisible = insets.isVisible(WindowInsetsCompat.Type.ime())
            view.updatePadding(top = statusBars.top)
            updateBottomNavigationVisibility()
            insets
        }
    }

    private fun updateBottomNavigationVisibility() {
        val visibility = if (shouldShowBottomNavigation && !isImeVisible) {
            View.VISIBLE
        } else {
            View.GONE
        }

        binding.mainBottomNavigation.visibility = visibility
        binding.mainDivider.visibility = visibility
    }

    private fun setupNavigationBar() {
        val navHostFragment = supportFragmentManager.findFragmentById(
            R.id.mainFragmentContainer
        ) as NavHostFragment

        val navController = navHostFragment.navController
        binding.mainBottomNavigation.setupWithNavController(navController)
        setupDestinationListener(navController)
    }

    private fun setupDestinationListener(controller: NavController) {
        controller.addOnDestinationChangedListener { _, destination, _ ->
            shouldShowBottomNavigation = when (destination.id) {
                R.id.searchFragment,
                R.id.mediaFragment,
                R.id.settingsFragment -> true
                else -> false
            }
            updateBottomNavigationVisibility()
        }
    }
}