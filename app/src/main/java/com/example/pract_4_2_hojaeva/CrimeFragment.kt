package com.example.pract_4_2_hojaeva

import android.Manifest
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Calendar
import java.util.Locale

class CrimeFragmentt : Fragment(R.layout.fragment_crime) {

    private var crimeId: String? = null
    private lateinit var crime: Crime
    private lateinit var repository: CrimeRepository

    private lateinit var titleField: EditText
    private lateinit var dateButton: Button
    private lateinit var solvedCheckBox: CheckBox
    private lateinit var suspectButton: Button
    private lateinit var callButton: Button
    private lateinit var reportButton: Button
    private lateinit var saveButton: Button
    private lateinit var listButton: Button
    private lateinit var categorySpinner: Spinner
    private lateinit var recipientField: EditText

    private val responsiblePerson = "Ходжаева"
    private val categoryKeys = listOf("administrative", "criminal", "especially_grave", "other")

    private val categoryLabels: List<String>
        get() = listOf(
            getString(R.string.category_administrative),
            getString(R.string.category_criminal),
            getString(R.string.category_especially_grave),
            getString(R.string.category_other)
        )

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) pickContactLauncher.launch(null)
        else Toast.makeText(requireContext(), R.string.error_permission_contacts, Toast.LENGTH_LONG).show()
    }

    private val pickContactLauncher = registerForActivityResult(ActivityResultContracts.PickContact()) { contactUri ->
        contactUri?.let { loadContact(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = CrimeRepository(requireContext())
        crimeId = arguments?.getString("crime_id")

        lifecycleScope.launch {
            if (crimeId != null) {
                // Загружаем существующее
                crime = repository.getCrimeById(crimeId!!) ?: Crime()
            } else {
                // Создаем новое
                crime = Crime()
                repository.saveCrime(crime)
                crimeId = crime.id.toString()
            }
            // Обновляем экран после загрузки
            updateUIFromCrime()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_crime, container, false)

        titleField = view.findViewById(R.id.crime_title)
        dateButton = view.findViewById(R.id.crime_date)
        solvedCheckBox = view.findViewById(R.id.crime_solved)
        suspectButton = view.findViewById(R.id.crime_suspect)
        callButton = view.findViewById(R.id.crime_call)
        reportButton = view.findViewById(R.id.crime_report)
        saveButton = view.findViewById(R.id.crime_save)
        listButton = view.findViewById(R.id.crime_list)
        categorySpinner = view.findViewById(R.id.crime_category)
        recipientField = view.findViewById(R.id.crime_recipient)

        setupCategorySpinner()
        updateDateButtonText()

        suspectButton.setOnClickListener { checkContactsPermission() }

        callButton.setOnClickListener {
            if (this::crime.isInitialized) {
                if (crime.suspect.isBlank()) {
                    Toast.makeText(requireContext(), R.string.error_choose_suspect, Toast.LENGTH_SHORT).show()
                } else if (crime.phone.isBlank()) {
                    Toast.makeText(requireContext(), R.string.error_no_phone, Toast.LENGTH_SHORT).show()
                } else {
                    startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${crime.phone}")))
                }
            }
        }

        reportButton.setOnClickListener {
            if (crime.title.isBlank()) {
                titleField.error = getString(R.string.error_empty_title)
                return@setOnClickListener
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, getCrimeReport())
                putExtra(Intent.EXTRA_SUBJECT, getString(R.string.send_report))
            }
            startActivity(Intent.createChooser(intent, getString(R.string.send_report)))
        }

        saveButton.setOnClickListener { saveCrimeInformation() }
        listButton.setOnClickListener { (requireActivity() as MainActivity).showRecipientList() }
        dateButton.setOnClickListener { showDatePickerDialog() }

        titleField.setOnFocusChangeListener { _, hasFocus -> if (!hasFocus) updateCrimeFromFields() }
        solvedCheckBox.setOnCheckedChangeListener { _, _ -> updateCrimeFromFields() }

        return view
    }

    private fun updateUIFromCrime() {
        if (!isAdded || !this::crime.isInitialized) return
        titleField.setText(crime.title)
        solvedCheckBox.isChecked = crime.isSolved
        suspectButton.text = crime.suspect.ifBlank { getString(R.string.crime_suspect_text) }
        updateDateButtonText()
        val index = categoryKeys.indexOf(crime.category)
        if (index >= 0) categorySpinner.setSelection(index)
    }

    private fun updateCrimeFromFields() {
        if (!this::crime.isInitialized) return
        crime.title = titleField.text.toString().trim()
        crime.isSolved = solvedCheckBox.isChecked
        lifecycleScope.launch { repository.saveCrime(crime) }
    }

    private fun setupCategorySpinner() {
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categoryLabels)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = adapter

        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (this@CrimeFragmentt::crime.isInitialized) {
                    crime.category = categoryKeys[position]
                    lifecycleScope.launch { repository.saveCrime(crime) }
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun checkContactsPermission() {
        val permission = Manifest.permission.READ_CONTACTS
        if (ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED) {
            pickContactLauncher.launch(null)
        } else {
            permissionLauncher.launch(permission)
        }
    }

    private fun loadContact(contactUri: Uri) {
        val projection = arrayOf(ContactsContract.Contacts._ID, ContactsContract.Contacts.DISPLAY_NAME)
        requireActivity().contentResolver.query(contactUri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val contactId = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID))
                val contactName = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME))
                crime.suspect = contactName
                suspectButton.text = contactName
                loadPhoneNumber(contactId)
                lifecycleScope.launch { repository.saveCrime(crime) }
            }
        }
    }

    private fun loadPhoneNumber(contactId: String) {
        val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER)
        val selection = "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?"
        requireActivity().contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI, projection, selection, arrayOf(contactId), null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                crime.phone = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))
                Toast.makeText(requireContext(), R.string.toast_phone_received, Toast.LENGTH_SHORT).show()
            } else {
                crime.phone = ""
                Toast.makeText(requireContext(), R.string.error_no_phone, Toast.LENGTH_SHORT).show()
            }
        }
        lifecycleScope.launch { repository.saveCrime(crime) }
    }

    private fun saveCrimeInformation() {
        crime.title = titleField.text.toString().trim()
        crime.isSolved = solvedCheckBox.isChecked
        val recipientName = recipientField.text.toString().trim()

        if (crime.title.isBlank()) { titleField.error = getString(R.string.error_empty_title); return }
        if (recipientName.isBlank()) { recipientField.error = getString(R.string.error_empty_recipient); return }
        if (crime.suspect.isBlank()) { Toast.makeText(requireContext(), R.string.error_choose_suspect, Toast.LENGTH_SHORT).show(); return }

        val surname = recipientName.substringAfterLast(" ").uppercase(Locale("ru", "RU"))
        val firstLetter = surname.firstOrNull()

        val allowed = firstLetter != null && when (crime.category) {
            "administrative" -> firstLetter in 'А'..'Д'
            "criminal" -> firstLetter in 'Е'..'К'
            "especially_grave" -> firstLetter in 'Л'..'П'
            "other" -> firstLetter in 'Р'..'Я'
            else -> false
        }

        if (!allowed) { Toast.makeText(requireContext(), R.string.error_recipient_category, Toast.LENGTH_LONG).show(); return }

        val dateString = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault()).format(crime.date)
        val categoryLabel = categoryLabels[categoryKeys.indexOf(crime.category).coerceAtLeast(0)]

        val record = RecipientRecord(
            recipientName = recipientName,
            crimeTitle = crime.title,
            category = categoryLabel,
            crimeDate = dateString,
            suspect = crime.suspect,
            phone = crime.phone,
            responsiblePerson = responsiblePerson,
            isSolved = crime.isSolved
        )

        RecipientListFragment.saveRecord(requireContext(), record)
        lifecycleScope.launch { repository.saveCrime(crime) }
        Toast.makeText(requireContext(), getString(R.string.toast_saved_for, recipientName), Toast.LENGTH_LONG).show()
        (requireActivity() as MainActivity).showRecipientList()
    }

    private fun getCrimeReport(): String {
        val solvedString = if (crime.isSolved) getString(R.string.crime_report_solved) else getString(R.string.crime_report_unsolved)
        val dateString = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault()).format(crime.date)
        val categoryLabel = categoryLabels[categoryKeys.indexOf(crime.category).coerceAtLeast(0)]
        return getString(R.string.crime_report_template, crime.title, dateString, categoryLabel, solvedString, crime.suspect, crime.phone, responsiblePerson)
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        calendar.time = crime.date
        DatePickerDialog(requireContext(), { _, year, month, day ->
            calendar.set(year, month, day)
            crime.date = calendar.time
            updateDateButtonText()
            lifecycleScope.launch { repository.saveCrime(crime) }
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun updateDateButtonText() {
        val dateFormat = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault())
        dateButton.text = dateFormat.format(crime.date)
    }
}