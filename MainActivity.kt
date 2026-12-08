package com.jarvis.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.BatteryManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.*
import android.net.Uri
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.*

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private val bg = Color.rgb(5, 12, 24)
    private val panel = Color.rgb(12, 27, 48)
    private val cyan = Color.rgb(69, 210, 255)
    private lateinit var status: TextView
    private lateinit var transcript: TextView
    private lateinit var input: EditText
    private lateinit var log: LinearLayout
    private var tts: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null
    private val prefs by lazy { getSharedPreferences("jarvis_memory", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        tts = TextToSpeech(this, this)
        buildUi()
        addLine("J.A.R.V.I.S. V2.0", "Systems online. Voice, local memory and command modules ready.")
        status.text = "SYSTEM ONLINE  •  ANDROID NODE"
    }

    private fun buildUi() {
        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 28)
        }
        scroll.addView(page)
        val title = TextView(this).apply {
            text = "J.A.R.V.I.S."
            textSize = 30f; setTextColor(cyan); gravity = Gravity.CENTER
            letterSpacing = .18f
        }
        page.addView(title, matchWrap())
        val sub = TextView(this).apply {
            text = "JUST A RATHER VERY INTELLIGENT SYSTEM"
            textSize = 10f; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER
        }
        page.addView(sub, matchWrap())
        status = TextView(this).apply {
            textSize = 12f; setTextColor(cyan); gravity = Gravity.CENTER
            setPadding(0, 18, 0, 18)
        }
        page.addView(status, matchWrap())

        val orb = TextView(this).apply {
            text = "◉"
            textSize = 76f; setTextColor(cyan); gravity = Gravity.CENTER
            setPadding(0, 6, 0, 6)
        }
        page.addView(orb, matchWrap())

        transcript = TextView(this).apply {
            text = "Awaiting your command."
            textSize = 15f; setTextColor(Color.WHITE)
            setPadding(16, 18, 16, 18); setBackgroundColor(panel)
        }
        page.addView(transcript, matchWrap())

        val mic = makeButton("🎙  ACTIVATE VOICE")
        mic.setOnClickListener { startListening() }
        page.addView(mic, matchWrap())

        input = EditText(this).apply {
            hint = "Type a command…"
            setHintTextColor(Color.GRAY); setTextColor(Color.WHITE)
            textSize = 15f; setSingleLine(true)
            setPadding(14, 12, 14, 12)
            setBackgroundColor(panel)
        }
        page.addView(input, matchWrap())
        val send = makeButton("SEND COMMAND")
        send.setOnClickListener {
            val command = input.text.toString().trim()
            if (command.isNotEmpty()) { input.setText(""); handleCommand(command) }
        }
        page.addView(send, matchWrap())

        val quick = TextView(this).apply {
            text = "QUICK COMMANDS"
            setTextColor(cyan); textSize = 12f; setPadding(0, 22, 0, 8)
        }
        page.addView(quick)
        listOf(
            "What time is it?", "What's my battery level?",
            "Search the web for Autodesk Inventor",
            "Open YouTube", "Engineering formulas",
            "What do you remember?"
        ).forEach { command ->
            val b = makeButton(command)
            b.setOnClickListener { handleCommand(command) }
            page.addView(b, matchWrap())
        }

        val heading = TextView(this).apply {
            text = "ACTIVITY LOG"; setTextColor(cyan)
            textSize = 12f; setPadding(0, 20, 0, 8)
        }
        page.addView(heading)
        log = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 12, 12, 12); setBackgroundColor(panel)
        }
        page.addView(log, matchWrap())
        val footer = TextView(this).apply {
            text = "V2.0 • LOCAL-FIRST FOUNDATION • EXPANDABLE MODULES"
            setTextColor(Color.GRAY); textSize = 9f
            gravity = Gravity.CENTER; setPadding(0, 22, 0, 0)
        }
        page.addView(footer, matchWrap())
        setContentView(scroll)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = 10 }

    private fun makeButton(label: String) = Button(this).apply {
        text = label; isAllCaps = false; textSize = 13f
        setTextColor(cyan); setBackgroundColor(panel)
    }

    private fun addLine(who: String, message: String) {
        val t = TextView(this).apply {
            text = "$who\n$message"
            textSize = 13f; setTextColor(Color.WHITE)
            setPadding(4, 7, 4, 7)
        }
        if (::log.isInitialized) log.addView(t, 0)
        if (::transcript.isInitialized) transcript.text = message
    }

    private fun speak(message: String) {
        addLine("JARVIS", message)
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) tts?.language = Locale.UK
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            speak("Speech recognition is not available on this device. You can type commands instead.")
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 41)
            return
        }
        try {
            recognizer?.destroy()
            recognizer = SpeechRecognizer.createSpeechRecognizer(this)
            recognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { status.text = "LISTENING…" }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { status.text = "PROCESSING…" }
                override fun onError(error: Int) {
                    status.text = "SYSTEM ONLINE"
                    speak("I didn't catch that. Please try again.")
                }
                override fun onResults(results: Bundle?) {
                    status.text = "SYSTEM ONLINE"
                    val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    words?.firstOrNull()?.let {
                        addLine("YOU", it)
                        handleCommand(it)
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-GB")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            }
            recognizer?.startListening(intent)
        } catch (e: Exception) {
            speak("Voice activation failed. Please use the command box.")
        }
    }

    private fun handleCommand(raw: String) {
        val c = raw.trim()
        val s = c.lowercase(Locale.UK)
        addLine("YOU", c)

        when {
            s.startsWith("remember ") || s.startsWith("save note ") -> {
                val note = c.substringAfter(" ").trim()
                val old = prefs.getString("notes", "") ?: ""
                val updated = (old.lines().filter { it.isNotBlank() } + note).takeLast(50).joinToString("\n")
                prefs.edit().putString("notes", updated).apply()
                speak("Saved to local memory.")
            }
            s.contains("what do you remember") || s == "show memory" -> {
                val notes = prefs.getString("notes", "").orEmpty()
                speak(if (notes.isBlank()) "Your local memory is currently empty. Say remember followed by a note to save one."
                      else "Your saved notes are: ${notes.replace("\n", ". ")}")
            }
            s.contains("time") -> speak("The time is " + SimpleDateFormat("h:mm a", Locale.UK).format(Date()))
            s.contains("date") || s.contains("day is it") -> speak("Today is " + SimpleDateFormat("EEEE, d MMMM yyyy", Locale.UK).format(Date()))
            s.contains("battery") -> {
                val bm = getSystemService(BATTERY_SERVICE) as BatteryManager
                val level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
                speak("Your battery level is $level percent.")
            }
            s.startsWith("search ") || s.startsWith("research ") -> {
                val query = c.substringAfter(" ").trim()
                speak("Opening a web search for $query.")
                val i = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(query)))
                startActivity(i)
            }
            s.startsWith("open ") -> openApp(s.removePrefix("open ").trim())
            s.contains("engineering formula") || s.contains("engineering equations") -> {
                speak("Here are some core formulas. Force equals mass times acceleration. Work equals force times distance. Power equals work divided by time. Stress equals force divided by area. Density equals mass divided by volume.")
            }
            s.startsWith("calculate ") || s.startsWith("what is ") -> {
                val expr = c.substringAfter(" ").trim()
                val result = calculate(expr)
                speak(result ?: "I can currently calculate simple expressions using plus, minus, multiply and divide. Try calculate 12 times 4.")
            }
            s.contains("help") || s.contains("what can you do") -> {
                speak("I can tell the time and date, check battery, search the web, open selected apps, save local notes and provide basic engineering formulas and arithmetic. More modules can be added.")
            }
            s.contains("hello") || s.contains("hi jarvis") -> speak("Good day. How may I assist you?")
            else -> speak("I have logged your command, but that skill is not installed yet. Try saying help to hear my current capabilities.")
        }
    }

    private fun openApp(name: String) {
        val packages = mapOf(
            "youtube" to "com.google.android.youtube",
            "chrome" to "com.android.chrome",
            "settings" to "com.android.settings",
            "camera" to "com.android.camera2",
            "calculator" to "com.google.android.calculator",
            "maps" to "com.google.android.apps.maps",
            "gmail" to "com.google.android.gm",
            "photos" to "com.google.android.apps.photos"
        )
        val pkg = packages[name]
        val launch = pkg?.let { packageManager.getLaunchIntentForPackage(it) }
        if (launch != null) {
            speak("Opening $name.")
            startActivity(launch)
        } else {
            speak("I couldn't find $name. You can open it manually or add its package to my app launcher module.")
        }
    }

    private fun calculate(text: String): String? {
        val cleaned = text.lowercase(Locale.UK)
            .replace(Regex("^what is\\s*"), "").replace(Regex("^calculate\\s*"), "")
            .replace("multiplied by", "*").replace("times", "*")
            .replace("divided by", "/").replace("plus", "+")
            .replace("minus", "-").trim()
        val m = Regex("""^\s*(-?\d+(?:\.\d+)?)\s*([+\-*/])\s*(-?\d+(?:\.\d+)?)\s*$""").matchEntire(cleaned) ?: return null
        val a = m.groupValues[1].toDouble()
        val op = m.groupValues[2]
        val b = m.groupValues[3].toDouble()
        if (op == "/" && b == 0.0) return "Division by zero is undefined."
        val r = when (op) { "+" -> a+b; "-" -> a-b; "*" -> a*b; "/" -> a/b; else -> return null }
        return "The answer is ${"%.4f".format(Locale.UK, r).trimEnd('0').trimEnd('.') }."
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 41 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) startListening()
        else if (requestCode == 41) speak("Microphone permission is needed for voice commands. Typed commands remain available.")
    }

    override fun onDestroy() {
        recognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
