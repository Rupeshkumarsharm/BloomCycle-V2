package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.MainViewModelFactory

class MainActivity : FragmentActivity() {
  internal val mainViewModel: MainViewModel by viewModels {
    MainViewModelFactory(applicationContext)
  }

  private var dateReceiverRegistered = false

  private val dateChangeReceiver = object : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
      when (intent?.action) {
        Intent.ACTION_DATE_CHANGED,
        Intent.ACTION_TIME_CHANGED,
        Intent.ACTION_TIMEZONE_CHANGED -> {
          mainViewModel.refreshCurrentDate()
          mainViewModel.syncRemindersNow()
        }
      }
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    // Protect initial loading frames and recent-app snapshots until non-sensitive screen is confirmed.
    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
    com.example.notifications.BloomReminderScheduler.ensureChannels(applicationContext)
    enableEdgeToEdge()

    lifecycle.addObserver(
      LifecycleEventObserver { _, event ->
        when (event) {
          Lifecycle.Event.ON_START -> registerDateChangeReceiver()
          Lifecycle.Event.ON_RESUME -> {
            mainViewModel.refreshCurrentDate()
            mainViewModel.syncRemindersNow()
          }
          Lifecycle.Event.ON_STOP -> {
            unregisterDateChangeReceiver()
            if (!isChangingConfigurations) {
              mainViewModel.lockAppNow(fromLifecycleStop = true)
            }
          }
          else -> Unit
        }
      }
    )

    setContent {
      BloomCycleApp(viewModel = mainViewModel)
    }
  }

  private fun registerDateChangeReceiver() {
    if (dateReceiverRegistered) return
    val filter = IntentFilter().apply {
      addAction(Intent.ACTION_DATE_CHANGED)
      addAction(Intent.ACTION_TIME_CHANGED)
      addAction(Intent.ACTION_TIMEZONE_CHANGED)
    }
    ContextCompat.registerReceiver(
      this,
      dateChangeReceiver,
      filter,
      ContextCompat.RECEIVER_NOT_EXPORTED
    )
    dateReceiverRegistered = true
  }

  private fun unregisterDateChangeReceiver() {
    if (!dateReceiverRegistered) return
    dateReceiverRegistered = false
    runCatching { unregisterReceiver(dateChangeReceiver) }
  }
}
