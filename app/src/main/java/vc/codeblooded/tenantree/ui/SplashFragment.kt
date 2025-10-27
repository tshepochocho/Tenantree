package vc.codeblooded.tenantree.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.util.RoleNavigator
import vc.codeblooded.tenantree.util.TokenStore

class SplashFragment : Fragment() {

    private var navJob: Job? = null
    private var navigated = false
    private val tokenStore by lazy { TokenStore(requireContext()) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_splash, container, false)

    override fun onResume() {
        super.onResume()

        val w = requireActivity().window
        w.statusBarColor = requireContext().getColor(R.color.brand_mint_50)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightStatusBars = true
        startFlow()
    }

    override fun onPause() {
        super.onPause()

        val w = requireActivity().window
        w.statusBarColor = requireContext().getColor(R.color.brand_ink_900)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightStatusBars = false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        navJob?.cancel()
    }

    private fun startFlow() {
        navJob?.cancel()
        navigated = false

        navJob = viewLifecycleOwner.lifecycleScope.launch {
            delay(1200) // let the logo breathe

            if (!isAdded || navigated) return@launch

            val token = tokenStore.getToken()
            val nav = findNavController()
            val opts = navOptions {
                popUpTo(R.id.splashFragment) { inclusive = true }
            }
            navigated = true

            if (token.isNullOrBlank()) {

                runCatching { nav.navigate(R.id.action_splash_to_language, null, opts) }
                    .onFailure { runCatching { nav.navigate(R.id.languageFragment, null, opts) } }
                return@launch
            }

            val roles = tokenStore.getRolesCsv()
                ?.split(',')
                ?.map { it.trim() }
                .orEmpty()

            when (RoleNavigator.decide(roles)) {
                RoleNavigator.Destination.ADMIN ->
                    runCatching { nav.navigate(R.id.adminDashboardFragment, null, opts) }
                        .onFailure { runCatching { nav.navigate(R.id.action_global_to_adminDashboard) } }
                RoleNavigator.Destination.MANAGER ->
                    runCatching { nav.navigate(R.id.managerHostFragment, null, opts) }
                RoleNavigator.Destination.CARETAKER ->
                    runCatching { nav.navigate(R.id.caretakerHostFragment, null, opts) }
                RoleNavigator.Destination.TENANT ->
                    runCatching { nav.navigate(R.id.tenantHostFragment, null, opts) }
                        .onFailure { runCatching { nav.navigate(R.id.prospectHostFragment, null, opts) } }
                RoleNavigator.Destination.PROSPECT ->
                    runCatching { nav.navigate(R.id.prospectHostFragment, null, opts) }
                RoleNavigator.Destination.SIGN_IN -> {
                    tokenStore.clear()
                    runCatching { nav.navigate(R.id.action_splash_to_language, null, opts) }
                        .onFailure { runCatching { nav.navigate(R.id.languageFragment, null, opts) } }
                }
            }
        }
    }
}
