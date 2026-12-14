package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.HalaqahLevel

@Entity(tableName = "institution_profile")
data class InstitutionProfileEntity(
    @PrimaryKey val id: Int = 1,
    val namaLembaga: String = "Rumah Tahfizh Baitul Qur'an",
    val alamat: String = "Jorong Baringin, Nagari Pitalah, Kecamatan Batipuh, Kabupaten Tanah Datar, Provinsi Sumatera Barat",
    val moto: String = "Membentuk Generasi Qur'ani, Berakhlak Mulia, dan Cinta Al-Qur'an",
    val visi: String = "Menjadi pusat pendidikan Al-Qur'an unggulan di Nagari Pitalah yang melahirkan para penghafal Al-Qur'an mutqin dan beradab Islami.",
    val misi: String = "1. Menyelenggarakan pembinaan tahfizh Al-Qur'an berjenjang dari Juz 30 hingga 3 Juz+.\n2. Membina kefasihan tilawah sesuai kaidah tajwid.\n3. Mengembangkan keterampilan kaligrafi dan Bahasa Arab santri.\n4. Menanamkan adab dan akhlak Qur'ani dalam kehidupan sehari-hari.",
    val pimpinan: String = "Ustadz Ahmad Fauzi, Lc.",
    val noTelepon: String = "0812-7500-2025",
    val email: String = "baitulquran.pitalah@gmail.com",
    val appsScriptUrl: String = "",
    val formSantriUrl: String = "",
    val formGuruUrl: String = "",
    val lastDriveBackupAt: String = "Belum pernah dicadangkan",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "guru",
    indices = [
        Index(value = ["nig"], unique = true),
        Index(value = ["barcodeValue"])
    ]
)
data class GuruEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nig: String,
    val nama: String,
    val tanggalLahir: String, // format dd-MM-yyyy
    val barcodeValue: String, // e.g. "BQ-G-19920514" or normalized ddMMyyyy / dd-MM-yyyy
    val noWa: String,
    val halaqahUtama: String = HalaqahLevel.JUZ_30.name,
    val alamat: String = "",
    val fotoUri: String = "",
    val kkUri: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "santri",
    indices = [
        Index(value = ["nis"], unique = true),
        Index(value = ["barcodeValue"]),
        Index(value = ["halaqahLevel"])
    ]
)
data class SantriEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nis: String,
    val nama: String,
    val tanggalLahir: String, // format dd-MM-yyyy
    val barcodeValue: String, // birth date barcode string
    val namaWali: String,
    val noWaWali: String,
    val halaqahLevel: String = HalaqahLevel.JUZ_30.name,
    val alamat: String = "",
    val fotoUri: String = "",
    val kkUri: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "attendance_evaluations",
    foreignKeys = [
        ForeignKey(
            entity = GuruEntity::class,
            parentColumns = ["id"],
            childColumns = ["guruId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = SantriEntity::class,
            parentColumns = ["id"],
            childColumns = ["santriId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["dateIso", "halaqahLevel", "santriId"], unique = true),
        Index(value = ["santriId"]),
        Index(value = ["guruId"]),
        Index(value = ["monthKey", "halaqahLevel"])
    ]
)
data class AttendanceEvaluationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dateIso: String, // yyyy-MM-dd
    val monthKey: String, // yyyy-MM
    val halaqahLevel: String,
    val guruId: Long?,
    val guruNamaSnapshot: String,
    val santriId: Long,
    val attendanceStatus: String = "HADIR",
    val setorSurat: String = "",
    val setorAyat: String = "",
    val hafalanIndicator: String = "",
    val hafalanNote: String = "",
    val tilawahCapaian: String = "",
    val kaligrafiCapaian: String = "",
    val adabAkhlak: String = "BAIK",
    val catatanTambahan: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
