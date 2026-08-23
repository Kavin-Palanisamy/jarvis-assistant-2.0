package com.jarvis.assistant.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.view.isVisible
import com.jarvis.assistant.R
import com.jarvis.assistant.audio.AudioRecorder
import com.jarvis.assistant.network.JarvisClient
import kotlinx.coroutines.*
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString.Companion.toByteString
import org.json.JSONObject
import java.util.Locale

class AssistantController(
    private val context: Context,
    private val view: View,
    private val onClose: () -> Unit
) : TextToSpeech.OnInitListener {

    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private val client = JarvisClient(context)
    private var audioRecorder: AudioRecorder? = null
    private var audioWebSocket: WebSocket? = null
    private var statusWebSocket: WebSocket? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val txtStatus: TextView = view.findViewById(R.id.txt_status)
    private val txtTranscript: TextView = view.findViewById(R.id.txt_transcript)
    private val txtResponse: TextView = view.findViewById(R.id.txt_response)
    private val progressBar: ProgressBar = view.findViewById(R.id.progress_bar)
    private val btnMic: ImageButton = view.findViewById(R.id.btn_mic)
    private val btnClose: ImageButton = view.findViewById(R.id.btn_close)
    private val arcReactor: ArcReactorView? = view.findViewById(R.id.arc_reactor)

    init {
        tts = TextToSpeech(context.applicationContext, this)

        btnClose.setOnClickListener {
            stop()
            onClose()
        }

        btnMic.setOnClickListener {
            if (audioRecorder?.isRunning() == true) {
                stopListening()
            } else {
                startListening()
            }
        }

        // Quick action chips
        view.findViewById<Button>(R.id.chip_briefing)?.setOnClickListener {
            sendCommand("morning briefing")
        }
        view.findViewById<Button>(R.id.chip_weather)?.setOnClickListener {
            sendCommand("weather report")
        }
        view.findViewById<Button>(R.id.chip_telemetry)?.setOnClickListener {
            sendCommand("system telemetry")
        }
        view.findViewById<Button>(R.id.chip_lock)?.setOnClickListener {
            sendCommand("lock workstation")
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            ttsReady = true
        }
    }

    fun start() {
        resetUI()
        vibrateHaptic()
        startListening()
    }

    private fun resetUI() {
        txtStatus.text = "JARVIS listening…"
        txtTranscript.text = ""
        txtTranscript.isVisible = false
        txtResponse.text = ""
        txtResponse.isVisible = false
        progressBar.isVisible = false
        arcReactor?.setState(listening = true, speaking = false)
    }

    fun startListening() {
        txtStatus.text = "JARVIS listening…"
        progressBar.isVisible = true
        arcReactor?.setState(listening = true, speaking = false)

        connectStatusWebSocket()
        connectAudioWebSocket()
    }

    private fun sendCommand(command: String) {
        txtTranscript.text = "You: $command"
        txtTranscript.isVisible = true
        txtStatus.text = "JARVIS thinking…"
        progressBar.isVisible = true
        arcReactor?.setState(listening = false, speaking = false)

        scope.launch {
            client.sendCommand(command)
        }
    }

    private fun connectAudioWebSocket() {
        audioWebSocket = client.openPhoneAudioWebSocket(object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                scope.launch(Dispatchers.Main) {
                    txtStatus.text = "JARVIS listening…"
                    arcReactor?.setState(listening = true, speaking = false)
                    audioRecorder = AudioRecorder { pcmBytes ->
                        audioWebSocket?.send(pcmBytes.toByteString(0, pcmBytes.size))
                    }
                    audioRecorder?.start()
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                scope.launch(Dispatchers.Main) {
                    txtStatus.text = "Audio link: ${t.localizedMessage}"
                    progressBar.isVisible = false
                }
            }
        })
    }

    private fun connectStatusWebSocket() {
        statusWebSocket = client.openStatusWebSocket(object : WebSocketListener() {
            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val json = JSONObject(text)
                    val type = json.optString("type")
                    val speaker = json.optString("speaker")
                    val msgText = json.optString("text")

                    scope.launch(Dispatchers.Main) {
                        if (type == "log" || type == "chat") {
                            if (speaker.equals("user", ignoreCase = true)) {
                                txtTranscript.text = "You: $msgText"
                                txtTranscript.isVisible = true
                                txtStatus.text = "JARVIS thinking…"
                                arcReactor?.setState(listening = false, speaking = false)
                            } else if (speaker.equals("jarvis", ignoreCase = true) || speaker.equals("ai", ignoreCase = true)) {
                                txtStatus.text = "JARVIS"
                                txtResponse.text = msgText
                                txtResponse.isVisible = true
                                progressBar.isVisible = false
                                arcReactor?.setState(listening = false, speaking = true)

                                if (ttsReady && msgText.isNotEmpty()) {
                                    tts?.speak(msgText, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
                                }
                            }
                        } else if (type == "status") {
                            val state = json.optString("state")
                            if (state == "sleeping") {
                                txtStatus.text = "JARVIS Standby"
                                arcReactor?.setState(listening = false, speaking = false)
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                scope.launch(Dispatchers.Main) {
                    txtStatus.text = "Status: ${t.localizedMessage}"
                }
            }
        })
    }

    fun stopListening() {
        audioRecorder?.stop()
        audioRecorder = null
        txtStatus.text = "Processing request…"
        arcReactor?.setState(listening = false, speaking = false)
    }

    fun stop() {
        audioRecorder?.stop()
        audioRecorder = null
        audioWebSocket?.close(1000, "Closed")
        audioWebSocket = null
        statusWebSocket?.close(1000, "Closed")
        statusWebSocket = null
        tts?.stop()
        arcReactor?.setState(listening = false, speaking = false)
        scope.coroutineContext.cancelChildren()
    }

    private fun vibrateHaptic() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                @Suppress("DEPRECATION")
                vibrator?.vibrate(40)
            }
        } catch (e: Exception) {
            // Ignore
        }
    }
}
