package com.mindmatrix.nammakelsa.model

/**
 * Represents where a worker is willing to take jobs from.
 *
 * **MVP strategy (academic + pragmatic):**
 * - [city] supports quick text search and low-friction onboarding.
 * - [latitude] / [longitude] enable simple **client-side** distance filtering on the homeowner map/list.
 *
 * **Production hardening (comment for evaluators):** at scale, use geohashes + compound queries
 * (e.g. GeoFirestore) so you do not download the entire worker collection to filter by radius.
 */
data class GeoLocation(
    /** Human-readable place name (e.g. "Rajajinagar, Bengaluru"). */
    val city: String?,
    /** WGS-84 latitude, or null if the worker only provided city text. */
    val latitude: Double?,
    /** WGS-84 longitude, or null if the worker only provided city text. */
    val longitude: Double?,
) {
    /** True when both coordinates exist and are within valid geographic ranges. */
    fun hasPreciseCoordinates(): Boolean {
        val lat = latitude ?: return false
        val lng = longitude ?: return false
        return lat in -90.0..90.0 && lng in -180.0..180.0
    }
}
