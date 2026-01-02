package com.nisa.tugasproyek

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,
    val amount: Int,
    val type: String, // "IN" atau "OUT"
    val category: String,
    val date: Long // timestamp
)