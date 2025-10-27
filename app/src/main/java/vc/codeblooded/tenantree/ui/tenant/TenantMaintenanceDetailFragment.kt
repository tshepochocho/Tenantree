package vc.codeblooded.tenantree.ui.tenant

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import coil.load
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.TenantMobileRepository
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class TenantMaintenanceDetailFragment : Fragment() {

    private lateinit var repo: TenantMobileRepository
    private var requestId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestId = arguments?.getString("requestId")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_tenant_maintenance_detail, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repo = TenantMobileRepository.get(requireContext())
        loadDetail(view)
    }

    private fun loadDetail(root: View) {
        val id = requestId
        if (id.isNullOrBlank()) {
            Toast.makeText(requireContext(), "Request not found.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            repo.maintenanceDetail(id).onSuccess { detail ->
                root.findViewById<TextView>(R.id.tvTitle).text = detail.title
                root.findViewById<TextView>(R.id.tvMeta).text = "${detail.category} • ${detail.priority}"
                root.findViewById<TextView>(R.id.tvStatus).text = detail.status
                root.findViewById<TextView>(R.id.tvDescription).text = detail.description

                val container = root.findViewById<LinearLayout>(R.id.layoutPhotos)
                container.removeAllViews()
                detail.imageUrls.forEach { url ->
                    val image = ImageView(requireContext())
                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        resources.getDimensionPixelSize(R.dimen.maintenance_photo_height)
                    )
                    params.topMargin = resources.getDimensionPixelSize(R.dimen.spacing_small)
                    image.layoutParams = params
                    image.scaleType = ImageView.ScaleType.CENTER_CROP
                    image.load(url) {
                        placeholder(R.drawable.bg_image_placeholder)
                        error(R.drawable.bg_image_placeholder)
                    }
                    container.addView(image)
                }
            }.onFailure {
                Toast.makeText(requireContext(), it.message ?: "Failed to load maintenance detail.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

