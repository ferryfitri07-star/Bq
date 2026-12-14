package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.AttendanceDao
import com.example.data.local.dao.GuruDao
import com.example.data.local.dao.InstitutionDao
import com.example.data.local.dao.SantriDao
import com.example.data.local.entity.AttendanceEvaluationEntity
import com.example.data.local.entity.GuruEntity
import com.example.data.local.entity.InstitutionProfileEntity
import com.example.data.local.entity.SantriEntity
import com.example.data.model.AdabLevel
import com.example.data.model.AttendanceStatus
import com.example.data.model.HafalanIndicator
import com.example.data.model.HafalanNote
import com.example.data.model.HalaqahLevel
import com.example.data.model.KaligrafiLevel
import com.example.data.model.TilawahLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Database(
    entities = [
        InstitutionProfileEntity::class,
        GuruEntity::class,
        SantriEntity::class,
        AttendanceEvaluationEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun institutionDao(): InstitutionDao
    abstract fun guruDao(): GuruDao
    abstract fun santriDao(): SantriDao
    abstract fun attendanceDao(): AttendanceDao

    suspend fun checkpointWal() {
        openHelper.writableDatabase.query(SimpleSQLiteQuery("PRAGMA wal_checkpoint(FULL)")).close()
    }

    companion object {
        const val DB_NAME = "baitul_quran.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        fun closeAndResetInstance() {
            synchronized(this) {
                INSTANCE?.close()
                INSTANCE = null
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE institution_profile ADD COLUMN formSantriUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE institution_profile ADD COLUMN formGuruUrl TEXT NOT NULL DEFAULT ''")
            }
        }

        private fun buildDatabase(appContext: Context): AppDatabase {
            return Room.databaseBuilder(
                appContext,
                AppDatabase::class.java,
                DB_NAME
            )
                .addMigrations(MIGRATION_1_2)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedInitialData(getInstance(appContext))
                        }
                    }
                })
                .build()
        }

        private suspend fun seedInitialData(db: AppDatabase) {
            val institutionDao = db.institutionDao()
            if (institutionDao.getProfileOnce() == null) {
                institutionDao.upsertProfile(InstitutionProfileEntity())
            }

            val guruDao = db.guruDao()
            if (guruDao.getAllGuruOnce().isEmpty()) {
                val g1 = guruDao.insertGuru(
                    GuruEntity(
                        nig = "BQ-G-001",
                        nama = "Ustadz Ahmad Fauzi, Lc.",
                        tanggalLahir = "14-05-1990",
                        barcodeValue = "14-05-1990",
                        noWa = "081275001101",
                        halaqahUtama = HalaqahLevel.JUZ_30.name,
                        alamat = "Jorong Baringin, Nagari Pitalah"
                    )
                )
                val g2 = guruDao.insertGuru(
                    GuruEntity(
                        nig = "BQ-G-002",
                        nama = "Ustadzah Siti Rahmah, S.Pd.I",
                        tanggalLahir = "22-08-1994",
                        barcodeValue = "22-08-1994",
                        noWa = "081275001102",
                        halaqahUtama = HalaqahLevel.TILAWAH.name,
                        alamat = "Nagari Pitalah, Kec. Batipuh"
                    )
                )
                val g3 = guruDao.insertGuru(
                    GuruEntity(
                        nig = "BQ-G-003",
                        nama = "Ustadz Muhammad Ilham",
                        tanggalLahir = "03-11-1996",
                        barcodeValue = "03-11-1996",
                        noWa = "081275001103",
                        halaqahUtama = HalaqahLevel.KALIGRAFI_ARAB.name,
                        alamat = "Batipuh, Kab. Tanah Datar"
                    )
                )

                val santriDao = db.santriDao()
                val s1 = santriDao.insertSantri(
                    SantriEntity(
                        nis = "BQ-S-001",
                        nama = "Muhammad Al-Fatih",
                        tanggalLahir = "12-03-2014",
                        barcodeValue = "12-03-2014",
                        namaWali = "Bpk. Hendra Putra",
                        noWaWali = "081374002201",
                        halaqahLevel = HalaqahLevel.JUZ_30.name,
                        alamat = "Jorong Baringin, Pitalah"
                    )
                )
                val s2 = santriDao.insertSantri(
                    SantriEntity(
                        nis = "BQ-S-002",
                        nama = "Aisyah Humaira",
                        tanggalLahir = "25-07-2013",
                        barcodeValue = "25-07-2013",
                        namaWali = "Ibu Ratna Sari",
                        noWaWali = "081374002202",
                        halaqahLevel = HalaqahLevel.JUZ_1.name,
                        alamat = "Nagari Pitalah"
                    )
                )
                val s3 = santriDao.insertSantri(
                    SantriEntity(
                        nis = "BQ-S-003",
                        nama = "Zaidan Mubarak",
                        tanggalLahir = "09-01-2012",
                        barcodeValue = "09-01-2012",
                        namaWali = "Bpk. Syafrizal",
                        noWaWali = "081374002203",
                        halaqahLevel = HalaqahLevel.JUZ_29.name,
                        alamat = "Batipuh, Tanah Datar"
                    )
                )
                val s4 = santriDao.insertSantri(
                    SantriEntity(
                        nis = "BQ-S-004",
                        nama = "Khadijah Azzahra",
                        tanggalLahir = "18-09-2011",
                        barcodeValue = "18-09-2011",
                        namaWali = "Bpk. Rahmat Hidayat",
                        noWaWali = "081374002204",
                        halaqahLevel = HalaqahLevel.DUA_JUZ.name,
                        alamat = "Jorong Baringin"
                    )
                )
                val s5 = santriDao.insertSantri(
                    SantriEntity(
                        nis = "BQ-S-005",
                        nama = "Abdullah Azzam",
                        tanggalLahir = "04-12-2010",
                        barcodeValue = "04-12-2010",
                        namaWali = "Ibu Nurhayati",
                        noWaWali = "081374002205",
                        halaqahLevel = HalaqahLevel.TIGA_JUZ.name,
                        alamat = "Nagari Pitalah"
                    )
                )
                val s6 = santriDao.insertSantri(
                    SantriEntity(
                        nis = "BQ-S-006",
                        nama = "Fatimah Az-Zahra",
                        tanggalLahir = "15-04-2009",
                        barcodeValue = "15-04-2009",
                        namaWali = "Bpk. Zulkifli",
                        noWaWali = "081374002206",
                        halaqahLevel = HalaqahLevel.TIGA_JUZ_PLUS.name,
                        alamat = "Kec. Batipuh"
                    )
                )
                val s7 = santriDao.insertSantri(
                    SantriEntity(
                        nis = "BQ-S-007",
                        nama = "Rayyan Ramadhan",
                        tanggalLahir = "29-06-2015",
                        barcodeValue = "29-06-2015",
                        namaWali = "Ibu Melati",
                        noWaWali = "081374002207",
                        halaqahLevel = HalaqahLevel.TILAWAH.name,
                        alamat = "Jorong Baringin"
                    )
                )
                val s8 = santriDao.insertSantri(
                    SantriEntity(
                        nis = "BQ-S-008",
                        nama = "Nayla Salsabila",
                        tanggalLahir = "17-10-2013",
                        barcodeValue = "17-10-2013",
                        namaWali = "Bpk. Darmawan",
                        noWaWali = "081374002208",
                        halaqahLevel = HalaqahLevel.KALIGRAFI_ARAB.name,
                        alamat = "Nagari Pitalah"
                    )
                )

                val todayIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                val monthKey = todayIso.substring(0, 7)
                val attendanceDao = db.attendanceDao()

                attendanceDao.upsertEvaluation(
                    AttendanceEvaluationEntity(
                        dateIso = todayIso,
                        monthKey = monthKey,
                        halaqahLevel = HalaqahLevel.JUZ_30.name,
                        guruId = g1,
                        guruNamaSnapshot = "Ustadz Ahmad Fauzi, Lc.",
                        santriId = s1,
                        attendanceStatus = AttendanceStatus.HADIR.name,
                        setorSurat = "An-Naba'",
                        setorAyat = "1 - 25",
                        hafalanIndicator = HafalanIndicator.LANCAR_SEKALI.name,
                        hafalanNote = HafalanNote.LANJUT.name,
                        adabAkhlak = AdabLevel.BAIK.name
                    )
                )
                attendanceDao.upsertEvaluation(
                    AttendanceEvaluationEntity(
                        dateIso = todayIso,
                        monthKey = monthKey,
                        halaqahLevel = HalaqahLevel.TILAWAH.name,
                        guruId = g2,
                        guruNamaSnapshot = "Ustadzah Siti Rahmah, S.Pd.I",
                        santriId = s7,
                        attendanceStatus = AttendanceStatus.HADIR.name,
                        tilawahCapaian = TilawahLevel.PANDAI.name,
                        adabAkhlak = AdabLevel.BAIK.name
                    )
                )
                attendanceDao.upsertEvaluation(
                    AttendanceEvaluationEntity(
                        dateIso = todayIso,
                        monthKey = monthKey,
                        halaqahLevel = HalaqahLevel.KALIGRAFI_ARAB.name,
                        guruId = g3,
                        guruNamaSnapshot = "Ustadz Muhammad Ilham",
                        santriId = s8,
                        attendanceStatus = AttendanceStatus.HADIR.name,
                        kaligrafiCapaian = KaligrafiLevel.SANGAT_BISA.name,
                        adabAkhlak = AdabLevel.BAIK.name
                    )
                )
                // Keep unused local val refs clear
                listOf(s2, s3, s4, s5, s6)
            }
        }
    }
}
