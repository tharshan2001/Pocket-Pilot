package com.example.pocketpilot

import java.io.Serializable

data class Transaction(
    val id: Int,
    val date: String,
    val type: String,
    val category: String,
    val description: String,
    val amount: Double
) : Serializable

