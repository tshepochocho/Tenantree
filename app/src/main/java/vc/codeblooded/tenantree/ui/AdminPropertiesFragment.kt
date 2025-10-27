package vc.codeblooded.tenantree.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import vc.codeblooded.tenantree.R
import vc.codeblooded.tenantree.data.AuthError
import vc.codeblooded.tenantree.data.AuthResult
import vc.codeblooded.tenantree.data.PropertiesRepository
import vc.codeblooded.tenantree.data.remote.PropertyDto

class AdminPropertiesFragment : Fragment() {

    private lateinit var repo: PropertiesRepository
    private lateinit var rv: RecyclerView
    private lateinit var adapter: PropAdapter
    private lateinit var inputSearch: TextInputEditText
    private lateinit var btnFilterAll: MaterialButton
    private lateinit var btnFilterActive: MaterialButton
    private lateinit var btnFilterInactive: MaterialButton
    private lateinit var fab: FloatingActionButton
    private var all: List<PropertyDto> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_admin_properties, container, false)

    override fun onResume() {
        super.onResume()
        val w = requireActivity().window
        w.statusBarColor = requireContext().getColor(R.color.brand_ink_900)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightStatusBars = false
        w.navigationBarColor = requireContext().getColor(R.color.white)
        WindowInsetsControllerCompat(w, w.decorView).isAppearanceLightNavigationBars = true
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        repo = PropertiesRepository.get(requireContext())
        rv = view.findViewById(R.id.rvProps)
        inputSearch = view.findViewById(R.id.etSearch)
        btnFilterAll = view.findViewById(R.id.btnFilterAll)
        btnFilterActive = view.findViewById(R.id.btnFilterActive)
        btnFilterInactive = view.findViewById(R.id.btnFilterInactive)
        fab = view.findViewById(R.id.fabAdd)

        adapter = PropAdapter(
            onClick = { openEdit(it) },
            onDelete = { delete(it) }
        )
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter
        rv.addItemDecoration(DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL))

        btnFilterAll.isChecked = true
        btnFilterAll.setOnClickListener { applyFilters() }
        btnFilterActive.setOnClickListener { applyFilters() }
        btnFilterInactive.setOnClickListener { applyFilters() }

        inputSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = applyFilters()
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        fab.setOnClickListener { openCreate() }

        // listen for dialog result to refresh
        parentFragmentManager.setFragmentResultListener(
            AdminPropertyEditDialogFragment.RESULT_KEY, viewLifecycleOwner
        ) { _, _ -> load() }

        load()
    }

    private fun load() {
        viewLifecycleOwner.lifecycleScope.launch {
            when (val res = repo.list()) {
                is AuthResult.Success -> {
                    all = res.data
                    applyFilters()
                }
                is AuthResult.Error -> {
                    toast(errorText(res.error))
                }
            }
        }
    }

    private fun applyFilters() {
        val q = inputSearch.text?.toString()?.trim()?.lowercase().orEmpty()
        val status = when {
            btnFilterActive.isPressed || btnFilterActive.isChecked -> "active"
            btnFilterInactive.isPressed || btnFilterInactive.isChecked -> "inactive"
            else -> null
        }
        val filtered = all.filter { p ->
            val matchesQ = q.isBlank() ||
                    p.name.lowercase().contains(q) ||
                    (p.city ?: "").lowercase().contains(q) ||
                    (p.area ?: "").lowercase().contains(q)
            val matchesStatus = status?.let { p.status.equals(it, true) } ?: true
            matchesQ && matchesStatus
        }
        adapter.submit(filtered)
    }

    private fun openCreate() {
        AdminPropertyEditDialogFragment.newInstance(null)
            .show(parentFragmentManager, "prop_edit")
    }

    private fun openEdit(p: PropertyDto) {
        AdminPropertyEditDialogFragment.newInstance(p.id, p.name, p.city, p.area, p.status)
            .show(parentFragmentManager, "prop_edit")
    }

    private fun delete(p: PropertyDto) {
        confirm(
            title = "Delete property?",
            msg = "This action cannot be undone."
        ) {
            viewLifecycleOwner.lifecycleScope.launch {
                when (val res = repo.delete(p.id)) {
                    is AuthResult.Success -> {
                        toast("Deleted")
                        load()
                    }
                    is AuthResult.Error -> toast(errorText(res.error))
                }
            }
        }
    }

    private fun toast(msg: String) =
        android.widget.Toast.makeText(requireContext(), msg, android.widget.Toast.LENGTH_SHORT).show()

    private fun errorText(e: AuthError) = when (e) {
        is AuthError.Network      -> e.message ?: "Network error"
        is AuthError.Unauthorized -> e.message ?: "Unauthorized"
        is AuthError.Validation   -> e.message ?: "Invalid input"
        is AuthError.Server       -> e.message ?: "Server error"
        is AuthError.Unknown      -> e.message ?: "Unknown error"
    }

    private fun confirm(title: String, msg: String, onYes: () -> Unit) {
        val d = androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(msg)
            .setPositiveButton("Delete") { _, _ -> onYes() }
            .setNegativeButton("Cancel", null)
            .create()
        d.show()
    }

    // ---------------- Recycler adapter ----------------
    private class PropAdapter(
        val onClick: (PropertyDto) -> Unit,
        val onDelete: (PropertyDto) -> Unit
    ) : RecyclerView.Adapter<PropVH>() {

        private val items = mutableListOf<PropertyDto>()

        fun submit(list: List<PropertyDto>) {
            items.clear()
            items.addAll(list)
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PropVH {
            val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_admin_property, parent, false)
            return PropVH(v, onClick, onDelete)
        }

        override fun onBindViewHolder(holder: PropVH, position: Int) =
            holder.bind(items[position])

        override fun getItemCount(): Int = items.size
    }

    private class PropVH(
        v: View,
        private val onClick: (PropertyDto) -> Unit,
        private val onDelete: (PropertyDto) -> Unit
    ) : RecyclerView.ViewHolder(v) {
        private val card: MaterialCardView = v.findViewById(R.id.card)
        private val tvTitle: TextView = v.findViewById(R.id.tvTitle)
        private val tvSub: TextView = v.findViewById(R.id.tvSubtitle)
        private val chipStatus: TextView = v.findViewById(R.id.chipStatus)
        private val btnEdit: ImageButton = v.findViewById(R.id.btnEdit)
        private val btnDelete: ImageButton = v.findViewById(R.id.btnDelete)
        private lateinit var bound: PropertyDto

        fun bind(p: PropertyDto) {
            bound = p
            tvTitle.text = p.name
            val cityArea = listOfNotNull(p.city, p.area).joinToString(" • ").ifBlank { "—" }
            tvSub.text = cityArea
            chipStatus.text = p.status
            card.setOnClickListener { onClick(bound) }
            btnEdit.setOnClickListener { onClick(bound) }
            btnDelete.setOnClickListener { onDelete(bound) }
        }
    }
}
