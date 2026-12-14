package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.AttendanceEvaluationEntity
import com.example.data.local.entity.GuruEntity
import com.example.data.local.entity.InstitutionProfileEntity
import com.example.data.local.entity.SantriEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InstitutionDao {
    @Query("SELECT * FROM institution_profile WHERE id = 1")
    fun observeProfile(): Flow<InstitutionProfileEntity?>

    @Query("SELECT * FROM institution_profile WHERE id = 1")
    suspend fun getProfileOnce(): InstitutionProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: InstitutionProfileEntity)

    @Query("UPDATE institution_profile SET lastDriveBackupAt = :timestamp WHERE id = 1")
    suspend fun updateBackupTimestamp(timestamp: String)

    @Query("UPDATE institution_profile SET appsScriptUrl = :url WHERE id = 1")
    suspend fun updateAppsScriptUrl(url: String)

    @Query("UPDATE institution_profile SET formSantriUrl = :santriUrl, formGuruUrl = :guruUrl, updatedAt = :updatedAt WHERE id = 1")
    suspend fun updateFormLinks(santriUrl: String, guruUrl: String, updatedAt: Long = System.currentTimeMillis())
}

@Dao
interface GuruDao {
    @Query("SELECT * FROM guru WHERE isActive = 1 ORDER BY nama ASC")
    fun observeAllGuru(): Flow<List<GuruEntity>>

    @Query("SELECT * FROM guru WHERE isActive = 1 ORDER BY nama ASC")
    suspend fun getAllGuruOnce(): List<GuruEntity>

    @Query("SELECT * FROM guru WHERE id = :id")
    suspend fun getGuruById(id: Long): GuruEntity?

    @Query(
        """
        SELECT * FROM guru
        WHERE isActive = 1 AND (
            barcodeValue = :code
            OR tanggalLahir = :code
            OR nig = :code
            OR REPLACE(tanggalLahir, '-', '') = REPLACE(:code, '-', '')
        )
        LIMIT 1
        """
    )
    suspend fun findGuruByBarcodeOrBirthDate(code: String): GuruEntity?

    @Query("SELECT * FROM guru WHERE nig = :nig LIMIT 1")
    suspend fun findByNig(nig: String): GuruEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuru(guru: GuruEntity): Long

    @Update
    suspend fun updateGuru(guru: GuruEntity)

    @Delete
    suspend fun deleteGuru(guru: GuruEntity)

    @Query("SELECT COUNT(*) FROM guru WHERE isActive = 1")
    fun observeGuruCount(): Flow<Int>
}

@Dao
interface SantriDao {
    @Query("SELECT * FROM santri WHERE isActive = 1 ORDER BY nama ASC")
    fun observeAllSantri(): Flow<List<SantriEntity>>

    @Query("SELECT * FROM santri WHERE isActive = 1 ORDER BY nama ASC")
    suspend fun getAllSantriOnce(): List<SantriEntity>

    @Query("SELECT * FROM santri WHERE isActive = 1 AND halaqahLevel = :halaqahLevel ORDER BY nama ASC")
    fun observeSantriByHalaqah(halaqahLevel: String): Flow<List<SantriEntity>>

    @Query("SELECT * FROM santri WHERE id = :id")
    suspend fun getSantriById(id: Long): SantriEntity?

    @Query("SELECT * FROM santri WHERE nis = :nis LIMIT 1")
    suspend fun findByNis(nis: String): SantriEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSantri(santri: SantriEntity): Long

    @Update
    suspend fun updateSantri(santri: SantriEntity)

    @Delete
    suspend fun deleteSantri(santri: SantriEntity)

    @Query("SELECT COUNT(*) FROM santri WHERE isActive = 1")
    fun observeSantriCount(): Flow<Int>
}

@Dao
interface AttendanceDao {
    @Query(
        """
        SELECT * FROM attendance_evaluations
        WHERE dateIso = :dateIso AND halaqahLevel = :halaqahLevel
        ORDER BY updatedAt DESC
        """
    )
    fun observeDailyByHalaqah(dateIso: String, halaqahLevel: String): Flow<List<AttendanceEvaluationEntity>>

    @Query(
        """
        SELECT * FROM attendance_evaluations
        WHERE monthKey = :monthKey AND halaqahLevel = :halaqahLevel
        ORDER BY dateIso DESC, santriId ASC
        """
    )
    fun observeMonthlyRecapByHalaqah(monthKey: String, halaqahLevel: String): Flow<List<AttendanceEvaluationEntity>>

    @Query(
        """
        SELECT * FROM attendance_evaluations
        WHERE monthKey = :monthKey AND halaqahLevel = :halaqahLevel
        ORDER BY dateIso DESC, santriId ASC
        """
    )
    suspend fun getMonthlyRecapByHalaqahOnce(monthKey: String, halaqahLevel: String): List<AttendanceEvaluationEntity>

    @Query(
        """
        SELECT * FROM attendance_evaluations
        WHERE santriId = :santriId AND monthKey IN (:monthKeys)
        ORDER BY dateIso DESC
        """
    )
    fun observeSantriRecordsForMonths(santriId: Long, monthKeys: List<String>): Flow<List<AttendanceEvaluationEntity>>

    @Query(
        """
        SELECT * FROM attendance_evaluations
        WHERE santriId = :santriId AND monthKey IN (:monthKeys)
        ORDER BY dateIso DESC
        """
    )
    suspend fun getSantriRecordsForMonthsOnce(santriId: Long, monthKeys: List<String>): List<AttendanceEvaluationEntity>

    @Query("SELECT * FROM attendance_evaluations WHERE dateIso = :dateIso")
    fun observeAllForDate(dateIso: String): Flow<List<AttendanceEvaluationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEvaluation(evaluation: AttendanceEvaluationEntity): Long
}
