package vc.codeblooded.tenantree.ui.manager

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import vc.codeblooded.tenantree.R

class ManagerDashboardFragment : Fragment() {

    private lateinit var swipeRefresh: androidx.swiperefreshlayout.widget.SwipeRefreshLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var tvTotalProperties: TextView
    private lateinit var tvTotalTenants: TextView
    private lateinit var tvOccupancyRate: TextView
    private lateinit var tvMonthlyRevenue: TextView
    private lateinit var tvPendingApplications: TextView
    private lateinit var tvMaintenanceRequests: TextView
    private lateinit var recentActivityContainer: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_manager_dashboard, container, false)

    override fun onResume() {
        super.onResume()
        val w = requireActivity().window
        w.statusBarColor = requireContext().getColor(R.color.brand_ink_900)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightStatusBars = false
        w.navigationBarColor = requireContext().getColor(R.color.white)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightNavigationBars = true
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        swipeRefresh = view.findViewById(R.id.swipeRefresh)
        progressBar = view.findViewById(R.id.progressBar)
        tvTotalProperties = view.findViewById(R.id.tvTotalProperties)
        tvTotalTenants = view.findViewById(R.id.tvTotalTenants)
        tvOccupancyRate = view.findViewById(R.id.tvOccupancyRate)
        tvMonthlyRevenue = view.findViewById(R.id.tvMonthlyRevenue)
        tvPendingApplications = view.findViewById(R.id.tvPendingApplications)
        tvMaintenanceRequests = view.findViewById(R.id.tvMaintenanceRequests)
        recentActivityContainer = view.findViewById(R.id.recentActivityContainer)

        swipeRefresh.setOnRefreshListener { loadData() }
        swipeRefresh.setColorSchemeResources(R.color.brand_green_500)

        loadData()
    }

    private fun loadData() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Simulate loading data
                updateDashboard()
            } catch (e: Exception) {
                // Handle error
            } finally {
                swipeRefresh.isRefreshing = false
            }
        }
    }

    private fun updateDashboard() {
        // Update dashboard with mock data
        tvTotalProperties.text = "8"
        tvTotalTenants.text = "156"
        tvOccupancyRate.text = "94%"
        tvMonthlyRevenue.text = "R 245,600"
        tvPendingApplications.text = "12"
        tvMaintenanceRequests.text = "7"

        // Populate recent activity
        recentActivityContainer.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())
        
        val recentActivities = listOf(
            "New application submitted - Unit 302",
            "Maintenance completed - Building A",
            "Payment received - Unit 105",
            "Lease renewal - Unit 208"
        )

        recentActivities.forEach { activity ->
            val activityView = inflater.inflate(R.layout.item_manager_activity, recentActivityContainer, false)
            activityView.findViewById<TextView>(R.id.tvActivityTitle).text = activity
            activityView.findViewById<TextView>(R.id.tvActivityTime).text = "2 hours ago"
            recentActivityContainer.addView(activityView)
        }
    }
}
