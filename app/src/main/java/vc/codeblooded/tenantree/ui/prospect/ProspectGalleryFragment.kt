package vc.codeblooded.tenantree.ui.prospect

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.ProgressBar
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.ProspectRepository
import vc.codeblooded.tenantree.data.remote.ProspectListingSummaryDto

class ProspectGalleryFragment : Fragment() {

    private lateinit var repo: ProspectRepository
    private lateinit var adapter: ProspectListingAdapter
    private lateinit var recycler: RecyclerView
    private lateinit var swipe: SwipeRefreshLayout
    private lateinit var progress: ProgressBar
    private lateinit var etSearch: TextInputEditText
    private lateinit var chipGroup: ChipGroup

    private var minBeds: Int? = null
    private var searchQuery: String? = null
    private var searchJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_prospect_gallery, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repo = ProspectRepository.get(requireContext())
        adapter = ProspectListingAdapter { onListingSelected(it) }

        recycler = view.findViewById(R.id.recyclerListings)
        swipe = view.findViewById(R.id.swipeRefresh)
        progress = view.findViewById(R.id.progressBar)
        etSearch = view.findViewById(R.id.etSearch)
        chipGroup = view.findViewById(R.id.chipGroupBeds)
        val btnFilter: MaterialButton = view.findViewById(R.id.btnFilter)

        recycler.layoutManager = GridLayoutManager(requireContext(), 2)
        recycler.adapter = adapter
        recycler.setHasFixedSize(true)

        swipe.setOnRefreshListener { loadListings() }

        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchQuery = etSearch.text?.toString()?.trim().orEmpty()
                loadListings()
                true
            } else false
        }
        etSearch.doAfterTextChanged { text ->
            searchJob?.cancel()
            searchJob = lifecycleScope.launch {
                delay(400)
                searchQuery = text?.toString()?.trim().orEmpty()
                loadListings(showLoading = false)
            }
        }

        chipGroup.setOnCheckedChangeListener { group, checkedId ->
            minBeds = when (checkedId) {
                R.id.chipBeds2 -> 2
                R.id.chipBeds3 -> 3
                R.id.chipBeds4 -> 4
                else -> null
            }
            if (checkedId == View.NO_ID) {
                // ensure at least "All" stays selected
                group.findViewById<Chip>(R.id.chipBedsAll)?.isChecked = true
                minBeds = null
            }
            loadListings()
        }

        btnFilter.setOnClickListener {
            Toast.makeText(requireContext(), "Filter coming soon – showing best matches.", Toast.LENGTH_SHORT).show()
        }

        loadListings()
    }

    private fun onListingSelected(item: ProspectListingSummaryDto) {
        val bundle = Bundle().apply { putString("propertyId", item.propertyId) }
        findNavController().navigate(R.id.action_prospectGallery_to_detail, bundle)
    }

    private fun loadListings(showLoading: Boolean = true) {
        lifecycleScope.launch {
            if (showLoading) {
                progress.visibility = View.VISIBLE
            }
            swipe.isRefreshing = false
            val result = repo.listings(
                city = searchQuery.takeUnless { it.isNullOrBlank() },
                minBeds = minBeds
            )
            progress.visibility = View.GONE
            result.onSuccess { page ->
                adapter.submit(page.items)
                if (page.items.isEmpty()) {
                    Toast.makeText(requireContext(), "No listings found. Try adjusting your filters.", Toast.LENGTH_SHORT).show()
                }
            }.onFailure {
                Toast.makeText(requireContext(), it.message ?: "Could not load listings.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
