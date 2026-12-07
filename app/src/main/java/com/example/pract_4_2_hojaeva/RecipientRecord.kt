package com.example.pract_4_2_hojaeva

data class RecipientRecord(
    val recipientName: String,
    val crimeTitle: String,
    val category: String,
    val crimeDate: String,
    val suspect: String,
    val phone: String,
    val responsiblePerson: String,
    val isSolved: Boolean
)