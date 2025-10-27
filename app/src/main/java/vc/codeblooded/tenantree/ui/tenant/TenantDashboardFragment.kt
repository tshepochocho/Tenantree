package vc.codeblooded.tenantree.ui.tenant

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.TenantMobileRepository
import vc.codeblooded.tenantree.data.remote.TenantDashboardDto
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class TenantDashboardFragment : Fragment() {

    private lateinit var repo: TenantMobileRepository
    private lateinit var adapter: TenantActivityAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_tenant_dashboard, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repo = TenantMobileRepository.get(requireContext())
        adapter = TenantActivityAdapter()

        val toolbar: MaterialToolbar = view.findViewById(R.id.toolbar)
        toolbar.setOnMenuItemClickListener(::onMenuItemSelected)

        val recycler = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recyclerActivity)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        val swipe: SwipeRefreshLayout = view.findViewById(R.id.swipeRefresh)
        val progress: ProgressBar = view.findViewById(R.id.progress)
        swipe.setOnRefreshListener { loadDashboard(progress) }

        view.findViewById<MaterialButton>(R.id.btnPayNow).setOnClickListener {
            findNavController().navigate(R.id.tenantPaymentsFragment)
        }
        view.findViewById<MaterialButton>(R.id.btnReportMaintenance).setOnClickListener {
            findNavController().navigate(R.id.tenantMaintenanceFragment)
        }

        loadDashboard(progress)
    }

    private fun onMenuItemSelected(item: MenuItem): Boolean {
        val nav = findNavController()
        return when (item.itemId) {
            R.id.action_notifications -> {
                nav.navigate(R.id.action_tenantDashboard_to_notifications)
                true
            }
            R.id.action_assistant -> {
                nav.navigate(R.id.action_tenantDashboard_to_assistant)
                true
            }
            else -> false
        }
    }

    private fun loadDashboard(progress: ProgressBar) {
        lifecycleScope.launch {
            progress.visibility = View.VISIBLE
            repo.dashboard().onSuccess { bindDashboard(it) }
                .onFailure { Toast.makeText(requireContext(), it.message ?: "Failed to load dashboard.", Toast.LENGTH_SHORT).show() }
            progress.visibility = View.GONE
            view?.findViewById<SwipeRefreshLayout>(R.id.swipeRefresh)?.isRefreshing = false
        }
    }

    private fun bindDashboard(dto: TenantDashboardDto) {
        view?.findViewById<TextView>(R.id.tvAmountDueValue)?.text = "R${formatMoney(dto.nextRentAmount)}"
        view?.findViewById<TextView>(R.id.tvDueDate)?.text = "Next due ${formatDate(dto.nextRentDueDate)}"
        view?.findViewById<TextView>(R.id.tvLeaseExpires)?.text = formatDate(dto.leaseExpirationDate)
        view?.findViewById<TextView>(R.id.tvOpenMaintenance)?.text = dto.openMaintenanceRequests.toString()

        dto.currentProperty?.let {
            view?.findViewById<TextView>(R.id.tvPropertyName)?.text = it.name
            view?.findViewById<TextView>(R.id.tvPropertyAddress)?.text =
                "${it.address}, ${it.city}"
        }

        adapter.submit(dto.recentActivity)
    }

    private fun formatDate(iso: String): String {
        return try {
            OffsetDateTime.parse(iso).format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
        } catch (ex: DateTimeParseException) {
            iso
        }
    }

    private fun formatMoney(amount: Double): String =
        String.format("%,.0f", amount)
}
