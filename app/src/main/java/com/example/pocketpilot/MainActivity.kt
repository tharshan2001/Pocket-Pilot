package com.example.pocketpilot

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import android.Manifest
import android.content.pm.PackageManager
import com.example.pocketpilot.recent.RecentTransactionFragment

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        supportFragmentManager.beginTransaction()
            .replace(R.id.linksFragment, LinksFragment())
            .commit()

        supportFragmentManager.beginTransaction()
            .replace(R.id.transactionsFragment, ExpenseIncomeFragment())
            .commit()

        supportFragmentManager.beginTransaction()
            .replace(R.id.recentFragment, RecentTransactionFragment())
            .commit()

        // Request notification permission if needed
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    100
                )
            } else {
                showImmediateNotification()
                scheduleReminderEveryHour(this)
            }
        } else {
            showImmediateNotification()
            scheduleReminderEveryHour(this)
        }
    }

    private fun scheduleReminderEveryHour(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val existing = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )

        if (existing == null) {
            val triggerTime = SystemClock.elapsedRealtime() + AlarmManager.INTERVAL_HOUR
            alarmManager.setInexactRepeating(
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                triggerTime,
                AlarmManager.INTERVAL_HOUR,
                pendingIntent
            )
        }
    }

    private fun showImmediateNotification() {
        val helper = ReminderNotificationHelper(this)
        helper.showReminderNotification()
    }
}
