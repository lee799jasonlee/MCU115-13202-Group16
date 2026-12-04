package com.example.homework7

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BootReceiver", "裝置已重新啟動，提醒開始每日學習課程！")
            Toast.makeText(
                context,
                "Device rebooted! Ready to start your daily focus session?",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}