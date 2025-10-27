package vc.codeblooded.tenantree.ui.tenant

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

class TenantHostFragment : Fragment(R.layout.fragment_tenant_host) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val navHost =
            childFragmentManager.findFragmentById(R.id.tenant_nav_host) as NavHostFragment
        val navController = navHost.navController

        val toolbar: MaterialToolbar = view.findViewById(R.id.tenantToolbar)
        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.tenantDashboardFragment,
                R.id.tenantLeasesFragment,
                R.id.tenantPaymentsFragment,
                R.id.tenantMaintenanceFragment,
                R.id.tenantProfileFragment
            )
        )
        toolbar.setupWithNavController(navController, appBarConfiguration)
        toolbar.inflateMenu(R.menu.menu_tenant_host)
        toolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.action_tenant_notifications -> {
                    navController.navigate(R.id.tenantNotificationsFragment)
                    true
                }
                R.id.action_tenant_settings -> {
                    findNavController().navigate(R.id.settingsFragment)
                    true
                }
                else -> false
            }
        }

        view.findViewById<BottomNavigationView>(R.id.tenantBottomNav).apply {
            setupWithNavController(navController)
            setOnItemReselectedListener { }
        }
    }
}
