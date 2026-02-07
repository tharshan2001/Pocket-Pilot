package com.example.pocketpilot

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileOutputStream
import java.io.FileReader

class Profile : AppCompatActivity() {

    private lateinit var monthlyBudgetTextView: TextView
    private lateinit var dbHelper: DatabaseHelper
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        monthlyBudgetTextView = findViewById(R.id.monthlyBudgetTextView)
        dbHelper = DatabaseHelper(this)

        // Adjust padding for system bars (navigation and status bars)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Load the monthly budget from shared preferences
        val sharedPreferences = getSharedPreferences("PocketPilotPrefs", Context.MODE_PRIVATE)
        val savedBudget = sharedPreferences.getString("monthlyBudget", "Not Set")
        monthlyBudgetTextView.text = "Monthly Budget: $savedBudget"

        // Backup button click listener
        findViewById<Button>(R.id.backupButton).setOnClickListener {
            backupDataToLocal()
        }

        // Restore button click listener
        findViewById<Button>(R.id.restoreButton).setOnClickListener {
            restoreDataFromLocal()
        }
    }

    // Navigate to the BudgetForm activity to set the monthly budget
    fun onSetMonthlyBudgetClick(view: android.view.View) {
        startActivity(Intent(this, BudgetForm::class.java))
    }

    // Backup data to local storage as JSON
    private fun backupDataToLocal() {
        val cursor = dbHelper.getAllTransactions()
        val transactions = mutableListOf<Transaction>()

        while (cursor.moveToNext()) {
            val transaction = Transaction(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)),
                date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE)),
                type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TYPE)),
                category = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY)),
                description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION)),
                amount = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_AMOUNT))
            )
            transactions.add(transaction)
        }
        cursor.close()

        // Convert the list of transactions to JSON and save to a file
        val jsonString = gson.toJson(transactions)
        val file = File(getExternalFilesDir(null), "pocketpilot_backup.json")
        FileOutputStream(file).use {
            it.write(jsonString.toByteArray())
        }

        // Show Toast message after backup
        Toast.makeText(this, "✅ Backup saved to ${file.absolutePath}", Toast.LENGTH_LONG).show()
    }

    // Restore data from local storage and insert into the database
    private fun restoreDataFromLocal() {
        val file = File(getExternalFilesDir(null), "pocketpilot_backup.json")
        if (!file.exists()) {
            // Show Toast message if backup file is not found
            Toast.makeText(this, "❌ No backup file found", Toast.LENGTH_SHORT).show()
            return
        }

        // Read the backup JSON file and convert it back to a list of transactions
        val reader = FileReader(file)
        val type = object : TypeToken<List<Transaction>>() {}.type
        val transactions: List<Transaction> = gson.fromJson(reader, type)

        // Clear the existing transactions in the database before restoring
        dbHelper.clearAllTransactions()
        for (t in transactions) {
            dbHelper.insertTransaction(t)
        }

        // Show Toast message after restore
        Toast.makeText(this, "✅ Restore successful!", Toast.LENGTH_SHORT).show()
    }
}
