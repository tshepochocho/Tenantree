package vc.codeblooded.tenantree.ui.tenant

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.remote.TenantInvoiceDto
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class TenantInvoiceAdapter : RecyclerView.Adapter<TenantInvoiceAdapter.ViewHolder>() {

    private val items = mutableListOf<TenantInvoiceDto>()

    fun submit(list: List<TenantInvoiceDto>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tenant_invoice, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvReference: TextView = itemView.findViewById(R.id.tvReference)
        private val tvPeriod: TextView = itemView.findViewById(R.id.tvPeriod)
        private val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)

        fun bind(item: TenantInvoiceDto) {
            tvReference.text = item.reference
            tvPeriod.text = "Due ${formatDate(item.dueDate)}"
            tvAmount.text = "R${String.format("%,.0f", item.amount)}"
            tvStatus.text = item.status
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

