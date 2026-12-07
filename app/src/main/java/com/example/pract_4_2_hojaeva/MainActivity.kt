package com.example.pract_4_2_hojaeva

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.fragment.app.FragmentManager
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragment_container, CrimeFragmentt())
                .commit()
        }

        val fab = findViewById<FloatingActionButton>(R.id.fab_new_crime)
        fab.setOnClickListener {
            supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, CrimeFragmentt())
                .commit()
        }
    }

    fun showRecipientList() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, RecipientListFragment())
            .addToBackStack(null)
            .commit()
    }

    fun showRecipientDetail(record: RecipientRecord) {
        val fragment = RecipientDetailFragment()
        fragment.arguments = Bundle().apply {
            putString("recipientName", record.recipientName)
            putString("crimeTitle", record.crimeTitle)
            putString("category", record.category)
            putString("crimeDate", record.crimeDate)
            putString("suspect", record.suspect)
            putString("phone", record.phone)
            putString("responsiblePerson", record.responsiblePerson)
            putBoolean("isSolved", record.isSolved)
        }
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}