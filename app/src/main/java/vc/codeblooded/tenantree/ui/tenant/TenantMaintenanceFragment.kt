package vc.codeblooded.tenantree.ui.tenant

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.TenantMobileRepository
import kotlinx.coroutines.launch
import androidx.navigation.fragment.findNavController

class TenantMaintenanceFragment : Fragment() {

    private lateinit var repo: TenantMobileRepository
    private lateinit var adapter: TenantMaintenanceAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_tenant_maintenance, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repo = TenantMobileRepository.get(requireContext())
        adapter = TenantMaintenanceAdapter { request ->
            val bundle = Bundle().apply { putString("requestId", request.requestId) }
            findNavController().navigate(R.id.action_tenantMaintenance_to_detail, bundle)
        }

        val toolbar: MaterialToolbar = view.findViewById(R.id.toolbar)
        toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        val recycler = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recycler)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        val swipe: SwipeRefreshLayout = view.findViewById(R.id.swipeRefresh)
        swipe.setOnRefreshListener { loadMaintenance() }

        view.findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            findNavController().navigate(R.id.action_tenantMaintenance_to_create)
        }

        loadMaintenance()
    }

    private fun loadMaintenance() {
        val swipe = view?.findViewById<SwipeRefreshLayout>(R.id.swipeRefresh)
        swipe?.isRefreshing = true
        lifecycleScope.launch {
            repo.maintenanceRequests()
                .onSuccess { adapter.submit(it) }
                .onFailure { Toast.makeText(requireContext(), it.message ?: "Failed to load maintenance.", Toast.LENGTH_SHORT).show() }
            swipe?.isRefreshing = false
        }
    }
}
