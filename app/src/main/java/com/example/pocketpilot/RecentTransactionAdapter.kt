package com.example.pocketpilot.recent

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.pocketpilot.databinding.ItemTransactionRecentBinding
import com.example.pocketpilot.Transaction

class RecentTransactionAdapter(
    private val transactions: MutableList<Transaction>
) : RecyclerView.Adapter<RecentTransactionAdapter.RecentTransactionViewHolder>() {

    inner class RecentTransactionViewHolder(val binding: ItemTransactionRecentBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecentTransactionViewHolder {
        val binding = ItemTransactionRecentBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RecentTransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecentTransactionViewHolder, position: Int) {
        val transaction = transactions[position]
        holder.binding.apply {
            textDate.text = transaction.date
            textType.text = transaction.type
            textCategory.text = transaction.category
            textDescription.text = transaction.description
            textAmount.text = "Rs. %.2f".format(transaction.amount)

            // Change text color based on transaction type
            if (transaction.type.equals("expense", true)) {
                // Expense - Red
                textAmount.setTextColor(Color.RED)
            } else if (transaction.type.equals("income", true)) {
                // Income - Green
                textAmount.setTextColor(Color.GREEN)
            }
        }
    }

    override fun getItemCount(): Int = transactions.size

    fun updateTransactions(newList: List<Transaction>) {
        transactions.clear()
        transactions.addAll(newList)
        notifyDataSetChanged()
    }
}
