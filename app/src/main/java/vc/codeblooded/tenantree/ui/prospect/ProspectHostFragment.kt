package vc.codeblooded.tenantree.ui.prospect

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

class ProspectHostFragment : Fragment(R.layout.fragment_prospect_host) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val navHost =
            childFragmentManager.findFragmentById(R.id.prospect_nav_host) as NavHostFragment
        val navController = navHost.navController

        val toolbar: MaterialToolbar = view.findViewById(R.id.prospectToolbar)
        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.prospectGalleryFragment,
                R.id.prospectMapFragment,
                R.id.prospectAssistantFragment,
                R.id.prospectApplicationsFragment,
                R.id.prospectProfileFragment
            )
        )
        toolbar.setupWithNavController(navController, appBarConfiguration)
        toolbar.inflateMenu(R.menu.menu_prospect_host)
        toolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.action_prospect_notifications -> {
                    findNavController().navigate(R.id.notificationsFragment)
                    true
                }
                R.id.action_prospect_settings -> {
                    findNavController().navigate(R.id.settingsFragment)
                    true
                }
                else -> false
            }
        }

        view.findViewById<BottomNavigationView>(R.id.prospectBottomNav).apply {
            setupWithNavController(navController)
            setOnItemReselectedListener { /* ignore reselection */ }
        }
    }
}
