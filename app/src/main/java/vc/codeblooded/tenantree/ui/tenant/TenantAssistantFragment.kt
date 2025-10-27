package vc.codeblooded.tenantree.ui.tenant

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.navigation.fragment.findNavController
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.TenantMobileRepository
import vc.codeblooded.tenantree.data.remote.TenantAssistantMessageDto
import vc.codeblooded.tenantree.data.remote.TenantAssistantQuickActionDto
import vc.codeblooded.tenantree.data.remote.TenantAssistantSendRequest
import vc.codeblooded.tenantree.ui.common.ChatMessage
import vc.codeblooded.tenantree.ui.common.ChatMessageAdapter
import kotlinx.coroutines.launch

class TenantAssistantFragment : Fragment() {

    private lateinit var repo: TenantMobileRepository
    private lateinit var adapter: ChatMessageAdapter
    private var threadId: String? = null
    private lateinit var chipGroup: ChipGroup

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_tenant_assistant, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repo = TenantMobileRepository.get(requireContext())
        adapter = ChatMessageAdapter()

        val toolbar: MaterialToolbar = view.findViewById(R.id.toolbar)
        toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        val recycler = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recyclerChat)
        recycler.layoutManager = LinearLayoutManager(requireContext()).apply { stackFromEnd = true }
        recycler.adapter = adapter

        chipGroup = view.findViewById(R.id.chipActions)

        val etMessage: TextInputEditText = view.findViewById(R.id.etMessage)
        val btnSend: MaterialButton = view.findViewById(R.id.btnSend)
        btnSend.setOnClickListener {
            val text = etMessage.text?.toString()?.trim().orEmpty()
            if (text.isBlank()) {
                Toast.makeText(requireContext(), "Type a message.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            sendMessage(TenantAssistantSendRequest(message = text, actionId = null))
            etMessage.setText("")
        }

        loadThread()
    }

    private fun loadThread() {
        lifecycleScope.launch {
            repo.assistantThread().onSuccess { thread ->
                threadId = thread.threadId
                adapter.submit(thread.messages.map { it.asChatMessage() })
                bindQuickActions(thread.quickActions)
            }.onFailure {
                Toast.makeText(requireContext(), it.message ?: "Assistant unavailable.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun bindQuickActions(actions: List<TenantAssistantQuickActionDto>) {
        chipGroup.removeAllViews()
        actions.forEach { action ->
            val chip = layoutInflater.inflate(R.layout.view_chip_small, chipGroup, false) as Chip
            chip.text = action.label
            chip.setOnClickListener { sendMessage(TenantAssistantSendRequest(message = null, actionId = action.actionId)) }
            chipGroup.addView(chip)
        }
    }

    private fun sendMessage(request: TenantAssistantSendRequest) {
        val id = threadId
        if (id == null) {
            Toast.makeText(requireContext(), "Assistant thread not ready.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            repo.assistantSend(request).onSuccess { res ->
                threadId = res.threadId
                res.messages.forEach { msg -> adapter.append(msg.asChatMessage()) }
                bindQuickActions(res.quickActions)
                view?.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recyclerChat)?.post {
                    adapter.itemCount.takeIf { it > 0 }?.let { count ->
                        view?.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recyclerChat)?.smoothScrollToPosition(count - 1)
                    }
                }
            }.onFailure {
                Toast.makeText(requireContext(), it.message ?: "Failed to send message.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun TenantAssistantMessageDto.asChatMessage(): ChatMessage {
        val senderType = sender.lowercase()
        val sender = if (senderType == "tenant") ChatMessage.Sender.USER else ChatMessage.Sender.ASSISTANT
        return ChatMessage(sender, content)
    }
}


