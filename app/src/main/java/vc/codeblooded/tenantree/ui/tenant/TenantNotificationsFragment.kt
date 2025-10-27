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

class TenantNotificationsFragment : Fragment() {

    private lateinit var repo: TenantMobileRepository
    private lateinit var adapter: TenantNotificationsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_tenant_notifications, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repo = TenantMobileRepository.get(requireContext())
        adapter = TenantNotificationsAdapter { notification ->
            val bundle = Bundle().apply {
                putString("title", notification.title)
                putString("content", notification.content)
                putString("timestamp", notification.createdAtUtc)
            }
            findNavController().navigate(R.id.action_tenantNotifications_to_detail, bundle)
        }

        val toolbar: MaterialToolbar = view.findViewById(R.id.toolbar)
        toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        val recycler = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recycler)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        val swipe = view.findViewById<SwipeRefreshLayout>(R.id.swipeRefresh)
        val empty = view.findViewById<TextView>(R.id.tvEmpty)
        swipe.setOnRefreshListener { loadNotifications(empty) }

        loadNotifications(empty)
    }

    private fun loadNotifications(empty: TextView) {
        val swipe = view?.findViewById<SwipeRefreshLayout>(R.id.swipeRefresh)
        swipe?.isRefreshing = true
        lifecycleScope.launch {
            repo.notifications().onSuccess { list ->
                adapter.submit(list)
                empty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }.onFailure {
                Toast.makeText(requireContext(), it.message ?: "Failed to load notifications.", Toast.LENGTH_SHORT).show()
            }
            swipe?.isRefreshing = false
        }
    }
}
