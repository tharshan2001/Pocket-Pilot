package com.example.pocketpilot

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate

class ExpenseChartFragment : Fragment() {

    private lateinit var pieChart: PieChart
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var messageTextView: TextView // For showing the message based on the chart data

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the fragment layout
        val view = inflater.inflate(R.layout.fragment_expense_chart, container, false)

        // Initialize the PieChart, DatabaseHelper, and TextView for messages
        pieChart = view.findViewById(R.id.pieChart)
        dbHelper = DatabaseHelper(requireContext())
        messageTextView = view.findViewById(R.id.messageTextView) // TextView to show the message

        // Load the initial chart and message when the fragment is created
        loadExpenseChart()

        return view
    }

    override fun onResume() {
        super.onResume()
        // Reload the chart and message when the fragment resumes
        loadExpenseChart()
    }

    private fun loadExpenseChart() {
        // Retrieve the total expenses categorized by expense type from the database
        val categoryTotals = dbHelper.getTotalExpensesByCategory()

        // Prepare the list of PieEntry objects to hold the data for the chart
        val entries = ArrayList<PieEntry>()

        // Iterate through the category totals and create a PieEntry for each category
        for ((category, total) in categoryTotals) {
            // PieEntry represents the data: amount (value) and category (label)
            entries.add(PieEntry(total.toFloat(), category))
        }

        // Create a PieDataSet using the entries list and set a title for the dataset
        val dataSet = PieDataSet(entries, "Expenses by Category")

        // Set the colors for the slices (using predefined color template)
        dataSet.colors = ColorTemplate.MATERIAL_COLORS.toList()

        // Customize the appearance of the dataset
        dataSet.sliceSpace = 2f // Set space between slices
        dataSet.valueTextColor = Color.TRANSPARENT // Make slice value text invisible
        dataSet.valueTextSize = 14f // Set text size (though it will be invisible)

        // Create PieData using the dataset
        val data = PieData(dataSet)

        // Set the PieData to the PieChart
        pieChart.data = data

        // Customize PieChart appearance
        pieChart.description.isEnabled = false // Disable the description
        pieChart.centerText = "Expenses" // Set the center text (label)
        pieChart.animateY(1000) // Add animation (Y-axis) to the chart for 1000ms

        // Enable category labels on each slice (whether or not you want the label to be visible)
        pieChart.setDrawSliceText(true)

        // Disable the legend (below the chart)
        pieChart.legend.isEnabled = false

        // Refresh and update the chart view
        pieChart.invalidate()

        // Display a message based on the data
        displayMessage(categoryTotals)
    }

    private fun displayMessage(categoryTotals: Map<String, Double>) {
        // Calculate the total expense amount
        val totalExpense = categoryTotals.values.sum()

        // Determine the category with the highest expense
        val mostExpensiveCategory = categoryTotals.maxByOrNull { it.value }

        // Constructing a casual, conversational message based on the data
        val message = when {
            mostExpensiveCategory == null -> "Looks like you haven't spent anything yet. Time to track those expenses!"
            mostExpensiveCategory.value > totalExpense * 0.5 ->
                "Whoa! You're spending a lot on ${mostExpensiveCategory.key}. Maybe time to cut back a little?"
            totalExpense > 0 && categoryTotals.size > 1 -> {
                val sortedCategories = categoryTotals.entries.sortedByDescending { it.value }
                val secondCategory = sortedCategories.getOrNull(1)?.key
                "It looks like you're spending the most on ${mostExpensiveCategory.key}, but don't forget about $secondCategory too!"
            }
            totalExpense > 0 -> "You're spreading your expenses across different things, but nothing stands out too much."
            else -> "No expenses recorded yet. Go ahead and add some!"
        }

        // Update the TextView with the message
        messageTextView.text = message
    }
}
