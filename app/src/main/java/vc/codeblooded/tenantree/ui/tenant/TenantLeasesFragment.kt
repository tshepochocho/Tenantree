package vc.codeblooded.tenantree.ui.tenant

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.appbar.MaterialToolbar
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.TenantMobileRepository
import kotlinx.coroutines.launch
import androidx.navigation.fragment.findNavController

class TenantLeasesFragment : Fragment() {

    private lateinit var repo: TenantMobileRepository
    private lateinit var adapter: TenantLeasesAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_tenant_leases, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repo = TenantMobileRepository.get(requireContext())
        adapter = TenantLeasesAdapter { lease ->
            val bundle = Bundle().apply { putString("leaseId", lease.leaseId) }
            findNavController().navigate(R.id.action_tenantLeases_to_detail, bundle)
        }

        val toolbar: MaterialToolbar = view.findViewById(R.id.toolbar)
        toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        val recycler = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recycler)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        val swipe: SwipeRefreshLayout = view.findViewById(R.id.swipeRefresh)
        val empty: TextView = view.findViewById(R.id.tvEmpty)
        swipe.setOnRefreshListener { loadLeases(empty) }

        loadLeases(empty)
    }

    private fun loadLeases(empty: TextView) {
        lifecycleScope.launch {
            view?.findViewById<SwipeRefreshLayout>(R.id.swipeRefresh)?.isRefreshing = true
            repo.leases().onSuccess {
                adapter.submit(it)
                empty.visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
            }.onFailure {
                Toast.makeText(requireContext(), it.message ?: "Failed to load leases.", Toast.LENGTH_SHORT).show()
            }
            view?.findViewById<SwipeRefreshLayout>(R.id.swipeRefresh)?.isRefreshing = false
        }
    }
}
