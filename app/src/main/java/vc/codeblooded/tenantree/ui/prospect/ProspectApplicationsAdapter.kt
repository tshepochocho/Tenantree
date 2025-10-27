package vc.codeblooded.tenantree.ui.prospect

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.remote.ProspectApplicationStatusDto
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class ProspectApplicationsAdapter : RecyclerView.Adapter<ProspectApplicationsAdapter.ViewHolder>() {

    private val items = mutableListOf<ProspectApplicationStatusDto>()

    fun submit(list: List<ProspectApplicationStatusDto>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_prospect_application, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvSubject: TextView = itemView.findViewById(R.id.tvSubject)
        private val tvProperty: TextView = itemView.findViewById(R.id.tvProperty)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        private val tvTimestamp: TextView = itemView.findViewById(R.id.tvTimestamp)

        fun bind(item: ProspectApplicationStatusDto) {
            tvSubject.text = item.subject
            val property = buildString {
                append(item.propertyName ?: "Property")
                item.unitCode?.let { append(" • ").append(it) }
            }
            tvProperty.text = property
            tvStatus.text = "Status: ${item.status}"
            tvTimestamp.text = "Submitted ${formatDate(item.createdAtUtc)}"
        }

        private fun formatDate(iso: String): String {
            return try {
                val odt = OffsetDateTime.parse(iso)
                odt.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
            } catch (ex: DateTimeParseException) {
                iso
            }
        }
    }
}

