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
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.TenantMobileRepository
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class TenantLeaseDetailFragment : Fragment() {

    private lateinit var repo: TenantMobileRepository
    private lateinit var adapter: TenantInvoiceAdapter

    private var leaseId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        leaseId = arguments?.getString("leaseId")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_tenant_lease_detail, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repo = TenantMobileRepository.get(requireContext())
        adapter = TenantInvoiceAdapter()

        val recycler = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recyclerInvoices)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        loadDetail(view)
    }

    private fun loadDetail(root: View) {
        val id = leaseId
        if (id.isNullOrBlank()) {
            Toast.makeText(requireContext(), "Lease not found.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            repo.leaseDetail(id).onSuccess { detail ->
                root.findViewById<TextView>(R.id.tvProperty).text = detail.propertyName
                root.findViewById<TextView>(R.id.tvUnit).text = "Unit ${detail.unitCode}"
                val dates = "${formatDate(detail.startDate)} - ${formatDate(detail.endDate)}"
                root.findViewById<TextView>(R.id.tvDates).text = dates
                root.findViewById<TextView>(R.id.tvMonthlyRent).text =
                    "R${String.format("%,.0f", detail.monthlyRent)} / mo"
                adapter.submit(detail.invoices)
            }.onFailure {
                Toast.makeText(requireContext(), it.message ?: "Failed to load lease.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun formatDate(iso: String): String {
        return try {
            OffsetDateTime.parse(iso).format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
        } catch (ex: DateTimeParseException) {
            iso
        }
    }
}

