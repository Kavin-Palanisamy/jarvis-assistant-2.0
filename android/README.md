# 📱 JARVIS Android Assistant (Google Assistant Replacement)

This is the native Android companion app for **Mark-L (JARVIS)**. It turns your personal JARVIS into your Android phone's **Default Digital Assistant** — replacing Google Assistant with zero changes to your assistant's core Python brain.

---

## ✨ Features

- **Google Assistant Replacement**: Replaces Google Assistant as your system assistant.
- **System Gesture Triggers**:
  - **Gesture Navigation**: Swipe diagonally from the bottom-left or bottom-right corner.
  - **3-Button Navigation**: Long-press the Home button (circle).
  - **Power Button**: Hold Power/Side button (on Android 12+).
- **Floating HUD Overlay**: Bottom-sheet JARVIS HUD appears over any app without closing what you're doing.
- **Low-Latency Streaming**: Streams 16kHz PCM audio straight to your Mark-L host via WebSockets.
- **100% Private**: Connects directly to your own PC over local Wi-Fi, Tailscale VPN, or Cloudflare Tunnel.

---

## 🚀 How to Build & Install on Your Phone

### Step 1: Open in Android Studio
1. Open **Android Studio**.
2. Select **Open** and choose the `android/` folder inside this repository:
   ```
   c:\Users\kavin\Documents\jarvis 2.0\Mark-L-main\Mark-L-main\android
   ```
3. Let Gradle sync dependencies.

### Step 2: Build the APK
1. In Android Studio top menu, click **Build** → **Build Bundle(s) / APK(s)** → **Build APK(s)**.
2. Once finished, click **locate** to find `app-debug.apk` (inside `app/build/outputs/apk/debug/`).

### Step 3: Install onto Your Android Phone
- **Option A (Direct Run)**: Connect your phone to your PC via USB with USB Debugging enabled and click the green **Run (▶)** button in Android Studio.
- **Option B (File Transfer)**: Copy `app-debug.apk` to your phone and tap it to install.

---

## ⚙️ Setup & Activation on Phone

### 1. Connect to your PC
1. Ensure Mark-L is running on your PC (`python main.py`).
2. Open the **JARVIS Assistant** app on your phone.
3. Enter your PC's IP address:
   - **On Home Wi-Fi**: `http://192.168.x.x:8000` (check your PC IP with `ipconfig`).
   - **Anywhere in the World (Tailscale)**: `http://100.x.y.z:8000`
4. Tap **Save & Connect**. You will see `● Connected: Connected to Mark-L host!`.

### 2. Set as Default Assistant
1. In the app, tap **"Set JARVIS as Default Assistant"**.
2. Android settings will open:
   - Tap **Default digital assistant app**.
   - Select **JARVIS** instead of Google.

---

## 🎯 How to Use

From **any screen or app** on your phone:
1. **Swipe from the bottom corner** or **hold the Home / Power button**.
2. The JARVIS HUD will pop up at the bottom and vibrate.
3. Speak your command naturally:
   - *"What's the weather today?"*
   - *"Turn on morning briefing"*
   - *"Check my PC temperature"*
   - *"Lock my workstation"*
4. JARVIS processes your command and responds in real time!
