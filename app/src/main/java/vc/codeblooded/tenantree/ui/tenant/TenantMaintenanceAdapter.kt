package vc.codeblooded.tenantree.ui.tenant

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.remote.TenantMaintenanceSummaryDto
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class TenantMaintenanceAdapter(
    private val onClick: (TenantMaintenanceSummaryDto) -> Unit
) : RecyclerView.Adapter<TenantMaintenanceAdapter.ViewHolder>() {

    private val items = mutableListOf<TenantMaintenanceSummaryDto>()

    fun submit(list: List<TenantMaintenanceSummaryDto>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tenant_maintenance, parent, false)
        return ViewHolder(view, onClick)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(
        itemView: View,
        private val onClick: (TenantMaintenanceSummaryDto) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        private val tvUpdated: TextView = itemView.findViewById(R.id.tvUpdated)

        fun bind(item: TenantMaintenanceSummaryDto) {
            tvTitle.text = item.title
            tvCategory.text = "${item.category} • ${item.priority}"
            tvStatus.text = item.status
            tvUpdated.text = "Updated ${formatDate(item.updatedAtUtc)}"
            itemView.setOnClickListener { onClick(item) }
        }

        private fun formatDate(iso: String): String {
            return try {
                OffsetDateTime.parse(iso).format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"))
            } catch (ex: DateTimeParseException) {
                iso
            }
        }
    }
}

