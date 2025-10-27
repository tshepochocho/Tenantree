package vc.codeblooded.tenantree.ui.prospect

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.ProspectRepository
import vc.codeblooded.tenantree.data.remote.ProspectListingSummaryDto

class ProspectMapFragment : Fragment() {

    private lateinit var repo: ProspectRepository
    private lateinit var mapImage: ImageView
    private lateinit var listAdapter: ProspectListingMiniAdapter
    private lateinit var bottomCard: MaterialCardView
    private lateinit var bottomName: TextView
    private lateinit var bottomMeta: TextView
    private lateinit var bottomRent: TextView
    private lateinit var bottomButton: MaterialButton

    private var listings: List<ProspectListingSummaryDto> = emptyList()
    private var selected: ProspectListingSummaryDto? = null
    private var searchQuery: String? = null
    private var searchJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_prospect_map, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repo = ProspectRepository.get(requireContext())
        listAdapter = ProspectListingMiniAdapter { selectListing(it, true) }

        val toolbar: MaterialToolbar = view.findViewById(R.id.toolbar)
        toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        mapImage = view.findViewById(R.id.imgMap)
        bottomCard = view.findViewById(R.id.cardBottom)
        bottomName = view.findViewById(R.id.tvPropertyName)
        bottomMeta = view.findViewById(R.id.tvPropertyMeta)
        bottomRent = view.findViewById(R.id.tvPropertyRent)
        bottomButton = view.findViewById(R.id.btnViewDetail)

        val recycler = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recyclerListings)
        recycler.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        recycler.adapter = listAdapter

        val etSearch: TextInputEditText = view.findViewById(R.id.etSearch)
        val btnReset: MaterialButton = view.findViewById(R.id.btnReset)
        val progress: ProgressBar = view.findViewById(R.id.progress)

        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchQuery = etSearch.text?.toString()?.trim()
                loadListings(progress)
                true
            } else false
        }
        etSearch.addTextChangedListener {
            searchJob?.cancel()
            searchJob = viewLifecycleOwner.lifecycleScope.launch {
                delay(300)
                searchQuery = it?.toString()?.trim()
                loadListings(progress, showLoading = false)
            }
        }

        btnReset.setOnClickListener {
            etSearch.setText("")
            searchQuery = null
            loadListings(progress)
        }

        bottomButton.setOnClickListener {
            selected?.let {
                val bundle = Bundle().apply { putString("propertyId", it.propertyId) }
                findNavController().navigate(R.id.action_prospectMap_to_detail, bundle)
            }
        }

        loadListings(progress)
    }

    private fun loadListings(progress: ProgressBar, showLoading: Boolean = true) {
        viewLifecycleOwner.lifecycleScope.launch {
            if (showLoading) progress.visibility = View.VISIBLE
            repo.listings(city = searchQuery).onSuccess { page ->
                progress.visibility = View.GONE
                listings = page.items
                listAdapter.submit(page.items)
                selectListing(page.items.firstOrNull(), false)
            }.onFailure {
                progress.visibility = View.GONE
                Toast.makeText(requireContext(), it.message ?: "Failed to load map.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun selectListing(item: ProspectListingSummaryDto?, animateToDetail: Boolean) {
        selected = item
        if (item == null) {
            bottomCard.visibility = View.GONE
            mapImage.setImageResource(R.drawable.bg_image_placeholder)
            return
        }

        bottomCard.visibility = View.VISIBLE
        bottomName.text = item.propertyName
        bottomMeta.text = "${item.city} • ${item.bedrooms} Beds • ${item.bathrooms} Baths"
        bottomRent.text = item.monthlyRent?.let { "R${String.format("%,.0f", it)} / mo" } ?: "Rate on request"

        updateStaticMap(item)

        if (animateToDetail) {
            // no animation necessary, but we could scroll list to position
        }
    }

    private fun updateStaticMap(center: ProspectListingSummaryDto?) {
        val url = buildStaticMapUrl(center, listings)
        if (url == null) {
            mapImage.setImageResource(R.drawable.bg_image_placeholder)
        } else {
            mapImage.load(url) {
                placeholder(R.drawable.bg_image_placeholder)
                error(R.drawable.bg_image_placeholder)
            }
        }
    }

    private fun buildStaticMapUrl(
        centerCandidate: ProspectListingSummaryDto?,
        allListings: List<ProspectListingSummaryDto>
    ): String? {
        val token = getString(R.string.mapbox_access_token)
        if (token.isBlank()) return null

        val valid = allListings.filter { it.latitude != null && it.longitude != null }
        if (valid.isEmpty()) return null

        val center = centerCandidate?.takeIf { it.latitude != null && it.longitude != null }
            ?: valid.first()

        val markers = valid.take(10).joinToString(",") { item ->
            val lng = item.longitude
            val lat = item.latitude
            "pin-s+1CAF82($lng,$lat)"
        }

        val zoom = 13
        val width = 600
        val height = 600
        return "https://api.mapbox.com/styles/v1/mapbox/streets-v12/static/$markers/${center.longitude},${center.latitude},$zoom/${width}x$height@2x?access_token=$token"
    }
}

