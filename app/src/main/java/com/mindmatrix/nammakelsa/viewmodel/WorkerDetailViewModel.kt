package com.mindmatrix.nammakelsa.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.nammakelsa.data.WorkerRepository
import com.mindmatrix.nammakelsa.model.LaborSkill
import com.mindmatrix.nammakelsa.utils.AppResult
import com.mindmatrix.nammakelsa.utils.FirestorePaths
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WorkerDetailUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val name: String = "",
    val skills: List<String> = emptyList(),
    val dailyRateInr: Int = 0,
    val city: String = "",
    val phoneNumber: String = "",
    val profilePhotoUrl: String? = null,
    val galleryUrls: List<String> = emptyList(),
    val isAvailable: Boolean = false
)

class WorkerDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val workerRepository: WorkerRepository = WorkerRepository()
) : ViewModel() {

    private val workerId: String = checkNotNull(savedStateHandle["workerId"])

    private val _uiState = MutableStateFlow(WorkerDetailUiState())
    val uiState: StateFlow<WorkerDetailUiState> = _uiState.asStateFlow()

    init {
        loadWorkerProfile()
    }

    private fun loadWorkerProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = workerRepository.getWorkerProfile(workerId)) {
                is AppResult.Success -> {
                    val data = result.data
                    if (data == null) {
                        _uiState.update { it.copy(isLoading = false, error = "Worker profile not found") }
                        return@launch
                    }

                    val name = data[FirestorePaths.WorkerFields.DISPLAY_NAME] as? String ?: "Unknown"
                    val rateNum = data[FirestorePaths.WorkerFields.DAILY_RATE_INR] as? Number
                    val rate = rateNum?.toInt() ?: 0
                    val city = data[FirestorePaths.WorkerFields.CITY] as? String ?: ""
                    val phone = data[FirestorePaths.WorkerFields.PHONE_NUMBER] as? String ?: ""
                    val profilePhotoUrl = data[FirestorePaths.WorkerFields.PROFILE_PHOTO_URL] as? String
                    val isAvailable = data[FirestorePaths.WorkerFields.AVAILABLE_TODAY] as? Boolean ?: false

                    val rawSkills = data[FirestorePaths.WorkerFields.SKILL_IDS] as? List<*> ?: emptyList<Any>()
                    val skillLabels = rawSkills.mapNotNull { id ->
                        LaborSkill.fromId(id as String)?.defaultLabel
                    }

                    val galleryUrls = mutableListOf<String>()
                    (data[FirestorePaths.WorkerFields.GALLERY_URL_1] as? String)?.let { galleryUrls.add(it) }
                    (data[FirestorePaths.WorkerFields.GALLERY_URL_2] as? String)?.let { galleryUrls.add(it) }
                    (data[FirestorePaths.WorkerFields.GALLERY_URL_3] as? String)?.let { galleryUrls.add(it) }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            name = name,
                            skills = skillLabels,
                            dailyRateInr = rate,
                            city = city,
                            phoneNumber = phone,
                            profilePhotoUrl = profilePhotoUrl,
                            galleryUrls = galleryUrls,
                            isAvailable = isAvailable
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }
}
