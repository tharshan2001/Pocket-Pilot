package com.example.pocketpilot

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class AddTransaction : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var datePickerTextView: TextView
    private lateinit var transactionTypeRadioGroup: RadioGroup
    private lateinit var categorySpinner: Spinner
    private lateinit var descriptionEditText: EditText
    private lateinit var amountEditText: EditText
    private lateinit var addTransactionButton: Button
    private lateinit var selectedDate: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_transaction)

        // Initialize views
        dbHelper = DatabaseHelper(this)
        datePickerTextView = findViewById(R.id.datePickerTextView)
        transactionTypeRadioGroup = findViewById(R.id.transactionTypeRadioGroup)
        categorySpinner = findViewById(R.id.categorySpinner)
        descriptionEditText = findViewById(R.id.descriptionEditText)
        amountEditText = findViewById(R.id.amountEditText)
        addTransactionButton = findViewById(R.id.addTransactionButton)

        // Set current date as default
        selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        datePickerTextView.text = selectedDate

        // Set up DatePicker
        datePickerTextView.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePickerDialog = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    selectedDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
                    datePickerTextView.text = selectedDate
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.show()
        }

        // Populate category spinner
        val categories = listOf("Food", "Transport", "Entertainment", "Bills", "Other")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        categorySpinner.adapter = spinnerAdapter

        // Toggle visibility based on transaction type
        transactionTypeRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            categorySpinner.visibility = if (checkedId == R.id.expenseRadioButton) View.VISIBLE else View.GONE
        }

        // Set initial category visibility
        categorySpinner.visibility =
            if (transactionTypeRadioGroup.checkedRadioButtonId == R.id.expenseRadioButton) View.VISIBLE else View.GONE

        // Handle add transaction
        addTransactionButton.setOnClickListener {
            val transactionType =
                if (transactionTypeRadioGroup.checkedRadioButtonId == R.id.incomeRadioButton) "Income" else "Expense"
            val category =
                if (transactionType == "Expense") categorySpinner.selectedItem.toString() else ""
            val description = descriptionEditText.text.toString().trim()
            val amount = amountEditText.text.toString().toDoubleOrNull() ?: 0.0

            if (description.isEmpty() || amount <= 0.0 || (transactionType == "Expense" && category.isEmpty())) {
                Toast.makeText(this, "Please fill in all required fields.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val success = dbHelper.addTransaction(selectedDate, transactionType, category, description, amount)

            if (success) {
                Toast.makeText(this, "Transaction added successfully", Toast.LENGTH_SHORT).show()
                finish()  // Finish and go back to RecentTransactionFragment
            } else {
                Toast.makeText(this, "Failed to add transaction", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
