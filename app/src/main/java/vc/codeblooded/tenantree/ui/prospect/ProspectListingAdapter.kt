package vc.codeblooded.tenantree.ui.prospect

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.remote.ProspectListingSummaryDto

class ProspectListingAdapter(
    private val onClick: (ProspectListingSummaryDto) -> Unit
) : RecyclerView.Adapter<ProspectListingAdapter.ViewHolder>() {

    private val items = mutableListOf<ProspectListingSummaryDto>()

    fun submit(list: List<ProspectListingSummaryDto>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_prospect_listing, parent, false)
        return ViewHolder(view, onClick)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(
        itemView: View,
        private val onClick: (ProspectListingSummaryDto) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val imgHero: ImageView = itemView.findViewById(R.id.imgHero)
        private val tvName: TextView = itemView.findViewById(R.id.tvName)
        private val tvCity: TextView = itemView.findViewById(R.id.tvCity)
        private val tvRent: TextView = itemView.findViewById(R.id.tvRent)

        fun bind(item: ProspectListingSummaryDto) {
            tvName.text = item.propertyName
            tvCity.text = "${item.city} • ${item.bedrooms} Beds • ${item.bathrooms} Baths"
            tvRent.text = item.monthlyRent?.let { "R${String.format("%,.0f", it)} / mo" } ?: "Rate on request"

            val placeholder = R.drawable.bg_image_placeholder
            if (!item.heroImageUrl.isNullOrBlank()) {
                imgHero.load(item.heroImageUrl) {
                    placeholder(placeholder)
                    error(placeholder)
                    transformations(RoundedCornersTransformation(12f))
                }
            } else {
                imgHero.setImageResource(placeholder)
            }

            itemView.setOnClickListener { onClick(item) }
        }
    }
}

