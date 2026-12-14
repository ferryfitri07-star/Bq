package com.example.network

import android.content.Context
import android.net.Uri
import com.example.data.local.AppDatabase
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class DriveBackupFileItem(
    val id: String,
    val name: String,
    val modifiedTime: String,
    val sizeBytes: Long
)

sealed class DriveAuthState {
    data class Authorized(val accessToken: String) : DriveAuthState()
    data class NeedsResolution(val result: AuthorizationResult) : DriveAuthState()
    data class Error(val message: String) : DriveAuthState()
}

class GoogleDriveBackupManager(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    companion object {
        const val DRIVE_BACKUP_FOLDER = "Backup_Baitul_Quran"
        private const val DRIVE_SCOPE = "https://www.googleapis.com/auth/drive.file"
        private const val DRIVE_FILES_URL = "https://www.googleapis.com/drive/v3/files"
        private const val DRIVE_UPLOAD_URL = "https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart"
    }

    suspend fun requestDriveAuthorization(): DriveAuthState {
        return try {
            val request = AuthorizationRequest.builder()
                .setRequestedScopes(listOf(Scope(DRIVE_SCOPE)))
                .build()
            val result = Identity.getAuthorizationClient(context)
                .authorize(request)
                .await()
            if (result.hasResolution() && result.pendingIntent != null) {
                DriveAuthState.NeedsResolution(result)
            } else {
                val token = result.accessToken
                if (!token.isNullOrBlank()) {
                    DriveAuthState.Authorized(token)
                } else {
                    DriveAuthState.Error("Token Google Drive tidak tersedia.")
                }
            }
        } catch (e: Exception) {
            DriveAuthState.Error(
                e.localizedMessage ?: "Gagal terhubung ke Google Sign-In / Drive."
            )
        }
    }

    suspend fun createBackupZip(db: AppDatabase): File = withContext(Dispatchers.IO) {
        db.checkpointWal()
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val backupDir = File(context.cacheDir, "backups").apply { mkdirs() }
        val zipFile = File(backupDir, "BaitulQuran_Backup_$stamp.zip")

        val dbFile = context.getDatabasePath(AppDatabase.DB_NAME)
        val photosDir = File(context.filesDir, "photos")

        ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile))).use { zip ->
            if (dbFile.exists()) {
                addFileToZip(zip, dbFile, "database/${AppDatabase.DB_NAME}")
            }
            if (photosDir.exists() && photosDir.isDirectory) {
                photosDir.listFiles()?.forEach { photo ->
                    if (photo.isFile) {
                        addFileToZip(zip, photo, "photos/${photo.name}")
                    }
                }
            }
        }
        zipFile
    }

    suspend fun restoreFromBackupZip(zipFile: File): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val tempDir = File(context.cacheDir, "restore_tmp_${System.currentTimeMillis()}").apply { mkdirs() }
            ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
                var entry: ZipEntry? = zis.nextEntry
                while (entry != null) {
                    val outFile = File(tempDir, entry.name)
                    if (!outFile.canonicalPath.startsWith(tempDir.canonicalPath)) {
                        throw SecurityException("Entri zip tidak valid")
                    }
                    if (entry.isDirectory) {
                        outFile.mkdirs()
                    } else {
                        outFile.parentFile?.mkdirs()
                        FileOutputStream(outFile).use { fos ->
                            zis.copyTo(fos)
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }

            val restoredDb = File(tempDir, "database/${AppDatabase.DB_NAME}")
            if (!restoredDb.exists()) {
                throw IllegalStateException("File database baitul_quran.db tidak ditemukan dalam cadangan.")
            }

            // Close Room cleanly before overwriting SQLite files
            AppDatabase.closeAndResetInstance()

            val targetDb = context.getDatabasePath(AppDatabase.DB_NAME)
            targetDb.parentFile?.mkdirs()
            File(targetDb.absolutePath + "-wal").delete()
            File(targetDb.absolutePath + "-shm").delete()
            restoredDb.copyTo(targetDb, overwrite = true)

            val restoredPhotosDir = File(tempDir, "photos")
            val targetPhotosDir = File(context.filesDir, "photos").apply { mkdirs() }
            if (restoredPhotosDir.exists()) {
                restoredPhotosDir.listFiles()?.forEach { photo ->
                    if (photo.isFile) {
                        photo.copyTo(File(targetPhotosDir, photo.name), overwrite = true)
                    }
                }
            }

            tempDir.deleteRecursively()
            "Database & lampiran foto berhasil dipulihkan."
        }
    }

    suspend fun exportLocalBackupToUri(db: AppDatabase, destinationUri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val zipFile = createBackupZip(db)
                context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                    FileInputStream(zipFile).use { input ->
                        input.copyTo(out)
                    }
                } ?: throw IllegalStateException("Tidak dapat menulis ke lokasi tujuan.")
                zipFile.name
            }
        }

    suspend fun restoreLocalBackupFromUri(sourceUri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val tempZip = File(context.cacheDir, "import_backup_${System.currentTimeMillis()}.zip")
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(tempZip).use { out ->
                        input.copyTo(out)
                    }
                } ?: throw IllegalStateException("Tidak dapat membaca file cadangan.")
                restoreFromBackupZip(tempZip).getOrThrow()
            }
        }

    suspend fun uploadBackupToDrive(
        accessToken: String,
        db: AppDatabase
    ): Result<DriveBackupFileItem> = withContext(Dispatchers.IO) {
        runCatching {
            val folderId = ensureBackupFolder(accessToken)
            val zipFile = createBackupZip(db)

            val metadataJson = JSONObject().apply {
                put("name", zipFile.name)
                put("parents", JSONArray().put(folderId))
            }.toString()

            val multipartBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addPart(
                    metadataJson.toRequestBody("application/json; charset=UTF-8".toMediaType())
                )
                .addPart(
                    zipFile.asRequestBody("application/zip".toMediaType())
                )
                .build()

            val request = Request.Builder()
                .url("$DRIVE_UPLOAD_URL&fields=id,name,modifiedTime,size")
                .addHeader("Authorization", "Bearer $accessToken")
                .post(multipartBody)
                .build()

            client.newCall(request).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException("Upload Drive gagal (${resp.code}): $body")
                }
                val json = JSONObject(body)
                DriveBackupFileItem(
                    id = json.optString("id"),
                    name = json.optString("name", zipFile.name),
                    modifiedTime = json.optString("modifiedTime", ""),
                    sizeBytes = json.optString("size", "0").toLongOrNull() ?: zipFile.length()
                )
            }
        }
    }

    suspend fun listBackupsInDrive(accessToken: String): Result<List<DriveBackupFileItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val folderId = findBackupFolder(accessToken) ?: return@runCatching emptyList()
                val query = "'$folderId' in parents and trashed = false"
                val url = "$DRIVE_FILES_URL?q=${Uri.encode(query)}&orderBy=modifiedTime desc&fields=files(id,name,modifiedTime,size)"
                val request = Request.Builder()
                    .url(url)
                    .addHeader("Authorization", "Bearer $accessToken")
                    .get()
                    .build()

                client.newCall(request).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        throw IllegalStateException("Gagal membaca folder Drive (${resp.code}): $body")
                    }
                    val filesArray = JSONObject(body).optJSONArray("files") ?: JSONArray()
                    buildList {
                        for (i in 0 until filesArray.length()) {
                            val item = filesArray.getJSONObject(i)
                            add(
                                DriveBackupFileItem(
                                    id = item.optString("id"),
                                    name = item.optString("name"),
                                    modifiedTime = item.optString("modifiedTime"),
                                    sizeBytes = item.optString("size", "0").toLongOrNull() ?: 0L
                                )
                            )
                        }
                    }
                }
            }
        }

    suspend fun downloadAndRestoreFromDrive(
        accessToken: String,
        fileId: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("$DRIVE_FILES_URL/$fileId?alt=media")
                .addHeader("Authorization", "Bearer $accessToken")
                .get()
                .build()

            val downloadedZip = File(context.cacheDir, "drive_restore_${System.currentTimeMillis()}.zip")
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw IllegalStateException("Unduh cadangan Drive gagal (${resp.code})")
                }
                val stream = resp.body?.byteStream()
                    ?: throw IllegalStateException("Respon kosong dari Google Drive.")
                FileOutputStream(downloadedZip).use { out ->
                    stream.copyTo(out)
                }
            }
            restoreFromBackupZip(downloadedZip).getOrThrow()
        }
    }

    private fun findBackupFolder(accessToken: String): String? {
        val query = "name = '$DRIVE_BACKUP_FOLDER' and mimeType = 'application/vnd.google-apps.folder' and trashed = false"
        val url = "$DRIVE_FILES_URL?q=${Uri.encode(query)}&fields=files(id,name)"
        val request = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer $accessToken")
            .get()
            .build()
        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val body = resp.body?.string().orEmpty()
            val files = JSONObject(body).optJSONArray("files") ?: return null
            return if (files.length() > 0) files.getJSONObject(0).optString("id") else null
        }
    }

    private fun ensureBackupFolder(accessToken: String): String {
        findBackupFolder(accessToken)?.let { return it }
        val payload = JSONObject().apply {
            put("name", DRIVE_BACKUP_FOLDER)
            put("mimeType", "application/vnd.google-apps.folder")
        }.toString()

        val request = Request.Builder()
            .url("$DRIVE_FILES_URL?fields=id")
            .addHeader("Authorization", "Bearer $accessToken")
            .post(payload.toRequestBody("application/json; charset=UTF-8".toMediaType()))
            .build()

        client.newCall(request).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException("Gagal membuat folder $DRIVE_BACKUP_FOLDER (${resp.code}): $body")
            }
            return JSONObject(body).getString("id")
        }
    }

    private fun addFileToZip(zip: ZipOutputStream, file: File, entryName: String) {
        zip.putNextEntry(ZipEntry(entryName))
        FileInputStream(file).use { input ->
            input.copyTo(zip)
        }
        zip.closeEntry()
    }
}
