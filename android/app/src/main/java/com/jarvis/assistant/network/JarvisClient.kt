package com.jarvis.assistant.network

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

class JarvisClient(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("jarvis_prefs", Context.MODE_PRIVATE)

    // Trust self-signed certificates for personal home lab / local assistant servers
    private val httpClient: OkHttpClient = createTrustAllHttpClient()

    private fun createTrustAllHttpClient(): OkHttpClient {
        val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
            override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
        })

        val sslContext = SSLContext.getInstance("SSL")
        sslContext.init(null, trustAllCerts, java.security.SecureRandom())

        return OkHttpClient.Builder()
            .sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
            .hostnameVerifier { _, _ -> true }
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    fun getServerUrl(): String {
        return prefs.getString("server_url", "https://10.19.47.192:8000") ?: "https://10.19.47.192:8000"
    }

    fun setServerUrl(url: String) {
        val cleanUrl = url.trim().trimEnd('/')
        prefs.edit().putString("server_url", cleanUrl).apply()
    }

    fun getDeviceToken(): String {
        return prefs.getString("device_token", "") ?: ""
    }

    fun setDeviceToken(token: String) {
        prefs.edit().putString("device_token", token.trim()).apply()
    }

    /**
     * Test connection to Mark-L host server (automatically tests both HTTP and HTTPS)
     */
    suspend fun testConnection(): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        var currentUrl = getServerUrl()
        
        // Attempt 1: Connect to provided URL
        var result = tryConnect(currentUrl)
        if (result.first) return@withContext result

        // Attempt 2: Auto-switch between http and https if connection failed
        if (currentUrl.startsWith("http://")) {
            val httpsUrl = currentUrl.replace("http://", "https://")
            result = tryConnect(httpsUrl)
            if (result.first) {
                setServerUrl(httpsUrl)
                return@withContext Pair(true, "Connected via HTTPS!")
            }
        } else if (currentUrl.startsWith("https://")) {
            val httpUrl = currentUrl.replace("https://", "http://")
            result = tryConnect(httpUrl)
            if (result.first) {
                setServerUrl(httpUrl)
                return@withContext Pair(true, "Connected via HTTP!")
            }
        }

        return@withContext result
    }

    private fun tryConnect(url: String): Pair<Boolean, String> {
        return try {
            val request = Request.Builder()
                .url("$url/api/files")
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful || response.code == 401 || response.code == 404) {
                    Pair(true, "Connected to Mark-L host!")
                } else {
                    Pair(false, "Server responded with code: ${response.code}")
                }
            }
        } catch (e: Exception) {
            Pair(false, "Connection failed: ${e.localizedMessage}")
        }
    }

    /**
     * Send text command to Mark-L assistant
     */
    suspend fun sendCommand(text: String): Boolean = withContext(Dispatchers.IO) {
        val baseUrl = getServerUrl()
        val token = getDeviceToken()
        try {
            val json = JSONObject().apply {
                put("text", text)
            }
            val body = json.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$baseUrl/api/command")
                .addHeader("Authorization", "Bearer $token")
                .post(body)
                .build()

            httpClient.newCall(request).execute().use { response ->
                response.isSuccessful
            }
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Open real-time WebSocket for streaming microphone audio to Mark-L
     */
    fun openPhoneAudioWebSocket(listener: WebSocketListener): WebSocket {
        val baseUrl = getServerUrl().replace("http://", "ws://").replace("https://", "wss://")
        val token = getDeviceToken()
        val request = Request.Builder()
            .url("$baseUrl/ws/phone-audio?token=$token")
            .build()

        return httpClient.newWebSocket(request, listener)
    }

    /**
     * Connect to general status / transcript WebSocket
     */
    fun openStatusWebSocket(listener: WebSocketListener): WebSocket {
        val baseUrl = getServerUrl().replace("http://", "ws://").replace("https://", "wss://")
        val token = getDeviceToken()
        val request = Request.Builder()
            .url("$baseUrl/ws?token=$token")
            .build()

        return httpClient.newWebSocket(request, listener)
    }
}
