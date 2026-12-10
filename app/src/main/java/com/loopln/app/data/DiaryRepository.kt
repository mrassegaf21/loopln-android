package com.loopln.app.data

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

sealed interface UploadStatus {
    data object Idle : UploadStatus
    data class Uploading(val message: String = "Mengunggah foto terbaru ke Recap...") : UploadStatus
    data object Success : UploadStatus
    data class Error(val message: String) : UploadStatus
}

object DiaryRepository {
    private const val TAG = "DiaryRepository"
    private const val SYNC_PREFS = "loopln_diary_sync"
    private const val KEY_SYNCED_FILES = "synced_files"
    private const val PREFIX_FILE_TO_PHOTO = "file_photo_"
    private const val PREFIX_PHOTO_TO_FILE = "photo_file_"

    private val syncMutex = Mutex()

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
                .orderBy("createdAt", Query.Direction.ASCENDING)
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
        caption: String = "",
        context: Context? = null,
        statusMessage: String = "Mengunggah foto terbaru ke Recap..."
    ): Result<DiaryPhoto> {
        _uploadStatus.value = UploadStatus.Uploading(statusMessage)
        return runCatching {
            val user = FirebaseClient.ensureAnonymousAuth().getOrThrow()
            val photoId = UUID.randomUUID().toString()
            val createdAt = file.lastModified().takeIf { it > 0L } ?: System.currentTimeMillis()
            val localDate = Instant.ofEpochMilli(createdAt)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            val dateKey = localDate.toString()

            val cloudinaryResult = CloudinaryUploader.uploadImage(file)

            val photo = DiaryPhoto(
                id = photoId,
                groupId = groupId,
                authorUid = user.uid,
                authorName = authorName.ifBlank { "Teman" },
                imageUrl = cloudinaryResult.secureUrl,
                storagePath = cloudinaryResult.publicId,
                caption = caption.trim(),
                createdAt = createdAt,
                dateKey = dateKey
            )

            diaryCollection(groupId).document(photoId).set(photo).await()
            context?.let { markFileSynced(it, file.name, photoId) }
            photo
        }.onSuccess {
            _uploadStatus.value = UploadStatus.Success
        }.onFailure { e ->
            Log.w(TAG, "Failed uploading diary photo", e)
            _uploadStatus.value = UploadStatus.Error(
                e.localizedMessage ?: "Gagal mengunggah foto"
            )
        }
    }

    suspend fun syncPendingLocalPhotos(
        context: Context,
        authorName: String,
        groupId: String = FirebaseClient.DEFAULT_GROUP_ID
    ) {
        syncMutex.withLock {
            withContext(Dispatchers.IO) {
                val appContext = context.applicationContext
                val dir = File(appContext.filesDir, "loopln_photos")
                if (!dir.exists() || !dir.isDirectory) return@withContext

                val localFiles = dir.listFiles { f ->
                    f.isFile && f.extension.equals("jpg", ignoreCase = true) && f.length() > 0L
                }?.sortedBy { it.lastModified() }.orEmpty()

                if (localFiles.isEmpty()) return@withContext

                val syncedNames = getSyncedFileNames(appContext)
                val candidates = localFiles.filter { it.name !in syncedNames }
                if (candidates.isEmpty()) return@withContext

                val authResult = FirebaseClient.ensureAnonymousAuth()
                if (authResult.isFailure) return@withContext

                val existingDocsByCreatedAt = runCatching {
                    diaryCollection(groupId).get().await().documents.mapNotNull { doc ->
                        val createdAt = doc.getLong("createdAt") ?: return@mapNotNull null
                        createdAt to doc.id
                    }.toMap()
                }.getOrElse { emptyMap() }

                val toUpload = mutableListOf<File>()
                for (file in candidates) {
                    val createdAt = file.lastModified()
                    val matchedPhotoId = existingDocsByCreatedAt[createdAt]
                    if (createdAt > 0L && matchedPhotoId != null) {
                        markFileSynced(appContext, file.name, matchedPhotoId)
                    } else {
                        toUpload.add(file)
                    }
                }

                if (toUpload.isEmpty()) return@withContext

                toUpload.forEachIndexed { index, file ->
                    val result = uploadPhoto(
                        file = file,
                        authorName = authorName,
                        groupId = groupId,
                        context = appContext,
                        statusMessage = "Menyinkronkan foto sebelumnya (${index + 1}/${toUpload.size})..."
                    )
                    if (result.isFailure) {
                        return@withContext
                    }
                }
            }
        }
    }

    suspend fun deletePhoto(
        photo: DiaryPhoto,
        context: Context? = null
    ): Result<Unit> = runCatching {
        FirebaseClient.ensureAnonymousAuth().getOrThrow()
        diaryCollection(photo.groupId).document(photo.id).delete().await()
        context?.let { ctx ->
            deleteMatchingLocalFiles(ctx.applicationContext, photo)
        }
        Unit
    }

    suspend fun deleteLocalAndRemotePhoto(
        context: Context,
        file: File,
        groupId: String = FirebaseClient.DEFAULT_GROUP_ID
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val appContext = context.applicationContext
            val fileName = file.name
            val createdAt = file.lastModified()
            val mappedPhotoId = getPhotoIdForFile(appContext, fileName)

            if (file.exists()) {
                file.delete()
            }
            removeSyncMapping(appContext, fileName = fileName, photoId = mappedPhotoId)
            withContext(Dispatchers.Main) {
                LocalPhotoStore.refresh(appContext)
            }

            val user = FirebaseClient.ensureAnonymousAuth().getOrNull() ?: return@runCatching
            if (!mappedPhotoId.isNullOrBlank()) {
                runCatching {
                    diaryCollection(groupId).document(mappedPhotoId).delete().await()
                }
            } else if (createdAt > 0L) {
                val snap = diaryCollection(groupId)
                    .whereEqualTo("createdAt", createdAt)
                    .get()
                    .await()
                snap.documents.forEach { doc ->
                    if (doc.getString("authorUid") == user.uid) {
                        doc.reference.delete().await()
                    }
                }
            }
        }
    }

    private fun deleteMatchingLocalFiles(context: Context, photo: DiaryPhoto) {
        val dir = File(context.filesDir, "loopln_photos")
        val prefs = context.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
        val mappedFileName = prefs.getString("$PREFIX_PHOTO_TO_FILE${photo.id}", null)

        var deletedAny = false
        if (!mappedFileName.isNullOrBlank()) {
            val mappedFile = File(dir, mappedFileName)
            if (mappedFile.exists() && mappedFile.delete()) {
                deletedAny = true
            }
            removeSyncMapping(context, fileName = mappedFileName, photoId = photo.id)
        }

        if (dir.exists() && dir.isDirectory && photo.createdAt > 0L) {
            dir.listFiles { f ->
                f.isFile && f.extension.equals("jpg", ignoreCase = true) && f.lastModified() == photo.createdAt
            }?.forEach { matchingFile ->
                val name = matchingFile.name
                if (matchingFile.delete()) {
                    deletedAny = true
                }
                removeSyncMapping(context, fileName = name, photoId = photo.id)
            }
        }

        if (deletedAny) {
            LocalPhotoStore.refresh(context)
        }
    }

    private fun getSyncedFileNames(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_SYNCED_FILES, emptySet()).orEmpty()
    }

    private fun getPhotoIdForFile(context: Context, fileName: String): String? {
        val prefs = context.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
        return prefs.getString("$PREFIX_FILE_TO_PHOTO$fileName", null)
    }

    private fun markFileSynced(context: Context, fileName: String, photoId: String) {
        val prefs = context.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
        val updated = prefs.getStringSet(KEY_SYNCED_FILES, emptySet()).orEmpty().toMutableSet()
        updated.add(fileName)
        prefs.edit()
            .putStringSet(KEY_SYNCED_FILES, updated)
            .putString("$PREFIX_FILE_TO_PHOTO$fileName", photoId)
            .putString("$PREFIX_PHOTO_TO_FILE$photoId", fileName)
            .apply()
    }

    private fun removeSyncMapping(context: Context, fileName: String?, photoId: String?) {
        val prefs = context.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        if (!fileName.isNullOrBlank()) {
            val updated = prefs.getStringSet(KEY_SYNCED_FILES, emptySet()).orEmpty().toMutableSet()
            updated.remove(fileName)
            editor.putStringSet(KEY_SYNCED_FILES, updated)
            editor.remove("$PREFIX_FILE_TO_PHOTO$fileName")
        }
        if (!photoId.isNullOrBlank()) {
            editor.remove("$PREFIX_PHOTO_TO_FILE$photoId")
        }
        editor.apply()
    }
}
