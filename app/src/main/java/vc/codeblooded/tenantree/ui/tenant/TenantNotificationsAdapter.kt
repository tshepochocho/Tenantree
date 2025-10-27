package vc.codeblooded.tenantree.ui.tenant

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.remote.TenantNotificationDto
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class TenantNotificationsAdapter(
    private val onClick: (TenantNotificationDto) -> Unit
) : RecyclerView.Adapter<TenantNotificationsAdapter.ViewHolder>() {

    private val items = mutableListOf<TenantNotificationDto>()

    fun submit(list: List<TenantNotificationDto>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tenant_notification, parent, false)
        return ViewHolder(view, onClick)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(
        itemView: View,
        private val onClick: (TenantNotificationDto) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvContentPreview: TextView = itemView.findViewById(R.id.tvContentPreview)
        private val tvTimestamp: TextView = itemView.findViewById(R.id.tvTimestamp)

        fun bind(item: TenantNotificationDto) {
            tvTitle.text = item.title
            tvContentPreview.text = item.content
            tvTimestamp.text = formatDate(item.createdAtUtc)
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

