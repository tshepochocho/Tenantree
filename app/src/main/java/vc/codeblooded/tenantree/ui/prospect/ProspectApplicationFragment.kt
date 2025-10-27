package vc.codeblooded.tenantree.ui.prospect

import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.ProspectRepository
import vc.codeblooded.tenantree.data.remote.ProspectApplicationRequestDto
import vc.codeblooded.tenantree.data.remote.ProspectDocumentUploadDto
import java.io.IOException

class ProspectApplicationFragment : Fragment() {

    private lateinit var repo: ProspectRepository

    private var propertyId: String? = null
    private var propertyName: String? = null
    private var unitId: String? = null

    private val uploads = mutableListOf<ProspectDocumentUploadDto>()
    private lateinit var uploadsContainer: LinearLayout

    private val pickDocument = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { addDocument(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        propertyId = arguments?.getString("propertyId")
        propertyName = arguments?.getString("propertyName")
        unitId = arguments?.getString("unitId")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_prospect_application, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repo = ProspectRepository.get(requireContext())

        val tvProperty: TextView = view.findViewById(R.id.tvProperty)
        tvProperty.text = buildString {
            append(propertyName ?: "Property")
            unitId?.let { append(" • Unit ").append(it) }
        }

        uploadsContainer = view.findViewById(R.id.layoutUploads)
        val btnAddDocument: MaterialButton = view.findViewById(R.id.btnAddDocument)
        btnAddDocument.setOnClickListener { pickDocument.launch("*/*") }

        val btnSubmit: MaterialButton = view.findViewById(R.id.btnSubmit)
        val cbConsent: MaterialCheckBox = view.findViewById(R.id.cbConsent)
        val progress: ProgressBar = view.findViewById(R.id.progress)

        btnSubmit.setOnClickListener {
            val name = view.findViewById<TextInputEditText>(R.id.etName).text?.toString()?.trim().orEmpty()
            val email = view.findViewById<TextInputEditText>(R.id.etEmail).text?.toString()?.trim().orEmpty()
            val phone = view.findViewById<TextInputEditText>(R.id.etPhone).text?.toString()?.trim().orEmpty()
            val message = view.findViewById<TextInputEditText>(R.id.etMessage).text?.toString()?.trim()

            when {
                name.isBlank() -> toast("Please enter your full name.")
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> toast("Enter a valid email address.")
                !cbConsent.isChecked -> toast("Consent is required to process your application.")
                else -> submitApplication(name, email, phone, message, progress)
            }
        }
    }

    private fun submitApplication(
        name: String,
        email: String,
        phone: String?,
        message: String?,
        progress: ProgressBar
    ) {
        val id = propertyId
        if (id.isNullOrBlank()) {
            toast("Missing property reference.")
            return
        }

        progress.visibility = View.VISIBLE
        val request = ProspectApplicationRequestDto(
            propertyId = id,
            unitId = unitId,
            fullName = name,
            email = email,
            phone = phone,
            message = message,
            documents = uploads.toList()
        )

        lifecycleScope.launch {
            repo.submitApplication(request).onSuccess {
                progress.visibility = View.GONE
                val bundle = Bundle().apply {
                    putString("message", "Reference ${it.escalationId.take(8)} created.")
                }
                findNavController().navigate(R.id.action_prospectApplication_to_success, bundle)
            }.onFailure {
                progress.visibility = View.GONE
                toast(it.message ?: "Could not submit application.")
            }
        }
    }

    private fun addDocument(uri: Uri) {
        try {
            val resolver = requireContext().contentResolver
            val name = resolveFileName(uri) ?: "document-${uploads.size + 1}"
            val bytes = resolver.openInputStream(uri)?.use { stream ->
                stream.readBytes()
            } ?: throw IOException("Empty file.")
            val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            val dto = ProspectDocumentUploadDto(name, base64)
            uploads.add(dto)
            addUploadView(dto)
        } catch (ex: Exception) {
            toast("Unable to attach file: ${ex.message}")
        }
    }

    private fun addUploadView(dto: ProspectDocumentUploadDto) {
        val view = layoutInflater.inflate(R.layout.view_upload_item, uploadsContainer, false)
        view.findViewById<TextView>(R.id.tvFileName).text = dto.fileName ?: "document"
        view.findViewById<ImageButton>(R.id.btnRemove).setOnClickListener {
            uploads.remove(dto)
            uploadsContainer.removeView(view)
        }
        uploadsContainer.addView(view)
    }

    private fun resolveFileName(uri: Uri): String? {
        val cursor = requireContext().contentResolver.query(uri, null, null, null, null)
        return cursor?.use {
            val nameIndex = it.getColumnIndex("_display_name")
            if (it.moveToFirst() && nameIndex != -1) it.getString(nameIndex) else null
        }
    }

    private fun toast(msg: String) =
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
}
