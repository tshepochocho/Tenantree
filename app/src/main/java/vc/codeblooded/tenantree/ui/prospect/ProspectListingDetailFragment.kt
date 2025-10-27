package vc.codeblooded.tenantree.ui.prospect

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import coil.load
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.ProspectRepository
import vc.codeblooded.tenantree.data.remote.ProspectPropertyDetailDto
import vc.codeblooded.tenantree.data.remote.ProspectUnitDto
import vc.codeblooded.tenantree.ui.common.ImageSliderAdapter

class ProspectListingDetailFragment : Fragment() {

    private lateinit var repo: ProspectRepository
    private var propertyId: String? = null

    private lateinit var sliderAdapter: ImageSliderAdapter
    private lateinit var unitAdapter: ProspectUnitAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        propertyId = arguments?.getString("propertyId")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_prospect_listing_detail, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repo = ProspectRepository.get(requireContext())

        val toolbar: MaterialToolbar = view.findViewById(R.id.toolbar)
        toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        val viewPager: ViewPager2 = view.findViewById(R.id.vpGallery)
        val tabDots: TabLayout = view.findViewById(R.id.tabDots)
        sliderAdapter = ImageSliderAdapter()
        viewPager.adapter = sliderAdapter
        TabLayoutMediator(tabDots, viewPager) { _, _ -> }.attach()

        val recyclerUnits: androidx.recyclerview.widget.RecyclerView = view.findViewById(R.id.recyclerUnits)
        unitAdapter = ProspectUnitAdapter {
            Toast.makeText(requireContext(), "Selected ${it.code}", Toast.LENGTH_SHORT).show()
        }
        recyclerUnits.layoutManager = LinearLayoutManager(requireContext())
        recyclerUnits.adapter = unitAdapter

        view.findViewById<MaterialButton>(R.id.btnApply).setOnClickListener {
            propertyId?.let { id ->
                val bundle = Bundle().apply {
                    putString("propertyId", id)
                    putString("propertyName", view.findViewById<TextView>(R.id.tvName).text.toString())
                }
                findNavController().navigate(R.id.action_prospectListingDetail_to_application, bundle)
            }
        }

        loadDetail(view)
    }

    private fun loadDetail(root: View) {
        val progress: ProgressBar = root.findViewById(R.id.progress)
        val id = propertyId
        if (id.isNullOrBlank()) {
            Toast.makeText(requireContext(), "Invalid property.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            progress.visibility = View.VISIBLE
            repo.listingDetail(id).onSuccess {
                progress.visibility = View.GONE
                bindDetail(root, it)
            }.onFailure {
                progress.visibility = View.GONE
                Toast.makeText(requireContext(), it.message ?: "Failed to load detail.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun bindDetail(root: View, detail: ProspectPropertyDetailDto) {
        root.findViewById<TextView>(R.id.tvName).text = detail.name
        root.findViewById<TextView>(R.id.tvAddress).text =
            "${detail.address}, ${detail.city} • ${detail.propertyType}"
        root.findViewById<TextView>(R.id.tvRent).text =
            detail.startingRent?.let { "From R${String.format("%,.0f", it)} / mo" } ?: "Rate on request"
        root.findViewById<TextView>(R.id.tvDescription).text = detail.description
        root.findViewById<TextView>(R.id.tvAmenities).text =
            detail.amenities.joinToString(separator = "\n") { "• $it" }

        val chipGroup: ChipGroup = root.findViewById(R.id.chipGroupTags)
        chipGroup.removeAllViews()
        detail.tags.forEach { tag ->
            val chip = layoutInflater.inflate(R.layout.view_chip_small, chipGroup, false) as Chip
            chip.text = tag
            chipGroup.addView(chip)
        }

        sliderAdapter.submit(detail.galleryImageUrls.ifEmpty { detail.heroImageUrl?.let { listOf(it) } ?: emptyList() })
        unitAdapter.submit(detail.units)

        updateStaticMap(root.findViewById(R.id.imgMap), detail)
    }

    private fun updateStaticMap(imageView: ImageView, detail: ProspectPropertyDetailDto) {
        val lat = detail.latitude
        val lng = detail.longitude
        val token = getString(R.string.mapbox_access_token)
        if (lat == null || lng == null || token.isBlank()) {
            imageView.setImageResource(R.drawable.bg_image_placeholder)
            return
        }

        val url = "https://api.mapbox.com/styles/v1/mapbox/streets-v12/static/pin-l-home+1CAF82($lng,$lat)/$lng,$lat,14/800x600@2x?access_token=$token"
        imageView.load(url) {
            placeholder(R.drawable.bg_image_placeholder)
            error(R.drawable.bg_image_placeholder)
        }
    }
}

