package vc.codeblooded.tenantree.ui

import android.os.Bundle
import android.text.TextUtils
import android.view.*
import android.widget.*
import androidx.core.view.isVisible
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.*
import vc.codeblooded.tenantree.data.remote.HistoryItemDto

class AdminCommunicationsFragment : Fragment() {

    private lateinit var repo: AdminCommunicationsRepository

    // builder controls
    private lateinit var tabSend: TextView
    private lateinit var tabHistory: TextView
    private lateinit var cardBuilder: View
    private lateinit var cardHistory: View

    private lateinit var groupAudience: RadioGroup
    private lateinit var groupPriority: RadioGroup
    private lateinit var etTitle: TextInputEditText
    private lateinit var etContent: TextInputEditText
    private lateinit var btnSend: View
    private lateinit var pbSend: ProgressBar

    // history
    private lateinit var rv: RecyclerView
    private lateinit var pbHistory: ProgressBar
    private val historyAdapter = HistoryAdapter(
        onResend = { id -> doResend(id) },
        onCancel = { id -> doCancel(id) }
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?)
            : View = inflater.inflate(R.layout.fragment_admin_communications, container, false)

    override fun onResume() {
        super.onResume()
        val w = requireActivity().window
        w.statusBarColor = requireContext().getColor(R.color.brand_ink_900)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightStatusBars = false
        w.navigationBarColor = requireContext().getColor(R.color.white)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightNavigationBars = true
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        repo = AdminCommunicationsRepository.get(requireContext())

        tabSend = view.findViewById(R.id.tabSend)
        tabHistory = view.findViewById(R.id.tabHistory)
        cardBuilder = view.findViewById(R.id.cardBuilder)
        cardHistory = view.findViewById(R.id.cardHistory)

        groupAudience = view.findViewById(R.id.groupAudience)
        groupPriority = view.findViewById(R.id.groupPriority)
        etTitle = view.findViewById(R.id.etTitle)
        etContent = view.findViewById(R.id.etContent)
        btnSend = view.findViewById(R.id.btnSend)
        pbSend = view.findViewById(R.id.pbSend)

        rv = view.findViewById(R.id.recyclerHistory)
        pbHistory = view.findViewById(R.id.pbHistory)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = historyAdapter

        tabSend.setOnClickListener { showBuilder() }
        tabHistory.setOnClickListener { showHistory() }

        btnSend.setOnClickListener { onSendClick() }

        showBuilder()
    }

    private fun showBuilder() {
        tabSend.isSelected = true; tabHistory.isSelected = false
        cardBuilder.isVisible = true
        cardHistory.isVisible = false
    }

    private fun showHistory() {
        tabSend.isSelected = false; tabHistory.isSelected = true
        cardBuilder.isVisible = false
        cardHistory.isVisible = true
        loadHistory()
    }

    private fun onSendClick() {
        val audience = when (groupAudience.checkedRadioButtonId) {
            R.id.rbTenants -> "tenants"
            R.id.rbManagers -> "managers"
            R.id.rbCaretakers -> "caretakers"
            else -> "all"
        }
        val priority = when (groupPriority.checkedRadioButtonId) {
            R.id.rbMed -> "medium"
            R.id.rbHigh -> "high"
            else -> "low"
        }
        val title = etTitle.text?.toString()?.trim().orEmpty()
        val content = etContent.text?.toString()?.trim().orEmpty()

        if (title.isBlank()) { etTitle.error = "Required"; return }
        if (content.isBlank()) { etContent.error = "Required"; return }

        pbSend.visibility = View.VISIBLE
        btnSend.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            when (val r = repo.send(audience, priority, title, content, null)) {
                is AuthResult.Success -> {
                    toast("Sent to ${r.data.recipients} recipients")
                    etTitle.setText("")
                    etContent.setText("")
                    showHistory()
                }
                is AuthResult.Error -> toast(errorText(r.error))
            }
            pbSend.visibility = View.GONE
            btnSend.isEnabled = true
        }
    }

    private fun loadHistory() {
        pbHistory.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            when (val r = repo.history()) {
                is AuthResult.Success -> historyAdapter.submitList(r.data.items)
                is AuthResult.Error -> toast(errorText(r.error))
            }
            pbHistory.visibility = View.GONE
        }
    }

    private fun doCancel(id: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            when (val r = repo.cancel(id)) {
                is AuthResult.Success -> { toast(r.data.message ?: "Cancelled"); loadHistory() }
                is AuthResult.Error -> toast(errorText(r.error))
            }
        }
    }

    private fun doResend(id: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            when (val r = repo.resend(id)) {
                is AuthResult.Success -> { toast("Queued to resend"); loadHistory() }
                is AuthResult.Error -> toast(errorText(r.error))
            }
        }
    }

    private fun toast(msg: String) =
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()

    private fun errorText(e: AuthError) = when (e) {
        is AuthError.Network      -> e.message ?: "Network error"
        is AuthError.Unauthorized -> e.message ?: "Unauthorized"
        is AuthError.Validation   -> e.message ?: "Invalid input"
        is AuthError.Server       -> e.message ?: "Server error"
        is AuthError.Unknown      -> e.message ?: "Unknown error"
    }

    // --------- History adapter ----------
    private class HistoryAdapter(
        val onResend: (String) -> Unit,
        val onCancel: (String) -> Unit
    ) : RecyclerView.Adapter<HistoryVH>() {

        private val items = mutableListOf<HistoryItemDto>()

        fun submitList(newItems: List<HistoryItemDto>) {
            items.clear(); items.addAll(newItems); notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryVH {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_admin_message, parent, false)
            return HistoryVH(v, onResend, onCancel)
        }

        override fun onBindViewHolder(holder: HistoryVH, position: Int) = holder.bind(items[position])
        override fun getItemCount(): Int = items.size
    }

    private class HistoryVH(
        itemView: View,
        val onResend: (String) -> Unit,
        val onCancel: (String) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvMeta: TextView = itemView.findViewById(R.id.tvMeta)
        private val chipPriority: TextView = itemView.findViewById(R.id.chipPriority)
        private val chipAudience: TextView = itemView.findViewById(R.id.chipAudience)
        private val btnResend: View = itemView.findViewById(R.id.btnResend)
        private val btnCancel: View = itemView.findViewById(R.id.btnCancel)

        fun bind(m: HistoryItemDto) {
            tvTitle.text = m.title
            tvMeta.text = "${m.status} â€¢ ${m.recipients} recipients â€¢ Opens ${m.opens}% â€¢ Clicks ${m.clicks}%"

            chipPriority.text = m.priority
            chipAudience.text = m.audience

            btnResend.isEnabled = m.status.equals("Sent", true)
            btnCancel.isEnabled = m.status.equals("Scheduled", true)

            btnResend.setOnClickListener { onResend(m.id) }
            btnCancel.setOnClickListener { onCancel(m.id) }
        }
    }
}

