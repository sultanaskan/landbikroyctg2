package com.landbikroyctg2

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.landbikroyctg2.ui.theme.Landbikroyctg2Theme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Landbikroyctg2Theme {
                var showSplash by remember { mutableStateOf(true) }

                if (showSplash) {
                    SplashScreen(onTimeout = { showSplash = false })
                } else {
                    WebViewScreen("https://www.landbikroyctg.com")
                }
            }
        }
    }
}

// --- PRODUCTION COMPOSABLES (Used in the app) ---

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "bounce")
    val translateY by infiniteTransition.animateFloat(
        initialValue = -20f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "yTranslation"
    )

    LaunchedEffect(Unit) {
        delay(3000)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_splash),
            contentDescription = "Logo",
            modifier = Modifier
                .size(400.dp)
                .graphicsLayer(translationY = translateY)
        )
    }
}



@Composable
fun WebViewScreen(url: String) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )

                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val uri = request?.url ?: return false
                        val uriString = uri.toString()

                        // ১. WhatsApp, Facebook, Messenger বা অন্য অ্যাপের স্কিম চেক করা
                        // ২. ফেসবুক বা ইনস্টাগ্রামের ইউআরএল থাকলে সরাসরি অ্যাপে পাঠানোর চেষ্টা করা
                        if (!uriString.startsWith("http://") && !uriString.startsWith("https://") ||
                            uriString.contains("facebook.com") ||
                            uriString.contains("fb.me") ||
                            uriString.contains("instagram.com")) {

                            try {
                                val intent = Intent(Intent.ACTION_VIEW, uri)
                                // এটি নিশ্চিত করে যে অ্যাপটি বাইরের অ্যাপে ওপেন হবে
                                context.startActivity(intent)
                                return true
                            } catch (e: Exception) {
                                // যদি সংশ্লিষ্ট অ্যাপটি ফোনে না থাকে
                                if (uriString.startsWith("http")) {
                                    return false // সাধারণ ব্রাউজারে লোড হবে
                                }
                            }
                        }
                        return false // বাকি সব লিঙ্ক WebView তেই ওপেন হবে
                    }
                }

                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                // জেনুইন মোবাইল ব্রাউজার হিসেবে দেখানোর জন্য UserAgent (অপশনাল কিন্তু কার্যকরী)
                settings.userAgentString = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Mobile Safari/537.36"

                loadUrl(url)
            }
        },
        update = { webView ->
            webView.loadUrl(url)
        }
    )
}