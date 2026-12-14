package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.AttendanceEvaluationEntity
import com.example.data.local.entity.GuruEntity
import com.example.data.local.entity.SantriEntity
import com.example.data.model.AdabLevel
import com.example.data.model.AttendanceStatus
import com.example.data.model.HafalanIndicator
import com.example.data.model.HafalanNote
import com.example.data.model.HalaqahCategory
import com.example.data.model.HalaqahLevel
import com.example.data.model.KaligrafiLevel
import com.example.data.model.TilawahLevel
import com.example.ui.components.BarcodeScannerModal
import com.example.ui.components.BirthDateBarcodeView
import com.example.ui.components.PersonAvatar
import com.example.ui.theme.StatusAlpaColor
import com.example.ui.theme.StatusHadirColor
import com.example.ui.theme.StatusIzinColor
import com.example.ui.theme.StatusSakitColor

@Composable
fun AbsensiScreen(
    todayIso: String,
    selectedHalaqah: HalaqahLevel,
    activeGuru: GuruEntity?,
    allGuru: List<GuruEntity>,
    santriList: List<SantriEntity>,
    dailyEvaluations: List<AttendanceEvaluationEntity>,
    onSelectHalaqah: (HalaqahLevel) -> Unit,
    onVerifyGuruBarcode: (String, (GuruEntity?) -> Unit) -> Unit,
    onSelectActiveGuru: (GuruEntity) -> Unit,
    onSaveEvaluation: (
        santri: SantriEntity,
        status: AttendanceStatus,
        setorSurat: String,
        setorAyat: String,
        hafalanIndicator: String,
        hafalanNote: String,
        tilawahCapaian: String,
        kaligrafiCapaian: String,
        adabAkhlak: String
    ) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showScannerModal by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Header + 8 Halaqah Selector
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)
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
                        Column {
                            Text(
                                text = "Absensi & Evaluasi Halaqah",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tanggal: $todayIso • Terhubung ke Rekap Bulanan",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Text(
                        text = "Pilih Tingkatan Halaqah (8 Tingkatan):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HalaqahLevel.entries) { level ->
                            FilterChip(
                                selected = selectedHalaqah == level,
                                onClick = { onSelectHalaqah(level) },
                                label = { Text(level.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("halaqah_chip_${level.name}")
                            )
                        }
                    }
                }
            }
        }

        // 2. Single Active Guru Penanggung Jawab Card (ONLY ONE teacher card shown!)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (activeGuru != null) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (activeGuru != null) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)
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
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "GURU PENANGGUNG JAWAB BERTUGAS",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (activeGuru != null) {
                            OutlinedButton(
                                onClick = { showScannerModal = true },
                                modifier = Modifier.testTag("ganti_guru_scan_button")
                            ) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text("Ganti Guru")
                            }
                        }
                    }

                    if (activeGuru == null) {
                        Text(
                            text = "Silakan verifikasi Guru bertugas dengan memindai barcode tanggal lahir guru (CameraX + ML Kit).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { showScannerModal = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("scan_barcode_guru_button")
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text("Scan Barcode Guru")
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PersonAvatar(photoPath = activeGuru.fotoUri, name = activeGuru.nama, size = 58.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeGuru.nama,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "NIG: ${activeGuru.nig} • ${HalaqahLevel.fromString(activeGuru.halaqahUtama).shortName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "WA: ${activeGuru.noWa} • Tgl Lahir: ${activeGuru.tanggalLahir}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                        BirthDateBarcodeView(
                            birthDateCode = activeGuru.barcodeValue.ifBlank { activeGuru.tanggalLahir },
                            height = 54.dp
                        )
                    }
                }
            }
        }

        // 3. Santri Rows with Photo, Birth Date Barcode, Status H/S/I/A, and Dynamic Evaluation Form
        if (santriList.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)
                ) {
                    Text(
                        text = "Belum ada santri terdaftar di ${selectedHalaqah.displayName}. Tambahkan santri melalui menu Dashboard.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(santriList, key = { "${selectedHalaqah.name}_${it.id}" }) { santri ->
                val existingEval = dailyEvaluations.firstOrNull { it.santriId == santri.id }
                SantriAbsensiEvaluationCard(
                    santri = santri,
                    halaqah = selectedHalaqah,
                    existing = existingEval,
                    onSave = { status, surat, ayat, indicator, note, tilawah, kaligrafi, adab ->
                        onSaveEvaluation(
                            santri,
                            status,
                            surat,
                            ayat,
                            indicator,
                            note,
                            tilawah,
                            kaligrafi,
                            adab
                        )
                    },
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }
        }
    }

    if (showScannerModal) {
        BarcodeScannerModal(
            guruList = allGuru,
            onBarcodeScanned = { code ->
                onVerifyGuruBarcode(code) { matched ->
                    if (matched != null) {
                        showScannerModal = false
                    } else {
                        onShowMessage("Barcode '$code' tidak cocok dengan data guru manapun.")
                    }
                }
            },
            onManualSelectGuru = { guru ->
                onSelectActiveGuru(guru)
                showScannerModal = false
            },
            onDismiss = { showScannerModal = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SantriAbsensiEvaluationCard(
    santri: SantriEntity,
    halaqah: HalaqahLevel,
    existing: AttendanceEvaluationEntity?,
    onSave: (
        status: AttendanceStatus,
        setorSurat: String,
        setorAyat: String,
        hafalanIndicator: String,
        hafalanNote: String,
        tilawahCapaian: String,
        kaligrafiCapaian: String,
        adabAkhlak: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var status by remember(existing, santri.id) {
        mutableStateOf(AttendanceStatus.fromString(existing?.attendanceStatus ?: AttendanceStatus.HADIR.name))
    }
    var setorSurat by remember(existing, santri.id) { mutableStateOf(existing?.setorSurat ?: "") }
    var setorAyat by remember(existing, santri.id) { mutableStateOf(existing?.setorAyat ?: "") }
    var hafalanIndicator by remember(existing, santri.id) {
        mutableStateOf(
            HafalanIndicator.fromString(existing?.hafalanIndicator ?: "") ?: HafalanIndicator.LANCAR
        )
    }
    var hafalanNote by remember(existing, santri.id) {
        mutableStateOf(
            HafalanNote.fromString(existing?.hafalanNote ?: "") ?: HafalanNote.LANJUT
        )
    }
    var tilawahCapaian by remember(existing, santri.id) {
        mutableStateOf(
            TilawahLevel.fromString(existing?.tilawahCapaian ?: "") ?: TilawahLevel.BISA
        )
    }
    var kaligrafiCapaian by remember(existing, santri.id) {
        mutableStateOf(
            KaligrafiLevel.fromString(existing?.kaligrafiCapaian ?: "") ?: KaligrafiLevel.BISA
        )
    }
    var adabAkhlak by remember(existing, santri.id) {
        mutableStateOf(
            AdabLevel.fromString(existing?.adabAkhlak ?: "") ?: AdabLevel.BAIK
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (existing != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PersonAvatar(photoPath = santri.fotoUri, name = santri.nama, size = 50.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = santri.nama,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${santri.nis} • Lahir: ${santri.tanggalLahir}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (existing != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(99.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Tersimpan",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Tercatat",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            BirthDateBarcodeView(
                birthDateCode = santri.barcodeValue.ifBlank { santri.tanggalLahir },
                height = 46.dp
            )

            // Status Kehadiran
            Text(
                text = "Status Kehadiran:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AttendanceStatus.entries.forEach { st ->
                    val activeColor = when (st) {
                        AttendanceStatus.HADIR -> StatusHadirColor
                        AttendanceStatus.SAKIT -> StatusSakitColor
                        AttendanceStatus.IZIN -> StatusIzinColor
                        AttendanceStatus.ALPA -> StatusAlpaColor
                    }
                    FilterChip(
                        selected = status == st,
                        onClick = { status = st },
                        label = { Text(st.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = activeColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            HorizontalDivider()

            // Formulir Evaluasi Dinamis sesuai Halaqah!
            when (halaqah.category) {
                HalaqahCategory.HAFALAN -> {
                    Text(
                        text = "Evaluasi Setor Hafalan (${halaqah.shortName})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = setorSurat,
                            onValueChange = { setorSurat = it },
                            label = { Text("Surat") },
                            placeholder = { Text("Cth: An-Naba'") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )
                        OutlinedTextField(
                            value = setorAyat,
                            onValueChange = { setorAyat = it },
                            label = { Text("Ayat") },
                            placeholder = { Text("1 - 20") },
                            singleLine = true,
                            modifier = Modifier.weight(0.9f)
                        )
                    }

                    Text("Indikator Kelancaran:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HafalanIndicator.entries.forEach { ind ->
                            FilterChip(
                                selected = hafalanIndicator == ind,
                                onClick = { hafalanIndicator = ind },
                                label = { Text(ind.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Text("Catatan Guru:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HafalanNote.entries.forEach { note ->
                            FilterChip(
                                selected = hafalanNote == note,
                                onClick = { hafalanNote = note },
                                label = { Text(note.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                HalaqahCategory.TILAWAH -> {
                    Text(
                        text = "Evaluasi Capaian Tilawah",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TilawahLevel.entries.forEach { lvl ->
                            FilterChip(
                                selected = tilawahCapaian == lvl,
                                onClick = { tilawahCapaian = lvl },
                                label = { Text(lvl.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                HalaqahCategory.KALIGRAFI_ARAB -> {
                    Text(
                        text = "Evaluasi Kaligrafi & Bahasa Arab",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        KaligrafiLevel.entries.forEach { lvl ->
                            FilterChip(
                                selected = kaligrafiCapaian == lvl,
                                onClick = { kaligrafiCapaian = lvl },
                                label = { Text(lvl.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // Adab / Akhlak (required for all 3 categories)
            Text("Adab / Akhlak:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AdabLevel.entries.forEach { adab ->
                    FilterChip(
                        selected = adabAkhlak == adab,
                        onClick = { adabAkhlak = adab },
                        label = { Text(adab.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Button(
                onClick = {
                    onSave(
                        status,
                        if (halaqah.category == HalaqahCategory.HAFALAN) setorSurat.trim() else "",
                        if (halaqah.category == HalaqahCategory.HAFALAN) setorAyat.trim() else "",
                        if (halaqah.category == HalaqahCategory.HAFALAN) hafalanIndicator.name else "",
                        if (halaqah.category == HalaqahCategory.HAFALAN) hafalanNote.name else "",
                        if (halaqah.category == HalaqahCategory.TILAWAH) tilawahCapaian.name else "",
                        if (halaqah.category == HalaqahCategory.KALIGRAFI_ARAB) kaligrafiCapaian.name else "",
                        adabAkhlak.name
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_eval_santri_${santri.id}")
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("Simpan Absensi & Evaluasi")
            }
        }
    }
}
