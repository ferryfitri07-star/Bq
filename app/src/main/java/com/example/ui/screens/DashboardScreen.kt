package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.GuruEntity
import com.example.data.local.entity.SantriEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.HalaqahLevel
import com.example.ui.components.BirthDateBarcodeView
import com.example.ui.components.FormLinksCard
import com.example.ui.components.PersonAvatar
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    searchQuery: String,
    selectedHalaqahFilter: HalaqahLevel?,
    santriList: List<SantriEntity>,
    guruList: List<GuruEntity>,
    totalSantriCount: Int,
    totalGuruCount: Int,
    todayHadirCount: Int,
    formSantriUrl: String,
    formGuruUrl: String,
    onSaveFormLinks: (String, String) -> Unit,
    onToast: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onHalaqahFilterChange: (HalaqahLevel?) -> Unit,
    onSaveSantri: (SantriEntity) -> Unit,
    onDeleteSantri: (SantriEntity) -> Unit,
    onSaveGuru: (GuruEntity) -> Unit,
    onDeleteGuru: (GuruEntity) -> Unit,
    onCopyPickedImage: suspend (android.content.Context, android.net.Uri, String) -> String,
    onOpenCloudSync: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Santri, 1 = Guru
    var editingSantri by remember { mutableStateOf<SantriEntity?>(null) }
    var showSantriForm by remember { mutableStateOf(false) }
    var editingGuru by remember { mutableStateOf<GuruEntity?>(null) }
    var showGuruForm by remember { mutableStateOf(false) }

    androidx.compose.foundation.layout.Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Summary KPIs + Cloud Sync Banner
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiMiniCard("Santri", "$totalSantriCount", Modifier.weight(1f))
                    KpiMiniCard("Guru", "$totalGuruCount", Modifier.weight(1f))
                    KpiMiniCard("Hadir Hari Ini", "$todayHadirCount", Modifier.weight(1f))
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Google Drive & Apps Script",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Cadangkan SQLite + foto atau tarik pendaftaran online",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = onOpenCloudSync,
                            modifier = Modifier.testTag("dashboard_cloud_button")
                        ) {
                            Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Sync")
                        }
                    }
                }
            }

            item {
                FormLinksCard(
                    formSantriUrl = formSantriUrl,
                    formGuruUrl = formGuruUrl,
                    onSaveFormLinks = onSaveFormLinks,
                    onToast = onToast
                )
            }

            // Smart Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                    placeholder = { Text("Cari nama, NIS/NIG, wali, halaqah, tgl lahir...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_search_input")
                )
            }

            // Halaqah Level Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedHalaqahFilter == null,
                            onClick = { onHalaqahFilterChange(null) },
                            label = { Text("Semua Halaqah") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                    items(HalaqahLevel.entries) { level ->
                        FilterChip(
                            selected = selectedHalaqahFilter == level,
                            onClick = {
                                onHalaqahFilterChange(if (selectedHalaqahFilter == level) null else level)
                            },
                            label = { Text(level.shortName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }

            // Segmented Tab: Santri / Guru
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        modifier = Modifier.testTag("tab_data_santri")
                    ) {
                        Text("Data Santri (${santriList.size})")
                    }
                    SegmentedButton(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("tab_data_guru")
                    ) {
                        Text("Data Guru (${guruList.size})")
                    }
                }
            }

            if (activeTab == 0) {
                if (santriList.isEmpty()) {
                    item {
                        EmptyDashboardCard("Belum ada data santri sesuai pencarian.")
                    }
                } else {
                    items(santriList, key = { it.id }) { santri ->
                        SantriDashboardCard(
                            santri = santri,
                            onEdit = {
                                editingSantri = santri
                                showSantriForm = true
                            },
                            onDelete = { onDeleteSantri(santri) }
                        )
                    }
                }
            } else {
                if (guruList.isEmpty()) {
                    item {
                        EmptyDashboardCard("Belum ada data guru sesuai pencarian.")
                    }
                } else {
                    items(guruList, key = { it.id }) { guru ->
                        GuruDashboardCard(
                            guru = guru,
                            onEdit = {
                                editingGuru = guru
                                showGuruForm = true
                            },
                            onDelete = { onDeleteGuru(guru) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                if (activeTab == 0) {
                    editingSantri = null
                    showSantriForm = true
                } else {
                    editingGuru = null
                    showGuruForm = true
                }
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("dashboard_add_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Tambah Data")
        }
    }

    if (showSantriForm) {
        SantriFormSheet(
            initial = editingSantri,
            onCopyPickedImage = onCopyPickedImage,
            onSave = {
                onSaveSantri(it)
                showSantriForm = false
            },
            onDismiss = { showSantriForm = false }
        )
    }

    if (showGuruForm) {
        GuruFormSheet(
            initial = editingGuru,
            onCopyPickedImage = onCopyPickedImage,
            onSave = {
                onSaveGuru(it)
                showGuruForm = false
            },
            onDismiss = { showGuruForm = false }
        )
    }
}

@Composable
private fun KpiMiniCard(title: String, count: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyDashboardCard(message: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(24.dp)
        )
    }
}

@Composable
private fun SantriDashboardCard(
    santri: SantriEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val halaqah = HalaqahLevel.fromString(santri.halaqahLevel)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PersonAvatar(photoPath = santri.fotoUri, name = santri.nama, size = 54.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = santri.nama,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${santri.nis} • ${halaqah.displayName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Wali: ${santri.namaWali} (${santri.noWaWali})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (santri.kkUri.isNotBlank()) {
                        Text(
                            text = "Lampiran KK tersimpan",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit ${santri.nama}")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Hapus ${santri.nama}",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            BirthDateBarcodeView(
                birthDateCode = santri.barcodeValue.ifBlank { santri.tanggalLahir },
                height = 50.dp
            )
        }
    }
}

@Composable
private fun GuruDashboardCard(
    guru: GuruEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val halaqah = HalaqahLevel.fromString(guru.halaqahUtama)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PersonAvatar(photoPath = guru.fotoUri, name = guru.nama, size = 54.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = guru.nama,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${guru.nig} • ${halaqah.displayName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "WA: ${guru.noWa} • Lahir: ${guru.tanggalLahir}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit ${guru.nama}")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Hapus ${guru.nama}",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            BirthDateBarcodeView(
                birthDateCode = guru.barcodeValue.ifBlank { guru.tanggalLahir },
                height = 50.dp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SantriFormSheet(
    initial: SantriEntity?,
    onCopyPickedImage: suspend (android.content.Context, android.net.Uri, String) -> String,
    onSave: (SantriEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var nis by remember(initial) { mutableStateOf(initial?.nis ?: "BQ-S-${(100..999).random()}") }
    var nama by remember(initial) { mutableStateOf(initial?.nama ?: "") }
    var tglLahir by remember(initial) { mutableStateOf(initial?.tanggalLahir ?: "01-01-2014") }
    var namaWali by remember(initial) { mutableStateOf(initial?.namaWali ?: "") }
    var noWaWali by remember(initial) { mutableStateOf(initial?.noWaWali ?: "") }
    var alamat by remember(initial) { mutableStateOf(initial?.alamat ?: "") }
    var halaqah by remember(initial) {
        mutableStateOf(HalaqahLevel.fromString(initial?.halaqahLevel ?: HalaqahLevel.JUZ_30.name))
    }
    var fotoUri by remember(initial) { mutableStateOf(initial?.fotoUri ?: "") }
    var kkUri by remember(initial) { mutableStateOf(initial?.kkUri ?: "") }
    var halaqahMenuExpanded by remember { mutableStateOf(false) }

    val pickPhoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch { fotoUri = onCopyPickedImage(context, uri, "santri_foto") }
        }
    }

    val pickKk = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch { kkUri = onCopyPickedImage(context, uri, "santri_kk") }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (initial == null) "Tambah Data Santri" else "Edit Data Santri",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PersonAvatar(photoPath = fotoUri, name = nama.ifBlank { "Santri" }, size = 60.dp)
                OutlinedButton(
                    onClick = {
                        pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Foto Diri")
                }
                OutlinedButton(
                    onClick = {
                        pickKk.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                ) {
                    Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(if (kkUri.isBlank()) "Foto KK" else "KK OK")
                }
            }

            OutlinedTextField(value = nis, onValueChange = { nis = it }, label = { Text("NIS") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Lengkap Santri") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                value = tglLahir,
                onValueChange = { tglLahir = it },
                label = { Text("Tanggal Lahir (dd-MM-yyyy) -> Barcode") },
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(
                expanded = halaqahMenuExpanded,
                onExpandedChange = { halaqahMenuExpanded = !halaqahMenuExpanded }
            ) {
                OutlinedTextField(
                    value = halaqah.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tingkatan Halaqah") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = halaqahMenuExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = halaqahMenuExpanded,
                    onDismissRequest = { halaqahMenuExpanded = false }
                ) {
                    HalaqahLevel.entries.forEach { level ->
                        DropdownMenuItem(
                            text = { Text(level.displayName) },
                            onClick = {
                                halaqah = level
                                halaqahMenuExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(value = namaWali, onValueChange = { namaWali = it }, label = { Text("Nama Orang Tua / Wali") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = noWaWali, onValueChange = { noWaWali = it }, label = { Text("No. WhatsApp Wali") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = alamat, onValueChange = { alamat = it }, label = { Text("Alamat") }, modifier = Modifier.fillMaxWidth())

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Batal") }
                Button(
                    onClick = {
                        if (nama.isNotBlank()) {
                            onSave(
                                SantriEntity(
                                    id = initial?.id ?: 0L,
                                    nis = nis.trim(),
                                    nama = nama.trim(),
                                    tanggalLahir = tglLahir.trim(),
                                    barcodeValue = tglLahir.trim(),
                                    namaWali = namaWali.trim().ifBlank { "Orang Tua/Wali" },
                                    noWaWali = noWaWali.trim(),
                                    halaqahLevel = halaqah.name,
                                    alamat = alamat.trim(),
                                    fotoUri = fotoUri,
                                    kkUri = kkUri
                                )
                            )
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Simpan")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GuruFormSheet(
    initial: GuruEntity?,
    onCopyPickedImage: suspend (android.content.Context, android.net.Uri, String) -> String,
    onSave: (GuruEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var nig by remember(initial) { mutableStateOf(initial?.nig ?: "BQ-G-${(10..99).random()}") }
    var nama by remember(initial) { mutableStateOf(initial?.nama ?: "") }
    var tglLahir by remember(initial) { mutableStateOf(initial?.tanggalLahir ?: "10-05-1995") }
    var noWa by remember(initial) { mutableStateOf(initial?.noWa ?: "") }
    var alamat by remember(initial) { mutableStateOf(initial?.alamat ?: "") }
    var halaqah by remember(initial) {
        mutableStateOf(HalaqahLevel.fromString(initial?.halaqahUtama ?: HalaqahLevel.JUZ_30.name))
    }
    var fotoUri by remember(initial) { mutableStateOf(initial?.fotoUri ?: "") }
    var kkUri by remember(initial) { mutableStateOf(initial?.kkUri ?: "") }
    var halaqahMenuExpanded by remember { mutableStateOf(false) }

    val pickPhoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch { fotoUri = onCopyPickedImage(context, uri, "guru_foto") }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (initial == null) "Tambah Data Guru" else "Edit Data Guru",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PersonAvatar(photoPath = fotoUri, name = nama.ifBlank { "Guru" }, size = 60.dp)
                OutlinedButton(
                    onClick = {
                        pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Pilih Foto Diri")
                }
            }

            OutlinedTextField(value = nig, onValueChange = { nig = it }, label = { Text("NIG (Nomor Induk Guru)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Lengkap Guru") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                value = tglLahir,
                onValueChange = { tglLahir = it },
                label = { Text("Tanggal Lahir (dd-MM-yyyy) -> Barcode Absensi") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(value = noWa, onValueChange = { noWa = it }, label = { Text("No. WhatsApp") }, modifier = Modifier.fillMaxWidth())

            ExposedDropdownMenuBox(
                expanded = halaqahMenuExpanded,
                onExpandedChange = { halaqahMenuExpanded = !halaqahMenuExpanded }
            ) {
                OutlinedTextField(
                    value = halaqah.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Halaqah Utama") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = halaqahMenuExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = halaqahMenuExpanded,
                    onDismissRequest = { halaqahMenuExpanded = false }
                ) {
                    HalaqahLevel.entries.forEach { level ->
                        DropdownMenuItem(
                            text = { Text(level.displayName) },
                            onClick = {
                                halaqah = level
                                halaqahMenuExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(value = alamat, onValueChange = { alamat = it }, label = { Text("Alamat") }, modifier = Modifier.fillMaxWidth())

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Batal") }
                Button(
                    onClick = {
                        if (nama.isNotBlank()) {
                            onSave(
                                GuruEntity(
                                    id = initial?.id ?: 0L,
                                    nig = nig.trim(),
                                    nama = nama.trim(),
                                    tanggalLahir = tglLahir.trim(),
                                    barcodeValue = tglLahir.trim(),
                                    noWa = noWa.trim(),
                                    halaqahUtama = halaqah.name,
                                    alamat = alamat.trim(),
                                    fotoUri = fotoUri,
                                    kkUri = kkUri
                                )
                            )
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Simpan")
                }
            }
        }
    }
}
