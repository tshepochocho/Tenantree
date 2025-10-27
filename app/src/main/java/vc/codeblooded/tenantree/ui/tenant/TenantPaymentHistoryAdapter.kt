package vc.codeblooded.tenantree.ui.tenant

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.remote.TenantPaymentHistoryItemDto
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class TenantPaymentHistoryAdapter : RecyclerView.Adapter<TenantPaymentHistoryAdapter.ViewHolder>() {

    private val items = mutableListOf<TenantPaymentHistoryItemDto>()

    fun submit(list: List<TenantPaymentHistoryItemDto>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tenant_payment, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvInvoice: TextView = itemView.findViewById(R.id.tvInvoice)
        private val tvDueDate: TextView = itemView.findViewById(R.id.tvDueDate)
        private val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        private val tvPayments: TextView = itemView.findViewById(R.id.tvPayments)

        fun bind(item: TenantPaymentHistoryItemDto) {
            tvInvoice.text = item.reference
            tvDueDate.text = "Due ${formatDate(item.dueDate)}"
            tvAmount.text = "R${String.format("%,.0f", item.amount)}"
            tvStatus.text = item.status
            val payments = if (item.payments.isEmpty()) {
                "No payments recorded"
            } else {
                item.payments.joinToString { payment ->
                    val date = payment.paidAtUtc ?: payment.createdAtUtc
                    "${formatDate(date)} • R${String.format("%,.0f", payment.amount)}"
                }
            }
            tvPayments.text = payments
        }

        private fun formatDate(iso: String): String {
            return try {
                OffsetDateTime.parse(iso).format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
            } catch (ex: DateTimeParseException) {
                iso
            }
        }
    }
}

