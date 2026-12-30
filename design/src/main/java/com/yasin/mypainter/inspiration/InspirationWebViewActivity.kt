/*
 * My Painter: A graphic design and image manipulation application for Android.
 * Copyright (C) 2026 Yasin Adnan
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package com.yasin.mypainter.inspiration

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.android.material.button.MaterialButton
import com.yasin.mypainter.design.R
import org.catrobat.paintroid.LanguageHelper

class InspirationWebViewActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var titleView: TextView
    private lateinit var subtitleView: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var errorContainer: View
    private lateinit var backButton: ImageButton
    private lateinit var forwardButton: ImageButton

    private var initialUrl: String = InspirationSource.DEFAULT_URL

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        LanguageHelper.applySavedTheme(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mypainter_inspiration_webview)
        setupEdgeToEdge()

        webView = findViewById(R.id.mypainter_webview)
        titleView = findViewById(R.id.mypainter_webview_title)
        subtitleView = findViewById(R.id.mypainter_webview_subtitle)
        progressBar = findViewById(R.id.mypainter_webview_progress)
        errorContainer = findViewById(R.id.mypainter_webview_error_container)
        backButton = findViewById(R.id.mypainter_webview_back)
        forwardButton = findViewById(R.id.mypainter_webview_forward)

        val closeButton = findViewById<ImageButton>(R.id.mypainter_webview_close)
        val reloadButton = findViewById<ImageButton>(R.id.mypainter_webview_reload)
        val retryButton = findViewById<MaterialButton>(R.id.mypainter_webview_retry)

        val requestedUrl = intent.getStringExtra(EXTRA_URL)
        initialUrl = if (InspirationSource.isAllowedWebUrl(requestedUrl)) {
            requestedUrl!!
        } else {
            InspirationSource.DEFAULT_URL
        }
        val requestedTitle = intent.getStringExtra(EXTRA_TITLE)
        if (!requestedTitle.isNullOrBlank()) {
            titleView.text = requestedTitle
        }
        subtitleView.text = Uri.parse(initialUrl).host.orEmpty()

        closeButton.setOnClickListener { finish() }
        backButton.setOnClickListener {
            if (webView.canGoBack()) webView.goBack()
        }
        forwardButton.setOnClickListener {
            if (webView.canGoForward()) webView.goForward()
        }
        reloadButton.setOnClickListener {
            errorContainer.visibility = View.GONE
            webView.reload()
        }
        retryButton.setOnClickListener {
            errorContainer.visibility = View.GONE
            if (webView.url.isNullOrBlank()) {
                webView.loadUrl(initialUrl)
            } else {
                webView.reload()
            }
        }

        configureWebView()
        setupBackNavigation()

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState)
        } else {
            webView.loadUrl(initialUrl)
        }
        updateNavButtons()
    }

    @Suppress("DEPRECATION")
    private fun setupEdgeToEdge() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
        }
        val root = findViewById<View>(R.id.mypainter_webview_root)
        val toolbar = findViewById<View>(R.id.mypainter_webview_toolbar)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            toolbar.setPadding(bars.left + 4, bars.top, bars.right + 4, 0)
            view.setPadding(0, 0, 0, bars.bottom)
            insets
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            builtInZoomControls = true
            displayZoomControls = false
            allowFileAccess = false
            allowContentAccess = false
            setSupportMultipleWindows(false)
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progressBar.progress = newProgress
                progressBar.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                if (!title.isNullOrBlank()) {
                    titleView.text = title
                }
            }
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val targetUrl = request?.url?.toString()
                if (InspirationSource.isAllowedWebUrl(targetUrl)) {
                    // Keep all web navigation inside My Painter's in-app WebView
                    return false
                }
                Toast.makeText(
                    this@InspirationWebViewActivity,
                    R.string.mypainter_webview_blocked_scheme,
                    Toast.LENGTH_SHORT
                ).show()
                return true
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                errorContainer.visibility = View.GONE
                if (!url.isNullOrBlank()) {
                    subtitleView.text = Uri.parse(url).host.orEmpty()
                }
                updateNavButtons()
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                progressBar.visibility = View.GONE
                if (!url.isNullOrBlank()) {
                    subtitleView.text = Uri.parse(url).host.orEmpty()
                }
                updateNavButtons()
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    errorContainer.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun updateNavButtons() {
        val canBack = webView.canGoBack()
        val canForward = webView.canGoForward()
        backButton.isEnabled = canBack
        backButton.alpha = if (canBack) 1.0f else 0.4f
        forwardButton.isEnabled = canForward
        forwardButton.alpha = if (canForward) 1.0f else 0.4f
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (webView.canGoBack()) {
                        webView.goBack()
                    } else {
                        finish()
                    }
                }
            }
        )
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        webView.saveState(outState)
    }

    override fun onDestroy() {
        webView.stopLoading()
        webView.destroy()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_URL = "com.yasin.mypainter.extra.INSPIRATION_URL"
        private const val EXTRA_TITLE = "com.yasin.mypainter.extra.INSPIRATION_TITLE"

        fun createIntent(context: Context, url: String, title: String? = null): Intent =
            Intent(context, InspirationWebViewActivity::class.java).apply {
                putExtra(EXTRA_URL, url)
                if (!title.isNullOrBlank()) {
                    putExtra(EXTRA_TITLE, title)
                }
            }
    }
}
