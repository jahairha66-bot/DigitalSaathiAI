package com.digitalsaathi.ai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null
    private lateinit var status: TextView
    private lateinit var answer: TextView
    private var torchOn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "इस फोन में speech recognition service उपलब्ध नहीं है।"
        } else {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        }
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 36)
            setBackgroundColor(0xFFF2F6FA.toInt())
        }
        val title = TextView(this).apply {
            text = "DIGITAL SAATHI AI"
            textSize = 27f
            setTextColor(0xFF102A43.toInt())
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "नमस्ते! बोलने के लिए नीचे बटन दबाएँ।"
            textSize = 17f
            gravity = Gravity.CENTER
            setPadding(8, 28, 8, 18)
        }
        answer = TextView(this).apply {
            text = "मैं आपकी आवाज़ सुनने के लिए तैयार हूँ।"
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(8, 12, 8, 24)
        }
        val listen = Button(this).apply {
            text = "🎙 बोलने के लिए दबाएँ"
            textSize = 18f
            setOnClickListener { listenNow() }
        }
        val torch = Button(this).apply {
            text = "टॉर्च चालू / बंद"
            setOnClickListener { toggleTorch() }
        }
        val help = Button(this).apply {
            text = "मैं क्या कर सकती हूँ?"
            setOnClickListener {
                val msg = "आप मुझसे समय पूछ सकते हैं, नमस्ते कह सकते हैं, और टॉर्च चालू या बंद करने को कह सकते हैं।"
                answer.text = msg
                speak(msg)
            }
        }
        root.addView(title)
        root.addView(status)
        root.addView(answer)
        root.addView(listen)
        root.addView(torch)
        root.addView(help)
        setContentView(root)
    }

    private fun listenNow() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
            return
        }
        val sr = recognizer ?: run {
            status.text = "Speech recognition उपलब्ध नहीं है।"
            return
        }
        status.text = "सुन रही हूँ…"
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "अपनी बात बोलिए")
        }
        sr.setRecognitionListener(object : android.speech.RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { status.text = "अब बोलिए…" }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { status.text = "समझ रही हूँ…" }
            override fun onError(error: Int) {
                status.text = "आवाज़ समझ नहीं आई। फिर से बटन दबाएँ।"
            }
            override fun onResults(results: Bundle?) {
                val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                answer.text = "आपने कहा: $words"
                handleCommand(words.lowercase(Locale.ROOT))
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        sr.startListening(intent)
    }

    private fun handleCommand(command: String) {
        when {
            command.contains("समय") || command.contains("time") || command.contains("कितने बजे") -> {
                val now = SimpleDateFormat("hh:mm a", Locale("hi", "IN")).format(Date())
                reply("अभी समय है $now")
            }
            command.contains("टॉर्च") || command.contains("torch") || command.contains("flash") -> toggleTorch()
            command.contains("नमस्ते") || command.contains("hello") || command.contains("हेलो") -> reply("नमस्ते! बताइए, मैं आपकी क्या मदद करूँ?")
            command.contains("तुम कौन") || command.contains("who are you") -> reply("मैं डिजिटल साथी हूँ, आपका छोटा आवाज़ सहायक।")
            else -> reply("मैंने सुना: $command। अभी मैं यह काम नहीं कर सकती।")
        }
    }

    private fun reply(message: String) {
        answer.text = message
        speak(message)
    }

    private fun speak(message: String) {
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "digital_saathi_reply")
    }

    private fun toggleTorch() {
        try {
            val manager = getSystemService(CAMERA_SERVICE) as CameraManager
            val cameraId = manager.cameraIdList.firstOrNull { id ->
                manager.getCameraCharacteristics(id).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            if (cameraId == null) {
                reply("इस फोन में टॉर्च उपलब्ध नहीं है।")
                return
            }
            if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.CAMERA), 11)
                return
            }
            torchOn = !torchOn
            manager.setTorchMode(cameraId, torchOn)
            reply(if (torchOn) "टॉर्च चालू कर दी।" else "टॉर्च बंद कर दी।")
        } catch (e: Exception) {
            reply("टॉर्च चालू नहीं हो पाई।")
        }
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            tts?.language = Locale("hi", "IN")
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (requestCode == 10) listenNow()
            if (requestCode == 11) toggleTorch()
        } else {
            Toast.makeText(this, "काम करने के लिए permission जरूरी है।", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        recognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
