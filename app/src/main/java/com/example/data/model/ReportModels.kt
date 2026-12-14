package com.example.data.model

import com.example.data.local.entity.AttendanceEvaluationEntity
import com.example.data.local.entity.SantriEntity

data class SantriMonthlySummary(
    val santri: SantriEntity,
    val hadir: Int,
    val sakit: Int,
    val izin: Int,
    val alpa: Int,
    val totalPertemuan: Int,
    val capaianTerakhir: String,
    val rataRataAdab: String
)

data class SantriReportSummary(
    val santri: SantriEntity,
    val periodLabel: String,
    val monthKeys: List<String>,
    val hadir: Int,
    val sakit: Int,
    val izin: Int,
    val alpa: Int,
    val totalHari: Int,
    val persentaseKehadiran: Int,
    val daftarSetoranHafalan: List<String>,
    val rataRataKelancaran: String,
    val rataRataTilawah: String,
    val rataRataKaligrafi: String,
    val rataRataAdab: String,
    val namaGuruHalaqah: String,
    val records: List<AttendanceEvaluationEntity>
)
