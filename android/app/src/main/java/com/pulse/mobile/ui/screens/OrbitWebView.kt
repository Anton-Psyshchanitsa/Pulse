package com.pulse.mobile.ui.screens

import android.graphics.Color
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebSettings
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pulse.mobile.R
import com.pulse.mobile.domain.model.PulseEvent
import java.io.ByteArrayInputStream
import java.util.Locale

@Composable
fun OrbitWebView(
    events: List<PulseEvent>,
    source: String,
    focusedEventId: Long?,
    returnToken: Int,
    detailVisible: Boolean,
    onEventOpen: (Long) -> Unit,
    onSelectionCleared: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val pageReady = remember { mutableStateOf(false) }
    val loadFailed = remember { mutableStateOf(false) }
    val eventDeliveryFailed = remember { mutableStateOf(false) }
    val webViewState = remember { mutableStateOf<WebView?>(null) }
    val handledReturnToken = remember { mutableIntStateOf(0) }
    val bridge = remember { OrbitJavascriptBridge() }
    bridge.onReady = { pageReady.value = true }
    bridge.onEventOpen = onEventOpen
    bridge.onSelectionCleared = onSelectionCleared

    val assetLoader = remember(context) {
        WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
            .build()
    }
    val updateScript = remember(events, source) { createEventUpdateScript(events, source) }
    val countryNames = remember {
        Locale.getISOCountries().mapNotNull { countryCode ->
            val countryLocale = Locale("", countryCode)
            runCatching {
                countryLocale.isO3Country to countryLocale.getDisplayCountry(Locale.getDefault())
            }
                .getOrNull()
        }.toMap()
    }
    val countryNamesJson = remember(countryNames) { Gson().toJson(countryNames) }
    val isPageReady = pageReady.value
    val hasLoadFailed = loadFailed.value
    val expectedEventCount = events.count { it.latitude.isFinite() && it.longitude.isFinite() }

    LaunchedEffect(updateScript, countryNamesJson, focusedEventId, returnToken, detailVisible, isPageReady, hasLoadFailed) {
        val webView = webViewState.value ?: return@LaunchedEffect
        if (!isPageReady || hasLoadFailed) return@LaunchedEffect
        val focusId = Gson().toJson(focusedEventId?.toString())
        val restoreOnReturn = returnToken > handledReturnToken.intValue && !detailVisible
        if (restoreOnReturn) handledReturnToken.intValue = returnToken
        val eventUpdate = updateScript.removeSuffix(";")
        val script = "(() => {" +
            "window.OrbitGlobe.setCountryNames(JSON.parse(${Gson().toJson(countryNamesJson)}));" +
            "const deliveredCount = $eventUpdate;" +
            "window.OrbitGlobe.restoreFocus($focusId);" +
            "if ($restoreOnReturn) window.OrbitGlobe.resumeAfterDetail();" +
            "return deliveredCount;" +
            "})()"
        webView.evaluateJavascript(script) { result ->
            val deliveredCount = result
                ?.removeSurrounding("\"")
                ?.toIntOrNull()
            eventDeliveryFailed.value = deliveredCount != expectedEventCount
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { viewContext ->
                WebView(viewContext).apply {
                    setBackgroundColor(Color.BLACK)
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = false
                        allowFileAccess = false
                        allowContentAccess = false
                        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        javaScriptCanOpenWindowsAutomatically = false
                        setSupportMultipleWindows(false)
                    }
                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
                    addJavascriptInterface(bridge, "Android")
                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(
                            view: WebView,
                            request: WebResourceRequest
                        ): WebResourceResponse {
                            if (!request.url.isOrbitAssetUrl()) return blockedResponse()
                            return assetLoader.shouldInterceptRequest(request.url) ?: blockedResponse()
                        }

                        override fun shouldOverrideUrlLoading(
                            view: WebView,
                            request: WebResourceRequest
                        ): Boolean = !request.url.isOrbitAssetUrl()

                        override fun onPageStarted(
                            view: WebView,
                            url: String?,
                            favicon: android.graphics.Bitmap?
                        ) {
                            pageReady.value = false
                            loadFailed.value = false
                            view.tag = null
                        }

                        override fun onReceivedError(
                            view: WebView,
                            request: WebResourceRequest,
                            error: android.webkit.WebResourceError
                        ) {
                            if (request.isForMainFrame) {
                                Log.e(
                                    ORBIT_LOG_TAG,
                                    "Main document failed (${error.errorCode}): ${error.description}"
                                )
                                loadFailed.value = true
                            }
                        }

                        override fun onReceivedHttpError(
                            view: WebView,
                            request: WebResourceRequest,
                            errorResponse: WebResourceResponse
                        ) {
                            if (request.isForMainFrame && errorResponse.statusCode >= 400) {
                                loadFailed.value = true
                            }
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onConsoleMessage(message: android.webkit.ConsoleMessage): Boolean {
                            if (message.messageLevel() == android.webkit.ConsoleMessage.MessageLevel.ERROR) {
                                Log.e(
                                    ORBIT_LOG_TAG,
                                    "${message.sourceId()}:${message.lineNumber()} ${message.message()}"
                                )
                                if (!pageReady.value) loadFailed.value = true
                            }
                            return true
                        }
                    }
                    webViewState.value = this
                    loadUrl(ORBIT_PAGE_URL)
                }
            },
            update = {}
        )

        if (loadFailed.value || eventDeliveryFailed.value) {
            Surface(
                modifier = Modifier.align(Alignment.Center),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Text(
                    text = stringResource(
                        if (loadFailed.value) {
                            R.string.orbit_page_load_failed
                        } else {
                            R.string.orbit_events_load_failed
                        }
                    ),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewState.value?.apply {
                stopLoading()
                removeJavascriptInterface("Android")
                destroy()
            }
        }
    }
}

private class OrbitJavascriptBridge {
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    var onReady: (() -> Unit)? = null

    @Volatile
    var onEventOpen: ((Long) -> Unit)? = null

    @Volatile
    var onSelectionCleared: (() -> Unit)? = null

    @JavascriptInterface
    fun onReady() {
        mainHandler.post { onReady?.invoke() }
    }

    @JavascriptInterface
    fun onEventOpen(eventId: String) {
        val id = eventId.toLongOrNull() ?: return
        mainHandler.post { onEventOpen?.invoke(id) }
    }

    @JavascriptInterface
    fun onEventSelected(eventId: String) {
        val id = eventId.toLongOrNull()
        if (id == null) {
            mainHandler.post { onSelectionCleared?.invoke() }
        } else {
            mainHandler.post { onEventOpen?.invoke(id) }
        }
    }
}

internal fun createEventUpdateScript(events: List<PulseEvent>, source: String): String {
    val payload = JsonArray()
    events.forEach { event ->
        if (!event.latitude.isFinite() || !event.longitude.isFinite()) return@forEach
        payload.add(JsonObject().apply {
            addProperty("id", event.id.toString())
            addProperty("type", event.type.name)
            addProperty("severity", event.severity.name)
            addProperty("title", event.title)
            addProperty("description", event.description)
            addProperty("latitude", event.latitude)
            addProperty("longitude", event.longitude)
            addProperty("place", event.country)
            addProperty("country", event.country)
            addProperty("region", event.region)
            addProperty("source", event.source)
            addProperty("timestamp", event.timestamp.toEpochMilli())
        })
    }
    val gson = Gson()
    return "window.OrbitGlobe.setEvents(JSON.parse(${gson.toJson(payload.toString())})," +
        "${gson.toJson(source)});"
}

private fun Uri.isOrbitAssetUrl(): Boolean =
    scheme == "https" &&
        host == "appassets.androidplatform.net" &&
        path?.startsWith("/assets/orbit/") == true

private fun blockedResponse() = WebResourceResponse(
    "text/plain",
    "UTF-8",
    403,
    "Blocked",
    emptyMap(),
    ByteArrayInputStream(ByteArray(0))
)

private const val ORBIT_PAGE_URL =
    "https://appassets.androidplatform.net/assets/orbit/index.html?q=low&view=globe"
private const val ORBIT_LOG_TAG = "OrbitWebView"
