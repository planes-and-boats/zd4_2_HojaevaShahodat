package com.example.pract_4_2_hojaeva

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment

class RecipientDetailFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val args = requireArguments()
        val recipientName = args.getString("recipientName", "")
        val crimeTitle = args.getString("crimeTitle", "")
        val category = args.getString("category", "")
        val crimeDate = args.getString("crimeDate", "")
        val suspect = args.getString("suspect", "")
        val phone = args.getString("phone", "")
        val responsible = args.getString("responsiblePerson", "")

        val isSolved = args.getBoolean("isSolved", false)

        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        val title = TextView(requireContext()).apply {
            text = getString(R.string.recipient_detail_title)
            textSize = 24f
        }
        layout.addView(title)

        val statusText = if (isSolved) {
            getString(R.string.crime_report_solved)
        } else {
            getString(R.string.crime_report_unsolved)
        }

        val details = TextView(requireContext()).apply {
            textSize = 18f
            setPadding(0, 32, 0, 32)
            text = getString(
                R.string.recipient_detail_template,
                recipientName, category, crimeTitle, crimeDate, suspect, phone, responsible, statusText
            )
        }
        layout.addView(details)

        val backButton = Button(requireContext()).apply {
            text = getString(R.string.button_back_to_list)
            setOnClickListener { parentFragmentManager.popBackStack() }
        }
        layout.addView(backButton)

        return layout
    }
}