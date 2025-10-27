package vc.codeblooded.tenantree.ui.caretaker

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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import kotlinx.coroutines.launch
import vc.codeblooded.tenantree.R

class CaretakerDashboardFragment : Fragment() {

    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var tvPendingTasks: TextView
    private lateinit var tvCompletedToday: TextView
    private lateinit var tvPropertiesManaged: TextView
    private lateinit var tvUrgentTasks: TextView
    private lateinit var recentTasksContainer: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_caretaker_dashboard, container, false)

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
        tvPendingTasks = view.findViewById(R.id.tvPendingTasks)
        tvCompletedToday = view.findViewById(R.id.tvCompletedToday)
        tvPropertiesManaged = view.findViewById(R.id.tvPropertiesManaged)
        tvUrgentTasks = view.findViewById(R.id.tvUrgentTasks)
        recentTasksContainer = view.findViewById(R.id.recentTasksContainer)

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
        tvPendingTasks.text = "12"
        tvCompletedToday.text = "8"
        tvPropertiesManaged.text = "3"
        tvUrgentTasks.text = "2"

        // Populate recent tasks
        recentTasksContainer.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())
        
        val recentTasks = listOf(
            "Fix leaky faucet - Unit 204",
            "Replace light bulb - Common area",
            "Clean hallway - Building A",
            "Check smoke detector - Unit 101"
        )

        recentTasks.forEach { task ->
            val taskView = inflater.inflate(R.layout.item_caretaker_task, recentTasksContainer, false)
            taskView.findViewById<TextView>(R.id.tvTaskTitle).text = task
            taskView.findViewById<TextView>(R.id.tvTaskStatus).text = "Pending"
            recentTasksContainer.addView(taskView)
        }
    }
}
