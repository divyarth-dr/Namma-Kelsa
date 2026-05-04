package com.mindmatrix.nammakelsa.utils

/**
 * Firebase Storage object paths for uploads/downloads.
 *
 * **Convention:** `workers/{uid}/...` keeps Storage Security Rules aligned with Firestore `workers`.
 */
object StoragePaths {

    fun workerProfilePhoto(uid: String): String = "workers/$uid/profile/profile.jpg"

    fun workerGalleryPhoto(uid: String, slotIndex1Based: Int): String {
        require(slotIndex1Based in 1..3) { "Gallery slot must be 1..3" }
        return "workers/$uid/gallery/slot_$slotIndex1Based.jpg"
    }
}
