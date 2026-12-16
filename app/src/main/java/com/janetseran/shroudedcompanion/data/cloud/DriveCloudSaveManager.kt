package com.janetseran.shroudedcompanion.data.cloud

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.ByteArrayContent
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import com.google.api.services.drive.model.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Collections
import java.util.Date
import java.util.Locale

data class CloudSaveMetadata(
    val fileId: String,
    val modifiedTimeMillis: Long,
    val sizeBytes: Long
) {
    fun getFormattedModifiedTime(): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
        return sdf.format(Date(modifiedTimeMillis))
    }
}

class DriveCloudSaveManager(
    context: Context,
    account: GoogleSignInAccount
) {
    private val saveFileName = "shrouded_companion_cloud_save.json"

    private val driveService: Drive by lazy {
        val credential = GoogleAccountCredential.usingOAuth2(
            context,
            Collections.singleton(DriveScopes.DRIVE_APPDATA)
        ).apply {
            selectedAccount = account.account
        }

        Drive.Builder(
            NetHttpTransport(),
            GsonFactory.getDefaultInstance(),
            credential
        )
            .setApplicationName("Shrouded Companion")
            .build()
    }

    suspend fun uploadCloudSave(jsonData: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val existingFile = findSaveFile()
            val contentStream = ByteArrayContent.fromString("application/json", jsonData)

            if (existingFile != null) {
                val updatedFile = driveService.files().update(existingFile.id, null, contentStream).execute()
                Result.success(updatedFile.id)
            } else {
                val fileMetadata = File().apply {
                    name = saveFileName
                    parents = Collections.singletonList("appDataFolder")
                }
                val createdFile = driveService.files().create(fileMetadata, contentStream)
                    .setFields("id")
                    .execute()
                Result.success(createdFile.id)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun downloadCloudSave(): Result<String> = withContext(Dispatchers.IO) {
        try {
            val saveFile = findSaveFile()
                ?: return@withContext Result.failure(NoSuchElementException("No cloud save found on Google Drive."))

            val outputStream = ByteArrayOutputStream()
            driveService.files().get(saveFile.id).executeMediaAndDownloadTo(outputStream)
            val jsonString = outputStream.toString("UTF-8")
            Result.success(jsonString)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun getCloudSaveMetadata(): Result<CloudSaveMetadata?> = withContext(Dispatchers.IO) {
        try {
            val saveFile = findSaveFile() ?: return@withContext Result.success(null)
            val modifiedTime = saveFile.modifiedTime?.value ?: 0L
            val size = saveFile.getSize() ?: 0L
            Result.success(
                CloudSaveMetadata(
                    fileId = saveFile.id,
                    modifiedTimeMillis = modifiedTime,
                    sizeBytes = size
                )
            )
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    private fun findSaveFile(): File? {
        val result = driveService.files().list()
            .setSpaces("appDataFolder")
            .setQ("name = '$saveFileName' and trashed = false")
            .setFields("files(id, name, modifiedTime, size)")
            .execute()

        val files = result.files
        return if (!files.isNullOrEmpty()) files[0] else null
    }
}
