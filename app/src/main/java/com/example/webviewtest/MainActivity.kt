package com.example.webviewtest

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val editUrl = findViewById<EditText>(R.id.edit_url)
        val checkJs = findViewById<CheckBox>(R.id.check_js)
        val checkDomStorage = findViewById<CheckBox>(R.id.check_dom_storage)
        val checkZoom = findViewById<CheckBox>(R.id.check_zoom)
        val checkWideViewport = findViewById<CheckBox>(R.id.check_wide_viewport)
        val checkMixedContent = findViewById<CheckBox>(R.id.check_mixed_content)
        val checkNoCache = findViewById<CheckBox>(R.id.check_no_cache)
        val checkWebAuthn = findViewById<CheckBox>(R.id.check_web_authn)
        val editUa = findViewById<EditText>(R.id.edit_ua)
        val editTextZoom = findViewById<EditText>(R.id.edit_text_zoom)
        val btnSubmit = findViewById<Button>(R.id.btn_submit)
        val linkMock = findViewById<TextView>(R.id.link_mock)

        btnSubmit.setOnClickListener {
            val rawUrl = editUrl.text.toString().trim()
            if (rawUrl.isEmpty()) {
                Toast.makeText(this, "请输入 URL", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // 未带 scheme 时默认补 https://
            val url = if (!rawUrl.matches(Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://.*"))) {
                "https://$rawUrl"
            } else {
                rawUrl
            }
            val uri = Uri.parse(url)
            if (uri.host.isNullOrBlank()) {
                Toast.makeText(this, "URL 格式不正确", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, WebActivity::class.java).apply {
                putExtra(WebActivity.EXTRA_URL, url)
                putExtra(WebActivity.EXTRA_JS, checkJs.isChecked)
                putExtra(WebActivity.EXTRA_DOM_STORAGE, checkDomStorage.isChecked)
                putExtra(WebActivity.EXTRA_ZOOM, checkZoom.isChecked)
                putExtra(WebActivity.EXTRA_WIDE_VIEWPORT, checkWideViewport.isChecked)
                putExtra(WebActivity.EXTRA_MIXED_CONTENT, checkMixedContent.isChecked)
                putExtra(WebActivity.EXTRA_NO_CACHE, checkNoCache.isChecked)
                putExtra(WebActivity.EXTRA_WEB_AUTHN, checkWebAuthn.isChecked)
                putExtra(WebActivity.EXTRA_UA, editUa.text.toString().trim())
                putExtra(
                    WebActivity.EXTRA_TEXT_ZOOM,
                    editTextZoom.text.toString().trim().toIntOrNull() ?: 100
                )
            }
            startActivity(intent)
        }

        linkMock.setOnClickListener {
            val intent = Intent(this, WebActivity::class.java).apply {
                putExtra(WebActivity.EXTRA_URL, "https://ore-site.netlify.app/")
            }
            startActivity(intent)
        }
    }
}
