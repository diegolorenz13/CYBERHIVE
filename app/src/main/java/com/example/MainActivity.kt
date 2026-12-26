package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.CyberHiveApp
import com.example.ui.theme.CyberHiveTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    com.example.util.configureAppCheck(this, intent)
    com.example.util.ReminderNotificationHelper.createNotificationChannel(this)
    enableEdgeToEdge()
    setContent {
      CyberHiveTheme {
        CyberHiveApp()
      }
    }
  }
}
