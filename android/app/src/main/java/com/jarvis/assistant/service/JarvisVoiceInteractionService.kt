package com.jarvis.assistant.service

import android.os.Bundle
import android.service.voice.VoiceInteractionService

class JarvisVoiceInteractionService : VoiceInteractionService() {

    override fun onReady() {
        super.onReady()
        // Service bound and ready to handle system assistant triggers
    }

    override fun onShutdown() {
        super.onShutdown()
    }
}
