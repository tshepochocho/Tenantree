package vc.codeblooded.tenantree.ui.common

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import vc.codeblooded.tenantree.R

data class ChatMessage(
    val sender: Sender,
    val content: String
) {
    enum class Sender { USER, ASSISTANT }
}

class ChatMessageAdapter : RecyclerView.Adapter<ChatMessageAdapter.ViewHolder>() {

    private val items = mutableListOf<ChatMessage>()

    fun submit(list: List<ChatMessage>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    fun append(message: ChatMessage) {
        items.add(message)
        notifyItemInserted(items.lastIndex)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat_message, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val card: MaterialCardView = itemView.findViewById(R.id.cardMessage)
        private val tvContent: TextView = itemView.findViewById(R.id.tvContent)

        fun bind(message: ChatMessage) {
            tvContent.text = message.content
            val context = itemView.context
            if (message.sender == ChatMessage.Sender.USER) {
                card.setCardBackgroundColor(ContextCompat.getColor(context, R.color.brand_green_500))
                tvContent.setTextColor(ContextCompat.getColor(context, R.color.white))
                (card.layoutParams as ViewGroup.MarginLayoutParams).apply {
                    marginStart = 80
                    marginEnd = 0
                }
                card.layoutDirection = View.LAYOUT_DIRECTION_RTL
            } else {
                card.setCardBackgroundColor(ContextCompat.getColor(context, R.color.neutral_100))
                tvContent.setTextColor(ContextCompat.getColor(context, R.color.brand_ink_900))
                (card.layoutParams as ViewGroup.MarginLayoutParams).apply {
                    marginStart = 0
                    marginEnd = 80
                }
                card.layoutDirection = View.LAYOUT_DIRECTION_LTR
            }
        }
    }
}

