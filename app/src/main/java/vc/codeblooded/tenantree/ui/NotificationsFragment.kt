package vc.codeblooded.tenantree.ui

import android.os.Bundle
import android.view.*
import android.widget.TextView
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.card.MaterialCardView
import vc.codeblooded.tenantree.R

class NotificationsFragment : Fragment() {

    private lateinit var toggle: MaterialButtonToggleGroup
    private lateinit var btnAll: MaterialButton
    private lateinit var btnPayments: MaterialButton
    private lateinit var btnMaint: MaterialButton
    private lateinit var btnSystem: MaterialButton
    private lateinit var rv: RecyclerView
    private val adapter = NotificationAdapter()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_notifications, container, false)

    override fun onResume() {
        super.onResume()
        val w = requireActivity().window
        w.statusBarColor = requireContext().getColor(R.color.brand_ink_900)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightStatusBars = false
        w.navigationBarColor = requireContext().getColor(R.color.white)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightNavigationBars = true
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        toggle = view.findViewById(R.id.toggleCats)
        btnAll = view.findViewById(R.id.btnAll)
        btnPayments = view.findViewById(R.id.btnPayments)
        btnMaint = view.findViewById(R.id.btnMaint)
        btnSystem = view.findViewById(R.id.btnSystem)

        rv = view.findViewById(R.id.rv)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.addItemDecoration(DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL))
        rv.adapter = adapter

        toggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val cat = when (checkedId) {
                R.id.btnPayments -> "payments"
                R.id.btnMaint    -> "maintenance"
                R.id.btnSystem   -> "system"
                else             -> "all"
            }
            adapter.submit(sample().filter { cat == "all" || it.category == cat })
        }

        // Default
        toggle.check(R.id.btnAll)
    }

    private fun sample(): List<NItem> = listOf(
        NItem("payments", "Payment Overdue: Unit 3C", "Due today • Tap to pay", "urgent"),
        NItem("maintenance", "Maintenance assigned", "Leaking tap • Technician ETA 1h 30m", "in progress"),
        NItem("system", "System update", "Tenantree app v2.0 now available", "update")
    )
}

/* ---------------- Items & Simple Adapter ---------------- */
data class NItem(
    val category: String,
    val title: String,
    val sub: String,
    val tag: String
)

private class NotificationAdapter : RecyclerView.Adapter<NVH>() {
    private val items = mutableListOf<NItem>()
    fun submit(list: List<NItem>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_notification, parent, false)
        return NVH(v)
    }

    override fun onBindViewHolder(holder: NVH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}

private class NVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val card: MaterialCardView = itemView.findViewById(R.id.card)
    private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
    private val tvSub: TextView = itemView.findViewById(R.id.tvSub)
    private val tvTag: TextView = itemView.findViewById(R.id.tvTag)

    fun bind(n: NItem) {
        tvTitle.text = n.title
        tvSub.text = n.sub
        tvTag.text = n.tag

    }
}
