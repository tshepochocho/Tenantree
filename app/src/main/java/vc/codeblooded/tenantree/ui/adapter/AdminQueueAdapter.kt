package vc.codeblooded.tenantree.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.remote.EscalationItemDto

class AdminQueueAdapter(
    private val onClick: (EscalationItemDto) -> Unit
) : RecyclerView.Adapter<AdminQueueAdapter.VH>() {

    private val items = mutableListOf<EscalationItemDto>()

    fun submit(newItems: List<EscalationItemDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_escalation, parent, false)
        return VH(v, onClick)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])

    class VH(itemView: View, val onClick: (EscalationItemDto) -> Unit) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvMeta: TextView = itemView.findViewById(R.id.tvMeta)
        private val tvBadgeStatus: TextView = itemView.findViewById(R.id.tvBadgeStatus)
        private val tvBadgePriority: TextView = itemView.findViewById(R.id.tvBadgePriority)
        private val tvPreview: TextView = itemView.findViewById(R.id.tvPreview)

        private var current: EscalationItemDto? = null

        init {
            itemView.setOnClickListener { current?.let(onClick) }
        }

        fun bind(it: EscalationItemDto) {
            current = it
            tvTitle.text = it.subject
            tvMeta.text = listOfNotNull(it.customerName ?: it.customerEmail, it.assignedToName).joinToString(" • ")
            tvBadgeStatus.text = it.status
            tvBadgePriority.text = it.priority
            tvPreview.text = it.lastMessagePreview ?: "No messages yet"
        }
    }
}
