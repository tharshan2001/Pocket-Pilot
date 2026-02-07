package com.example.pocketpilot


import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class LauncherActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPreferences = getSharedPreferences("AppPrefs", MODE_PRIVATE)
        val isSetupDone = sharedPreferences.getBoolean("setup_done", false)

        val intent = if (isSetupDone) {
            Intent(this, Login::class.java)
        } else {
            Intent(this, Setup::class.java)
        }

        startActivity(intent)
        finish()
    }
}
