package com.vicgarci.caius

import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.vicgarci.caius.ui.BrowserScreen
import com.vicgarci.caius.ui.CaiusTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Debug builds only: inspect pages from desktop Chrome at chrome://inspect
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)

        enableEdgeToEdge()
        setContent {
            CaiusTheme {
                BrowserScreen()
            }
        }
    }
}
