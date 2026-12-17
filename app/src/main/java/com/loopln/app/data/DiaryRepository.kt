package com.loopln.app.data

import android.content.Context
import android.util.Log
import androidx.core.content.edit
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.time.Duration.Companion.seconds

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
    private const val MAX_CONCURRENT_SYNC_UPLOADS = 3

    private val syncMutex = Mutex()
    private val prefsLock = Any()
    private val statusLock = Any()
    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var statusResetJob: Job? = null
    private val fileMutexes = ConcurrentHashMap<String, Mutex>()
    private val inFlightFiles = ConcurrentHashMap.newKeySet<String>()

    private val _uploadStatus = MutableStateFlow<UploadStatus>(UploadStatus.Idle)
    val uploadStatus: StateFlow<UploadStatus> = _uploadStatus.asStateFlow()

    private fun setUploadStatus(status: UploadStatus) {
        synchronized(statusLock) {
            statusResetJob?.cancel()
            statusResetJob = null
            _uploadStatus.value = status
            if (status is UploadStatus.Success) {
                statusResetJob = repoScope.launch {
                    delay(3.seconds)
                    synchronized(statusLock) {
                        if (_uploadStatus.value === UploadStatus.Success) {
                            _uploadStatus.value = UploadStatus.Idle
                        }
                    }
                }
            }
        }
    }

    fun notifyPreparingUpload(message: String = "Menyiapkan & mengunggah foto ke Recap...") {
        synchronized(statusLock) {
            if (_uploadStatus.value !is UploadStatus.Uploading) {
                setUploadStatus(UploadStatus.Uploading(message))
            }
        }
    }

    fun notifyUploadError(message: String) {
        setUploadStatus(UploadStatus.Error(message))
    }

    private fun diaryCollection(groupId: String) =
        FirebaseClient.firestore
            .collection("groups")
            .document(groupId)
            .collection("diary")

    private fun mutexForFile(fileName: String): Mutex =
        fileMutexes.getOrPut(fileName) { Mutex() }

    private fun deterministicPhotoId(authorUid: String, fileName: String): String =
        UUID.nameUUIDFromBytes("$authorUid:$fileName".toByteArray(Charsets.UTF_8)).toString()

    fun observePhotos(groupId: String = ""): Flow<Result<List<DiaryPhoto>>> =
        callbackFlow {
            val authResult = FirebaseClient.ensureAnonymousAuth()
            if (authResult.isFailure) {
                val err = authResult.exceptionOrNull() ?: IllegalStateException("Auth failed")
                Log.w(TAG, "Anonymous auth failed before observing diary", err)
                trySend(Result.failure(err))
                close()
                return@callbackFlow
            }

            val effectiveGroupId = groupId.ifBlank { authResult.getOrThrow().uid }
            val registration = diaryCollection(effectiveGroupId)
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Firestore diary listener failed", error)
                        trySend(Result.failure(error))
                        return@addSnapshotListener
                    }

                    val rawPhotos = snapshot?.documents?.mapNotNull { doc ->
                        doc.toObject(DiaryPhoto::class.java)?.let { item ->
                            if (item.id.isBlank()) item.copy(id = doc.id) else item
                        }
                    }.orEmpty()

                    val photos = rawPhotos.distinctBy { item ->
                        if (item.createdAt > 0L && item.authorUid.isNotBlank()) {
                            "${item.authorUid}_${item.createdAt}"
                        } else {
                            item.id
                        }
                    }

                    trySend(Result.success(photos))
                }

            awaitClose { registration.remove() }
        }

    suspend fun uploadPhoto(
        file: File,
        authorName: String,
        groupId: String = "",
        caption: String = "",
        context: Context? = null,
        statusMessage: String = "Mengunggah foto terbaru ke Recap..."
    ): Result<DiaryPhoto> {
        setUploadStatus(UploadStatus.Uploading(statusMessage))
        return uploadPhotoInternal(
            file = file,
            authorName = authorName,
            groupId = groupId,
            caption = caption,
            context = context
        ).onSuccess {
            setUploadStatus(UploadStatus.Success)
        }.onFailure { e ->
            Log.w(TAG, "Failed uploading diary photo", e)
            setUploadStatus(
                UploadStatus.Error(
                    e.localizedMessage ?: "Gagal mengunggah foto"
                )
            )
        }
    }

    private suspend fun uploadPhotoInternal(
        file: File,
        authorName: String,
        groupId: String,
        caption: String,
        context: Context?
    ): Result<DiaryPhoto> {
        val appContext = context?.applicationContext
        val fileName = file.name
        inFlightFiles.add(fileName)
        return try {
            mutexForFile(fileName).withLock {
                runCatching {
                    val user = FirebaseClient.ensureAnonymousAuth().getOrThrow()
                    val effectiveGroupId = groupId.ifBlank { user.uid }

                    if (appContext != null && isFileSynced(appContext, fileName)) {
                        val existingId = getPhotoIdForFile(appContext, fileName)
                        if (!existingId.isNullOrBlank()) {
                            val existingSnap = diaryCollection(effectiveGroupId).document(existingId).get().await()
                            existingSnap.toObject(DiaryPhoto::class.java)?.let { existingPhoto ->
                                return@runCatching if (existingPhoto.id.isBlank()) {
                                    existingPhoto.copy(id = existingSnap.id)
                                } else {
                                    existingPhoto
                                }
                            }
                        }
                    }

                    val photoId = deterministicPhotoId(user.uid, fileName)
                    val deterministicSnap = diaryCollection(effectiveGroupId).document(photoId).get().await()
                    if (deterministicSnap.exists()) {
                        val existingPhoto = deterministicSnap.toObject(DiaryPhoto::class.java)?.let { item ->
                            if (item.id.isBlank()) item.copy(id = deterministicSnap.id) else item
                        }
                        if (existingPhoto != null) {
                            appContext?.let { markFileSynced(it, fileName, photoId) }
                            return@runCatching existingPhoto
                        }
                    }

                    val createdAt = file.lastModified().takeIf { it > 0L } ?: System.currentTimeMillis()
                    val localDate = Instant.ofEpochMilli(createdAt)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                    val dateKey = localDate.toString()

                    val cloudinaryResult = CloudinaryUploader.uploadImage(file)

                    val photo = DiaryPhoto(
                        id = photoId,
                        groupId = effectiveGroupId,
                        authorUid = user.uid,
                        authorName = authorName.trim().ifBlank { "Teman" }.take(50),
                        imageUrl = cloudinaryResult.secureUrl,
                        storagePath = cloudinaryResult.publicId.take(200),
                        caption = caption.trim().take(300),
                        createdAt = createdAt,
                        dateKey = dateKey
                    )

                    diaryCollection(effectiveGroupId).document(photoId).set(photo).await()
                    appContext?.let { markFileSynced(it, fileName, photoId) }
                    photo
                }
            }
        } finally {
            inFlightFiles.remove(fileName)
        }
    }

    suspend fun syncPendingLocalPhotos(
        context: Context,
        authorName: String,
        groupId: String = ""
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
                val candidates = localFiles.filter { f ->
                    f.name !in syncedNames && f.name !in inFlightFiles
                }
                if (candidates.isEmpty()) return@withContext

                setUploadStatus(
                    UploadStatus.Uploading("Memeriksa & menyinkronkan ${candidates.size} foto...")
                )

                val authResult = FirebaseClient.ensureAnonymousAuth()
                val user = authResult.getOrNull()
                if (user == null) {
                    val err = authResult.exceptionOrNull()
                    setUploadStatus(
                        UploadStatus.Error(
                            err?.localizedMessage ?: "Koneksi belum siap untuk menyinkronkan foto"
                        )
                    )
                    return@withContext
                }

                val effectiveGroupId = groupId.ifBlank { user.uid }
                val existingDocsByCreatedAt = runCatching {
                    diaryCollection(effectiveGroupId)
                        .whereEqualTo("authorUid", user.uid)
                        .get()
                        .await()
                        .documents.mapNotNull { doc ->
                            val createdAt = doc.getLong("createdAt") ?: return@mapNotNull null
                            createdAt to doc.id
                        }.toMap()
                }.getOrElse { emptyMap() }

                val toUpload = mutableListOf<File>()
                for (file in candidates) {
                    if (file.name in inFlightFiles || isFileSynced(appContext, file.name)) continue
                    val createdAt = file.lastModified()
                    val matchedPhotoId = existingDocsByCreatedAt[createdAt]
                    if (createdAt > 0L && matchedPhotoId != null) {
                        markFileSynced(appContext, file.name, matchedPhotoId)
                    } else {
                        toUpload.add(file)
                    }
                }

                if (toUpload.isEmpty()) {
                    if (inFlightFiles.isEmpty()) {
                        setUploadStatus(UploadStatus.Idle)
                    }
                    return@withContext
                }

                val total = toUpload.size
                val completedCount = AtomicInteger(0)
                val firstFailure = AtomicReference<Throwable?>(null)
                val semaphore = Semaphore(MAX_CONCURRENT_SYNC_UPLOADS)

                setUploadStatus(UploadStatus.Uploading("Menyinkronkan foto (0/$total)..."))

                coroutineScope {
                    toUpload.map { file ->
                        async {
                            semaphore.withPermit {
                                val res = uploadPhotoInternal(
                                    file = file,
                                    authorName = authorName,
                                    groupId = effectiveGroupId,
                                    caption = "",
                                    context = appContext
                                )
                                res.onSuccess {
                                    val done = completedCount.incrementAndGet()
                                    setUploadStatus(
                                        UploadStatus.Uploading("Menyinkronkan foto ($done/$total)...")
                                    )
                                }.onFailure { err ->
                                    Log.w(TAG, "Failed syncing local photo ${file.name}", err)
                                    firstFailure.compareAndSet(null, err)
                                }
                            }
                        }
                    }.awaitAll()
                }

                val err = firstFailure.get()
                if (err == null) {
                    setUploadStatus(UploadStatus.Success)
                } else {
                    setUploadStatus(
                        UploadStatus.Error(
                            err.localizedMessage ?: "Gagal menyinkronkan beberapa foto"
                        )
                    )
                }
            }
        }
    }

    suspend fun deletePhoto(
        photo: DiaryPhoto,
        context: Context? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val user = FirebaseClient.ensureAnonymousAuth().getOrThrow()
            val effectiveGroupId = user.uid
            diaryCollection(effectiveGroupId).document(photo.id).delete().await()

            if (photo.createdAt > 0L && photo.authorUid == user.uid) {
                runCatching {
                    val dupes = diaryCollection(effectiveGroupId)
                        .whereEqualTo("createdAt", photo.createdAt)
                        .get()
                        .await()
                    dupes.documents.forEach { doc ->
                        if (doc.id != photo.id && doc.getString("authorUid") == user.uid) {
                            doc.reference.delete().await()
                        }
                    }
                }
            }

            if (context != null) {
                deleteMatchingLocalFiles(context.applicationContext, photo)
            }
        }
    }

    suspend fun deleteLocalAndRemotePhoto(
        context: Context,
        file: File,
        groupId: String = ""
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
            val effectiveGroupId = groupId.ifBlank { user.uid }
            if (!mappedPhotoId.isNullOrBlank()) {
                runCatching {
                    diaryCollection(effectiveGroupId).document(mappedPhotoId).delete().await()
                }
            }
            if (createdAt > 0L) {
                runCatching {
                    val snap = diaryCollection(effectiveGroupId)
                        .whereEqualTo("createdAt", createdAt)
                        .get()
                        .await()
                    snap.documents.forEach { doc ->
                        if (doc.id != mappedPhotoId && doc.getString("authorUid") == user.uid) {
                            doc.reference.delete().await()
                        }
                    }
                }
            }
        }
    }

    private fun deleteMatchingLocalFiles(context: Context, photo: DiaryPhoto) {
        val dir = File(context.filesDir, "loopln_photos")
        val mappedFileName = synchronized(prefsLock) {
            val prefs = context.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
            prefs.getString("$PREFIX_PHOTO_TO_FILE${photo.id}", null)
        }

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

    private fun getSyncedFileNames(context: Context): Set<String> = synchronized(prefsLock) {
        val prefs = context.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
        HashSet(prefs.getStringSet(KEY_SYNCED_FILES, emptySet()).orEmpty())
    }

    private fun isFileSynced(context: Context, fileName: String): Boolean =
        fileName in getSyncedFileNames(context)

    private fun getPhotoIdForFile(context: Context, fileName: String): String? = synchronized(prefsLock) {
        val prefs = context.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
        prefs.getString("$PREFIX_FILE_TO_PHOTO$fileName", null)
    }

    private fun markFileSynced(context: Context, fileName: String, photoId: String) {
        synchronized(prefsLock) {
            val prefs = context.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
            val updated = HashSet(prefs.getStringSet(KEY_SYNCED_FILES, emptySet()).orEmpty())
            updated.add(fileName)
            prefs.edit(commit = true) {
                putStringSet(KEY_SYNCED_FILES, updated)
                putString("$PREFIX_FILE_TO_PHOTO$fileName", photoId)
                putString("$PREFIX_PHOTO_TO_FILE$photoId", fileName)
            }
        }
    }

    private fun removeSyncMapping(context: Context, fileName: String?, photoId: String?) {
        synchronized(prefsLock) {
            val prefs = context.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
            prefs.edit(commit = true) {
                if (!fileName.isNullOrBlank()) {
                    val updated = HashSet(prefs.getStringSet(KEY_SYNCED_FILES, emptySet()).orEmpty())
                    updated.remove(fileName)
                    putStringSet(KEY_SYNCED_FILES, updated)
                    remove("$PREFIX_FILE_TO_PHOTO$fileName")
                }
                if (!photoId.isNullOrBlank()) {
                    remove("$PREFIX_PHOTO_TO_FILE$photoId")
                }
            }
        }
    }
}
