package com.example.pocketpilot

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.*

class UpdateTransactionActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var datePickerTextView: TextView
    private lateinit var transactionTypeRadioGroup: RadioGroup
    private lateinit var categorySpinner: Spinner
    private lateinit var descriptionEditText: EditText
    private lateinit var amountEditText: EditText
    private lateinit var updateTransactionButton: Button
    private var transactionId: Int = -1
    private lateinit var calendar: Calendar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_update_transaction)

        // Initialize DatabaseHelper
        databaseHelper = DatabaseHelper(this)

        // Get the views from XML
        datePickerTextView = findViewById(R.id.datePickerTextView)
        transactionTypeRadioGroup = findViewById(R.id.transactionTypeRadioGroup)
        categorySpinner = findViewById(R.id.categorySpinner)
        descriptionEditText = findViewById(R.id.descriptionEditText)
        amountEditText = findViewById(R.id.amountEditText)
        updateTransactionButton = findViewById(R.id.update)

        // Initialize the calendar to the current date
        calendar = Calendar.getInstance()

        // Fetch the transaction ID from intent extras
        transactionId = intent.getIntExtra("transaction_id", -1)

        // Load the transaction details if we have a valid ID
        if (transactionId != -1) {
            loadTransactionDetails(transactionId)
        }

        // Button click listener to update the transaction
        updateTransactionButton.setOnClickListener {
            val date = datePickerTextView.text.toString()
            val type = if (transactionTypeRadioGroup.checkedRadioButtonId == R.id.expenseRadioButton) "Expense" else "Income"
            val category = categorySpinner.selectedItem.toString()
            val description = descriptionEditText.text.toString()
            val amount = amountEditText.text.toString().toDoubleOrNull() ?: 0.0

            // Log values to check
            Log.d("UpdateTransactionActivity", "Date: $date, Type: $type, Category: $category, Description: $description, Amount: $amount")

            // Check if any required fields are empty
            if (date.isEmpty() || category.isEmpty() || description.isEmpty() || amount <= 0) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Update the transaction in the database
            val success = databaseHelper.updateTransaction(transactionId, date, type, category, description, amount)
            if (success) {
                Toast.makeText(this, "Transaction updated successfully", Toast.LENGTH_SHORT).show()
                finish() // Close the activity after updating
            } else {
                Toast.makeText(this, "Failed to update transaction", Toast.LENGTH_SHORT).show()
            }
        }

        // Setup Calendar View (DatePickerDialog) on Date TextView click
        datePickerTextView.setOnClickListener {
            val dateListener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
                // Set the selected date in the TextView
                val selectedDate = "$dayOfMonth/${month + 1}/$year"
                datePickerTextView.text = selectedDate
            }

            // Open DatePickerDialog
            DatePickerDialog(
                this,
                dateListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Setup WindowInsets for edge-to-edge layout
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Set up the category Spinner (Assuming categories are hardcoded)
        val categories = listOf("Food", "Transportation", "Entertainment", "Health", "Other")
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = categoryAdapter
    }

    // Load transaction details into the UI
    private fun loadTransactionDetails(id: Int) {
        val cursor = databaseHelper.getTransactionById(id)
        if (cursor.moveToFirst()) {
            val date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE))
            val type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TYPE))
            val category = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY))
            val description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION))
            val amount = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_AMOUNT))

            // Populate the UI with transaction data
            datePickerTextView.text = date
            if (type == "Expense") {
                transactionTypeRadioGroup.check(R.id.expenseRadioButton)
            } else {
                transactionTypeRadioGroup.check(R.id.incomeRadioButton)
            }
            // Set spinner selection (assumes categories are pre-populated in Spinner)
            val spinnerPosition = (categorySpinner.adapter as ArrayAdapter<String>).getPosition(category)
            categorySpinner.setSelection(spinnerPosition)
            descriptionEditText.setText(description)
            amountEditText.setText(amount.toString())
        }
        cursor.close()
    }
}
