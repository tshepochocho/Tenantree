package vc.codeblooded.tenantree.ui.prospect

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import vc.codeblooded.tenantree.R

class ProspectApplicationSuccessFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_prospect_application_success, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val message = arguments?.getString("message")
        view.findViewById<TextView>(R.id.tvMessage).text =
            message ?: "We’ll email you updates shortly."

        val nav = findNavController()
        view.findViewById<MaterialButton>(R.id.btnBackBrowse).setOnClickListener {
            nav.popBackStack(R.id.prospectGalleryFragment, false)
        }
        view.findViewById<MaterialButton>(R.id.btnViewApplications).setOnClickListener {
            nav.navigate(R.id.action_prospectApplicationSuccess_to_applications)
        }
    }
}
