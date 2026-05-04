package com.mindmatrix.nammakelsa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.nammakelsa.data.AuthRepository
import com.mindmatrix.nammakelsa.data.AuthRepositoryImpl
import com.mindmatrix.nammakelsa.data.WorkerRepository
import com.mindmatrix.nammakelsa.model.LaborSkill
import com.mindmatrix.nammakelsa.utils.AppResult
import com.mindmatrix.nammakelsa.utils.FirestorePaths
import com.mindmatrix.nammakelsa.utils.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WorkerProfileUiState(
    val workerName: String = "",
    val dailyRateInput: String = "",
    val location: String = "",
    val selectedSkill: LaborSkill? = null,
    val isAvailableToday: Boolean = false,
    val phoneNumber: String = "",
    val isSaving: Boolean = false,
    val saveError: String? = null,
    val saveSuccess: Boolean = false,
    val nameError: String? = null,
    val rateError: String? = null,
    val phoneError: String? = null,
    val locationError: String? = null,
    val skillError: String? = null
)

class WorkerProfileViewModel(
    private val authRepository: AuthRepository = AuthRepositoryImpl(),
    private val workerRepository: WorkerRepository = WorkerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkerProfileUiState())
    val uiState: StateFlow<WorkerProfileUiState> = _uiState.asStateFlow()

    val profileSkillOptions: List<LaborSkill> = listOf(
        LaborSkill.PAINTER,
        LaborSkill.PLUMBER,
        LaborSkill.GARDENER,
        LaborSkill.TILER,
        LaborSkill.ELECTRICIAN,
    )

    init {
        loadExistingProfile()
    }

    private fun loadExistingProfile() {
        val uid = authRepository.currentUid() ?: return
        viewModelScope.launch {
            when (val result = workerRepository.getWorkerProfile(uid)) {
                is AppResult.Success -> {
                    val data = result.data ?: return@launch
                    val name = data[FirestorePaths.WorkerFields.DISPLAY_NAME] as? String ?: ""
                    val rate = (data[FirestorePaths.WorkerFields.DAILY_RATE_INR] as? Long)?.toString() ?: ""
                    val city = data[FirestorePaths.WorkerFields.CITY] as? String ?: ""
                    val phone = data[FirestorePaths.WorkerFields.PHONE_NUMBER] as? String ?: ""
                    val isAvail = data[FirestorePaths.WorkerFields.AVAILABLE_TODAY] as? Boolean ?: false
                    
                    val skillIds = data[FirestorePaths.WorkerFields.SKILL_IDS] as? List<*>
                    val selectedSkill = skillIds?.firstOrNull()?.let { id ->
                        LaborSkill.fromId(id as String)
                    }

                    _uiState.update { 
                        it.copy(
                            workerName = name,
                            dailyRateInput = rate,
                            location = city,
                            phoneNumber = phone,
                            isAvailableToday = isAvail,
                            selectedSkill = selectedSkill
                        )
                    }
                }
                is AppResult.Error -> {
                    // Ignore or log error silently
                }
            }
        }
    }

    fun onWorkerNameChange(value: String) {
        _uiState.update { it.copy(workerName = value, nameError = null) }
    }

    fun onDailyRateChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }
        _uiState.update { it.copy(dailyRateInput = digitsOnly, rateError = null) }
    }

    fun onLocationChange(value: String) {
        _uiState.update { it.copy(location = value, locationError = null) }
    }

    fun onPhoneNumberChange(value: String) {
        val digitsAndPlus = value.filter { it.isDigit() || it == '+' }
        _uiState.update { it.copy(phoneNumber = digitsAndPlus, phoneError = null) }
    }

    fun onSkillSelected(skill: LaborSkill) {
        _uiState.update { it.copy(selectedSkill = skill, skillError = null) }
    }

    fun onAvailableTodayChange(enabled: Boolean) {
        _uiState.update { it.copy(isAvailableToday = enabled) }
    }

    fun clearSaveStatus() {
        _uiState.update { it.copy(saveError = null, saveSuccess = false) }
    }

    fun saveProfileToFirestore() {
        val s = _uiState.value
        val nameErr = Validators.validateName(s.workerName)
        val rateErr = Validators.validateDailyRate(s.dailyRateInput)
        val locErr = Validators.validateLocation(s.location)
        val phoneErr = Validators.validatePhone(s.phoneNumber)
        val skillErr = if (s.selectedSkill == null) "Please select a skill" else null

        if (nameErr != null || rateErr != null || locErr != null || phoneErr != null || skillErr != null) {
            _uiState.update { 
                it.copy(
                    nameError = nameErr,
                    rateError = rateErr,
                    locationError = locErr,
                    phoneError = phoneErr,
                    skillError = skillErr
                ) 
            }
            return
        }

        val uid = authRepository.currentUid()
        if (uid == null) {
            _uiState.update { it.copy(saveError = "User not logged in") }
            return
        }

        _uiState.update { it.copy(isSaving = true, saveError = null, saveSuccess = false) }

        viewModelScope.launch {
            val result = workerRepository.saveWorkerProfile(
                uid = uid,
                displayName = s.workerName,
                skillIds = listOf(s.selectedSkill!!.id),
                dailyRateInr = s.dailyRateInput.toInt(),
                city = s.location,
                phoneNumber = s.phoneNumber,
                availableToday = s.isAvailableToday
            )

            when (result) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, saveError = result.message) }
                }
            }
        }
    }

    companion object {
        private const val TAG = "WorkerProfileVM"
    }
}
