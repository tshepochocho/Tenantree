package vc.codeblooded.tenantree.ui.tenant

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.TenantMobileRepository
import vc.codeblooded.tenantree.data.remote.TenantPayFastFormDto
import vc.codeblooded.tenantree.data.remote.TenantPaymentHistoryItemDto
import kotlinx.coroutines.launch
import androidx.navigation.fragment.findNavController
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class TenantPaymentsFragment : Fragment() {

    private lateinit var repo: TenantMobileRepository
    private lateinit var adapter: TenantPaymentHistoryAdapter
    private var overviewAmount: Double? = null
    private var overviewDueDate: String? = null
    private var overviewInvoiceId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_tenant_payments, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repo = TenantMobileRepository.get(requireContext())
        adapter = TenantPaymentHistoryAdapter()

        val toolbar: MaterialToolbar = view.findViewById(R.id.toolbar)
        toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        val recycler = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recyclerHistory)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        val swipe: SwipeRefreshLayout = view.findViewById(R.id.swipeRefresh)
        swipe.setOnRefreshListener { fetchData() }

        view.findViewById<MaterialButton>(R.id.btnMakePayment).setOnClickListener {
            startPayFastFlow()
        }

        fetchData()
    }

    private fun fetchData() {
        val swipe = view?.findViewById<SwipeRefreshLayout>(R.id.swipeRefresh)
        swipe?.isRefreshing = true
        lifecycleScope.launch {
            repo.paymentOverview().onSuccess { bindOverview(it) }
                .onFailure { Toast.makeText(requireContext(), it.message ?: "Failed to load overview.", Toast.LENGTH_SHORT).show() }

            repo.paymentHistory().onSuccess { bindHistory(it) }
                .onFailure { Toast.makeText(requireContext(), it.message ?: "Failed to load history.", Toast.LENGTH_SHORT).show() }
            swipe?.isRefreshing = false
        }
    }

    private fun bindOverview(dto: vc.codeblooded.tenantree.data.remote.TenantPaymentOverviewDto) {
        overviewAmount = dto.amountDue ?: dto.outstandingBalance
        overviewDueDate = dto.dueDate
        overviewInvoiceId = dto.invoiceId

        view?.findViewById<TextView>(R.id.tvOverviewAmount)?.text =
            "R${String.format("%,.0f", overviewAmount ?: 0.0)}"
        view?.findViewById<TextView>(R.id.tvOverviewStatus)?.text =
            dto.status + if (dto.isOverdue) " • Overdue" else ""
        view?.findViewById<TextView>(R.id.tvOutstanding)?.text =
            "Outstanding: R${String.format("%,.0f", dto.outstandingBalance)}"
    }

    private fun bindHistory(items: List<TenantPaymentHistoryItemDto>) {
        adapter.submit(items)
    }

    private fun startPayFastFlow() {
        val amount = overviewAmount
        if (amount == null || amount <= 0) {
            Toast.makeText(requireContext(), "No outstanding amount to settle.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            repo.initiatePayFast(
                vc.codeblooded.tenantree.data.remote.TenantPayFastInitRequest(
                    amount = amount,
                    dueDate = overviewDueDate,
                    invoiceId = overviewInvoiceId,
                    itemDescription = "Tenant rent payment"
                )
            ).onSuccess { showPayFastDialog(it) }
                .onFailure { Toast.makeText(requireContext(), it.message ?: "Could not start PayFast payment.", Toast.LENGTH_SHORT).show() }
        }
    }

    private fun showPayFastDialog(form: TenantPayFastFormDto) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("PayFast Details")
            .setMessage(
                buildString {
                    appendLine("Merchant: ${form.merchantId}")
                    appendLine("Reference: ${form.paymentId}")
                    appendLine("Amount: R${String.format("%,.2f", form.amount)}")
                    appendLine()
                    append("Copy the reference to your browser and complete the secure payment.")
                }
            )
            .setPositiveButton("Copy reference") { dialog, _ ->
                val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Payment Reference", form.paymentId))
                Toast.makeText(requireContext(), "Reference copied.", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Close", null)
            .show()
    }
}
