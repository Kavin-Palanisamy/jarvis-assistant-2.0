package com.jarvis.assistant.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.jarvis.assistant.R
import com.jarvis.assistant.network.JarvisClient
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var client: JarvisClient
    private lateinit var editServerUrl: TextInputEditText
    private lateinit var txtStatus: TextView
    private lateinit var txtHeaderStatus: TextView
    private lateinit var btnSave: MaterialButton
    private lateinit var btnSetDefault: MaterialButton
    private lateinit var btnSummonJarvis: MaterialButton
    private lateinit var btnOpenDashboard: MaterialButton
    private lateinit var arcReactor: ArcReactorView

    private val requestAudioPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Toast.makeText(this, "Microphone access granted", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Microphone permission is needed to talk to JARVIS", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        client = JarvisClient(this)

        editServerUrl = findViewById(R.id.edit_server_url)
        txtStatus = findViewById(R.id.txt_connection_status)
        txtHeaderStatus = findViewById(R.id.txt_header_status)
        btnSave = findViewById(R.id.btn_save_config)
        btnSetDefault = findViewById(R.id.btn_set_default_assistant)
        btnSummonJarvis = findViewById(R.id.btn_summon_jarvis)
        btnOpenDashboard = findViewById(R.id.btn_open_dashboard)
        arcReactor = findViewById(R.id.main_arc_reactor)

        // Load saved host URL
        editServerUrl.setText(client.getServerUrl())

        // Request mic permission if not yet granted
        checkPermissions()

        btnSave.setOnClickListener {
            val url = editServerUrl.text.toString().trim()
            client.setServerUrl(url)

            txtStatus.setTextColor(Color.parseColor("#38BDF8"))
            txtStatus.text = "Testing link to $url…"

            lifecycleScope.launch {
                val (ok, message) = client.testConnection()
                if (ok) {
                    txtStatus.setTextColor(Color.parseColor("#22C55E"))
                    txtStatus.text = "● Connected: $message"
                    txtHeaderStatus.text = "● HOST LINKED"
                    txtHeaderStatus.setTextColor(Color.parseColor("#22C55E"))
                    arcReactor.setState(listening = true, speaking = false)
                    Toast.makeText(this@MainActivity, "Connected to JARVIS!", Toast.LENGTH_SHORT).show()
                } else {
                    txtStatus.setTextColor(Color.parseColor("#EF4444"))
                    txtStatus.text = "● Link Failed: $message"
                    txtHeaderStatus.text = "● OFFLINE"
                    txtHeaderStatus.setTextColor(Color.parseColor("#EF4444"))
                }
            }
        }

        btnSummonJarvis.setOnClickListener {
            val intent = Intent(this, AssistActivity::class.java)
            startActivity(intent)
        }

        btnOpenDashboard.setOnClickListener {
            val intent = Intent(this, WebDeckActivity::class.java)
            startActivity(intent)
        }

        btnSetDefault.setOnClickListener {
            openDefaultAssistantSettings()
        }

        // Tap Arc Reactor to summon JARVIS
        arcReactor.setOnClickListener {
            val intent = Intent(this, AssistActivity::class.java)
            startActivity(intent)
        }
    }

    private fun checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun openDefaultAssistantSettings() {
        try {
            val intent = Intent(Settings.ACTION_VOICE_INPUT_SETTINGS)
            startActivity(intent)
        } catch (e: Exception) {
            try {
                val intent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                startActivity(intent)
            } catch (e2: Exception) {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                }
                startActivity(intent)
            }
        }
    }
}
