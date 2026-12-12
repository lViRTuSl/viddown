package com.viddown

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private val MEDIA_RE = Regex("""\.(m3u8|mpd|mp4|webm|mp3|m4a|aac|ogg|opus|flv|mov)(\?|#|$)""", RegexOption.IGNORE_CASE)

/**
 * Listede olmayan siteler için: siteyi uygulama içinde aç, videoyu oynat; ağda geçen medya akışları
 * (HLS/DASH/MP4/MP3…) yakalanıp listelenir ve tek dokunuşla indirilir.
 */
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SniffScreen(engine: DownloadEngine, cfg: Config, onBack: () -> Unit) {
    var address by remember { mutableStateOf("") }
    var pageUrl by remember { mutableStateOf("") }
    var web by remember { mutableStateOf<WebView?>(null) }
    var info by remember { mutableStateOf("") }
    val found = remember { mutableStateListOf<String>() }
    val main = remember { Handler(Looper.getMainLooper()) }
    val fmt = cfg.defaultFormat
    val quality = cfg.qualityFor(fmt)

    fun go() {
        val t = address.trim()
        if (t.isEmpty()) return
        val u = if (t.startsWith("http", ignoreCase = true)) t else "https://$t"
        web?.loadUrl(u)
    }

    BackHandler { if (web?.canGoBack() == true) web?.goBack() else onBack() }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Tarayıcıdan yakala") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri") } },
        )
    }) { inner ->
        Column(Modifier.padding(inner).fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = address, onValueChange = { address = it }, singleLine = true,
                    modifier = Modifier.weight(1f), placeholder = { Text("Site adresi (https://…)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { go() }),
                )
                Button(onClick = { go() }) { Text("Git") }
            }
            AndroidView(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                        webViewClient = object : WebViewClient() {
                            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                                val u = request.url.toString()
                                if (MEDIA_RE.containsMatchIn(u)) main.post { if (u !in found) found.add(0, u) }
                                return null
                            }
                            override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
                                pageUrl = url; address = url
                            }
                        }
                        web = this
                    }
                },
            )
            Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (info.isNotEmpty()) Text(info, fontSize = 12.sp)
                OutlinedButton(
                    onClick = {
                        if (pageUrl.startsWith("http")) {
                            engine.resolveAndAdd(pageUrl, false, fmt, quality, generic = true)
                            info = "Sayfa kuyruğa eklenmeye çalışıldı (sonuç ana ekranda)."
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Bu sayfayı doğrudan ekle (desteklenen siteler)") }
                if (found.isEmpty()) {
                    Text("Videoyu oynat; yakalanan akışlar burada listelenir.", fontSize = 12.sp)
                } else {
                    Text("Yakalanan akışlar (${found.size})", fontSize = 12.sp)
                    LazyColumn(Modifier.heightIn(max = 170.dp)) {
                        items(found.toList()) { u ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(u.removePrefix("https://").take(90), fontSize = 11.sp, maxLines = 2, modifier = Modifier.weight(1f))
                                Button(onClick = {
                                    val cookie = CookieManager.getInstance().getCookie(u).orEmpty()
                                    engine.addSniffed(u, pageUrl, cookie, web?.settings?.userAgentString.orEmpty(), fmt, quality)
                                    info = "Kuyruğa eklendi; ana ekrandan başlatabilirsin."
                                }) { Text("İndir") }
                            }
                        }
                    }
                }
            }
        }
    }
}
