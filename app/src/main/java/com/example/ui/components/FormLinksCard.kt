package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun FormLinksCard(
    formSantriUrl: String,
    formGuruUrl: String,
    onSaveFormLinks: (santriUrl: String, guruUrl: String) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var showEditDialog by remember { mutableStateOf(false) }
    var qrPreviewPair by remember { mutableStateOf<Pair<String, String>?>(null) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Link Formulir Santri & Guru",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = { showEditDialog = true },
                    modifier = Modifier.testTag("edit_form_links_button")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Tempel Link")
                }
            }

            FormLinkRow(
                title = "Formulir Data Santri",
                url = formSantriUrl,
                testTagPrefix = "santri",
                onPasteEdit = { showEditDialog = true },
                onOpen = { openExternalUrl(context, formSantriUrl, onToast) },
                onCopy = {
                    if (formSantriUrl.isNotBlank()) {
                        clipboard.setText(AnnotatedString(formSantriUrl))
                        onToast("Link Formulir Santri disalin")
                    } else showEditDialog = true
                },
                onShare = { shareFormUrl(context, "Formulir Data Santri Baitul Qur'an", formSantriUrl, onToast) },
                onShowQr = {
                    if (formSantriUrl.isNotBlank()) {
                        qrPreviewPair = "QR Formulir Data Santri" to formSantriUrl
                    } else showEditDialog = true
                }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            FormLinkRow(
                title = "Formulir Data Guru",
                url = formGuruUrl,
                testTagPrefix = "guru",
                onPasteEdit = { showEditDialog = true },
                onOpen = { openExternalUrl(context, formGuruUrl, onToast) },
                onCopy = {
                    if (formGuruUrl.isNotBlank()) {
                        clipboard.setText(AnnotatedString(formGuruUrl))
                        onToast("Link Formulir Guru disalin")
                    } else showEditDialog = true
                },
                onShare = { shareFormUrl(context, "Formulir Data Guru Baitul Qur'an", formGuruUrl, onToast) },
                onShowQr = {
                    if (formGuruUrl.isNotBlank()) {
                        qrPreviewPair = "QR Formulir Data Guru" to formGuruUrl
                    } else showEditDialog = true
                }
            )
        }
    }

    if (showEditDialog) {
        var santriInput by remember(formSantriUrl) { mutableStateOf(formSantriUrl) }
        var guruInput by remember(formGuruUrl) { mutableStateOf(formGuruUrl) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Tempel Link Formulir Online") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Tempelkan URL Google Form atau Formulir HTML Apps Script untuk pendaftaran Santri dan Guru.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = santriInput,
                        onValueChange = { santriInput = it },
                        label = { Text("Link Formulir Data Santri") },
                        placeholder = { Text("https://forms.gle/... atau https://script.google.com/...") },
                        singleLine = true,
                        trailingIcon = {
                            IconButton(onClick = {
                                val clip = clipboard.getText()?.text?.trim().orEmpty()
                                if (clip.isNotBlank()) santriInput = clip
                            }) {
                                Icon(Icons.Default.ContentPaste, contentDescription = "Tempel link santri")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_form_santri_url")
                    )
                    OutlinedTextField(
                        value = guruInput,
                        onValueChange = { guruInput = it },
                        label = { Text("Link Formulir Data Guru") },
                        placeholder = { Text("https://forms.gle/... atau https://script.google.com/...") },
                        singleLine = true,
                        trailingIcon = {
                            IconButton(onClick = {
                                val clip = clipboard.getText()?.text?.trim().orEmpty()
                                if (clip.isNotBlank()) guruInput = clip
                            }) {
                                Icon(Icons.Default.ContentPaste, contentDescription = "Tempel link guru")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_form_guru_url")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveFormLinks(santriInput, guruInput)
                        showEditDialog = false
                    },
                    modifier = Modifier.testTag("save_form_links_button")
                ) {
                    Text("Simpan Link")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    qrPreviewPair?.let { (title, url) ->
        AlertDialog(
            onDismissRequest = { qrPreviewPair = null },
            title = { Text(title) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InstitutionQrCodeView(content = url, size = 190.dp)
                    Text(
                        text = url,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { qrPreviewPair = null }) {
                    Text("Tutup")
                }
            }
        )
    }
}

@Composable
private fun FormLinkRow(
    title: String,
    url: String,
    testTagPrefix: String,
    onPasteEdit: () -> Unit,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onShowQr: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = url.ifBlank { "Belum ada link ditempel. Ketuk 'Tempel Link' untuk mengisi URL formulir." },
            style = MaterialTheme.typography.bodySmall,
            color = if (url.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (url.isBlank()) {
                OutlinedButton(
                    onClick = onPasteEdit,
                    modifier = Modifier.testTag("paste_${testTagPrefix}_link_button")
                ) {
                    Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Tempel URL")
                }
            } else {
                Button(
                    onClick = onOpen,
                    modifier = Modifier.testTag("open_${testTagPrefix}_link_button")
                ) {
                    Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Buka")
                }
                IconButton(onClick = onCopy, modifier = Modifier.testTag("copy_${testTagPrefix}_link_button")) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Salin $title")
                }
                IconButton(onClick = onShare, modifier = Modifier.testTag("share_${testTagPrefix}_link_button")) {
                    Icon(Icons.Default.Share, contentDescription = "Bagikan $title")
                }
                IconButton(onClick = onShowQr, modifier = Modifier.testTag("qr_${testTagPrefix}_link_button")) {
                    Icon(Icons.Default.QrCode2, contentDescription = "QR $title")
                }
            }
        }
    }
}

private fun openExternalUrl(context: Context, rawUrl: String, onToast: (String) -> Unit) {
    val clean = rawUrl.trim()
    if (clean.isBlank()) {
        onToast("Link formulir belum diisi")
        return
    }
    val normalized = if (clean.startsWith("http://") || clean.startsWith("https://")) clean else "https://$clean"
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
    }.onFailure {
        onToast("Tidak dapat membuka tautan: ${it.localizedMessage}")
    }
}

private fun shareFormUrl(context: Context, title: String, rawUrl: String, onToast: (String) -> Unit) {
    val clean = rawUrl.trim()
    if (clean.isBlank()) {
        onToast("Link formulir belum diisi")
        return
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, "$title\n$clean")
    }
    context.startActivity(Intent.createChooser(intent, "Bagikan $title"))
}
