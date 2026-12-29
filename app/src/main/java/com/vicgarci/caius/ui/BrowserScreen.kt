package com.vicgarci.caius.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.vicgarci.caius.browser.BrowserTab
import com.vicgarci.caius.browser.UrlResolver

@Composable
fun BrowserScreen() {
    val context = LocalContext.current
    val tab = remember { BrowserTab(context).also { it.load(UrlResolver.HOME_URL) } }

    // The WebView doesn't know about Android lifecycles on its own: tell it.
    LifecycleResumeEffect(tab) {
        tab.resume()
        onPauseOrDispose { tab.pause() }
    }
    DisposableEffect(tab) {
        onDispose { tab.destroy() }
    }

    val focusManager = LocalFocusManager.current
    var editing by remember { mutableStateOf(false) }
    var addressText by remember { mutableStateOf("") }

    // System back: first leave the address bar, then go back in history, then exit.
    BackHandler(enabled = editing || tab.canGoBack) {
        if (editing) focusManager.clearFocus() else tab.goBack()
    }

    fun submit() {
        UrlResolver.resolve(addressText)?.let(tab::load)
        focusManager.clearFocus()
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!editing) {
                    IconButton(onClick = tab::goBack, enabled = tab.canGoBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    IconButton(onClick = tab::goForward, enabled = tab.canGoForward) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Forward")
                    }
                }

                TextField(
                    value = if (editing) addressText else tab.url,
                    onValueChange = { addressText = it },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                        .onFocusChanged { focus ->
                            if (focus.isFocused && !editing) addressText = tab.url
                            editing = focus.isFocused
                        },
                    singleLine = true,
                    placeholder = { Text("Search or type URL") },
                    leadingIcon = {
                        Icon(
                            if (!editing && tab.isSecure) Icons.Filled.Lock else Icons.Filled.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    trailingIcon = if (editing && addressText.isNotEmpty()) {
                        {
                            IconButton(onClick = { addressText = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear")
                            }
                        }
                    } else null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Go,
                        autoCorrectEnabled = false,
                    ),
                    keyboardActions = KeyboardActions(onGo = { submit() }),
                    shape = RoundedCornerShape(24.dp),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    textStyle = MaterialTheme.typography.bodyMedium,
                )

                if (!editing) {
                    if (tab.isLoading) {
                        IconButton(onClick = tab::stop) {
                            Icon(Icons.Filled.Close, contentDescription = "Stop")
                        }
                    } else {
                        IconButton(onClick = tab::reload) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Reload")
                        }
                    }
                }
            }
        }

        if (tab.isLoading) {
            LinearProgressIndicator(
                progress = { tab.progress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
            )
        }

        // Classic Android Views live inside Compose through AndroidView.
        AndroidView(
            factory = { tab.webView },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )
    }

    // Start with focus on the page, not the address bar. Without this, devices with a
    // hardware keyboard hand initial focus to the first focusable thing: the address bar.
    LaunchedEffect(tab) {
        tab.webView.requestFocus()
    }
}
