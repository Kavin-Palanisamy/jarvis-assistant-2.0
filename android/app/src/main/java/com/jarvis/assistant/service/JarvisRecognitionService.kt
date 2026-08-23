package com.jarvis.assistant.service

import android.content.Intent
import android.speech.RecognitionService

class JarvisRecognitionService : RecognitionService() {

    override fun onStartListening(recognizerIntent: Intent?, listener: Callback?) {
        // Recognition managed directly via VoiceInteractionSession
    }

    override fun onCancel(listener: Callback?) {
    }

    override fun onStopListening(listener: Callback?) {
    }
}
