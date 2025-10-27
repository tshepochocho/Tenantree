package vc.codeblooded.tenantree.ui.prospect

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.ProspectRepository
import kotlinx.coroutines.launch
import androidx.navigation.fragment.findNavController

class ProspectApplicationsFragment : Fragment() {

    private lateinit var repo: ProspectRepository
    private lateinit var adapter: ProspectApplicationsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_prospect_applications, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repo = ProspectRepository.get(requireContext())
        adapter = ProspectApplicationsAdapter()

        val toolbar: MaterialToolbar = view.findViewById(R.id.toolbar)
        toolbar.setNavigationIcon(R.drawable.ic_nav_back)
        toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        val recycler = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recycler)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        val swipe: SwipeRefreshLayout = view.findViewById(R.id.swipeRefresh)
        val progress: ProgressBar = view.findViewById(R.id.progress)
        val empty: TextView = view.findViewById(R.id.tvEmpty)

        swipe.setOnRefreshListener { loadApplications(progress, empty) }
        view.findViewById<FloatingActionButton>(R.id.fabStartApplication).setOnClickListener {
            findNavController().navigate(R.id.prospectGalleryFragment)
        }
        loadApplications(progress, empty)
    }

    private fun loadApplications(progress: ProgressBar, empty: TextView) {
        lifecycleScope.launch {
            progress.visibility = View.VISIBLE
            repo.applications().onSuccess { list ->
                progress.visibility = View.GONE
                view?.findViewById<SwipeRefreshLayout>(R.id.swipeRefresh)?.isRefreshing = false
                adapter.submit(list)
                empty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }.onFailure {
                progress.visibility = View.GONE
                view?.findViewById<SwipeRefreshLayout>(R.id.swipeRefresh)?.isRefreshing = false
                Toast.makeText(requireContext(), it.message ?: "Failed to load applications.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
