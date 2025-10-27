package vc.codeblooded.tenantree.ui

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.view.*
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.*
import vc.codeblooded.tenantree.data.remote.PropertyDto
import vc.codeblooded.tenantree.ui.widgets.ChartView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.*

class AdminReportsFragment : Fragment() {

    private lateinit var repo: AdminReportsRepository
    private lateinit var etFrom: TextInputEditText
    private lateinit var etTo: TextInputEditText
    private lateinit var btnSelectProps: MaterialButton
    private lateinit var btnGenerate: MaterialButton
    private lateinit var btnExport: MaterialButton
    private lateinit var btnShare: MaterialButton
    private lateinit var chart: ChartView

    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private var selectedProps: List<PropertyDto> = emptyList()
    private var chosenIds: MutableSet<String> = mutableSetOf()

    private val createPdfLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri: Uri? ->
        if (uri != null && pendingPdfBytes != null) writeBytes(uri, pendingPdfBytes!!)
        pendingPdfBytes = null
    }
    private var pendingPdfBytes: ByteArray? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?)
            : View = inflater.inflate(R.layout.fragment_admin_reports, container, false)

    override fun onResume() {
        super.onResume()
        val w = requireActivity().window
        w.statusBarColor = requireContext().getColor(R.color.brand_ink_900)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightStatusBars = false
        w.navigationBarColor = requireContext().getColor(R.color.white)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightNavigationBars = true
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        repo = AdminReportsRepository.get(requireContext())

        etFrom = view.findViewById(R.id.etFrom)
        etTo = view.findViewById(R.id.etTo)
        btnSelectProps = view.findViewById(R.id.btnSelectProps)
        btnGenerate = view.findViewById(R.id.btnGenerate)
        btnExport = view.findViewById(R.id.btnExportPdf)
        btnShare = view.findViewById(R.id.btnShare)
        chart = view.findViewById(R.id.chart)

        // defaults: last 6 months
        val cal = Calendar.getInstance()
        etTo.setText(sdf.format(cal.time))
        cal.add(Calendar.MONTH, -5); cal.set(Calendar.DAY_OF_MONTH, 1)
        etFrom.setText(sdf.format(cal.time))

        etFrom.setOnClickListener { pickDate(etFrom) }
        etTo.setOnClickListener { pickDate(etTo) }

        btnSelectProps.setOnClickListener { showPropertyPicker() }
        btnGenerate.setOnClickListener { generate() }
        btnExport.setOnClickListener { exportPdf() }
        btnShare.setOnClickListener { share() }

        // preload properties list
        lifecycleScope.launch {
            when (val r = repo.properties()) {
                is AuthResult.Success -> { selectedProps = r.data; updatePropButton() }
                is AuthResult.Error -> toast("Failed to load properties: ${errorText(r.error)}")
            }
        }

        generate() // initial load
    }

    private fun pickDate(target: TextInputEditText) {
        val parts = (target.text?.toString() ?: "").split("-").mapNotNull { it.toIntOrNull() }
        val cal = Calendar.getInstance()
        if (parts.size == 3) cal.set(parts[0], parts[1]-1, parts[2])
        DatePickerDialog(requireContext(), { _, y, m, d -> target.setText(String.format("%04d-%02d-%02d", y, m+1, d)) },
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun showPropertyPicker() {
        if (selectedProps.isEmpty()) {
            toast("No properties found"); return
        }
        val names: Array<CharSequence> = selectedProps.map { it.name }.toTypedArray()
        val checked = selectedProps.map { chosenIds.contains(it.id) }.toBooleanArray()
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Select properties")
            .setMultiChoiceItems(names, checked) { _, which, isChecked ->
                val id = selectedProps[which].id
                if (isChecked) chosenIds.add(id) else chosenIds.remove(id)
            }
            .setPositiveButton("Done") { d, _ -> d.dismiss(); updatePropButton() }
            .setNegativeButton("Clear") { d, _ -> chosenIds.clear(); d.dismiss(); updatePropButton() }
            .show()
    }

    private fun updatePropButton() {
        btnSelectProps.text = if (chosenIds.isEmpty()) "All Ã¢â‚¬Â¢ 0 selected" else "All Ã¢â‚¬Â¢ ${chosenIds.size} selected"
    }

    private fun generate() {
        val from = etFrom.text?.toString()
        val to = etTo.text?.toString()
        val ids = if (chosenIds.isEmpty()) null else chosenIds.toList()

        btnGenerate.isEnabled = false
        lifecycleScope.launch {
            when (val r = repo.summary(from, to, ids)) {
                is AuthResult.Success -> {
                    // summary tiles
                    view?.findViewById<android.widget.TextView>(R.id.tvRevenue)?.text = "R ${r.data.totalRevenue.toInt()}"
                    view?.findViewById<android.widget.TextView>(R.id.tvOcc)?.text = "${r.data.avgOccupancyPct}%"
                    view?.findViewById<android.widget.TextView>(R.id.tvArrears)?.text = "R ${r.data.arrearsTotal.toInt()}"

                    // chart: bars = revenue, line = occupancy
                    val bars = r.data.revenuePoints.map { it.revenue.toFloat() }
                    val line = r.data.occupancyPoints.map { it.occupancyPct.toFloat() }
                    val labels = r.data.revenuePoints.map { it.monthLabel }
                    chart.setData(bars, line, labels)
                }
                is AuthResult.Error -> toast(errorText(r.error))
            }
            btnGenerate.isEnabled = true
        }
    }

    private fun exportPdf() {
        val from = etFrom.text?.toString()
        val to = etTo.text?.toString()
        val ids = if (chosenIds.isEmpty()) null else chosenIds.toList()

        lifecycleScope.launch {
            when (val r = repo.exportPdf(from, to, ids)) {
                is AuthResult.Success -> {
                    pendingPdfBytes = r.data
                    val filename = "Tenantree_Report_${System.currentTimeMillis()}.pdf"
                    createPdfLauncher.launch(filename)
                }
                is AuthResult.Error -> toast("Export failed: ${errorText(r.error)}")
            }
        }
    }

    private fun writeBytes(uri: Uri, bytes: ByteArray) {
        runCatching {
            val os: OutputStream? = requireContext().contentResolver.openOutputStream(uri)
            os.use { it?.write(bytes) }
            toast("Saved")
        }.onFailure { toast("Failed to save: ${it.message}") }
    }

    private fun share() {
        toast("Tip: Use Download PDF, then share from your Files app.")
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
