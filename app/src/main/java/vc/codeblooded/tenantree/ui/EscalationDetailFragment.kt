package vc.codeblooded.tenantree.ui

import android.os.Bundle
import android.view.*
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.AdminQueueRepository
import vc.codeblooded.tenantree.data.AuthError
import vc.codeblooded.tenantree.data.AuthResult
import vc.codeblooded.tenantree.data.remote.EscalationDetailDto
import vc.codeblooded.tenantree.data.remote.EscalationMessageDto
import kotlinx.coroutines.launch

class EscalationDetailFragment : Fragment() {

    private lateinit var repo: AdminQueueRepository
    private lateinit var tvTitle: TextView
    private lateinit var tvBadges: TextView
    private lateinit var list: RecyclerView
    private lateinit var etReply: EditText
    private lateinit var btnSend: ImageButton
    private lateinit var btnAssign: ImageButton
    private lateinit var btnResolve: ImageButton

    private var id: String = ""
    private val adapter = MessagesAdapter()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_escalation_detail, container, false)

    override fun onResume() {
        super.onResume()
        val w = requireActivity().window
        w.statusBarColor = requireContext().getColor(R.color.brand_ink_900)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightStatusBars = false
        w.navigationBarColor = requireContext().getColor(R.color.white)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightNavigationBars = true
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        repo = AdminQueueRepository.get(requireContext())
        id = requireArguments().getString("id") ?: ""

        tvTitle = view.findViewById(R.id.tvTitle)
        tvBadges = view.findViewById(R.id.tvBadges)
        list = view.findViewById(R.id.recycler)
        etReply = view.findViewById(R.id.etReply)
        btnSend = view.findViewById(R.id.btnSend)
        btnAssign = view.findViewById(R.id.btnAssign)
        btnResolve = view.findViewById(R.id.btnResolve)

        list.layoutManager = LinearLayoutManager(requireContext())
        list.adapter = adapter

        btnSend.setOnClickListener { sendReply() }
        btnAssign.setOnClickListener { promptAssign() }
        btnResolve.setOnClickListener { resolve() }

        load()
    }

    private fun load() {
        lifecycleScope.launch {
            when (val r = repo.detail(id)) {
                is AuthResult.Success -> bind(r.data)
                is AuthResult.Error -> toast(errorText(r.error))
            }
        }
    }

    private fun bind(d: EscalationDetailDto) {
        tvTitle.text = d.subject
        tvBadges.text = "${d.status} • ${d.priority} • ${d.customerName ?: d.customerEmail ?: ""}"
        adapter.submit(d.messages)
        list.scrollToPosition(adapter.itemCount - 1)
    }

    private fun sendReply() {
        val msg = etReply.text?.toString()?.trim().orEmpty()
        if (msg.isBlank()) { toast("Type a reply"); return }
        etReply.setText("")
        lifecycleScope.launch {
            when (val r = repo.reply(id, msg)) {
                is AuthResult.Success -> load()
                is AuthResult.Error -> toast(errorText(r.error))
            }
        }
    }

    private fun promptAssign() {
        val input = EditText(requireContext())
        input.hint = "Assignee name (optional)"
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Assign")
            .setView(input)
            .setPositiveButton("Assign") { d, _ ->
                val name = input.text?.toString()?.trim().takeIf { !it.isNullOrEmpty() }
                lifecycleScope.launch {
                    when (val r = repo.assign(id, name)) {
                        is AuthResult.Success -> { toast("Assigned"); load() }
                        is AuthResult.Error -> toast(errorText(r.error))
                    }
                }
                d.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun resolve() {
        lifecycleScope.launch {
            when (val r = repo.resolve(id)) {
                is AuthResult.Success -> { toast("Resolved"); load() }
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

    // -------------------- messages adapter --------------------
    private class MessagesAdapter : RecyclerView.Adapter<MsgVH>() {
        private val items = mutableListOf<EscalationMessageDto>()
        fun submit(list: List<EscalationMessageDto>) { items.clear(); items.addAll(list); notifyDataSetChanged() }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MsgVH {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_message, parent, false)
            return MsgVH(v)
        }
        override fun getItemCount() = items.size
        override fun onBindViewHolder(h: MsgVH, pos: Int) = h.bind(items[pos])
    }

    private class MsgVH(v: View) : RecyclerView.ViewHolder(v) {
        private val tvName: TextView = v.findViewById(R.id.tvSender)
        private val tvBody: TextView = v.findViewById(R.id.tvBody)
        fun bind(m: EscalationMessageDto) {
            tvName.text = (m.senderName ?: m.senderType)
            tvBody.text = m.content
        }
    }
}
