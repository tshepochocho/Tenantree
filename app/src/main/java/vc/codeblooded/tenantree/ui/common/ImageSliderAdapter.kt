package vc.codeblooded.tenantree.ui.common

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import vc.codeblooded.tenantree.R

class ImageSliderAdapter : RecyclerView.Adapter<ImageSliderAdapter.ViewHolder>() {

    private val items = mutableListOf<String>()

    fun submit(images: List<String>) {
        items.clear()
        items.addAll(images.ifEmpty { listOf("") })
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_image_slider, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val image: ImageView = itemView.findViewById(R.id.imageView)

        fun bind(url: String) {
            val placeholder = R.drawable.bg_image_placeholder
            if (url.isBlank()) {
                image.setImageResource(placeholder)
            } else {
                image.load(url) {
                    placeholder(placeholder)
                    error(placeholder)
                }
            }
        }
    }
}

