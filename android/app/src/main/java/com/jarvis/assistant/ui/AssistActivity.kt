package com.jarvis.assistant.ui

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import com.jarvis.assistant.R

class AssistActivity : Activity() {

    private var controller: AssistantController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.jarvis_assistant_overlay)

        window?.let { w ->
            w.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val lp = w.attributes
            lp.gravity = Gravity.BOTTOM
            lp.width = WindowManager.LayoutParams.MATCH_PARENT
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT
            lp.dimAmount = 0.5f
            w.attributes = lp
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        }

        val rootView = findViewById<android.view.View>(R.id.overlay_root)
        controller = AssistantController(this, rootView) {
            finish()
        }
        controller?.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        controller?.stop()
    }
}
