package com.example.pocketpilot

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class BudgetForm : AppCompatActivity() {

    private lateinit var monthlyBudgetEditText: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_budget_form)

        // Initialize views
        monthlyBudgetEditText = findViewById(R.id.monthlyBudgetEditText)

        // Apply edge-to-edge layout
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // Save budget to SharedPreferences when the button is clicked
    fun onSaveBudgetClick(view: View) {
        val budget = monthlyBudgetEditText.text.toString()

        if (budget.isNotEmpty()) {
            // Save the budget value to SharedPreferences
            val sharedPreferences = getSharedPreferences("PocketPilotPrefs", Context.MODE_PRIVATE)
            val editor = sharedPreferences.edit()
            editor.putString("monthlyBudget", budget)
            editor.apply()

            // Display a confirmation message
            Toast.makeText(this, "Monthly Budget Saved!", Toast.LENGTH_SHORT).show()

            // Optionally, you can close the activity or perform any other action
            finish()
        } else {
            // Display a message if the user hasn't entered a value
            Toast.makeText(this, "Please enter a valid budget.", Toast.LENGTH_SHORT).show()
        }
    }
}
