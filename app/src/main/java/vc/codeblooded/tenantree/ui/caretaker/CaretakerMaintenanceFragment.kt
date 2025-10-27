package vc.codeblooded.tenantree.ui.caretaker

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import vc.codeblooded.tenantree.R

class CaretakerMaintenanceFragment : Fragment() {

    private lateinit var swipeRefresh: SwipeRefreshLayout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_caretaker_maintenance, container, false)

    override fun onResume() {
        super.onResume()
        val w = requireActivity().window
        w.statusBarColor = requireContext().getColor(R.color.brand_ink_900)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightStatusBars = false
        w.navigationBarColor = requireContext().getColor(R.color.white)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightNavigationBars = true
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        swipeRefresh = view.findViewById(R.id.swipeRefresh)
        swipeRefresh.setColorSchemeResources(R.color.brand_green_500)
        swipeRefresh.setOnRefreshListener {
            // Load maintenance tasks
            swipeRefresh.isRefreshing = false
        }
    }
}
