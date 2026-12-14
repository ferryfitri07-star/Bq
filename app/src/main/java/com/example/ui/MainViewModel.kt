package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entity.AttendanceEvaluationEntity
import com.example.data.local.entity.GuruEntity
import com.example.data.local.entity.InstitutionProfileEntity
import com.example.data.local.entity.SantriEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.HalaqahLevel
import com.example.data.model.ReportPeriod
import com.example.data.model.SantriMonthlySummary
import com.example.data.model.SantriReportSummary
import com.example.data.repository.BaitulQuranRepository
import com.example.network.DriveAuthState
import com.example.network.DriveBackupFileItem
import com.example.network.GoogleAppsScriptSyncService
import com.example.network.GoogleDriveBackupManager
import com.example.utils.PdfReportGenerator
import com.example.utils.SpreadsheetExporter
import com.google.android.gms.auth.api.identity.AuthorizationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class PendingDriveAction {
    NONE,
    UPLOAD_BACKUP,
    LIST_BACKUPS,
    RESTORE_BACKUP
}

data class CloudUiState(
    val isBusy: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val accessToken: String? = null,
    val pendingResolution: AuthorizationResult? = null,
    val pendingAction: PendingDriveAction = PendingDriveAction.NONE,
    val pendingRestoreFileId: String? = null,
    val driveBackups: List<DriveBackupFileItem> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private var database: AppDatabase = AppDatabase.getInstance(application)
    private var repository: BaitulQuranRepository = BaitulQuranRepository(database)
    private var syncService: GoogleAppsScriptSyncService = GoogleAppsScriptSyncService(repository)
    val driveBackupManager = GoogleDriveBackupManager(application)

    private val _todayIso = MutableStateFlow(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
    val todayIso: StateFlow<String> = _todayIso.asStateFlow()

    private val _selectedMonthKey = MutableStateFlow(SimpleDateFormat("yyyy-MM", Locale.US).format(Date()))
    val selectedMonthKey: StateFlow<String> = _selectedMonthKey.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _dashboardHalaqahFilter = MutableStateFlow<HalaqahLevel?>(null)
    val dashboardHalaqahFilter: StateFlow<HalaqahLevel?> = _dashboardHalaqahFilter.asStateFlow()

    private val _selectedHalaqah = MutableStateFlow(HalaqahLevel.JUZ_30)
    val selectedHalaqah: StateFlow<HalaqahLevel> = _selectedHalaqah.asStateFlow()

    private val _activeGuruId = MutableStateFlow<Long?>(null)

    private val _selectedRaporSantriId = MutableStateFlow<Long?>(null)
    private val _selectedRaporPeriod = MutableStateFlow(ReportPeriod.BULANAN)
    val selectedRaporPeriod: StateFlow<ReportPeriod> = _selectedRaporPeriod.asStateFlow()

    private val _cloudUiState = MutableStateFlow(CloudUiState())
    val cloudUiState: StateFlow<CloudUiState> = _cloudUiState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val institutionProfile: StateFlow<InstitutionProfileEntity> = repository.observeProfile()
        .combine(flowOf(Unit)) { profile, _ -> profile ?: InstitutionProfileEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), InstitutionProfileEntity())

    val allGuru: StateFlow<List<GuruEntity>> = repository.observeAllGuru()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSantri: StateFlow<List<SantriEntity>> = repository.observeAllSantri()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayAllAttendance: StateFlow<List<AttendanceEvaluationEntity>> = _todayIso
        .flatMapLatest { date -> repository.observeAllAttendanceForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredGuru: StateFlow<List<GuruEntity>> = combine(
        allGuru,
        _searchQuery,
        _dashboardHalaqahFilter
    ) { list, q, halaqah ->
        val query = q.trim().lowercase()
        list.filter { g ->
            val matchHalaqah = halaqah == null || g.halaqahUtama == halaqah.name
            val matchQuery = query.isEmpty() ||
                g.nama.lowercase().contains(query) ||
                g.nig.lowercase().contains(query) ||
                g.tanggalLahir.lowercase().contains(query) ||
                g.noWa.lowercase().contains(query) ||
                HalaqahLevel.fromString(g.halaqahUtama).displayName.lowercase().contains(query)
            matchHalaqah && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredSantri: StateFlow<List<SantriEntity>> = combine(
        allSantri,
        _searchQuery,
        _dashboardHalaqahFilter
    ) { list, q, halaqah ->
        val query = q.trim().lowercase()
        list.filter { s ->
            val matchHalaqah = halaqah == null || s.halaqahLevel == halaqah.name
            val matchQuery = query.isEmpty() ||
                s.nama.lowercase().contains(query) ||
                s.nis.lowercase().contains(query) ||
                s.namaWali.lowercase().contains(query) ||
                s.tanggalLahir.lowercase().contains(query) ||
                HalaqahLevel.fromString(s.halaqahLevel).displayName.lowercase().contains(query)
            matchHalaqah && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeGuru: StateFlow<GuruEntity?> = combine(
        allGuru,
        _activeGuruId
    ) { gurus, id ->
        if (id == null) null else gurus.firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val halaqahSantri: StateFlow<List<SantriEntity>> = _selectedHalaqah
        .flatMapLatest { level -> repository.observeSantriByHalaqah(level) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val halaqahDailyEvaluations: StateFlow<List<AttendanceEvaluationEntity>> = combine(
        _todayIso,
        _selectedHalaqah
    ) { date, level -> date to level }
        .flatMapLatest { (date, level) -> repository.observeDailyEvaluations(date, level) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthlyHalaqahRecap: StateFlow<List<SantriMonthlySummary>> = combine(
        _selectedMonthKey,
        _selectedHalaqah
    ) { month, level -> month to level }
        .flatMapLatest { (month, level) -> repository.observeMonthlyHalaqahRecap(month, level) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedRaporSantri: StateFlow<SantriEntity?> = combine(
        allSantri,
        _selectedRaporSantriId
    ) { list, selectedId ->
        list.firstOrNull { it.id == selectedId } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val santriReportSummary: StateFlow<SantriReportSummary?> = combine(
        selectedRaporSantri,
        _selectedMonthKey,
        _selectedRaporPeriod
    ) { santri, monthKey, period -> Triple(santri, monthKey, period) }
        .flatMapLatest { (santri, monthKey, period) ->
            if (santri == null) flowOf(null)
            else repository.observeSantriReport(santri, monthKey, period)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setDashboardHalaqahFilter(level: HalaqahLevel?) {
        _dashboardHalaqahFilter.value = level
    }

    fun selectHalaqah(level: HalaqahLevel) {
        _selectedHalaqah.value = level
    }

    fun selectMonthKey(monthKey: String) {
        _selectedMonthKey.value = monthKey
    }

    fun selectRaporSantri(santriId: Long) {
        _selectedRaporSantriId.value = santriId
    }

    fun selectRaporPeriod(period: ReportPeriod) {
        _selectedRaporPeriod.value = period
    }

    fun saveInstitutionProfile(profile: InstitutionProfileEntity) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            showToast("Profil Rumah Tahfizh berhasil diperbarui")
        }
    }

    fun saveFormLinks(santriUrl: String, guruUrl: String) {
        viewModelScope.launch {
            repository.updateFormLinks(santriUrl.trim(), guruUrl.trim())
            showToast("Link formulir data santri & guru berhasil ditempel")
        }
    }

    fun saveGuru(guru: GuruEntity) {
        viewModelScope.launch {
            repository.saveGuru(guru)
            showToast("Data guru ${guru.nama} disimpan")
        }
    }

    fun deleteGuru(guru: GuruEntity) {
        viewModelScope.launch {
            if (_activeGuruId.value == guru.id) _activeGuruId.value = null
            repository.deleteGuru(guru)
            showToast("Data guru ${guru.nama} dihapus")
        }
    }

    fun saveSantri(santri: SantriEntity) {
        viewModelScope.launch {
            repository.saveSantri(santri)
            showToast("Data santri ${santri.nama} disimpan")
        }
    }

    fun deleteSantri(santri: SantriEntity) {
        viewModelScope.launch {
            repository.deleteSantri(santri)
            showToast("Data santri ${santri.nama} dihapus")
        }
    }

    suspend fun copyPickedImageToInternal(context: Context, uri: Uri, prefix: String): String {
        return repository.persistPickedImageToInternal(context, uri, prefix)
    }

    fun verifyGuruByScannedBarcode(scannedCode: String, onResult: (GuruEntity?) -> Unit) {
        viewModelScope.launch {
            val found = repository.findGuruByBarcode(scannedCode)
            if (found != null) {
                _activeGuruId.value = found.id
                showToast("Verifikasi berhasil: ${found.nama}")
            }
            onResult(found)
        }
    }

    fun selectActiveGuru(guru: GuruEntity) {
        _activeGuruId.value = guru.id
        showToast("Guru Penanggung Jawab: ${guru.nama}")
    }

    fun clearActiveGuru() {
        _activeGuruId.value = null
    }

    fun saveAttendanceEvaluation(
        santri: SantriEntity,
        status: AttendanceStatus,
        setorSurat: String,
        setorAyat: String,
        hafalanIndicator: String,
        hafalanNote: String,
        tilawahCapaian: String,
        kaligrafiCapaian: String,
        adabAkhlak: String
    ) {
        val guru = activeGuru.value
        val date = _todayIso.value
        val month = date.substring(0, 7)
        val halaqah = _selectedHalaqah.value
        viewModelScope.launch {
            repository.upsertAttendanceEvaluation(
                AttendanceEvaluationEntity(
                    dateIso = date,
                    monthKey = month,
                    halaqahLevel = halaqah.name,
                    guruId = guru?.id,
                    guruNamaSnapshot = guru?.nama ?: "Belum Verifikasi Guru",
                    santriId = santri.id,
                    attendanceStatus = status.name,
                    setorSurat = setorSurat,
                    setorAyat = setorAyat,
                    hafalanIndicator = hafalanIndicator,
                    hafalanNote = hafalanNote,
                    tilawahCapaian = tilawahCapaian,
                    kaligrafiCapaian = kaligrafiCapaian,
                    adabAkhlak = adabAkhlak
                )
            )
            showToast("Evaluasi ${santri.nama} tersimpan ke Rekap Bulanan")
        }
    }

    // --- Export PDF / Excel / CSV ---

    fun exportSheetTerpaduPdf(context: Context, printNow: Boolean) {
        viewModelScope.launch {
            val profile = repository.getProfileOnce()
            val gurus = repository.getAllGuruOnce()
            val santris = repository.getAllSantriOnce()
            val file = withContext(Dispatchers.IO) {
                PdfReportGenerator.generateSheetTerpaduPdf(context, profile, gurus, santris)
            }
            if (printNow) {
                PdfReportGenerator.printPdfWithPrintManager(context, file, "Sheet Terpadu Baitul Quran")
            } else {
                PdfReportGenerator.shareFile(context, file, "application/pdf", "Bagikan PDF Sheet Terpadu")
            }
        }
    }

    fun exportSheetTerpaduSpreadsheet(context: Context, asXlsx: Boolean) {
        viewModelScope.launch {
            val profile = repository.getProfileOnce()
            val gurus = repository.getAllGuruOnce()
            val santris = repository.getAllSantriOnce()
            val file: File = withContext(Dispatchers.IO) {
                if (asXlsx) SpreadsheetExporter.exportSheetTerpaduXlsx(context, profile, gurus, santris)
                else SpreadsheetExporter.exportSheetTerpaduCsv(context, profile, gurus, santris)
            }
            val mime = if (asXlsx) "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" else "text/csv"
            PdfReportGenerator.shareFile(context, file, mime, "Bagikan Sheet Terpadu")
        }
    }

    fun exportMonthlyHalaqahRecapPdf(context: Context, printNow: Boolean) {
        viewModelScope.launch {
            val profile = repository.getProfileOnce()
            val level = _selectedHalaqah.value
            val month = _selectedMonthKey.value
            val label = BaitulQuranRepository.formatMonthLabel(month)
            val summaries = monthlyHalaqahRecap.value
            val file = withContext(Dispatchers.IO) {
                PdfReportGenerator.generateMonthlyHalaqahRecapPdf(context, profile, level, label, summaries)
            }
            if (printNow) {
                PdfReportGenerator.printPdfWithPrintManager(context, file, "Rekap Bulanan ${level.shortName}")
            } else {
                PdfReportGenerator.shareFile(context, file, "application/pdf", "Bagikan Rekap Bulanan PDF")
            }
        }
    }

    fun exportMonthlyHalaqahRecapXlsx(context: Context) {
        viewModelScope.launch {
            val profile = repository.getProfileOnce()
            val level = _selectedHalaqah.value
            val month = _selectedMonthKey.value
            val label = BaitulQuranRepository.formatMonthLabel(month)
            val summaries = monthlyHalaqahRecap.value
            val file = withContext(Dispatchers.IO) {
                SpreadsheetExporter.exportMonthlyHalaqahXlsx(context, profile, level, label, summaries)
            }
            PdfReportGenerator.shareFile(
                context,
                file,
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "Bagikan Rekap Bulanan Excel"
            )
        }
    }

    fun exportSantriRaporPdf(context: Context, printNow: Boolean) {
        val report = santriReportSummary.value ?: return
        viewModelScope.launch {
            val profile = repository.getProfileOnce()
            val file = withContext(Dispatchers.IO) {
                PdfReportGenerator.generateIndividualRaporPdf(context, profile, report)
            }
            if (printNow) {
                PdfReportGenerator.printPdfWithPrintManager(context, file, "Rapor ${report.santri.nama}")
            } else {
                PdfReportGenerator.shareFile(context, file, "application/pdf", "Bagikan Rapor PDF")
            }
        }
    }

    fun exportSantriRaporSpreadsheet(context: Context, asXlsx: Boolean) {
        val report = santriReportSummary.value ?: return
        viewModelScope.launch {
            val profile = repository.getProfileOnce()
            val file = withContext(Dispatchers.IO) {
                if (asXlsx) SpreadsheetExporter.exportSantriReportXlsx(context, profile, report)
                else SpreadsheetExporter.exportSantriReportCsv(context, profile, report)
            }
            val mime = if (asXlsx) "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" else "text/csv"
            PdfReportGenerator.shareFile(context, file, mime, "Bagikan Rapor Santri")
        }
    }

    // --- Google Drive Backup & Apps Script Sync ---

    fun syncFromGoogleAppsScript(url: String) {
        viewModelScope.launch {
            _cloudUiState.update { it.copy(isBusy = true, errorMessage = null, statusMessage = "Menarik data dari Google Sheets...") }
            repository.updateAppsScriptUrl(url.trim())
            val res = syncService.syncFromWebAppUrl(url)
            res.onSuccess { syncRes ->
                _cloudUiState.update {
                    it.copy(isBusy = false, statusMessage = syncRes.message, errorMessage = null)
                }
                showToast(syncRes.message)
            }.onFailure { err ->
                _cloudUiState.update {
                    it.copy(
                        isBusy = false,
                        errorMessage = err.localizedMessage ?: "Gagal sinkronisasi Google Apps Script",
                        statusMessage = null
                    )
                }
            }
        }
    }

    fun startDriveBackup() {
        executeDriveWithAuth(PendingDriveAction.UPLOAD_BACKUP)
    }

    fun loadDriveBackups() {
        executeDriveWithAuth(PendingDriveAction.LIST_BACKUPS)
    }

    fun restoreDriveBackup(fileId: String) {
        executeDriveWithAuth(PendingDriveAction.RESTORE_BACKUP, fileId)
    }

    private fun executeDriveWithAuth(action: PendingDriveAction, restoreFileId: String? = null) {
        viewModelScope.launch {
            _cloudUiState.update {
                it.copy(
                    isBusy = true,
                    errorMessage = null,
                    pendingAction = action,
                    pendingRestoreFileId = restoreFileId
                )
            }
            val cachedToken = _cloudUiState.value.accessToken
            if (!cachedToken.isNullOrBlank()) {
                performDriveAction(cachedToken, action, restoreFileId)
                return@launch
            }
            when (val auth = driveBackupManager.requestDriveAuthorization()) {
                is DriveAuthState.Authorized -> {
                    _cloudUiState.update { it.copy(accessToken = auth.accessToken) }
                    performDriveAction(auth.accessToken, action, restoreFileId)
                }
                is DriveAuthState.NeedsResolution -> {
                    _cloudUiState.update {
                        it.copy(isBusy = false, pendingResolution = auth.result)
                    }
                }
                is DriveAuthState.Error -> {
                    _cloudUiState.update {
                        it.copy(
                            isBusy = false,
                            pendingAction = PendingDriveAction.NONE,
                            errorMessage = auth.message
                        )
                    }
                }
            }
        }
    }

    fun onDriveAuthorizationResolved(accessToken: String?) {
        _cloudUiState.update { it.copy(pendingResolution = null) }
        val action = _cloudUiState.value.pendingAction
        val restoreId = _cloudUiState.value.pendingRestoreFileId
        if (accessToken.isNullOrBlank()) {
            _cloudUiState.update {
                it.copy(
                    isBusy = false,
                    pendingAction = PendingDriveAction.NONE,
                    errorMessage = "Otorisasi Google Drive dibatalkan atau ditolak."
                )
            }
            return
        }
        viewModelScope.launch {
            _cloudUiState.update { it.copy(accessToken = accessToken, isBusy = true) }
            performDriveAction(accessToken, action, restoreId)
        }
    }

    private suspend fun performDriveAction(
        token: String,
        action: PendingDriveAction,
        restoreFileId: String?
    ) {
        when (action) {
            PendingDriveAction.UPLOAD_BACKUP -> {
                val res = driveBackupManager.uploadBackupToDrive(token, database)
                res.onSuccess { item ->
                    val stamp = SimpleDateFormat("dd MMM yyyy HH:mm", Locale("id", "ID")).format(Date())
                    repository.updateBackupTimestamp("Google Drive ($stamp)")
                    val listRes = driveBackupManager.listBackupsInDrive(token).getOrDefault(emptyList())
                    _cloudUiState.update {
                        it.copy(
                            isBusy = false,
                            pendingAction = PendingDriveAction.NONE,
                            statusMessage = "Berhasil dicadangkan ke Backup_Baitul_Quran/${item.name}",
                            driveBackups = listRes
                        )
                    }
                }.onFailure { err ->
                    _cloudUiState.update {
                        it.copy(
                            isBusy = false,
                            accessToken = null,
                            pendingAction = PendingDriveAction.NONE,
                            errorMessage = err.localizedMessage ?: "Gagal upload ke Google Drive"
                        )
                    }
                }
            }
            PendingDriveAction.LIST_BACKUPS -> {
                val res = driveBackupManager.listBackupsInDrive(token)
                res.onSuccess { files ->
                    _cloudUiState.update {
                        it.copy(
                            isBusy = false,
                            pendingAction = PendingDriveAction.NONE,
                            driveBackups = files,
                            statusMessage = if (files.isEmpty()) "Folder Backup_Baitul_Quran masih kosong."
                            else "Ditemukan ${files.size} file cadangan di Drive."
                        )
                    }
                }.onFailure { err ->
                    _cloudUiState.update {
                        it.copy(
                            isBusy = false,
                            accessToken = null,
                            pendingAction = PendingDriveAction.NONE,
                            errorMessage = err.localizedMessage ?: "Gagal memuat daftar cadangan Drive"
                        )
                    }
                }
            }
            PendingDriveAction.RESTORE_BACKUP -> {
                val id = restoreFileId ?: return
                val res = driveBackupManager.downloadAndRestoreFromDrive(token, id)
                res.onSuccess { msg ->
                    reinitializeAfterRestore()
                    _cloudUiState.update {
                        it.copy(
                            isBusy = false,
                            pendingAction = PendingDriveAction.NONE,
                            statusMessage = msg
                        )
                    }
                }.onFailure { err ->
                    _cloudUiState.update {
                        it.copy(
                            isBusy = false,
                            pendingAction = PendingDriveAction.NONE,
                            errorMessage = err.localizedMessage ?: "Gagal memulihkan cadangan dari Drive"
                        )
                    }
                }
            }
            PendingDriveAction.NONE -> {
                _cloudUiState.update { it.copy(isBusy = false) }
            }
        }
    }

    fun exportLocalBackupZip(uri: Uri) {
        viewModelScope.launch {
            _cloudUiState.update { it.copy(isBusy = true, errorMessage = null) }
            val res = driveBackupManager.exportLocalBackupToUri(database, uri)
            res.onSuccess { name ->
                val stamp = SimpleDateFormat("dd MMM yyyy HH:mm", Locale("id", "ID")).format(Date())
                repository.updateBackupTimestamp("Lokal ($stamp)")
                _cloudUiState.update {
                    it.copy(isBusy = false, statusMessage = "Cadangan lokal disimpan: $name")
                }
            }.onFailure { err ->
                _cloudUiState.update {
                    it.copy(isBusy = false, errorMessage = err.localizedMessage ?: "Gagal menyimpan cadangan lokal")
                }
            }
        }
    }

    fun restoreLocalBackupZip(uri: Uri) {
        viewModelScope.launch {
            _cloudUiState.update { it.copy(isBusy = true, errorMessage = null) }
            val res = driveBackupManager.restoreLocalBackupFromUri(uri)
            res.onSuccess { msg ->
                reinitializeAfterRestore()
                _cloudUiState.update { it.copy(isBusy = false, statusMessage = msg) }
            }.onFailure { err ->
                _cloudUiState.update {
                    it.copy(isBusy = false, errorMessage = err.localizedMessage ?: "Gagal memulihkan cadangan lokal")
                }
            }
        }
    }

    private fun reinitializeAfterRestore() {
        database = AppDatabase.getInstance(getApplication())
        repository = BaitulQuranRepository(database)
        syncService = GoogleAppsScriptSyncService(repository)
        showToast("Database dipulihkan. Memuat ulang data...")
    }
}
