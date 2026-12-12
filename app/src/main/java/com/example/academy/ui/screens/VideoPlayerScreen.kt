package com.example.academy.ui.screens

import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academy.ui.theme.*

private val youtubeRegex = Regex(
    "(?:youtu\\.be/|youtube\\.com/(?:watch\\?(?:.*&)?v=|embed/|shorts/|live/))([A-Za-z0-9_-]{11})"
)

private fun youtubeId(url: String): String? =
    youtubeRegex.find(url)?.groupValues?.get(1)


@Composable
fun VideoPlayerScreen(
    title: String,
    url: String,
    onBack: () -> Unit = {}
) {
    SecureWindow()
    val id = remember(url) { youtubeId(url) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenHeader(title, "LESSON VIDEO", onBack)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
        ) {
            if (id != null) YoutubePlayer(id) else DirectVideoPlayer(url)
        }

        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
        Text(
            "This lesson is protected. Screenshots and screen recording are disabled.",
            fontSize = 11.sp, color = TextMuted
        )
    }
}

@Composable
private fun YoutubePlayer(videoId: String) {
    val context = LocalContext.current
    val webView = remember { WebView(context) }
    DisposableEffect(webView) { onDispose { webView.destroy() } }

    val html = """
        <html>
        <head><meta name="viewport" content="width=device-width, initial-scale=1"></head>
        <body style="margin:0;background:#000;height:100%;">
        <iframe style="position:absolute;top:0;left:0;width:100%;height:100%;border:0;"
            src="https://www.youtube.com/embed/$videoId?playsinline=1&rel=0&modestbranding=1&fs=0"
            allow="autoplay; encrypted-media; picture-in-picture"
            referrerpolicy="strict-origin-when-cross-origin"></iframe>
        </body></html>
    """.trimIndent()

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = {
            webView.apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webChromeClient = WebChromeClient()
                webViewClient = WebViewClient()
                setBackgroundColor(android.graphics.Color.BLACK)
                loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "utf-8", null)
            }
        }
    )
}

@Composable
private fun DirectVideoPlayer(url: String) {
    val context = LocalContext.current
    val videoView = remember { VideoView(context) }
    DisposableEffect(videoView) { onDispose { videoView.stopPlayback() } }
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = {
            videoView.apply {
                val controller = MediaController(context)
                controller.setAnchorView(this)
                setMediaController(controller)
                setVideoURI(Uri.parse(url))
                setOnPreparedListener { it.start() }
            }
        }
    )
}