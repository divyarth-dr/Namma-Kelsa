package com.mindmatrix.nammakelsa.model

/**
 * Exactly **three** recent work photos (MVP product rule).
 *
 * **Why a fixed triple instead of a list?**
 * - Enforces the business rule at the type level (repository validates count on write).
 * - Simplifies Compose grid layout and academic rubrics that ask for "exactly 3 slots".
 *
 * Empty strings mean "slot not filled yet" during onboarding; repository should block publish
 * until all three uploads succeed **or** product relaxes the rule (keep comments if that changes).
 */
data class WorkerWorkGallery(
    val uid: String,
    val photoUrl1: String?,
    val photoUrl2: String?,
    val photoUrl3: String?,
) {
    /** Ordered list for UI loops; filters null / blank entries. */
    fun nonEmptyUrls(): List<String> =
        listOfNotNull(photoUrl1, photoUrl2, photoUrl3).filter { it.isNotBlank() }

    /** True when all three Firebase Storage download URLs are present. */
    fun isComplete(): Boolean = nonEmptyUrls().size == REQUIRED_COUNT

    companion object {
        const val REQUIRED_COUNT: Int = 3
    }
}
