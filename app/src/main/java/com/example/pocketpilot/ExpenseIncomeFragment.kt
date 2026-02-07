package com.example.pocketpilot

import android.animation.ValueAnimator
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment

class ExpenseIncomeFragment : Fragment() {

    private lateinit var balanceValueTextView: TextView
    private lateinit var remainingBudgetValueTextView: TextView
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_income_expense, container, false)

        // Initialize TextViews
        balanceValueTextView = view.findViewById(R.id.balanceValueTextView)
        remainingBudgetValueTextView = view.findViewById(R.id.monthlyBudgetValueTextView)

        // Initialize DB helper
        dbHelper = DatabaseHelper(requireContext())

        // Load values
        loadBalances()

        return view
    }

    override fun onResume() {
        super.onResume()
        loadBalances()
    }

    private fun loadBalances() {
        // Fetch total expenses from SQLite
        val totalExpenses = dbHelper.getTotalExpenses().toFloat()

        // Fetch total income from SQLite
        val totalIncome = dbHelper.getTotalIncome().toFloat()

        // Fetch budget from SharedPreferences
        val sharedPrefs = requireContext().getSharedPreferences("PocketPilotPrefs", AppCompatActivity.MODE_PRIVATE)
        val budgetString = sharedPrefs.getString("monthlyBudget", "0.0")
        val monthlyBudget = budgetString?.toFloatOrNull() ?: 0.0f

        // Calculate remaining budget and balance
        val remainingBudget = monthlyBudget - totalExpenses
        val balance = totalIncome - totalExpenses

        // Animate both values
        animateValue(balanceValueTextView, 0f, balance)
        animateValue(remainingBudgetValueTextView, 0f, remainingBudget)

        // Show a warning if expenses exceed the budget
        if (remainingBudget < 0) {
            // Trigger the notification if expenses exceed the budget
            val reminderNotificationHelper = ReminderNotificationHelper(requireContext())
            reminderNotificationHelper.showReminderNotification()

            // Optional: You can also show a Toast as before
            Toast.makeText(requireContext(), "⚠️ Warning: Expenses exceed your monthly budget!", Toast.LENGTH_LONG).show()
        }
    }

    private fun animateValue(textView: TextView, startValue: Float, endValue: Float) {
        val animator = ValueAnimator.ofFloat(startValue, endValue)
        animator.duration = 1500
        animator.addUpdateListener { animation ->
            val animatedValue = animation.animatedValue as Float
            textView.text = String.format("Rs. %.2f", animatedValue)
        }
        animator.start()
    }
}
