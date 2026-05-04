package com.mindmatrix.nammakelsa.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.mindmatrix.nammakelsa.utils.AppResult
import com.mindmatrix.nammakelsa.utils.StoragePaths
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class StorageRepository(private val appContext: Context) {
    private val storage = Firebase.storage

    suspend fun uploadProfilePhoto(uid: String, imageUri: Uri): AppResult<String> = withContext(Dispatchers.IO) {
        try {
            val path = StoragePaths.workerProfilePhoto(uid)
            val downloadUrl = compressAndUpload(imageUri, path)
            AppResult.Success(downloadUrl)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Failed to upload profile photo", e)
        }
    }

    suspend fun uploadGalleryPhotos(uid: String, imageUris: List<Uri>): AppResult<List<String>> = withContext(Dispatchers.IO) {
        try {
            val urls = mutableListOf<String>()
            val urisToUpload = imageUris.take(3) // Max 3
            for ((index, uri) in urisToUpload.withIndex()) {
                val path = StoragePaths.workerGalleryPhoto(uid, index + 1)
                val downloadUrl = compressAndUpload(uri, path)
                urls.add(downloadUrl)
            }
            AppResult.Success(urls)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Failed to upload gallery photos", e)
        }
    }

    private suspend fun compressAndUpload(imageUri: Uri, storagePath: String): String {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(appContext.contentResolver, imageUri)
            ImageDecoder.decodeBitmap(source)
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(appContext.contentResolver, imageUri)
        }

        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
        val data = baos.toByteArray()

        val ref = storage.reference.child(storagePath)
        ref.putBytes(data).await()
        return ref.downloadUrl.await().toString()
    }
}
