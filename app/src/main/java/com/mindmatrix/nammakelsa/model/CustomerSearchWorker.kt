package com.mindmatrix.nammakelsa.model

/**
 * Lightweight row model for the **homeowner search** list (Phase 3 dummy data; later mapped from Firestore).
 *
 * [skill] is a display string aligned with filter chips (e.g. "Painter") — not the full [LaborSkill] enum
 * so the search layer can stay decoupled from onboarding until repositories converge on one vocabulary.
 */
data class CustomerSearchWorker(
    val id: String,
    val name: String,
    val skill: String,
    val dailyRateInr: Int,
    /** Contact phone number. */
    val phoneNumber: String = "",
    /** Straight-line / routing distance in whole kilometers (dummy MVP). */
    val distanceKm: Int,
    /** Only workers with `true` appear in the homeowner list (mirrors future `availableToday`). */
    val isAvailable: Boolean,
)
