package vc.codeblooded.tenantree.ui.tenant

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import vc.codeblooded.tenantree.R
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class TenantNotificationDetailFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_tenant_notification_detail, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val args = requireArguments()
        view.findViewById<TextView>(R.id.tvTitle).text = args.getString("title")
        view.findViewById<TextView>(R.id.tvContent).text = args.getString("content")
        view.findViewById<TextView>(R.id.tvTimestamp).text = formatDate(args.getString("timestamp") ?: "")
    }

    private fun formatDate(iso: String): String {
        return try {
            OffsetDateTime.parse(iso).format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"))
        } catch (ex: DateTimeParseException) {
            iso
        }
    }
}

