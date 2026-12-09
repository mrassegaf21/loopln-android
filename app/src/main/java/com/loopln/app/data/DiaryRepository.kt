package com.loopln.app.data

import android.net.Uri
import android.util.Log
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

sealed interface UploadStatus {
    data object Idle : UploadStatus
    data object Uploading : UploadStatus
    data object Success : UploadStatus
    data class Error(val message: String) : UploadStatus
}

object DiaryRepository {
    private const val TAG = "DiaryRepository"

    private val _uploadStatus = MutableStateFlow<UploadStatus>(UploadStatus.Idle)
    val uploadStatus: StateFlow<UploadStatus> = _uploadStatus.asStateFlow()

    private fun diaryCollection(groupId: String) =
        FirebaseClient.firestore
            .collection("groups")
            .document(groupId)
            .collection("diary")

    fun observePhotos(groupId: String = FirebaseClient.DEFAULT_GROUP_ID): Flow<Result<List<DiaryPhoto>>> =
        callbackFlow {
            val authResult = FirebaseClient.ensureAnonymousAuth()
            if (authResult.isFailure) {
                val err = authResult.exceptionOrNull() ?: IllegalStateException("Auth failed")
                Log.w(TAG, "Anonymous auth failed before observing diary", err)
                trySend(Result.failure(err))
                close()
                return@callbackFlow
            }

            val registration = diaryCollection(groupId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Firestore diary listener failed", error)
                        trySend(Result.failure(error))
                        return@addSnapshotListener
                    }

                    val photos = snapshot?.documents?.mapNotNull { doc ->
                        doc.toObject(DiaryPhoto::class.java)?.let { item ->
                            if (item.id.isBlank()) item.copy(id = doc.id) else item
                        }
                    }.orEmpty()

                    trySend(Result.success(photos))
                }

            awaitClose { registration.remove() }
        }

    suspend fun uploadPhoto(
        file: File,
        authorName: String,
        groupId: String = FirebaseClient.DEFAULT_GROUP_ID,
        caption: String = ""
    ): Result<DiaryPhoto> {
        _uploadStatus.value = UploadStatus.Uploading
        return runCatching {
            val user = FirebaseClient.ensureAnonymousAuth().getOrThrow()
            val photoId = UUID.randomUUID().toString()
            val createdAt = file.lastModified().takeIf { it > 0L } ?: System.currentTimeMillis()
            val localDate = Instant.ofEpochMilli(createdAt)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            val dateKey = localDate.toString()
            val storagePath = "groups/$groupId/diary/$photoId.jpg"

            val ref = FirebaseClient.storage.reference.child(storagePath)
            ref.putFile(Uri.fromFile(file)).await()
            val downloadUrl = ref.downloadUrl.await().toString()

            val photo = DiaryPhoto(
                id = photoId,
                groupId = groupId,
                authorUid = user.uid,
                authorName = authorName.ifBlank { "Teman" },
                imageUrl = downloadUrl,
                storagePath = storagePath,
                caption = caption.trim(),
                createdAt = createdAt,
                dateKey = dateKey
            )

            diaryCollection(groupId).document(photoId).set(photo).await()
            photo
        }.onSuccess {
            _uploadStatus.value = UploadStatus.Success
        }.onFailure { e ->
            Log.w(TAG, "Failed uploading diary photo to Firebase", e)
            _uploadStatus.value = UploadStatus.Error(
                e.localizedMessage ?: "Gagal mengunggah foto ke Firebase"
            )
        }
    }

    suspend fun deletePhoto(photo: DiaryPhoto): Result<Unit> = runCatching {
        FirebaseClient.ensureAnonymousAuth().getOrThrow()
        if (photo.storagePath.isNotBlank()) {
            runCatching {
                FirebaseClient.storage.reference.child(photo.storagePath).delete().await()
            }
        }
        diaryCollection(photo.groupId).document(photo.id).delete().await()
        Unit
    }
}
