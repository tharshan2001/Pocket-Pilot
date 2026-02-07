package com.example.pocketpilot

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TransactionAdapter(
    private val transactions: List<Transaction>,
    private val onEditClick: (Transaction) -> Unit,
    private val onDeleteClick: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]
        holder.bind(transaction)
    }

    override fun getItemCount(): Int {
        return transactions.size
    }

    inner class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val dateTextView: TextView = itemView.findViewById(R.id.dateTextView)
        private val typeTextView: TextView = itemView.findViewById(R.id.typeTextView)
        private val categoryTextView: TextView = itemView.findViewById(R.id.categoryTextView)
        private val descriptionTextView: TextView = itemView.findViewById(R.id.descriptionTextView)
        private val amountTextView: TextView = itemView.findViewById(R.id.amountTextView)
        private val editIcon: ImageView = itemView.findViewById(R.id.editIcon)
        private val deleteIcon: ImageView = itemView.findViewById(R.id.deleteIcon)

        fun bind(transaction: Transaction) {
            dateTextView.text = transaction.date
            typeTextView.text = transaction.type
            categoryTextView.text = transaction.category
            descriptionTextView.text = transaction.description
            amountTextView.text = transaction.amount.toString()

            // Set color based on transaction type
            if (transaction.type.equals("Income", ignoreCase = true)) {
                amountTextView.setTextColor(itemView.context.getColor(android.R.color.holo_green_dark))
            } else if (transaction.type.equals("Expense", ignoreCase = true)) {
                amountTextView.setTextColor(itemView.context.getColor(android.R.color.holo_red_dark))
            }

            editIcon.setOnClickListener {
                onEditClick(transaction)
            }

            deleteIcon.setOnClickListener {
                onDeleteClick(transaction)
            }
        }
    }
}
