package com.example.homework7

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var tvTimer: TextView
    private lateinit var btnStart: Button
    private lateinit var btnStop: Button

    private var isReceiverRegistered = false
    private val defaultSeconds = 25 * 60

    private val timerUpdateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == TimerService.ACTION_TIMER_UPDATE) {
                val seconds = intent.getIntExtra(TimerService.EXTRA_REMAINING_SECONDS, 0)
                updateTimerText(seconds)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        tvTimer = findViewById(R.id.tvTimer)
        btnStart = findViewById(R.id.btnStart)
        btnStop = findViewById(R.id.btnStop)

        updateTimerText(defaultSeconds)

        btnStart.setOnClickListener {
            registerTimerReceiver()

            tvStatus.text = "Focusing..."
            tvStatus.setTextColor(Color.parseColor("#E53935"))

            val serviceIntent = Intent(this, TimerService::class.java).apply {
                putExtra(TimerService.EXTRA_DURATION_SECONDS, defaultSeconds)
            }
            startService(serviceIntent)
        }

        btnStop.setOnClickListener {
            stopService(Intent(this, TimerService::class.java))
            unregisterTimerReceiver()

            tvStatus.text = "Ready to Focus"
            tvStatus.setTextColor(Color.parseColor("#2E7D32"))
            updateTimerText(defaultSeconds)
        }
    }

    private fun registerTimerReceiver() {
        if (!isReceiverRegistered) {
            val filter = IntentFilter(TimerService.ACTION_TIMER_UPDATE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(timerUpdateReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                registerReceiver(timerUpdateReceiver, filter)
            }
            isReceiverRegistered = true
        }
    }

    private fun unregisterTimerReceiver() {
        if (isReceiverRegistered) {
            unregisterReceiver(timerUpdateReceiver)
            isReceiverRegistered = false
        }
    }

    private fun updateTimerText(totalSeconds: Int) {
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        tvTimer.text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterTimerReceiver()
    }
}