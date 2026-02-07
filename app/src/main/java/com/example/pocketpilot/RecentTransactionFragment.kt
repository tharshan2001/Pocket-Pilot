package com.example.pocketpilot.recent

import android.database.Cursor
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pocketpilot.DatabaseHelper
import com.example.pocketpilot.Transaction
import com.example.pocketpilot.databinding.FragmentRecentTransactionBinding

class RecentTransactionFragment : Fragment() {

    private lateinit var binding: FragmentRecentTransactionBinding
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var adapter: RecentTransactionAdapter
    private val recentTransactions = mutableListOf<Transaction>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentRecentTransactionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        databaseHelper = DatabaseHelper(requireContext())

        adapter = RecentTransactionAdapter(recentTransactions)
        binding.recyclerViewRecentTransactions.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewRecentTransactions.adapter = adapter

        loadRecentTransactions()
    }

    override fun onResume() {
        super.onResume()
        refreshRecentTransactions()
    }

    private fun refreshRecentTransactions() {
        recentTransactions.clear()
        val cursor: Cursor = databaseHelper.getRecentTransactions()
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID))
                val date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE))
                val type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TYPE))
                val category = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY))
                val description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION))
                val amount = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_AMOUNT))

                val transaction = Transaction(id, date, type, category, description, amount)
                recentTransactions.add(transaction)
            } while (cursor.moveToNext())
        }
        cursor.close()
        adapter.notifyDataSetChanged()
    }

    private fun loadRecentTransactions() {
        // Called initially once
        refreshRecentTransactions()
    }
}
