package com.mindmatrix.nammakelsa.data

import com.mindmatrix.nammakelsa.utils.AppResult
import com.mindmatrix.nammakelsa.utils.FirestorePaths
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class WorkerRepository {
    private val firestore = Firebase.firestore
    private val workersCollection = firestore.collection(FirestorePaths.WORKERS_COLLECTION)

    suspend fun saveWorkerProfile(
        uid: String,
        displayName: String,
        skillIds: List<String>,
        dailyRateInr: Int,
        city: String,
        phoneNumber: String,
        availableToday: Boolean
    ): AppResult<Unit> {
        return try {
            val data = hashMapOf<String, Any>(
                FirestorePaths.WorkerFields.DISPLAY_NAME to displayName,
                FirestorePaths.WorkerFields.SKILL_IDS to skillIds,
                FirestorePaths.WorkerFields.DAILY_RATE_INR to dailyRateInr,
                FirestorePaths.WorkerFields.CITY to city,
                FirestorePaths.WorkerFields.PHONE_NUMBER to phoneNumber,
                FirestorePaths.WorkerFields.AVAILABLE_TODAY to availableToday,
                FirestorePaths.WorkerFields.UPDATED_AT_MS to System.currentTimeMillis()
            )
            workersCollection.document(uid).set(data, SetOptions.merge()).await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Failed to save profile", e)
        }
    }

    suspend fun getWorkerProfile(uid: String): AppResult<Map<String, Any>?> {
        return try {
            val doc = workersCollection.document(uid).get().await()
            AppResult.Success(doc.data)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Failed to fetch profile", e)
        }
    }

    fun observeAvailableWorkers(skillId: String? = null): Flow<AppResult<List<Map<String, Any>>>> = callbackFlow {
        var query = workersCollection.whereEqualTo(FirestorePaths.WorkerFields.AVAILABLE_TODAY, true)

        if (skillId != null) {
            query = query.whereArrayContains(FirestorePaths.WorkerFields.SKILL_IDS, skillId)
        }

        val listenerRegistration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(AppResult.Error(error.message ?: "Error listening to workers", error))
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val workers = snapshot.documents.mapNotNull { doc ->
                    doc.data?.apply { put("id", doc.id) }
                }
                trySend(AppResult.Success(workers))
            }
        }

        awaitClose {
            listenerRegistration.remove()
        }
    }

    suspend fun updateAvailability(uid: String, available: Boolean): AppResult<Unit> {
        return try {
            val updates = mapOf<String, Any>(
                FirestorePaths.WorkerFields.AVAILABLE_TODAY to available,
                FirestorePaths.WorkerFields.LAST_AVAILABILITY_UPDATE_MS to System.currentTimeMillis()
            )
            workersCollection.document(uid).update(updates).await()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Failed to update availability", e)
        }
    }

    suspend fun updateGalleryUrls(uid: String, urls: List<String>): AppResult<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>()
            if (urls.isNotEmpty()) updates[FirestorePaths.WorkerFields.GALLERY_URL_1] = urls[0]
            if (urls.size > 1) updates[FirestorePaths.WorkerFields.GALLERY_URL_2] = urls[1]
            if (urls.size > 2) updates[FirestorePaths.WorkerFields.GALLERY_URL_3] = urls[2]

            if (updates.isNotEmpty()) {
                workersCollection.document(uid).update(updates).await()
            }
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Failed to update gallery URLs", e)
        }
    }
}
