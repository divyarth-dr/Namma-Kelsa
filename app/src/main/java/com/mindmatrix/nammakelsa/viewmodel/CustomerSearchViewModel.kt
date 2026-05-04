package com.mindmatrix.nammakelsa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.nammakelsa.data.WorkerRepository
import com.mindmatrix.nammakelsa.model.CustomerSearchWorker
import com.mindmatrix.nammakelsa.model.LaborSkill
import com.mindmatrix.nammakelsa.utils.AppResult
import com.mindmatrix.nammakelsa.utils.FirestorePaths
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class CustomerSearchViewModel(
    private val workerRepository: WorkerRepository = WorkerRepository()
) : ViewModel() {

    private val _selectedSkillFilter = MutableStateFlow("")
    val selectedSkillFilter: StateFlow<String> = _selectedSkillFilter.asStateFlow()

    private val _maxDistance = MutableStateFlow(5f)
    val maxDistance: StateFlow<Float> = _maxDistance.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _allWorkers = MutableStateFlow<List<CustomerSearchWorker>>(emptyList())

    val skillFilterOptions: List<String> = listOf(
        "Painter",
        "Plumber",
        "Gardener",
        "Tiler",
        "Electrician",
    )

    init {
        viewModelScope.launch {
            workerRepository.observeAvailableWorkers().collect { result ->
                when (result) {
                    is AppResult.Success -> {
                        val mappedWorkers = result.data.mapNotNull { data ->
                            val id = data["id"] as? String ?: return@mapNotNull null
                            val name = data[FirestorePaths.WorkerFields.DISPLAY_NAME] as? String ?: "Unknown"
                            
                            // Handle both Long and Double/Int properly in case Firestore sends different types
                            val rateNum = data[FirestorePaths.WorkerFields.DAILY_RATE_INR] as? Number
                            val rate = rateNum?.toInt() ?: 0
                            
                            val skillIds = data[FirestorePaths.WorkerFields.SKILL_IDS] as? List<*>
                            val skillLabel = skillIds?.firstOrNull()?.let {
                                LaborSkill.fromId(it as String)?.defaultLabel
                            } ?: "Other"
                            val phoneNumber = data[FirestorePaths.WorkerFields.PHONE_NUMBER] as? String ?: ""
                            
                            CustomerSearchWorker(
                                id = id,
                                name = name,
                                skill = skillLabel,
                                dailyRateInr = rate,
                                phoneNumber = phoneNumber,
                                distanceKm = 3, // Dummy distance for MVP until Location is implemented
                                isAvailable = true // Pre-filtered by observeAvailableWorkers
                            )
                        }
                        _allWorkers.value = mappedWorkers
                        _isLoading.value = false
                    }
                    is AppResult.Error -> {
                        _errorMessage.value = result.message
                        _isLoading.value = false
                    }
                }
            }
        }
    }

    val filteredWorkers: StateFlow<List<CustomerSearchWorker>> = combine(
        _allWorkers,
        _selectedSkillFilter,
        _maxDistance,
    ) { allWorkers, skillFilter, maxDist ->
        val maxKm = maxDist.roundToInt().coerceAtLeast(1)
        allWorkers.filter { worker ->
            skillMatches(worker.skill, skillFilter) &&
                worker.distanceKm <= maxKm
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun onSkillFilterSelected(label: String) {
        _selectedSkillFilter.value = label.trim()
    }

    fun onClearSkillFilter() {
        _selectedSkillFilter.value = ""
    }

    fun onMaxDistanceChange(value: Float) {
        _maxDistance.update { value.coerceIn(MIN_DISTANCE_KM, MAX_DISTANCE_KM) }
    }

    companion object {
        const val MIN_DISTANCE_KM: Float = 2f
        const val MAX_DISTANCE_KM: Float = 10f

        private fun skillMatches(workerSkill: String, filter: String): Boolean {
            if (filter.isBlank()) return true
            return workerSkill.equals(filter, ignoreCase = true)
        }
    }
}
