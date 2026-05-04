package com.mindmatrix.nammakelsa.utils

/**
 * Centralized **Firestore collection + field names** for the whole app.
 *
 * **Academic rationale:** magic strings scattered across ViewModels cause typos that compile
 * but fail at runtime; a single object makes refactors grep-friendly and documents the schema.
 *
 * **Security reminder:** client-side paths are not security — always mirror rules in
 * `firestore.rules` on the Firebase console before production.
 */
object FirestorePaths {

    /** Top-level collection for worker identity + rates + skills (MVP single doc per uid). */
    const val WORKERS_COLLECTION: String = "workers"

    /** Document ID = Firebase Auth uid. */
    fun workerDocument(uid: String): String = uid

    /**
     * Field names inside each worker document (flat map for MVP simplicity).
     * Nested maps are fine later; flat fields keep index setup easier for semester timelines.
     */
    object WorkerFields {
        const val DISPLAY_NAME: String = "displayName"
        const val PROFILE_PHOTO_URL: String = "profilePhotoUrl"
        const val SKILL_IDS: String = "skillIds"
        const val DAILY_RATE_INR: String = "dailyRateInr"
        const val CITY: String = "city"
        const val LATITUDE: String = "latitude"
        const val LONGITUDE: String = "longitude"
        const val PHONE_NUMBER: String = "phoneNumber"
        const val AVAILABLE_TODAY: String = "availableToday"
        const val LAST_AVAILABILITY_UPDATE_MS: String = "lastAvailabilityUpdateMs"
        const val GALLERY_URL_1: String = "galleryUrl1"
        const val GALLERY_URL_2: String = "galleryUrl2"
        const val GALLERY_URL_3: String = "galleryUrl3"
        const val CREATED_AT_MS: String = "createdAtMs"
        const val UPDATED_AT_MS: String = "updatedAtMs"
    }
}
