package com.mindmatrix.nammakelsa.model

/**
 * **Real-time availability** for the "Available for Work Today" switch.
 *
 * **Firestore design:** keep this in a **small, dedicated document** (or embedded map) so the
 * homeowner query can filter on `availableToday == true` with minimal index complexity.
 *
 * **UX contract:** toggling the switch must optimistically update UI, then confirm via repository;
 * on failure, roll back [WorkerAvailabilityUiState] in the ViewModel (implemented in a later step).
 */
data class WorkerAvailability(
    val uid: String,
    /** When true, the worker should appear in the homeowner search results. */
    val availableToday: Boolean,
    /**
     * Server-side timestamp is ideal; for the model we carry epoch millis mapped from Firestore
     * [com.google.firebase.Timestamp] inside the repository layer.
     */
    val lastUpdatedEpochMillis: Long,
)
