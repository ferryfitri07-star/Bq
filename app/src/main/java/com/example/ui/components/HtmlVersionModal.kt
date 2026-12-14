package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.utils.PdfReportGenerator
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HtmlVersionModal(
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    val saveHtmlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/html")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.assets.open("baitul_quran_web.html").use { input ->
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        input.copyTo(out)
                    }
                }
            }.onSuccess {
                onToast("File baitul_quran_web.html berhasil disimpan")
            }.onFailure {
                onToast("Gagal menyimpan HTML: ${it.localizedMessage}")
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Aplikasi Versi HTML",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "baitul_quran_web.html (Offline & Apps Script)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Tutup Versi HTML")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { saveHtmlLauncher.launch("baitul_quran_web.html") },
                            modifier = Modifier.testTag("save_html_file_button")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = "Simpan file HTML")
                        }
                        IconButton(
                            onClick = { shareBundledHtmlFile(context) },
                            modifier = Modifier.testTag("share_html_file_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Bagikan file HTML")
                        }
                    }
                )
            },
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { saveHtmlLauncher.launch("baitul_quran_web.html") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Simpan .html")
                    }
                    Button(
                        onClick = { shareBundledHtmlFile(context) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Bagikan .html")
                    }
                }
            }
        ) { innerPadding ->
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val url = request?.url?.toString().orEmpty()
                                return !url.startsWith("file:///android_asset/")
                            }
                        }
                        loadUrl("file:///android_asset/baitul_quran_web.html")
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}

private fun shareBundledHtmlFile(context: Context) {
    val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
    val outFile = File(exportsDir, "baitul_quran_web.html")
    context.assets.open("baitul_quran_web.html").use { input ->
        outFile.outputStream().use { output -> input.copyTo(output) }
    }
    PdfReportGenerator.shareFile(
        context = context,
        file = outFile,
        mimeType = "text/html",
        title = "Bagikan Aplikasi Versi HTML"
    )
}
