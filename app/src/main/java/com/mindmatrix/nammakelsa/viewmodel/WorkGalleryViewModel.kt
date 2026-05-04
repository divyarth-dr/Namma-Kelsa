package com.mindmatrix.nammakelsa.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.nammakelsa.data.AuthRepository
import com.mindmatrix.nammakelsa.data.AuthRepositoryImpl
import com.mindmatrix.nammakelsa.data.StorageRepository
import com.mindmatrix.nammakelsa.data.WorkerRepository
import com.mindmatrix.nammakelsa.utils.AppResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GalleryUploadState(
    val isUploading: Boolean = false,
    val uploadError: String? = null,
    val uploadSuccess: Boolean = false
)

class WorkGalleryViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val authRepository: AuthRepository = AuthRepositoryImpl()
    private val workerRepository: WorkerRepository = WorkerRepository()
    private val storageRepository: StorageRepository = StorageRepository(application)

    private val _imageUris = MutableStateFlow<List<Uri>>(emptyList())
    val imageUris: StateFlow<List<Uri>> = _imageUris.asStateFlow()

    private val _uploadState = MutableStateFlow(GalleryUploadState())
    val uploadState: StateFlow<GalleryUploadState> = _uploadState.asStateFlow()

    fun addImageUri(uri: Uri) {
        _imageUris.update { current ->
            if (current.size >= MAX_PHOTOS) current else current + uri
        }
    }

    fun removeImageAt(index: Int) {
        _imageUris.update { current ->
            current.filterIndexed { i, _ -> i != index }
        }
    }

    fun clearUploadStatus() {
        _uploadState.update { it.copy(uploadError = null, uploadSuccess = false) }
    }

    fun uploadImagesToFirebase() {
        val uid = authRepository.currentUid()
        if (uid == null) {
            _uploadState.update { it.copy(uploadError = "User not logged in") }
            return
        }

        val uris = _imageUris.value
        if (uris.isEmpty()) return

        _uploadState.update { it.copy(isUploading = true, uploadError = null, uploadSuccess = false) }

        viewModelScope.launch {
            when (val uploadResult = storageRepository.uploadGalleryPhotos(uid, uris)) {
                is AppResult.Success -> {
                    when (val updateResult = workerRepository.updateGalleryUrls(uid, uploadResult.data)) {
                        is AppResult.Success -> {
                            _uploadState.update { it.copy(isUploading = false, uploadSuccess = true) }
                        }
                        is AppResult.Error -> {
                            _uploadState.update { it.copy(isUploading = false, uploadError = updateResult.message) }
                        }
                    }
                }
                is AppResult.Error -> {
                    _uploadState.update { it.copy(isUploading = false, uploadError = uploadResult.message) }
                }
            }
        }
    }

    companion object {
        const val MAX_PHOTOS: Int = 3
    }
}
