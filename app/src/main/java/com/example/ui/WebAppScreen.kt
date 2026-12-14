package com.example.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.JsResult
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.components.WebBarcodeScannerModal
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.ByteArrayInputStream

private const val APP_HOST = "appassets.baitulquran.local"
private const val APP_START_URL = "https://$APP_HOST/index.html"

private data class JsDialogState(
    val message: String,
    val isConfirm: Boolean,
    val result: JsResult
)

private class WebAppBridge(
    private val onPrint: () -> Unit,
    private val onSaveExport: (filename: String, mimeType: String, base64Data: String) -> Unit,
    private val onOpenExternal: (url: String) -> Unit,
    private val onCopyText: (text: String) -> Unit,
    private val onOpenBarcodeScanner: (mode: String) -> Unit
) {
    @JavascriptInterface
    fun printPage() {
        onPrint()
    }

    @JavascriptInterface
    fun saveExportFile(filename: String, mimeType: String, base64Data: String) {
        onSaveExport(filename, mimeType, base64Data)
    }

    @JavascriptInterface
    fun openExternalUrl(url: String) {
        onOpenExternal(url)
    }

    @JavascriptInterface
    fun copyText(text: String) {
        onCopyText(text)
    }

    @JavascriptInterface
    fun openBarcodeScanner(mode: String) {
        onOpenBarcodeScanner(mode)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BaitulQuranWebOnlyApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var filePathCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
    var pendingExportBytes by remember { mutableStateOf<ByteArray?>(null) }
    var jsDialogState by remember { mutableStateOf<JsDialogState?>(null) }
    var scannerMode by remember { mutableStateOf<String?>(null) }

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.showSnackbar(msg)
        }
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val callback = filePathCallback
        filePathCallback = null
        callback?.onReceiveValue(if (uri != null) arrayOf(uri) else null)
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val callback = filePathCallback
        filePathCallback = null
        callback?.onReceiveValue(if (uri != null) arrayOf(uri) else null)
    }

    val createExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        val bytes = pendingExportBytes
        pendingExportBytes = null
        if (uri != null && bytes != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(bytes)
                } ?: error("Output stream unavailable")
            }.onSuccess {
                showMessage("File berhasil disimpan")
            }.onFailure {
                showMessage("Gagal menyimpan file: ${it.localizedMessage}")
            }
        }
    }

    BackHandler(enabled = true) {
        val wv = webViewRef
        if (wv == null) {
            (context as? Activity)?.finish()
            return@BackHandler
        }
        wv.evaluateJavascript(
            """
            (function() {
              var openModals = document.querySelectorAll('.modal-backdrop.open');
              if (openModals.length > 0) {
                openModals.forEach(function(m) { m.classList.remove('open'); });
                return 'modal_closed';
              }
              var activePage = document.querySelector('.page.active');
              if (activePage && activePage.id !== 'page-profil' && typeof goPage === 'function') {
                goPage('profil');
                return 'navigated_home';
              }
              return 'exit';
            })();
            """.trimIndent()
        ) { result ->
            val clean = result?.trim('"')
            if (clean == "exit") {
                if (wv.canGoBack()) {
                    wv.goBack()
                } else {
                    (context as? Activity)?.finish()
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            filePathCallback?.onReceiveValue(null)
            filePathCallback = null
            jsDialogState?.result?.cancel()
            jsDialogState = null
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("baitul_quran_webview"),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.setSupportMultipleWindows(true)
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true

                        val bridge = WebAppBridge(
                            onPrint = {
                                post {
                                    val printManager = ctx.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                                    if (printManager != null) {
                                        val baseAdapter = createPrintDocumentAdapter("Dokumen_Baitul_Quran")
                                        val wrappedAdapter = object : android.print.PrintDocumentAdapter() {
                                            override fun onStart() = baseAdapter.onStart()
                                            override fun onLayout(
                                                oldAttributes: PrintAttributes?,
                                                newAttributes: PrintAttributes?,
                                                cancellationSignal: android.os.CancellationSignal?,
                                                callback: LayoutResultCallback?,
                                                extras: android.os.Bundle?
                                            ) = baseAdapter.onLayout(oldAttributes, newAttributes, cancellationSignal, callback, extras)

                                            override fun onWrite(
                                                pages: Array<out android.print.PageRange>?,
                                                destination: android.os.ParcelFileDescriptor?,
                                                cancellationSignal: android.os.CancellationSignal?,
                                                callback: WriteResultCallback?
                                            ) = baseAdapter.onWrite(pages, destination, cancellationSignal, callback)

                                            override fun onFinish() {
                                                baseAdapter.onFinish()
                                                post {
                                                    evaluateJavascript("document.body.classList.remove('printing-idcard');", null)
                                                }
                                            }
                                        }
                                        printManager.print(
                                            "Dokumen Baitul Qur'an",
                                            wrappedAdapter,
                                            PrintAttributes.Builder().build()
                                        )
                                    } else {
                                        showMessage("Layanan cetak tidak tersedia")
                                    }
                                }
                            },
                            onSaveExport = { filename, _, base64Data ->
                                post {
                                    runCatching {
                                        val cleanBase64 = base64Data.substringAfter(",", base64Data)
                                        val decoded = Base64.decode(cleanBase64, Base64.DEFAULT)
                                        pendingExportBytes = decoded
                                        createExportLauncher.launch(filename.ifBlank { "export.csv" })
                                    }.onFailure {
                                        showMessage("Gagal menyiapkan ekspor: ${it.localizedMessage}")
                                    }
                                }
                            },
                            onOpenExternal = { url ->
                                post {
                                    openExternalLink(ctx, url) { showMessage(it) }
                                }
                            },
                            onCopyText = { text ->
                                post {
                                    val clipboard = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    clipboard?.setPrimaryClip(ClipData.newPlainText("Baitul Qur'an", text))
                                }
                            },
                            onOpenBarcodeScanner = { mode ->
                                post {
                                    scannerMode = mode.ifBlank { "search" }
                                }
                            }
                        )
                        addJavascriptInterface(bridge, "AndroidBridge")

                        webViewClient = object : WebViewClient() {
                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): WebResourceResponse? {
                                val uri = request?.url ?: return null
                                if (uri.host != APP_HOST) return null
                                val path = (uri.path ?: "/index.html").trimStart('/').ifBlank { "index.html" }
                                val assetPath = "web/$path"
                                return runCatching {
                                    val bytes = ctx.assets.open(assetPath).use { it.readBytes() }
                                    val mime = when {
                                        path.endsWith(".html") -> "text/html"
                                        path.endsWith(".css") -> "text/css"
                                        path.endsWith(".js") -> "application/javascript"
                                        path.endsWith(".json") -> "application/json"
                                        path.endsWith(".svg") -> "image/svg+xml"
                                        path.endsWith(".png") -> "image/png"
                                        else -> "application/octet-stream"
                                    }
                                    WebResourceResponse(
                                        mime,
                                        "UTF-8",
                                        200,
                                        "OK",
                                        mapOf("Cache-Control" to "no-cache"),
                                        ByteArrayInputStream(bytes)
                                    )
                                }.getOrNull()
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val uri = request?.url ?: return false
                                if (uri.host == APP_HOST) return false
                                openExternalLink(ctx, uri.toString()) { showMessage(it) }
                                return true
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                view?.evaluateJavascript(ANDROID_BRIDGE_SHIM_JS, null)
                            }
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onShowFileChooser(
                                webView: WebView?,
                                callback: ValueCallback<Array<Uri>>?,
                                fileChooserParams: FileChooserParams?
                            ): Boolean {
                                filePathCallback?.onReceiveValue(null)
                                filePathCallback = callback
                                val acceptTypes = fileChooserParams?.acceptTypes
                                    ?.joinToString(",")
                                    ?.lowercase()
                                    .orEmpty()
                                return try {
                                    if (acceptTypes.contains("image")) {
                                        pickImageLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    } else {
                                        openDocumentLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                    }
                                    true
                                } catch (e: Exception) {
                                    filePathCallback?.onReceiveValue(null)
                                    filePathCallback = null
                                    showMessage("Tidak dapat membuka pemilih file")
                                    false
                                }
                            }

                            override fun onJsAlert(
                                view: WebView?,
                                url: String?,
                                message: String?,
                                result: JsResult?
                            ): Boolean {
                                if (result == null) return false
                                jsDialogState = JsDialogState(
                                    message = message.orEmpty(),
                                    isConfirm = false,
                                    result = result
                                )
                                return true
                            }

                            override fun onJsConfirm(
                                view: WebView?,
                                url: String?,
                                message: String?,
                                result: JsResult?
                            ): Boolean {
                                if (result == null) return false
                                jsDialogState = JsDialogState(
                                    message = message.orEmpty(),
                                    isConfirm = true,
                                    result = result
                                )
                                return true
                            }

                            override fun onCreateWindow(
                                view: WebView?,
                                isDialog: Boolean,
                                isUserGesture: Boolean,
                                resultMsg: android.os.Message?
                            ): Boolean {
                                val href = view?.hitTestResult?.extra
                                if (!href.isNullOrBlank()) {
                                    openExternalLink(ctx, href) { showMessage(it) }
                                }
                                return false
                            }
                        }

                        loadUrl(APP_START_URL)
                        webViewRef = this
                    }
                }
            )
        }
    }

    jsDialogState?.let { dialog ->
        AlertDialog(
            onDismissRequest = {
                dialog.result.cancel()
                jsDialogState = null
            },
            title = { Text("Rumah Tahfizh Baitul Qur'an") },
            text = { Text(dialog.message) },
            confirmButton = {
                Button(
                    onClick = {
                        dialog.result.confirm()
                        jsDialogState = null
                    }
                ) {
                    Text(if (dialog.isConfirm) "Ya" else "OK")
                }
            },
            dismissButton = if (dialog.isConfirm) {
                {
                    TextButton(
                        onClick = {
                            dialog.result.cancel()
                            jsDialogState = null
                        }
                    ) {
                        Text("Batal")
                    }
                }
            } else null
        )
    }

    scannerMode?.let { mode ->
        WebBarcodeScannerModal(
            mode = mode,
            onBarcodeScanned = { scannedCode ->
                scannerMode = null
                val safeMode = JSONObject.quote(mode)
                val safeCode = JSONObject.quote(scannedCode)
                webViewRef?.evaluateJavascript(
                    "if (typeof window.onNativeBarcodeScanned === 'function') { window.onNativeBarcodeScanned($safeMode, $safeCode); }",
                    null
                )
            },
            onDismiss = { scannerMode = null }
        )
    }
}

private fun openExternalLink(context: Context, rawUrl: String, onError: (String) -> Unit) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        onError("Tidak dapat membuka tautan: $rawUrl")
    }
}

private val ANDROID_BRIDGE_SHIM_JS = """
(function() {
  if (window.__androidBridgeInstalled) return;
  window.__androidBridgeInstalled = true;

  if (window.AndroidBridge) {
    window.print = function() {
      window.AndroidBridge.printPage();
    };

    window.open = function(url) {
      if (url) {
        window.AndroidBridge.openExternalUrl(String(url));
      }
      return null;
    };

    var origCreate = URL.createObjectURL.bind(URL);
    var origRevoke = URL.revokeObjectURL.bind(URL);
    var blobStore = new Map();

    URL.createObjectURL = function(obj) {
      var u = origCreate(obj);
      if (obj instanceof Blob) {
        blobStore.set(u, obj);
      }
      return u;
    };

    URL.revokeObjectURL = function(u) {
      setTimeout(function() {
        blobStore.delete(u);
        origRevoke(u);
      }, 2500);
    };

    var origClick = HTMLAnchorElement.prototype.click;
    HTMLAnchorElement.prototype.click = function() {
      var dl = this.getAttribute('download');
      var href = this.getAttribute('href') || this.href || '';
      if (dl && blobStore.has(href)) {
        var blob = blobStore.get(href);
        var filename = dl || 'export';
        var reader = new FileReader();
        reader.onloadend = function() {
          window.AndroidBridge.saveExportFile(filename, blob.type || 'application/octet-stream', String(reader.result || ''));
        };
        reader.readAsDataURL(blob);
        return;
      }
      return origClick.apply(this, arguments);
    };

    if (navigator.clipboard && navigator.clipboard.writeText) {
      var origWriteText = navigator.clipboard.writeText.bind(navigator.clipboard);
      navigator.clipboard.writeText = function(text) {
        window.AndroidBridge.copyText(String(text || ''));
        return origWriteText(text).catch(function() { return Promise.resolve(); });
      };
    } else {
      navigator.clipboard = {
        writeText: function(text) {
          window.AndroidBridge.copyText(String(text || ''));
          return Promise.resolve();
        }
      };
    }
  }
})();
""".trimIndent()
