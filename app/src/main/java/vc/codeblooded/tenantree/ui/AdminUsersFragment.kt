package vc.codeblooded.tenantree.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import android.widget.*
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.*
import vc.codeblooded.tenantree.data.remote.AdminUserDto
import vc.codeblooded.tenantree.data.remote.PagedUsersResponse

class AdminUsersFragment : Fragment() {

    private lateinit var repo: AdminUsersRepository

    private lateinit var etSearch: TextInputEditText
    private lateinit var btnSelectAll: View
    private lateinit var rv: RecyclerView

    private lateinit var footer: View
    private lateinit var tvSelected: TextView
    private lateinit var btnAssignRole: Button
    private lateinit var btnDeactivate: Button
    private lateinit var btnReactivate: Button
    private lateinit var btnResetPw: Button
    private lateinit var btnApply: Button
    private lateinit var pbLoading: ProgressBar

    private val adapter = UsersAdapter { updateFooter() }
    private var searchJob: Job? = null

    private var lastResult: PagedUsersResponse? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_admin_users, container, false)

    override fun onResume() {
        super.onResume()
        val w = requireActivity().window
        w.statusBarColor = requireContext().getColor(R.color.brand_ink_900)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightStatusBars = false
        w.navigationBarColor = requireContext().getColor(R.color.white)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightNavigationBars = true
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        repo = AdminUsersRepository.get(requireContext())

        etSearch = view.findViewById(R.id.etSearch)
        btnSelectAll = view.findViewById(R.id.btnSelectAll)
        rv = view.findViewById(R.id.recycler)
        footer = view.findViewById(R.id.footer)
        tvSelected = view.findViewById(R.id.tvSelected)
        btnAssignRole = view.findViewById(R.id.btnAssignRole)
        btnDeactivate = view.findViewById(R.id.btnDeactivate)
        btnReactivate = view.findViewById(R.id.btnReactivate)
        btnResetPw = view.findViewById(R.id.btnResetPw)
        btnApply = view.findViewById(R.id.btnApply)
        pbLoading = view.findViewById(R.id.pbLoading)

        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                debounceSearch()
            }
        })

        btnSelectAll.setOnClickListener {
            val all = adapter.currentList.toMutableList()
            val allSelected = all.all { it._selected }
            all.forEach { it._selected = !allSelected }
            adapter.submitList(all)
            updateFooter()
        }

        btnAssignRole.setOnClickListener { onAssignRole() }
        btnDeactivate.setOnClickListener { onDeactivate() }
        btnReactivate.setOnClickListener { onReactivate() }
        btnResetPw.setOnClickListener { onResetPw() }
        btnApply.setOnClickListener { toast("Nothing to apply right now") }

        load()
    }

    private fun debounceSearch() {
        searchJob?.cancel()
        searchJob = viewLifecycleOwner.lifecycleScope.launch {
            delay(350)
            load()
        }
    }

    private fun load() {
        setBusy(true)
        val q = etSearch.text?.toString()?.trim().orEmpty().ifBlank { null }

        viewLifecycleOwner.lifecycleScope.launch {
            when (val res = repo.list(q, role = null, active = null, page = 1, pageSize = 100)) {
                is AuthResult.Success -> {
                    lastResult = res.data
                    adapter.submitList(res.data.items.map { SelectableUser(it) })
                }
                is AuthResult.Error -> toast(errorText(res.error))
            }
            setBusy(false)
            updateFooter()
        }
    }

    private fun selectedIds(): List<String> =
        adapter.currentList.filter { it._selected }.map { it.dto.id }

    private fun onAssignRole() {
        val ids = selectedIds()
        if (ids.isEmpty()) { toast("Select users first"); return }

        val roles = arrayOf("Administrator", "PropertyManager", "Tenant", "CareTaker", "ProspectTenant")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Assign Role")
            .setItems(roles) { d, idx ->
                viewLifecycleOwner.lifecycleScope.launch {
                    setBusy(true)
                    when (val res = repo.assignRole(ids, roles[idx])) {
                        is AuthResult.Success -> { toast(res.data.message ?: "Updated"); load() }
                        is AuthResult.Error -> toast(errorText(res.error))
                    }
                    setBusy(false)
                }
                d.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun onDeactivate() {
        val ids = selectedIds()
        if (ids.isEmpty()) { toast("Select users first"); return }
        viewLifecycleOwner.lifecycleScope.launch {
            setBusy(true)
            when (val res = repo.deactivate(ids)) {
                is AuthResult.Success -> { toast(res.data.message ?: "Deactivated"); load() }
                is AuthResult.Error -> toast(errorText(res.error))
            }
            setBusy(false)
        }
    }

    private fun onReactivate() {
        val ids = selectedIds()
        if (ids.isEmpty()) { toast("Select users first"); return }
        viewLifecycleOwner.lifecycleScope.launch {
            setBusy(true)
            when (val res = repo.reactivate(ids)) {
                is AuthResult.Success -> { toast(res.data.message ?: "Reactivated"); load() }
                is AuthResult.Error -> toast(errorText(res.error))
            }
            setBusy(false)
        }
    }

    private fun onResetPw() {
        val ids = selectedIds()
        if (ids.isEmpty()) { toast("Select a user first"); return }
        if (ids.size > 1) { toast("Reset one user at a time"); return }
        val id = ids.first()

        viewLifecycleOwner.lifecycleScope.launch {
            setBusy(true)
            when (val res = repo.resetPassword(id)) {
                is AuthResult.Success -> {
                    val temp = res.data.tempPassword ?: "(generated)"
                    MaterialAlertDialogBuilder(requireContext())
                        .setIcon(R.drawable.ic_lock_24)
                        .setTitle("Temporary password created")
                        .setMessage("Give this to the user:\n\n$temp")
                        .setPositiveButton("OK", null)
                        .show()
                }
                is AuthResult.Error -> toast(errorText(res.error))
            }
            setBusy(false)
        }
    }

    private fun updateFooter() {
        val sel = adapter.currentList.count { it._selected }
        tvSelected.text = "$sel selected"
        footer.visibility = if (sel > 0) View.VISIBLE else View.GONE
    }

    private fun setBusy(busy: Boolean) {
        pbLoading.visibility = if (busy) View.VISIBLE else View.GONE
        btnAssignRole.isEnabled = !busy
        btnDeactivate.isEnabled = !busy
        btnReactivate.isEnabled = !busy
        btnResetPw.isEnabled = !busy
        btnApply.isEnabled = !busy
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

    // ---------------- Recycler ----------------

    private data class SelectableUser(val dto: AdminUserDto, var _selected: Boolean = false)

    private class UsersAdapter(private val onToggle: () -> Unit)
        : ListAdapter<SelectableUser, UsersAdapter.VH>(DIFF) {

        companion object {
            private val DIFF = object : DiffUtil.ItemCallback<SelectableUser>() {
                override fun areItemsTheSame(oldItem: SelectableUser, newItem: SelectableUser) =
                    oldItem.dto.id == newItem.dto.id
                override fun areContentsTheSame(oldItem: SelectableUser, newItem: SelectableUser) =
                    oldItem == newItem
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_admin_user, parent, false)
            return VH(v, onToggle)
        }

        override fun onBindViewHolder(holder: VH, position: Int) =
            holder.bind(getItem(position))

        class VH(itemView: View, private val onToggle: () -> Unit) : RecyclerView.ViewHolder(itemView) {
            private val cb: CheckBox = itemView.findViewById(R.id.cbSelect)
            private val tvName: TextView = itemView.findViewById(R.id.tvName)
            private val tvEmail: TextView = itemView.findViewById(R.id.tvEmail)
            private val tvRole: TextView = itemView.findViewById(R.id.tvRole)
            private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)

            fun bind(item: SelectableUser) {
                cb.setOnCheckedChangeListener(null)
                cb.isChecked = item._selected
                tvName.text = item.dto.fullName ?: item.dto.email
                tvEmail.text = item.dto.email
                tvRole.text = item.dto.roles.firstOrNull() ?: "—"

                tvStatus.text = if (item.dto.isActive) "active" else "inactive"
                tvStatus.setTextColor(itemView.context.getColor(
                    if (item.dto.isActive) R.color.brand_green_500 else R.color.neutral_500
                ))

                itemView.setOnClickListener {
                    cb.performClick()
                }
                cb.setOnCheckedChangeListener { _, isChecked ->
                    item._selected = isChecked
                    onToggle()
                }
            }
        }
    }
}
