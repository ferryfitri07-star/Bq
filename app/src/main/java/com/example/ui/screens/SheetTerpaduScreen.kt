package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.GuruEntity
import com.example.data.local.entity.InstitutionProfileEntity
import com.example.data.local.entity.SantriEntity
import com.example.data.model.HalaqahLevel
import com.example.data.model.SantriMonthlySummary
import com.example.data.repository.BaitulQuranRepository
import com.example.ui.components.KopSuratCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SheetTerpaduScreen(
    profile: InstitutionProfileEntity,
    guruList: List<GuruEntity>,
    santriList: List<SantriEntity>,
    selectedHalaqah: HalaqahLevel,
    selectedMonthKey: String,
    monthlySummaries: List<SantriMonthlySummary>,
    onSelectHalaqah: (HalaqahLevel) -> Unit,
    onPrintSheetTerpaduPdf: () -> Unit,
    onShareSheetTerpaduPdf: () -> Unit,
    onExportSheetTerpaduXlsx: () -> Unit,
    onExportSheetTerpaduCsv: () -> Unit,
    onPrintMonthlyRecapPdf: () -> Unit,
    onExportMonthlyRecapXlsx: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSubTab by remember { mutableIntStateOf(0) } // 0 = Sheet Terpadu, 1 = Rekap Bulanan Halaqah
    val timestampStamp = remember {
        val sdf = SimpleDateFormat("dd MMMM yyyy, HH:mm:ss 'WIB'", Locale("id", "ID"))
        "Stempel Waktu Otomatis: ${sdf.format(Date())}"
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp)) {
                KopSuratCard(
                    profile = profile,
                    subtitleStamp = timestampStamp
                )
            }
        }

        item {
            Box(modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp)) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = activeSubTab == 0,
                        onClick = { activeSubTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        modifier = Modifier.testTag("tab_sheet_terpadu")
                    ) {
                        Text("Sheet Guru & Santri")
                    }
                    SegmentedButton(
                        selected = activeSubTab == 1,
                        onClick = { activeSubTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("tab_rekap_bulanan")
                    ) {
                        Text("Rekap Bulanan Halaqah")
                    }
                }
            }
        }

        if (activeSubTab == 0) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onPrintSheetTerpaduPdf,
                            modifier = Modifier.weight(1f).testTag("print_sheet_terpadu_pdf")
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Cetak / PDF")
                        }
                        OutlinedButton(
                            onClick = onShareSheetTerpaduPdf,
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
                            onClick = onExportSheetTerpaduXlsx,
                            modifier = Modifier.weight(1f).testTag("export_sheet_terpadu_xlsx")
                        ) {
                            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Ekspor .xlsx")
                        }
                        OutlinedButton(
                            onClick = onExportSheetTerpaduCsv,
                            modifier = Modifier.weight(1f).testTag("export_sheet_terpadu_csv")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Ekspor .csv")
                        }
                    }
                }
            }

            // Unified Guru & Santri Preview Table
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "A. TABEL DATA GURU (${guruList.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            TableRowHeader(
                                listOf("No" to 38.dp, "NIG" to 92.dp, "Nama Guru" to 170.dp, "Tgl Lahir" to 95.dp, "No. WA" to 115.dp, "Halaqah" to 130.dp)
                            )
                            guruList.forEachIndexed { idx, g ->
                                TableRowData(
                                    alternate = idx % 2 == 1,
                                    cells = listOf(
                                        "${idx + 1}" to 38.dp,
                                        g.nig to 92.dp,
                                        g.nama to 170.dp,
                                        g.tanggalLahir to 95.dp,
                                        g.noWa to 115.dp,
                                        HalaqahLevel.fromString(g.halaqahUtama).shortName to 130.dp
                                    )
                                )
                            }
                        }

                        HorizontalDivider()

                        Text(
                            text = "B. TABEL DATA SANTRI (${santriList.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            TableRowHeader(
                                listOf("No" to 38.dp, "NIS" to 92.dp, "Nama Santri" to 165.dp, "Tgl Lahir" to 95.dp, "Halaqah" to 120.dp, "Wali & WA" to 175.dp)
                            )
                            santriList.forEachIndexed { idx, s ->
                                TableRowData(
                                    alternate = idx % 2 == 1,
                                    cells = listOf(
                                        "${idx + 1}" to 38.dp,
                                        s.nis to 92.dp,
                                        s.nama to 165.dp,
                                        s.tanggalLahir to 95.dp,
                                        HalaqahLevel.fromString(s.halaqahLevel).shortName to 120.dp,
                                        "${s.namaWali} (${s.noWaWali})" to 175.dp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Rekap Bulanan per Halaqah
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Rekap Sheet Bulanan: ${BaitulQuranRepository.formatMonthLabel(selectedMonthKey)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HalaqahLevel.entries) { level ->
                            FilterChip(
                                selected = selectedHalaqah == level,
                                onClick = { onSelectHalaqah(level) },
                                label = { Text(level.shortName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(onClick = onPrintMonthlyRecapPdf, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Cetak Rekap PDF")
                        }
                        OutlinedButton(onClick = onExportMonthlyRecapXlsx, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Ekspor .xlsx")
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "${selectedHalaqah.displayName} (${monthlySummaries.size} Santri)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (monthlySummaries.isEmpty()) {
                            Text(
                                text = "Belum ada santri di halaqah ini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                TableRowHeader(
                                    listOf(
                                        "No" to 36.dp,
                                        "Nama Santri" to 160.dp,
                                        "H/S/I/A" to 85.dp,
                                        "Capaian Terakhir" to 210.dp,
                                        "Adab" to 90.dp
                                    )
                                )
                                monthlySummaries.forEachIndexed { idx, item ->
                                    TableRowData(
                                        alternate = idx % 2 == 1,
                                        cells = listOf(
                                            "${idx + 1}" to 36.dp,
                                            item.santri.nama to 160.dp,
                                            "${item.hadir}/${item.sakit}/${item.izin}/${item.alpa}" to 85.dp,
                                            item.capaianTerakhir to 210.dp,
                                            item.rataRataAdab to 90.dp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TableRowHeader(columns: List<Pair<String, Dp>>) {
    Row(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
            .padding(vertical = 8.dp, horizontal = 8.dp)
    ) {
        columns.forEach { (title, width) ->
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(width)
            )
        }
    }
}

@Composable
private fun TableRowData(
    alternate: Boolean,
    cells: List<Pair<String, Dp>>
) {
    Row(
        modifier = Modifier
            .background(
                if (alternate) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                else Color.Transparent
            )
            .padding(vertical = 8.dp, horizontal = 8.dp)
    ) {
        cells.forEach { (value, width) ->
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(width)
            )
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}
