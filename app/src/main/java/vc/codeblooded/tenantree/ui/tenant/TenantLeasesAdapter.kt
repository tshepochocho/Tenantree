package vc.codeblooded.tenantree.ui.tenant

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.remote.TenantLeaseSummaryDto
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class TenantLeasesAdapter(
    private val onClick: (TenantLeaseSummaryDto) -> Unit
) : RecyclerView.Adapter<TenantLeasesAdapter.ViewHolder>() {

    private val items = mutableListOf<TenantLeaseSummaryDto>()

    fun submit(list: List<TenantLeaseSummaryDto>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tenant_lease, parent, false)
        return ViewHolder(view, onClick)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(
        itemView: View,
        private val onClick: (TenantLeaseSummaryDto) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvPropertyName: TextView = itemView.findViewById(R.id.tvPropertyName)
        private val tvUnit: TextView = itemView.findViewById(R.id.tvUnit)
        private val tvDates: TextView = itemView.findViewById(R.id.tvDates)
        private val tvMonthlyRent: TextView = itemView.findViewById(R.id.tvMonthlyRent)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)

        fun bind(item: TenantLeaseSummaryDto) {
            tvPropertyName.text = item.propertyName
            tvUnit.text = "Unit ${item.unitCode}"
            tvDates.text = "${formatDate(item.startDate)} - ${formatDate(item.endDate)}"
            tvMonthlyRent.text = "R${String.format("%,.0f", item.monthlyRent)} / mo"
            tvStatus.text = item.status
            itemView.setOnClickListener { onClick(item) }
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

