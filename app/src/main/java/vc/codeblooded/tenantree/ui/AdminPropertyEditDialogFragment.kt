package vc.codeblooded.tenantree.ui

import android.app.Dialog
import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.AuthError
import vc.codeblooded.tenantree.data.AuthResult
import vc.codeblooded.tenantree.data.PropertiesRepository
import vc.codeblooded.tenantree.data.remote.CreatePropertyRequest
import vc.codeblooded.tenantree.data.remote.UpdatePropertyRequest

class AdminPropertyEditDialogFragment : DialogFragment() {

    companion object {
        private const val ARG_ID = "id"
        private const val ARG_NAME = "name"
        private const val ARG_CITY = "city"
        private const val ARG_AREA = "area"
        private const val ARG_STATUS = "status"

        const val RESULT_KEY = "propertySaved"

        fun newInstance(
            id: String?,
            name: String? = null,
            city: String? = null,
            area: String? = null,
            status: String? = null
        ) = AdminPropertyEditDialogFragment().apply {
            arguments = bundleOf(
                ARG_ID to id,
                ARG_NAME to name,
                ARG_CITY to city,
                ARG_AREA to area,
                ARG_STATUS to status
            )
        }
    }

    private lateinit var repo: PropertiesRepository
    private lateinit var etName: TextInputEditText
    private lateinit var etCity: TextInputEditText
    private lateinit var etArea: TextInputEditText
    private lateinit var etStatus: TextInputEditText
    private lateinit var btnSave: MaterialButton
    private lateinit var btnCancel: MaterialButton

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val d = Dialog(requireContext())
        d.requestWindowFeature(Window.FEATURE_NO_TITLE)
        d.setContentView(R.layout.dialog_admin_property_edit)
        d.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        d.window?.setBackgroundDrawableResource(android.R.color.transparent)
        return d
    }

    override fun onStart() {
        super.onStart()
        dialog?.findViewById<View>(R.id.root)?.let { root ->
            repo = PropertiesRepository.get(requireContext())
            etName = root.findViewById(R.id.etName)
            etCity = root.findViewById(R.id.etCity)
            etArea = root.findViewById(R.id.etArea)
            etStatus = root.findViewById(R.id.etStatus)
            btnSave = root.findViewById(R.id.btnSave)
            btnCancel = root.findViewById(R.id.btnCancel)


            etName.setText(arguments?.getString(ARG_NAME))
            etCity.setText(arguments?.getString(ARG_CITY))
            etArea.setText(arguments?.getString(ARG_AREA))
            etStatus.setText(arguments?.getString(ARG_STATUS) ?: "Active")

            btnCancel.setOnClickListener { dismiss() }
            btnSave.setOnClickListener { onSave() }
        }
    }

    private fun onSave() {
        val id = arguments?.getString(ARG_ID)
        val name = etName.text?.toString()?.trim().orEmpty()
        val city = etCity.text?.toString()?.trim()?.ifBlank { null }
        val area = etArea.text?.toString()?.trim()?.ifBlank { null }
        val status = etStatus.text?.toString()?.trim()?.ifBlank { "Active" } ?: "Active"

        if (name.isBlank()) {
            toast("Name is required")
            return
        }

        btnSave.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            val res = if (id == null) {
                repo.create(CreatePropertyRequest(name = name, city = city, area = area, addressLine = null, status = status))
            } else {
                repo.update(id, UpdatePropertyRequest(name = name, city = city, area = area, addressLine = null, status = status))
            }

            when (res) {
                is AuthResult.Success -> {
                    parentFragmentManager.setFragmentResult(RESULT_KEY, Bundle.EMPTY)
                    dismiss()
                }
                is AuthResult.Error -> toast(errorText(res.error))
            }

            btnSave.isEnabled = true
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
}
