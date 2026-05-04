package com.mindmatrix.nammakelsa.model

/**
 * **Worker digital identity** — the public-facing professional profile stored in Firestore.
 *
 * This is the MVVM **Model** layer: pure Kotlin data with no Android or Firebase SDK types,
 * so ViewModels stay testable and repositories map Firestore snapshots ↔ these classes.
 *
 * **Privacy note:** [phoneNumber] is included because the MVP requires a direct dialer handoff.
 * Production apps often gate phone numbers behind an in-app "request contact" flow + consent logs.
 */
data class WorkerProfile(
    /** Firebase Auth UID — primary key for worker documents. */
    val uid: String,
    /** Display name shown to homeowners (may differ from Auth email). */
    val displayName: String,
    /**
     * HTTPS download URL for the profile photo in Firebase Storage.
     * Populated after upload completes (repository refreshes URL via metadata / download URL).
     */
    val profilePhotoUrl: String?,
    /** One or more trades the worker performs (multi-select chips in onboarding). */
    val skillIds: List<String>,
    /** Typical daily wage expectation in INR (integer keeps Firestore simple). */
    val dailyRateInr: Int,
    /** Where the worker operates / is discoverable from. */
    val location: GeoLocation,
    /**
     * E.164 or local-format number used only for `ACTION_DIAL` intents on the detail screen.
     * Sanitize in repository before persisting.
     */
    val phoneNumber: String,
    /** Epoch millis when the profile document was first created (optional analytics / sorting). */
    val createdAtEpochMillis: Long?,
    /** Epoch millis when the profile was last edited. */
    val updatedAtEpochMillis: Long?,
)
