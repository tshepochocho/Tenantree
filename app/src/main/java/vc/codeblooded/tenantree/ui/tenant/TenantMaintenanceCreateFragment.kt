package vc.codeblooded.tenantree.ui.tenant

import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.TenantMobileRepository
import vc.codeblooded.tenantree.data.remote.TenantMaintenanceCreateRequest
import kotlinx.coroutines.launch
import androidx.navigation.fragment.findNavController

class TenantMaintenanceCreateFragment : Fragment() {

    private lateinit var repo: TenantMobileRepository
    private lateinit var photoContainer: LinearLayout
    private val photosBase64 = mutableListOf<String>()

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { addPhoto(it) }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_tenant_maintenance_create, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repo = TenantMobileRepository.get(requireContext())

        photoContainer = view.findViewById(R.id.layoutPhotos)
        view.findViewById<MaterialButton>(R.id.btnAddPhoto).setOnClickListener {
            pickImage.launch("image/*")
        }
        view.findViewById<MaterialButton>(R.id.btnSubmit).setOnClickListener {
            submitRequest(view)
        }
    }

    private fun addPhoto(uri: Uri) {
        try {
            val bytes = requireContext().contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IllegalStateException("Unable to read image.")
            val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            photosBase64.add(base64)

            val view = layoutInflater.inflate(R.layout.view_photo_item, photoContainer, false)
            view.findViewById<ImageView>(R.id.imageView).setImageURI(uri)
            view.findViewById<ImageButton>(R.id.btnRemove).setOnClickListener {
                photoContainer.removeView(view)
                photosBase64.remove(base64)
            }
            photoContainer.addView(view)
        } catch (ex: Exception) {
            Toast.makeText(requireContext(), "Could not add photo: ${ex.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun submitRequest(root: View) {
        val category = root.findViewById<TextInputEditText>(R.id.etCategory).text?.toString()?.trim().orEmpty()
        val priority = root.findViewById<TextInputEditText>(R.id.etPriority).text?.toString()?.trim().orEmpty()
        val title = root.findViewById<TextInputEditText>(R.id.etTitle).text?.toString()?.trim()
        val description = root.findViewById<TextInputEditText>(R.id.etDescription).text?.toString()?.trim().orEmpty()
        val location = root.findViewById<TextInputEditText>(R.id.etLocation).text?.toString()?.trim()

        if (description.isBlank()) {
            Toast.makeText(requireContext(), "Please describe the issue.", Toast.LENGTH_SHORT).show()
            return
        }

        val request = TenantMaintenanceCreateRequest(
            title = title,
            category = if (category.isBlank()) "General" else category,
            description = description,
            priority = if (priority.isBlank()) "Normal" else priority,
            location = location,
            photos = photosBase64.toList()
        )

        lifecycleScope.launch {
            repo.createMaintenance(request).onSuccess {
                Toast.makeText(requireContext(), "Request submitted.", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }.onFailure {
                Toast.makeText(requireContext(), it.message ?: "Could not submit request.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
