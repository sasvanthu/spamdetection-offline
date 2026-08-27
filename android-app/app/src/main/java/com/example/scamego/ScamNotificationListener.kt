package com.example.scamego

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.app.Notification
import android.util.Log

import android.speech.tts.TextToSpeech
import java.util.Locale

class ScamNotificationListener : NotificationListenerService() {

    private var tts: TextToSpeech? = null

    override fun onCreate() {
        super.onCreate()
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val packageName = sbn.packageName
        
        if (packageName == "android" || packageName == "com.android.systemui" || packageName == "com.example.scamego") {
            return
        }

        val extras = sbn.notification.extras
        val title = extras.getString(Notification.EXTRA_TITLE) ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""

        if (text.isNotBlank()) {
            val score = analyzeOfflineHack(text)
            
            // Speak aloud if it's a scam! (Senior Citizen Feature)
            if (score >= 50) {
                tts?.speak(
                    "ScameGo Alert. High risk scam message intercepted.",
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    ""
                )
            }
            
            // Pass the intercepted text directly to our engine
            val dbHelper = DatabaseHelper(this)
            processRealSms(this, dbHelper, title, text)
        }
    }
}
