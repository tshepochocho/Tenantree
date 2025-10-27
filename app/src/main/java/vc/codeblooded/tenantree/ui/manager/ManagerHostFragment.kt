package vc.codeblooded.tenantree.ui.manager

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

class ManagerHostFragment : Fragment(R.layout.fragment_manager_host) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val navHost =
            childFragmentManager.findFragmentById(R.id.manager_nav_host) as NavHostFragment
        val navController = navHost.navController

        val toolbar: MaterialToolbar = view.findViewById(R.id.managerToolbar)
        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.managerDashboardFragment,
                R.id.managerPropertiesFragment,
                R.id.managerTenantsFragment,
                R.id.managerReportsFragment,
                R.id.managerProfileFragment
            )
        )
        toolbar.setupWithNavController(navController, appBarConfiguration)
        toolbar.inflateMenu(R.menu.menu_manager_host)
        toolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.action_manager_notifications -> {
                    navController.navigate(R.id.managerNotificationsFragment)
                    true
                }
                R.id.action_manager_settings -> {
                    findNavController().navigate(R.id.settingsFragment)
                    true
                }
                else -> false
            }
        }

        view.findViewById<BottomNavigationView>(R.id.managerBottomNav).apply {
            setupWithNavController(navController)
        }
    }
}
