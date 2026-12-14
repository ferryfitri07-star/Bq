package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.InstitutionProfileEntity
import com.example.data.local.entity.SantriEntity
import com.example.data.model.HalaqahLevel
import com.example.data.model.ReportPeriod
import com.example.data.model.SantriReportSummary
import com.example.ui.components.BirthDateBarcodeView
import com.example.ui.components.KopSuratCard
import com.example.ui.components.PersonAvatar
import com.example.ui.theme.StatusAlpaColor
import com.example.ui.theme.StatusHadirColor
import com.example.ui.theme.StatusIzinColor
import com.example.ui.theme.StatusSakitColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RaporScreen(
    profile: InstitutionProfileEntity,
    santriList: List<SantriEntity>,
    selectedSantri: SantriEntity?,
    selectedPeriod: ReportPeriod,
    reportSummary: SantriReportSummary?,
    onSelectSantri: (Long) -> Unit,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onPrintRaporPdf: () -> Unit,
    onShareRaporPdf: () -> Unit,
    onExportRaporXlsx: () -> Unit,
    onExportRaporCsv: () -> Unit,
    modifier: Modifier = Modifier
) {
    var santriDropdownExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Selector Santri & Periode Bulanan (1 Bulan) / Semester (6 Bulan)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Lembar Rapor Individual Santri",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    ExposedDropdownMenuBox(
                        expanded = santriDropdownExpanded,
                        onExpandedChange = { santriDropdownExpanded = !santriDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedSantri?.let { "${it.nama} (${it.nis})" } ?: "Pilih Santri",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Pilih Santri") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = santriDropdownExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                                .testTag("rapor_santri_selector")
                        )
                        ExposedDropdownMenu(
                            expanded = santriDropdownExpanded,
                            onDismissRequest = { santriDropdownExpanded = false }
                        ) {
                            santriList.forEach { s ->
                                DropdownMenuItem(
                                    text = {
                                        Text("${s.nama} • ${HalaqahLevel.fromString(s.halaqahLevel).shortName}")
                                    },
                                    onClick = {
                                        onSelectSantri(s.id)
                                        santriDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ReportPeriod.entries.forEachIndexed { idx, period ->
                            SegmentedButton(
                                selected = selectedPeriod == period,
                                onClick = { onSelectPeriod(period) },
                                shape = SegmentedButtonDefaults.itemShape(idx, ReportPeriod.entries.size),
                                modifier = Modifier.testTag("rapor_period_${period.name}")
                            ) {
                                Text(period.label)
                            }
                        }
                    }
                }
            }
        }

        if (reportSummary == null) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp)
                ) {
                    Text(
                        text = "Belum ada santri untuk ditampilkan pada lembar rapor.",
                        modifier = Modifier.padding(20.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            // 2. Formal Rapor Document Preview Card
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KopSuratCard(
                        profile = profile,
                        subtitleStamp = "LAPORAN CAPAIAN SANTRI • ${reportSummary.periodLabel.uppercase()}"
                    )

                    // Identitas Santri + Foto + Barcode Tanggal Lahir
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
                                PersonAvatar(
                                    photoPath = reportSummary.santri.fotoUri,
                                    name = reportSummary.santri.nama,
                                    size = 64.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = reportSummary.santri.nama,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "NIS: ${reportSummary.santri.nis} • Lahir: ${reportSummary.santri.tanggalLahir}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = HalaqahLevel.fromString(reportSummary.santri.halaqahLevel).displayName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Wali: ${reportSummary.santri.namaWali} (${reportSummary.santri.noWaWali})",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                            BirthDateBarcodeView(
                                birthDateCode = reportSummary.santri.barcodeValue.ifBlank { reportSummary.santri.tanggalLahir },
                                height = 52.dp
                            )
                        }
                    }

                    // Rekap Total Kehadiran (H, S, I, A)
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
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "1. Rekapitulasi Kehadiran",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Kehadiran: ${reportSummary.persentaseKehadiran}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AttendanceBadgeBox("Hadir (H)", "${reportSummary.hadir}", StatusHadirColor, Modifier.weight(1f))
                                AttendanceBadgeBox("Sakit (S)", "${reportSummary.sakit}", StatusSakitColor, Modifier.weight(1f))
                                AttendanceBadgeBox("Izin (I)", "${reportSummary.izin}", StatusIzinColor, Modifier.weight(1f))
                                AttendanceBadgeBox("Alpa (A)", "${reportSummary.alpa}", StatusAlpaColor, Modifier.weight(1f))
                            }
                        }
                    }

                    // Rata-rata Indikator & Akumulasi Setoran Surat/Ayat
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "2. Evaluasi Capaian & Akhlak",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            ReportMetricRow("Rata-rata Kelancaran Hafalan", reportSummary.rataRataKelancaran)
                            ReportMetricRow("Rata-rata Tilawah", reportSummary.rataRataTilawah)
                            ReportMetricRow("Rata-rata Kaligrafi & B. Arab", reportSummary.rataRataKaligrafi)
                            ReportMetricRow("Rata-rata Adab & Akhlak", reportSummary.rataRataAdab)

                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                            Text(
                                text = "3. Akumulasi Setoran Surat & Ayat Hafalan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (reportSummary.daftarSetoranHafalan.isEmpty()) {
                                Text(
                                    text = "Belum ada catatan setoran surat/ayat pada periode ini.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                reportSummary.daftarSetoranHafalan.forEach { setoran ->
                                    Text(
                                        text = "• $setoran",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }

                    // Kolom Tanda Tangan (Guru Halaqah, Pimpinan Rumah Tahfizh, Orang Tua/Wali)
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
                            Text(
                                text = "Pengesahan & Tanda Tangan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SignatureColumn("Guru Halaqah", reportSummary.namaGuruHalaqah, Modifier.weight(1f))
                                SignatureColumn("Pimpinan", profile.pimpinan, Modifier.weight(1f))
                                SignatureColumn("Orang Tua/Wali", reportSummary.santri.namaWali, Modifier.weight(1f))
                            }
                        }
                    }

                    // Export Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onPrintRaporPdf,
                            modifier = Modifier.weight(1f).testTag("print_rapor_pdf_button")
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Cetak / Simpan PDF")
                        }
                        OutlinedButton(
                            onClick = onShareRaporPdf,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Bagikan PDF")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExportRaporXlsx,
                            modifier = Modifier.weight(1f).testTag("export_rapor_xlsx_button")
                        ) {
                            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Ekspor .xlsx")
                        }
                        OutlinedButton(
                            onClick = onExportRaporCsv,
                            modifier = Modifier.weight(1f).testTag("export_rapor_csv_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Ekspor .csv")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttendanceBadgeBox(
    label: String,
    count: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ReportMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SignatureColumn(role: String, name: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = role,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(28.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.onSurface)
            )
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}
