package vc.codeblooded.tenantree.ui.prospect

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.navigation.fragment.findNavController
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.ui.common.ChatMessage
import vc.codeblooded.tenantree.ui.common.ChatMessageAdapter

class ProspectAssistantFragment : Fragment() {

    private lateinit var adapter: ChatMessageAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_prospect_assistant, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val toolbar: MaterialToolbar = view.findViewById(R.id.toolbar)
        toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        adapter = ChatMessageAdapter()
        val recycler = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recyclerChat)
        recycler.layoutManager = LinearLayoutManager(requireContext()).apply { stackFromEnd = true }
        recycler.adapter = adapter

        adapter.submit(
            listOf(
                ChatMessage(ChatMessage.Sender.ASSISTANT, "Hi there! Looking for properties or need help with your application?"),
                ChatMessage(ChatMessage.Sender.ASSISTANT, "Ask me about availability, booking viewings, or how to upload documents.")
            )
        )

        val etMessage: TextInputEditText = view.findViewById(R.id.etMessage)
        val btnSend: MaterialButton = view.findViewById(R.id.btnSend)

        btnSend.setOnClickListener {
            val message = etMessage.text?.toString()?.trim().orEmpty()
            if (message.isBlank()) {
                Toast.makeText(requireContext(), "Type a message to continue.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            appendMessage(ChatMessage.Sender.USER, message)
            etMessage.setText("")
            recycler.post { recycler.smoothScrollToPosition(adapter.itemCount - 1) }

            val response = when {
                message.contains("view", ignoreCase = true) ->
                    "You can tap on any property to see the gallery and request a viewing. Need me to highlight popular listings?"
                message.contains("apply", ignoreCase = true) ->
                    "Open a listing and select Apply Now. Be sure to upload your ID and latest payslip."
                message.contains("documents", ignoreCase = true) ->
                    "Accepted formats include PDF and JPG. If you have multiple files, upload them one at a time."
                else ->
                    "Thanks for reaching out. I’ll let the Tenantree team know you’re curious about \"$message\" and we’ll email you shortly."
            }
            appendMessage(ChatMessage.Sender.ASSISTANT, response)
            recycler.post { recycler.smoothScrollToPosition(adapter.itemCount - 1) }
        }
    }

    private fun appendMessage(sender: ChatMessage.Sender, content: String) {
        adapter.append(ChatMessage(sender, content))
    }
}
