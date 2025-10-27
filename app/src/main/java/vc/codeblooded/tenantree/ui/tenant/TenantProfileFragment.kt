package vc.codeblooded.tenantree.ui.tenant

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.AuthRepository
import vc.codeblooded.tenantree.data.AuthResult
import vc.codeblooded.tenantree.data.TenantMobileRepository
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class TenantProfileFragment : Fragment() {

    private lateinit var authRepo: AuthRepository
    private lateinit var tenantRepo: TenantMobileRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_tenant_profile, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        authRepo = AuthRepository.get(requireContext())
        tenantRepo = TenantMobileRepository.get(requireContext())

        view.findViewById<MaterialButton>(R.id.btnLogOut).setOnClickListener {
            authRepo.logout()
            Toast.makeText(requireContext(), "Logged out.", Toast.LENGTH_SHORT).show()
            findNavController().navigate(R.id.action_global_to_login)
        }

        view.findViewById<SwitchMaterial>(R.id.switchNotifications).setOnCheckedChangeListener { _, isChecked ->
            Toast.makeText(requireContext(), if (isChecked) "Notifications on" else "Notifications off", Toast.LENGTH_SHORT).show()
        }

        loadProfile(view)
    }

    private fun loadProfile(root: View) {
        lifecycleScope.launch {
            when (val result = authRepo.me()) {
                is AuthResult.Success -> {
                    val me = result.data
                    val name = listOfNotNull(me.firstName, me.lastName)
                        .joinToString(" ")
                        .ifBlank { me.email }
                    root.findViewById<TextView>(R.id.tvName).text = name
                    root.findViewById<TextView>(R.id.tvEmail).text = me.email
                }
                is AuthResult.Error -> {
                    Toast.makeText(requireContext(), result.error.message ?: "Failed to load profile.", Toast.LENGTH_SHORT).show()
                }
            }

            tenantRepo.profile()
                .onSuccess { profile ->
                    root.findViewById<TextView>(R.id.tvPhone).text = profile.phone ?: "No phone"
                    profile.currentProperty?.let {
                        root.findViewById<TextView>(R.id.tvProperty).text =
                            "${it.propertyName} - Unit ${it.unitCode}"
                        root.findViewById<TextView>(R.id.tvLeaseEnd).text =
                            "Lease ends ${formatDate(it.leaseEndDate)}"
                    }
                    root.findViewById<SwitchMaterial>(R.id.switchNotifications).isChecked = profile.notificationsEnabled
                }
                .onFailure {
                    Toast.makeText(requireContext(), it.message ?: "Failed to load tenant details.", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun formatDate(iso: String): String {
        return try {
            OffsetDateTime.parse(iso).format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
        } catch (ex: DateTimeParseException) {
            iso
        }
    }
}




