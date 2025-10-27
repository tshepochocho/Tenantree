package vc.codeblooded.tenantree.ui

import android.os.Bundle
import android.view.*
import android.widget.EditText
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButtonToggleGroup
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.AdminQueueRepository
import vc.codeblooded.tenantree.data.AuthError
import vc.codeblooded.tenantree.data.AuthResult
import vc.codeblooded.tenantree.ui.adapter.AdminQueueAdapter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AdminQueueFragment : Fragment() {

    private lateinit var repo: AdminQueueRepository
    private lateinit var list: RecyclerView
    private lateinit var adapter: AdminQueueAdapter
    private lateinit var etSearch: EditText
    private lateinit var toggleStatus: MaterialButtonToggleGroup
    private lateinit var togglePriority: MaterialButtonToggleGroup

    private var searchJob: Job? = null
    private var status: String? = "Open"    // Open | Pending | Resolved | All
    private var priority: String? = "All"   // Low | Normal | High | All

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_admin_queue, container, false)

    override fun onResume() {
        super.onResume()
        val w = requireActivity().window
        w.statusBarColor = requireContext().getColor(R.color.brand_ink_900)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightStatusBars = false
        w.navigationBarColor = requireContext().getColor(R.color.white)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightNavigationBars = true
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        repo = AdminQueueRepository.get(requireContext())

        list = view.findViewById(R.id.recycler)
        adapter = AdminQueueAdapter { item ->
            val b = Bundle().apply { putString("id", item.id) }
            runCatching { parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host, EscalationDetailFragment().apply { arguments = b })
                .addToBackStack(null).commit() }
        }
        list.layoutManager = LinearLayoutManager(requireContext())
        list.adapter = adapter

        etSearch = view.findViewById(R.id.etSearch)
        toggleStatus = view.findViewById(R.id.toggleStatus)
        togglePriority = view.findViewById(R.id.togglePriority)

        toggleStatus.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                status = when (checkedId) {
                    R.id.btnOpen     -> "Open"
                    R.id.btnPending  -> "Pending"
                    R.id.btnResolved -> "Resolved"
                    else -> "All"
                }
                load()
            }
        }
        togglePriority.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                priority = when (checkedId) {
                    R.id.btnLow    -> "Low"
                    R.id.btnNormal -> "Normal"
                    R.id.btnHigh   -> "High"
                    else -> "All"
                }
                load()
            }
        }

        etSearch.addTextChangedListener {
            searchJob?.cancel()
            searchJob = lifecycleScope.launch {
                delay(250)
                load()
            }
        }

        // defaults
        view.findViewById<View>(R.id.btnAll).performClick()
        view.findViewById<View>(R.id.btnAllPriority).performClick()

        load()
    }

    private fun load(page: Int = 1) {
        val q = etSearch.text?.toString()
        lifecycleScope.launch {
            when (val r = repo.list(status, priority, q, page, 50)) {
                is AuthResult.Success -> adapter.submit(r.data.items)
                is AuthResult.Error -> toast(errorText(r.error))
            }
        }
    }

    private fun toast(msg: String) =
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()

    private fun errorText(e: AuthError) = when (e) {
        is AuthError.Network      -> e.message ?: "Network error"
        is AuthError.Unauthorized -> e.message ?: "Unauthorized"
        is AuthError.Validation   -> e.message ?: "Invalid input"
        is AuthError.Server       -> e.message ?: "Server error"
        is AuthError.Unknown      -> e.message ?: "Unknown error"
    }
}
