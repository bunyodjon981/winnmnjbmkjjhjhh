package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.JsResult
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.AppProjectEntity
import com.example.data.ProjectJsonCodec
import com.example.data.ProjectRepository
import com.example.engine.AppCompilerEngine
import com.example.model.AppPermissionsCatalog
import com.example.model.TargetPlatform
import com.example.ui.components.PlatformBadge
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MintAccent
import com.example.ui.theme.ObsidianBg
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private class AppForgeJsBridge(
    private val onToast: (String) -> Unit,
    private val onVibrate: (Long) -> Unit,
    private val onShare: (String) -> Unit
) {
    @JavascriptInterface
    fun showToast(message: String) {
        onToast(message)
    }

    @JavascriptInterface
    fun vibrate(durationMs: Long) {
        onVibrate(durationMs)
    }

    @JavascriptInterface
    fun shareText(text: String) {
        onShare(text)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RunPreviewScreen(
    projectId: Long,
    repository: ProjectRepository,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var project by remember { mutableStateOf<AppProjectEntity?>(null) }
    var compiledHtml by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableIntStateOf(0) }
    var jsAlertMessage by remember { mutableStateOf<String?>(null) }
    var showInspector by remember { mutableStateOf(false) }
    val consoleLogs = remember { mutableStateListOf<String>() }

    LaunchedEffect(projectId, reloadKey) {
        val loaded = withContext(Dispatchers.IO) { repository.getProject(projectId) }
        project = loaded
        if (loaded != null) {
            val html = withContext(Dispatchers.IO) {
                val iconB64 = AppCompilerEngine.loadIconAsBase64(loaded.iconPath)
                AppCompilerEngine.compileToExecutableHtml(loaded, iconB64)
            }
            compiledHtml = html
            consoleLogs.add("[Run] ${loaded.name} (${loaded.packageName}) ishga tushirildi")
        }
    }

    val currentProject = project
    val currentHtml = compiledHtml

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = ObsidianBg,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("run_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Ortga")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentProject?.name ?: "Ishga tushirilmoqda...",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (currentProject != null) {
                            Text(
                                text = "Jonli sinov (Run)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MintAccent
                            )
                        }
                    }
                    if (currentProject != null) {
                        PlatformBadge(platform = TargetPlatform.fromId(currentProject.targetPlatform))
                    }
                    IconButton(onClick = { showInspector = true }) {
                        Icon(Icons.Rounded.Terminal, contentDescription = "Konsol va ruxsatlar")
                    }
                    IconButton(onClick = { reloadKey++ }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Qayta yuklash")
                    }
                }
            }
        }
    ) { innerPadding ->
        if (currentProject == null || currentHtml == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MintAccent)
            }
        } else {
            val platform = TargetPlatform.fromId(currentProject.targetPlatform)
            val frameWidth = when (platform) {
                TargetPlatform.ANDROID, TargetPlatform.IPHONE -> 420.dp
                TargetPlatform.WINDOWS -> 760.dp
            }
            val frameCorner = when (platform) {
                TargetPlatform.ANDROID -> 22.dp
                TargetPlatform.IPHONE -> 32.dp
                TargetPlatform.WINDOWS -> 12.dp
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .widthIn(max = frameWidth)
                        .fillMaxSize(),
                    shape = RoundedCornerShape(frameCorner),
                    color = Color.White,
                    border = BorderStroke(2.dp, platform.accentColor.copy(alpha = 0.65f))
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Subtle device status header for iPhone / Windows
                        if (platform == TargetPlatform.IPHONE) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White)
                                    .padding(top = 6.dp, bottom = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(80.dp)
                                        .height(18.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(ObsidianBg)
                                )
                            }
                        } else if (platform == TargetPlatform.WINDOWS) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF3F3F3))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${currentProject.name}.exe",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF101726),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(Modifier.size(9.dp).clip(CircleShape).background(Color(0xFF94A3B8)))
                                    Box(Modifier.size(9.dp).clip(CircleShape).background(Color(0xFF94A3B8)))
                                    Box(Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                                }
                            }
                        }

                        AndroidView(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("run_webview"),
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    addJavascriptInterface(
                                        AppForgeJsBridge(
                                            onToast = { msg ->
                                                post {
                                                    Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
                                                    consoleLogs.add("[Toast] $msg")
                                                }
                                            },
                                            onVibrate = { ms ->
                                                post {
                                                    runCatching {
                                                        val safeMs = ms.coerceIn(10L, 600L)
                                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                                            val vm = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                                                            vm?.defaultVibrator?.vibrate(
                                                                VibrationEffect.createOneShot(safeMs, VibrationEffect.DEFAULT_AMPLITUDE)
                                                            )
                                                        } else {
                                                            @Suppress("DEPRECATION")
                                                            val vib = ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                                                vib?.vibrate(
                                                                    VibrationEffect.createOneShot(safeMs, VibrationEffect.DEFAULT_AMPLITUDE)
                                                                )
                                                            } else {
                                                                @Suppress("DEPRECATION")
                                                                vib?.vibrate(safeMs)
                                                            }
                                                        }
                                                    }
                                                    consoleLogs.add("[Vibrate] ${ms}ms")
                                                }
                                            },
                                            onShare = { text ->
                                                post {
                                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_TEXT, text)
                                                    }
                                                    ctx.startActivity(Intent.createChooser(intent, "Ulashish"))
                                                    consoleLogs.add("[Share] $text")
                                                }
                                            }
                                        ),
                                        "AppForgeNative"
                                    )
                                    webViewClient = WebViewClient()
                                    webChromeClient = object : WebChromeClient() {
                                        override fun onJsAlert(
                                            view: WebView?,
                                            url: String?,
                                            message: String?,
                                            result: JsResult?
                                        ): Boolean {
                                            jsAlertMessage = message ?: ""
                                            result?.confirm()
                                            return true
                                        }

                                        override fun onConsoleMessage(cm: ConsoleMessage?): Boolean {
                                            if (cm != null) {
                                                consoleLogs.add("[JS] ${cm.message()}")
                                            }
                                            return true
                                        }
                                    }
                                    loadDataWithBaseURL(
                                        "https://appforge.local/",
                                        currentHtml,
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
                                }
                            },
                            update = { webView ->
                                if (webView.tag != reloadKey to currentHtml.hashCode()) {
                                    webView.tag = reloadKey to currentHtml.hashCode()
                                    webView.loadDataWithBaseURL(
                                        "https://appforge.local/",
                                        currentHtml,
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    jsAlertMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { jsAlertMessage = null },
            title = { Text(currentProject?.name ?: "Ilova xabari") },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { jsAlertMessage = null }) {
                    Text("OK")
                }
            }
        )
    }

    if (showInspector && currentProject != null) {
        val perms = remember(currentProject.permissionsJson) {
            ProjectJsonCodec.decodePermissions(currentProject.permissionsJson)
                .mapNotNull { AppPermissionsCatalog.findById(it) }
        }
        ModalBottomSheet(
            onDismissRequest = { showInspector = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Sinov Konsoli va Ruxsatlar", style = MaterialTheme.typography.titleLarge)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = MintAccent, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Faol ruxsatlar (${perms.size}): ${perms.joinToString { it.titleUz }.ifEmpty { "Yo'q" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianBg,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        consoleLogs.takeLast(12).forEach { line ->
                            Text(
                                text = line,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = ElectricCobalt
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }
        }
    }
}
