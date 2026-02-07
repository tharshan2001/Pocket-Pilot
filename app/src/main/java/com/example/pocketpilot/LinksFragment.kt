package com.example.pocketpilot

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class LinksFragment : Fragment() {

    private lateinit var welcomeTextView: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_links, container, false)

        // Initialize views
        welcomeTextView = view.findViewById(R.id.welcomeTextView)
        val btnHome = view.findViewById<Button>(R.id.btnHome)
        val btnAddTransaction = view.findViewById<Button>(R.id.btnAddTransaction)
        val btnNotification = view.findViewById<Button>(R.id.btnNotification)
        val btnSetting = view.findViewById<Button>(R.id.btnSetting)

        loadUsername()

        // Home Button Action
        btnHome.setOnClickListener {
            Toast.makeText(context, "Home", Toast.LENGTH_SHORT).show()
        }

        // Add Transaction Button Action
        btnAddTransaction.setOnClickListener {
            Toast.makeText(context, "Transaction", Toast.LENGTH_SHORT).show()
            val intent = Intent(requireContext(), Main_Transaction::class.java)
            startActivity(intent)
        }

        // Notification Button Action
        btnNotification.setOnClickListener {
            Toast.makeText(context, "Analyze", Toast.LENGTH_SHORT).show()
            val intent = Intent(requireContext(), Analyze::class.java)
            startActivity(intent)
        }

        // Settings Button Action (Navigate to Profile Activity)
        btnSetting.setOnClickListener {
            Toast.makeText(context, "Profile", Toast.LENGTH_SHORT).show()
            val intent = Intent(requireContext(), Profile::class.java)
            startActivity(intent)
        }

        return view
    }

    private fun loadUsername() {
        val sharedPreferences = requireContext().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val username = sharedPreferences.getString("username", null)

        if (username.isNullOrEmpty()) {
            welcomeTextView.text = "Welcome back, User!"
        } else {
            welcomeTextView.text = "Welcome back, $username!"
        }
    }
}
