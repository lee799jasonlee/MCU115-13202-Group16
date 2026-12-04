package com.example.homework7

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import android.widget.Toast

class TimerService : Service() {

    companion object {
        const val ACTION_TIMER_UPDATE = "com.example.homework7.TIMER_UPDATE"
        const val EXTRA_REMAINING_SECONDS = "remaining_seconds"
        const val EXTRA_DURATION_SECONDS = "duration_seconds"
    }

    private var remainingSeconds = 25 * 60
    @Volatile
    private var isRunning = false
    private var timerThread: Thread? = null

    private val screenOnReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_ON && isRunning) {
                val minsLeft = (remainingSeconds + 59) / 60
                Toast.makeText(
                    context,
                    "Focus Reminder: $minsLeft mins remaining!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        val filter = IntentFilter(Intent.ACTION_SCREEN_ON)
        registerReceiver(screenOnReceiver, filter)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val duration = intent?.getIntExtra(EXTRA_DURATION_SECONDS, 25 * 60) ?: (25 * 60)
        remainingSeconds = duration

        isRunning = false
        timerThread?.interrupt()

        isRunning = true
        timerThread = Thread {
            try {
                while (isRunning && remainingSeconds > 0) {
                    Thread.sleep(1000L)
                    if (!isRunning) break
                    remainingSeconds--

                    val updateIntent = Intent(ACTION_TIMER_UPDATE).apply {
                        setPackage(packageName)
                        putExtra(EXTRA_REMAINING_SECONDS, remainingSeconds)
                    }
                    sendBroadcast(updateIntent)
                }

                if (isRunning && remainingSeconds <= 0) {
                    isRunning = false
                    val finishIntent = Intent(this, FinishActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    }
                    startActivity(finishIntent)
                    stopSelf()
                }
            } catch (e: InterruptedException) {
            }
        }
        timerThread?.start()

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        timerThread?.interrupt()
        unregisterReceiver(screenOnReceiver)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}