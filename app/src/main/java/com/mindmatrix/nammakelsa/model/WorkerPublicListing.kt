package com.mindmatrix.nammakelsa.model

/**
 * **Denormalized card** combining profile + availability + gallery pointers for list/detail UIs.
 *
 * **Why this exists:** Firestore reads are billed per document; for the homeowner home feed you
 * often want one read per row. Repositories can:
 * - either store a flattened `workers_public` document updated by Cloud Functions, **or**
 * - for MVP, assemble this in memory from `profiles/{uid}` + `availability/{uid}` in the client.
 *
 * The ViewModel exposes `StateFlow<List<WorkerPublicListing>>` for Compose screens.
 */
data class WorkerPublicListing(
    val uid: String,
    val displayName: String,
    val profilePhotoUrl: String?,
    val skillIds: List<String>,
    val dailyRateInr: Int,
    val location: GeoLocation,
    val phoneNumber: String,
    val availableToday: Boolean,
    val gallery: WorkerWorkGallery,
)
