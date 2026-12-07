package com.example.pract_4_2_hojaeva

import android.content.Context

class CrimeRepository(context: Context) {
    private val dao = CrimeDatabase.getInstance(context).crimeDao()

    suspend fun getCrimeById(id: String): Crime? = dao.getById(id)
    suspend fun getLastCrime(): Crime? = dao.getLastCrime()

    suspend fun saveCrime(crime: Crime) {
        val existing = dao.getById(crime.id.toString())
        if (existing == null) {
            dao.insert(crime)
        } else {
            dao.update(crime)
        }
    }
}