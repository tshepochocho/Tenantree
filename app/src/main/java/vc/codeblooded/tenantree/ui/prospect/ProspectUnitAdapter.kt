package vc.codeblooded.tenantree.ui.prospect

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.remote.ProspectUnitDto

class ProspectUnitAdapter(
    private val onClick: (ProspectUnitDto) -> Unit
) : RecyclerView.Adapter<ProspectUnitAdapter.ViewHolder>() {

    private val items = mutableListOf<ProspectUnitDto>()

    fun submit(units: List<ProspectUnitDto>) {
        items.clear()
        items.addAll(units)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_prospect_unit, parent, false)
        return ViewHolder(view, onClick)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(
        itemView: View,
        private val onClick: (ProspectUnitDto) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvCode: TextView = itemView.findViewById(R.id.tvUnitCode)
        private val tvStats: TextView = itemView.findViewById(R.id.tvUnitStats)
        private val tvRent: TextView = itemView.findViewById(R.id.tvUnitRent)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvUnitStatus)

        fun bind(unit: ProspectUnitDto) {
            tvCode.text = unit.code
            val sqmText = unit.sqFt?.let { " • ${it} sq ft" } ?: ""
            tvStats.text = "${unit.bedrooms} Beds • ${unit.bathrooms} Baths$sqmText"
            tvRent.text = unit.monthlyRent?.let { "R${String.format("%,.0f", it)} / mo" } ?: "Rate on request"
            tvStatus.text = unit.status
            itemView.alpha = if (unit.status.equals("Available", ignoreCase = true)) 1f else 0.6f
            itemView.setOnClickListener { onClick(unit) }
        }
    }
}

