package vc.codeblooded.tenantree.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.AdminRepository
import vc.codeblooded.tenantree.data.AdminError
import vc.codeblooded.tenantree.data.AdminResult
import vc.codeblooded.tenantree.data.remote.AdminSummaryDto
import vc.codeblooded.tenantree.data.remote.RevenuePointDto

class AdminDashboardFragment : Fragment() {

    private lateinit var repo: AdminRepository

    private lateinit var tvUsers: TextView
    private lateinit var tvProps: TextView
    private lateinit var tvUnits: TextView
    private lateinit var tvOcc: TextView
    private lateinit var tvMaint: TextView
    private lateinit var tvArrears: TextView

    private lateinit var chartBars: LinearLayout
    private lateinit var tvLegendRevenue: TextView
    private lateinit var tvLegendOcc: TextView

    private lateinit var recentContainer: LinearLayout
    private lateinit var btnSeeProperties: View
    private lateinit var btnExport: View
    private lateinit var btnShare: View

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_admin_dashboard, container, false)

    override fun onResume() {
        super.onResume()
        val w = requireActivity().window
        w.statusBarColor = requireContext().getColor(R.color.brand_ink_900)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightStatusBars = false
        w.navigationBarColor = requireContext().getColor(R.color.white)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightNavigationBars = true
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        repo = AdminRepository.get(requireContext())

        tvUsers  = view.findViewById(R.id.tvUsers)
        tvProps  = view.findViewById(R.id.tvProperties)
        tvUnits  = view.findViewById(R.id.tvUnits)
        tvOcc    = view.findViewById(R.id.tvOccupancy)
        tvMaint  = view.findViewById(R.id.tvOpenMaint)
        tvArrears= view.findViewById(R.id.tvArrears)

        chartBars = view.findViewById(R.id.chartBars)
        tvLegendRevenue = view.findViewById(R.id.tvLegendRevenue)
        tvLegendOcc = view.findViewById(R.id.tvLegendOcc)

        recentContainer = view.findViewById(R.id.recentContainer)
        btnSeeProperties = view.findViewById(R.id.btnSeeProperties)
        btnExport = view.findViewById(R.id.btnExportPdf)
        btnShare = view.findViewById(R.id.btnShare)

        btnSeeProperties.setOnClickListener {
            // Make sure you have an action with this ID in nav_graph.xml
            runCatching { findNavController().navigate(R.id.action_admin_to_properties) }
        }
        btnExport.setOnClickListener { toast("Export to PDF coming soon") }
        btnShare.setOnClickListener { toast("Share coming soon") }

        load()
    }

    private fun load() {
        viewLifecycleOwner.lifecycleScope.launch {
            when (val res = repo.summary()) {
                is AdminResult.Success -> bind(res.data)
                is AdminResult.Error -> toast(errorText(res.error))
            }
        }
    }

    private fun bind(d: AdminSummaryDto) {
        tvUsers.text = d.totalUsers.toString()
        tvProps.text = d.totalProperties.toString()
        tvUnits.text = d.totalUnits.toString()
        tvOcc.text = "${d.occupancyPct}%"
        tvMaint.text = d.openMaintenance.toString()
        tvArrears.text = "R ${formatMoney(d.arrearsTotal)}"

        renderBars(d.revenue6m)
        tvLegendRevenue.text = "Revenue (last 6 months)"
        tvLegendOcc.text = "Avg occupancy: ${d.occupancyPct}%"

        recentContainer.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())
        d.recent.forEach { r ->
            val row = inflater.inflate(R.layout.item_admin_recent, recentContainer, false)
            row.findViewById<TextView>(R.id.tvType).text = r.type
            row.findViewById<TextView>(R.id.tvTitle).text = r.title
            row.findViewById<TextView>(R.id.tvTime).text = isoToFriendly(r.atUtc)
            recentContainer.addView(row)
        }
    }

    private fun renderBars(points: List<RevenuePointDto>) {
        chartBars.removeAllViews()
        if (points.isEmpty()) return
        val max = (points.maxOfOrNull { it.revenue } ?: 0.0).coerceAtLeast(1.0)
        val dp = resources.displayMetrics.density
        val maxHeight = (120 * dp).toInt()
        val minHeight = (8 * dp).toInt()
        val margin = (6 * dp).toInt()

        points.forEach { p ->
            val h = (p.revenue / max * maxHeight).toInt().coerceAtLeast(minHeight)
            val v = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(0, h, 1f).apply {
                    setMargins(margin, 0, margin, 0)
                    bottomMargin = (6 * dp).toInt()
                    topMargin = (18 * dp).toInt()
                }
                setBackgroundResource(R.drawable.bg_chart_bar_mint)
                contentDescription = "Revenue bar ${p.monthLabel}: R ${formatMoney(p.revenue)}"
            }
            chartBars.addView(v)
        }
    }

    private fun isoToFriendly(iso: String): String {

        return if (iso.length >= 16) iso.substring(0, 16).replace('T', ' ')
        else iso
    }

    private fun formatMoney(v: Double): String {
        val s = String.format(java.util.Locale.US, "%,.0f", v)
        return s.replace(",", " ")
    }

    private fun toast(msg: String) =
        android.widget.Toast.makeText(requireContext(), msg, android.widget.Toast.LENGTH_SHORT).show()

    private fun errorText(e: AdminError) = when (e) {
        is AdminError.Network -> e.message ?: "Network error"
        is AdminError.Unauthorized -> e.message ?: "Unauthorized"
        is AdminError.Server -> e.message ?: "Server error"
        is AdminError.Unknown -> e.message ?: "Unknown error"
    }
}
