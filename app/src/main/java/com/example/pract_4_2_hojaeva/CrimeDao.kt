package com.example.pract_4_2_hojaeva

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface CrimeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(crime: Crime)

    @Update
    suspend fun update(crime: Crime)

    @Query("SELECT * FROM crimes WHERE id = :id")
    suspend fun getById(id: String): Crime?

    @Query("SELECT * FROM crimes ORDER BY date DESC LIMIT 1")
    suspend fun getLastCrime(): Crime?
}