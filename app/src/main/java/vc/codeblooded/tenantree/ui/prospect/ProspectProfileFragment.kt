package vc.codeblooded.tenantree.ui.prospect

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.AuthRepository
import vc.codeblooded.tenantree.data.AuthResult
import kotlinx.coroutines.launch

class ProspectProfileFragment : Fragment() {

    private lateinit var authRepo: AuthRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_prospect_profile, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        authRepo = AuthRepository.get(requireContext())

        val btnSwitch: MaterialButton = view.findViewById(R.id.btnContinueTenant)
        btnSwitch.setOnClickListener {
            Toast.makeText(requireContext(), "You'll gain tenant access once approved.", Toast.LENGTH_SHORT).show()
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
                    root.findViewById<TextView>(R.id.tvRole).text = "Role(s): ${me.roles.joinToString()}"
                }
                is AuthResult.Error -> {
                    Toast.makeText(requireContext(), result.error.message ?: "Failed to load profile.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
