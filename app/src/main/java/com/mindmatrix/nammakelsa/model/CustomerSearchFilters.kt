package com.mindmatrix.nammakelsa.model

/**
 * Homeowner-side filters for the **Customer Search Engine** screen.
 *
 * **Skill filter:** Firestore can query **one** `array-contains` per disjunction; if the UI allows
 * multi-skill AND semantics, you need composite indexes or multiple queries. MVP uses **single**
 * skill selection from a ChipGroup (see [primarySkill]).
 *
 * **Distance filter:** interpreted as **kilometers** from [anchorLatitude] / [anchorLongitude].
 * Repository applies Haversine (or similar) client-side when coordinates exist; otherwise falls
 * back to city text match only.
 */
data class CustomerSearchFilters(
    /** Skill chip currently driving the Firestore `array-contains` query. */
    val primarySkill: LaborSkill?,
    /** Homeowner anchor point for distance filtering (GPS or saved home). */
    val anchorLatitude: Double?,
    val anchorLongitude: Double?,
    /** Max distance in kilometers; null means "no distance cap" (still city-only if no anchor). */
    val maxDistanceKm: Double?,
)
