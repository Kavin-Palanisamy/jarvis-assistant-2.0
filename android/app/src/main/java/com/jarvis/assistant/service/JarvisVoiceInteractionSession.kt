package com.jarvis.assistant.service

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.service.voice.VoiceInteractionSession
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import com.jarvis.assistant.R
import com.jarvis.assistant.ui.AssistantController

class JarvisVoiceInteractionSession(context: Context) : VoiceInteractionSession(context) {

    private var controller: AssistantController? = null

    override fun onCreate() {
        super.onCreate()
        window.window?.let { w ->
            w.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val lp = w.attributes
            lp.gravity = Gravity.BOTTOM
            lp.width = WindowManager.LayoutParams.MATCH_PARENT
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT
            lp.dimAmount = 0.5f
            w.attributes = lp
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        }
    }

    override fun onCreateContentView(): View {
        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.jarvis_assistant_overlay, null)
        controller = AssistantController(context, view) {
            hide()
        }
        return view
    }

    override fun onShow(args: Bundle?, showFlags: Int) {
        super.onShow(args, showFlags)
        controller?.start()
    }

    override fun onHide() {
        super.onHide()
        controller?.stop()
    }
}
