package vc.codeblooded.tenantree.ui.caretaker

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.appbar.MaterialToolbar
import vc.codeblooded.tenantree.R

class CaretakerHostFragment : Fragment(R.layout.fragment_caretaker_host) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val navHost =
            childFragmentManager.findFragmentById(R.id.caretaker_nav_host) as NavHostFragment
        val navController = navHost.navController

        val toolbar: MaterialToolbar = view.findViewById(R.id.caretakerToolbar)
        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.caretakerDashboardFragment,
                R.id.caretakerMaintenanceFragment,
                R.id.caretakerPropertiesFragment,
                R.id.caretakerProfileFragment
            )
        )
        toolbar.setupWithNavController(navController, appBarConfiguration)
        toolbar.inflateMenu(R.menu.menu_caretaker_host)
        toolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.action_caretaker_notifications -> {
                    navController.navigate(R.id.caretakerNotificationsFragment)
                    true
                }
                R.id.action_caretaker_settings -> {
                    findNavController().navigate(R.id.settingsFragment)
                    true
                }
                else -> false
            }
        }

        view.findViewById<BottomNavigationView>(R.id.caretakerBottomNav).apply {
            setupWithNavController(navController)
        }
    }
}
