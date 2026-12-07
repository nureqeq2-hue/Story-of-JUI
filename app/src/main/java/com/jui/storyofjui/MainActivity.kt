package com.jui.storyofjui

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.*
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import java.security.MessageDigest

class MainActivity : Activity() {
    // Set by running ./set-password.sh before building. Same APK uses the same password on every phone.
    private val sharedPasswordHash = "76697f29f63b0671edba4dedea5d6e8235c4d2abf8b98ce5cc766fe9932a8ddc"
    private lateinit var web: WebView
    private val bg = Color.rgb(12, 5, 30)
    private val pink = Color.rgb(255, 91, 211)
    private val white = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Prevent screenshots and screen recording of private story content.
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        showPrivacyGate()
    }

    private fun makeBase(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(26, 28, 26, 28)
            setBackgroundColor(bg)
        }
    }

    private fun title(text: String): TextView = TextView(this).apply {
        this.text = text
        textSize = 25f
        setTextColor(pink)
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setPadding(0, 8, 0, 18)
    }

    private fun paragraph(text: String): TextView = TextView(this).apply {
        this.text = text
        textSize = 16f
        setTextColor(white)
        gravity = Gravity.CENTER
        setLineSpacing(7f, 1f)
        setPadding(4, 8, 4, 18)
    }

    private fun actionButton(text: String, onClick: () -> Unit): Button =
        Button(this).apply {
            this.text = text
            setTextColor(white)
            setBackgroundColor(Color.rgb(112, 28, 145))
            textSize = 16f
            setOnClickListener { onClick() }
        }

    private fun showPrivacyGate() {
        val layout = makeBase()
        layout.addView(title("🔒 Story of JUI"))
        layout.addView(paragraph(
            "ব্যক্তিগত স্মৃতি ও কথোপকথনের গোপনীয়তা\\n\\n" +
            "• এই অ্যাপের ভেতরে ব্যক্তিগত গল্প ও অনুভূতির কথা রয়েছে।\\n" +
            "• জুঁইয়ের অনুমতি ছাড়া অ্যাপের লেখা, ছবি, অডিও বা ভিডিও অন্য কারও সঙ্গে শেয়ার করবেন না।\\n" +
            "• কারও ব্যক্তিগত তথ্য কপি, প্রকাশ বা অপব্যবহার করবেন না।\\n" +
            "• অ্যাপটি শুধু অনুমোদিত ব্যক্তির ব্যবহারের জন্য।\\n" +
            "• পাসওয়ার্ড অন্য কারও সঙ্গে শেয়ার করবেন না।\\n\\n" +
            "এই নিয়মগুলো মেনে চলতে সম্মত হলে পাসওয়ার্ড দিয়ে প্রবেশ করুন।"
        ))
        layout.addView(actionButton("আমি নিয়মগুলো মেনে নিচ্ছি — এগিয়ে যান") {
            showUnlock()
        })
        setContentView(layout)
    }

    private fun passwordInput(hint: String): EditText = EditText(this).apply {
        this.hint = hint
        inputType = 129 // textPassword
        setTextColor(white)
        setHintTextColor(Color.LTGRAY)
        textSize = 18f
        gravity = Gravity.CENTER
        setSingleLine(true)
        setPadding(16, 12, 16, 12)
        setBackgroundColor(Color.rgb(43, 25, 65))
    }

    private fun showUnlock() {
        val layout = makeBase()
        layout.addView(title("🔐 পাসওয়ার্ড দিয়ে প্রবেশ করুন"))
        layout.addView(paragraph("Story of JUI-এর ব্যক্তিগত অংশ দেখতে সঠিক পাসওয়ার্ড লিখুন।"))
        val input = passwordInput("আপনার পাসওয়ার্ড")
        layout.addView(input)
        layout.addView(actionButton("Unlock") {
            if (sharedPasswordHash != "PASTE_SHA256_HASH_HERE" &&
                hash(input.text.toString()) == sharedPasswordHash) {
                showUnlockedApp()
            } else {
                input.setText("")
                toast("পাসওয়ার্ড সঠিক নয়")
            }
        })
        setContentView(layout)
    }

    private fun showUnlockedApp() {
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.settings.mediaPlaybackRequiresUserGesture = true
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
    }

    private fun hash(value: String): String {
        val salt = "StoryOfJUI-shared-lock-v1:"
        return MessageDigest.getInstance("SHA-256")
            .digest((salt + value).toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }

    private fun toast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
