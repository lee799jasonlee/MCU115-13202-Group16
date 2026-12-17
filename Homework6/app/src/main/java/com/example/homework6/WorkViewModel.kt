package com.example.homework6

import android.app.Application
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData

class WorkViewModel(application: Application) : AndroidViewModel(application) {

    val progress = MutableLiveData(0)
    val progressStatus = MutableLiveData("Idle")
    val resultStatus = MutableLiveData("Idle")

    private var workerThread: Thread? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var mediaPlayer: MediaPlayer? = null
    @Volatile private var isCanceled = false

    fun startWork() {
        if (workerThread?.isAlive == true) return

        isCanceled = false
        progress.value = 0
        progressStatus.value = "Preparing..."
        resultStatus.value = "Preparing..."

        workerThread = Thread {
            try {
                Thread.sleep(2000)
                if (isCanceled) return@Thread

                mainHandler.post {
                    resultStatus.value = "Working..."
                    startMusic()
                }

                for (i in 1..100) {
                    if (isCanceled) return@Thread
                    Thread.sleep(100)
                    mainHandler.post {
                        progress.value = i
                        progressStatus.value = "Working... $i%"
                    }
                }

                if (!isCanceled) {
                    mainHandler.post {
                        stopMusic()
                        progressStatus.value = "背景工作結束!"
                        resultStatus.value = "背景工作結束!"
                    }
                }
            } catch (e: InterruptedException) {
                mainHandler.post {
                    stopMusic()
                    progressStatus.value = "Canceled"
                    resultStatus.value = "Canceled"
                }
            }
        }
        workerThread?.start()
    }

    fun cancelWork() {
        isCanceled = true
        workerThread?.interrupt()
        stopMusic()
        progressStatus.value = "Canceled"
        resultStatus.value = "Canceled"
    }

    private fun startMusic() {
        stopMusic()
        mediaPlayer = MediaPlayer.create(getApplication(), R.raw.bgm).apply {
            isLooping = true
            start()
        }
    }

    private fun stopMusic() {
        mediaPlayer?.let {
            if (it.isPlaying) it.stop()
            it.release()
        }
        mediaPlayer = null
    }

    override fun onCleared() {
        super.onCleared()
        cancelWork()
    }
}