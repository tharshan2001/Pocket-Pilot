package com.example.pocketpilot

import android.content.Intent
import android.database.Cursor
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pocketpilot.databinding.ActivityMainTransactionBinding
import com.google.android.material.floatingactionbutton.FloatingActionButton

@Suppress("ClassName")
class Main_Transaction : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var transactionList: MutableList<Transaction>
    private lateinit var transactionAdapter: TransactionAdapter
    private lateinit var recyclerView: RecyclerView

    // ViewBinding for accessing views
    private lateinit var binding: ActivityMainTransactionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding
        binding = ActivityMainTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        transactionList = mutableListOf()
        recyclerView = binding.recyclerView

        transactionAdapter = TransactionAdapter(transactionList,
            onEditClick = { transaction ->
                val intent = Intent(this, AddTransaction::class.java)
                intent.putExtra("transaction", transaction)
                startActivity(intent)
            },
            onDeleteClick = { transaction ->
                dbHelper.deleteTransaction(transaction.id)
                loadTransactions()
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = transactionAdapter

        loadTransactions()

        val fabAddTransaction: FloatingActionButton = binding.fabAddTransaction
        fabAddTransaction.setOnClickListener {
            val intent = Intent(this, AddTransaction::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadTransactions()
    }

    private fun loadTransactions() {
        transactionList.clear()

        val cursor: Cursor = dbHelper.getAllTransactions()
        if (cursor.moveToFirst()) {
            do {
                try {
                    val id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID))
                    val date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE))
                    val type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TYPE))
                    val category = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY))
                    val description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION))
                    val amount = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_AMOUNT))

                    transactionList.add(Transaction(id, date, type, category, description, amount))
                } catch (e: Exception) {
                    Log.e("DatabaseError", "Error reading from cursor", e)
                }
            } while (cursor.moveToNext())
        }
        cursor.close()

        transactionAdapter.notifyDataSetChanged()
    }
}
