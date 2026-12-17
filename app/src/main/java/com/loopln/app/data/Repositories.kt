package com.loopln.app.data

import android.util.Log
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class InMemoryRepository<T>(
    initial: List<T>,
    private val getId: (T) -> String,
    private val withId: (T, String) -> T
) {
    private val _items = MutableStateFlow(initial)
    val items: StateFlow<List<T>> = _items.asStateFlow()

    fun save(item: T) {
        _items.update { list ->
            if (getId(item).isBlank()) list + withId(item, UUID.randomUUID().toString())
            else list.map { if (getId(it) == getId(item)) item else it }
        }
    }

    fun delete(id: String) {
        _items.update { list -> list.filterNot { getId(it) == id } }
    }
}

object ActivityRepository {
    private const val TAG = "ActivityRepository"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _items = MutableStateFlow<List<Hangout>>(emptyList())
    val items: StateFlow<List<Hangout>> = _items.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    @Volatile
    private var started = false
    private var activeGroupId = ""
    private var registration: ListenerRegistration? = null

    private fun hangoutsCollection(groupId: String) =
        FirebaseClient.firestore
            .collection("groups")
            .document(groupId)
            .collection("hangouts")

    fun startObserving(
        groupId: String = "",
        forceRestart: Boolean = false
    ) {
        val resolvedGroupId = groupId.ifBlank { FirebaseClient.auth.currentUser?.uid.orEmpty() }
        if (started && !forceRestart && activeGroupId == resolvedGroupId && registration != null) return
        started = true
        activeGroupId = resolvedGroupId
        _isLoading.value = true
        _errorMessage.value = null

        scope.launch {
            val authResult = FirebaseClient.ensureAnonymousAuth()
            if (authResult.isFailure) {
                val err = authResult.exceptionOrNull()
                Log.w(TAG, "Anonymous auth failed before observing hangouts", err)
                _isLoading.value = false
                _errorMessage.value = err?.localizedMessage ?: "Gagal terhubung ke Firebase"
                started = false
                return@launch
            }

            val effectiveGroupId = resolvedGroupId.ifBlank { authResult.getOrThrow().uid }
            activeGroupId = effectiveGroupId
            registration?.remove()
            registration = hangoutsCollection(effectiveGroupId)
                .orderBy("dateMillis", Query.Direction.ASCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Firestore hangouts listener failed", error)
                        _isLoading.value = false
                        _errorMessage.value = error.localizedMessage
                            ?: "Gagal memuat rencana hangout"
                        return@addSnapshotListener
                    }

                    val hangouts = snapshot?.documents?.mapNotNull { doc ->
                        doc.toObject(Hangout::class.java)?.let { item ->
                            if (item.id.isBlank()) item.copy(id = doc.id) else item
                        }
                    }.orEmpty()

                    _items.value = hangouts
                    _isLoading.value = false
                    _errorMessage.value = null
                }
        }
    }

    suspend fun save(item: Hangout): Result<Hangout> = runCatching {
        val user = FirebaseClient.ensureAnonymousAuth().getOrThrow()
        val groupId = user.uid
        val isNew = item.id.isBlank()

        if (isNew) {
            val id = UUID.randomUUID().toString()
            val newHangout = Hangout(
                id = id,
                groupId = groupId,
                authorUid = user.uid,
                title = item.title.trim().take(60),
                dateMillis = item.dateMillis,
                time = item.time.trim().take(10),
                location = item.location.trim().take(60),
                participantIds = item.participantIds
                    .map { it.trim().take(50) }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .take(25),
                createdAt = System.currentTimeMillis()
            )
            hangoutsCollection(groupId).document(id).set(newHangout).await()
            startObserving(groupId)
            newHangout
        } else {
            val updates = mapOf(
                "title" to item.title.trim().take(60),
                "dateMillis" to item.dateMillis,
                "time" to item.time.trim().take(10),
                "location" to item.location.trim().take(60),
                "participantIds" to item.participantIds
                    .map { it.trim().take(50) }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .take(25)
            )
            hangoutsCollection(groupId).document(item.id).update(updates).await()
            startObserving(groupId)
            item
        }
    }

    suspend fun delete(
        id: String,
        groupId: String = ""
    ): Result<Unit> = runCatching {
        val user = FirebaseClient.ensureAnonymousAuth().getOrThrow()
        val effectiveGroupId = groupId.ifBlank { user.uid }
        hangoutsCollection(effectiveGroupId).document(id).delete().await()
    }
}

object WishlistRepository {
    private const val TAG = "WishlistRepository"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _items = MutableStateFlow<List<WishItem>>(emptyList())
    val items: StateFlow<List<WishItem>> = _items.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    @Volatile
    private var started = false
    private var activeGroupId = ""
    private var registration: ListenerRegistration? = null

    private fun wishlistCollection(groupId: String) =
        FirebaseClient.firestore
            .collection("groups")
            .document(groupId)
            .collection("wishlist")

    fun startObserving(
        groupId: String = "",
        forceRestart: Boolean = false
    ) {
        val resolvedGroupId = groupId.ifBlank { FirebaseClient.auth.currentUser?.uid.orEmpty() }
        if (started && !forceRestart && activeGroupId == resolvedGroupId && registration != null) return
        started = true
        activeGroupId = resolvedGroupId
        _isLoading.value = true
        _errorMessage.value = null

        scope.launch {
            val authResult = FirebaseClient.ensureAnonymousAuth()
            if (authResult.isFailure) {
                val err = authResult.exceptionOrNull()
                Log.w(TAG, "Anonymous auth failed before observing wishlist", err)
                _isLoading.value = false
                _errorMessage.value = err?.localizedMessage ?: "Gagal terhubung ke Firebase"
                started = false
                return@launch
            }

            val effectiveGroupId = resolvedGroupId.ifBlank { authResult.getOrThrow().uid }
            activeGroupId = effectiveGroupId
            registration?.remove()
            registration = wishlistCollection(effectiveGroupId)
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Firestore wishlist listener failed", error)
                        _isLoading.value = false
                        _errorMessage.value = error.localizedMessage
                            ?: "Gagal memuat wishlist"
                        return@addSnapshotListener
                    }

                    val wishes = snapshot?.documents?.mapNotNull { doc ->
                        doc.toObject(WishItem::class.java)?.let { item ->
                            if (item.id.isBlank()) item.copy(id = doc.id) else item
                        }
                    }.orEmpty()

                    _items.value = wishes
                    _isLoading.value = false
                    _errorMessage.value = null
                }
        }
    }

    suspend fun save(item: WishItem): Result<WishItem> = runCatching {
        val user = FirebaseClient.ensureAnonymousAuth().getOrThrow()
        val groupId = user.uid
        val isNew = item.id.isBlank()
        val cleanTitle = item.title.trim().take(60)
        val cleanNote = item.note.trim().take(100)

        val optimistic = if (isNew) {
            WishItem(
                id = UUID.randomUUID().toString(),
                groupId = groupId,
                authorUid = user.uid,
                title = cleanTitle,
                note = cleanNote,
                done = item.done,
                createdAt = System.currentTimeMillis()
            )
        } else {
            item.copy(title = cleanTitle, note = cleanNote)
        }

        // Optimistic UI: tampilkan langsung, rollback jika gagal
        val previous = _items.value
        _items.value = if (isNew) {
            previous + optimistic
        } else {
            previous.map { if (it.id == optimistic.id) optimistic else it }
        }

        try {
            if (isNew) {
                wishlistCollection(groupId).document(optimistic.id).set(optimistic).await()
            } else {
                val updates = mapOf(
                    "title" to cleanTitle,
                    "note" to cleanNote,
                    "done" to optimistic.done
                )
                wishlistCollection(groupId).document(optimistic.id).update(updates).await()
            }
            startObserving(groupId)
            optimistic
        } catch (e: Throwable) {
            _items.value = previous
            throw e
        }
    }

    suspend fun delete(
        id: String,
        groupId: String = ""
    ): Result<Unit> = runCatching {
        val user = FirebaseClient.ensureAnonymousAuth().getOrThrow()
        val effectiveGroupId = groupId.ifBlank { user.uid }
        wishlistCollection(effectiveGroupId).document(id).delete().await()
    }
}

object SplitBillRepository {
    private const val TAG = "SplitBillRepository"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _folders = MutableStateFlow<List<BillFolder>>(emptyList())
    val folders: StateFlow<List<BillFolder>> = _folders.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    @Volatile
    private var started = false
    private var activeGroupId = ""
    private var registration: ListenerRegistration? = null

    private fun splitBillsCollection(groupId: String) =
        FirebaseClient.firestore
            .collection("groups")
            .document(groupId)
            .collection("split_bills")

    fun startObserving(
        groupId: String = "",
        forceRestart: Boolean = false
    ) {
        val resolvedGroupId = groupId.ifBlank { FirebaseClient.auth.currentUser?.uid.orEmpty() }
        if (started && !forceRestart && activeGroupId == resolvedGroupId && registration != null) return
        started = true
        activeGroupId = resolvedGroupId
        _isLoading.value = true
        _errorMessage.value = null

        scope.launch {
            val authResult = FirebaseClient.ensureAnonymousAuth()
            if (authResult.isFailure) {
                val err = authResult.exceptionOrNull()
                Log.w(TAG, "Anonymous auth failed before observing split bills", err)
                _isLoading.value = false
                _errorMessage.value = err?.localizedMessage ?: "Gagal terhubung ke Firebase"
                started = false
                return@launch
            }

            val effectiveGroupId = resolvedGroupId.ifBlank { authResult.getOrThrow().uid }
            activeGroupId = effectiveGroupId
            registration?.remove()
            registration = splitBillsCollection(effectiveGroupId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Firestore split_bills listener failed", error)
                        _isLoading.value = false
                        _errorMessage.value = error.localizedMessage
                            ?: "Gagal memuat folder split bill"
                        return@addSnapshotListener
                    }

                    val list = snapshot?.documents?.mapNotNull { doc ->
                        doc.toObject(BillFolder::class.java)?.let { item ->
                            if (item.id.isBlank()) item.copy(id = doc.id) else item
                        }
                    }.orEmpty()

                    _folders.value = list
                    _isLoading.value = false
                    _errorMessage.value = null
                }
        }
    }

    private fun sanitizePayers(payers: List<BillPayer>): List<BillPayer> =
        payers.take(25).mapIndexed { idx, p ->
            BillPayer(
                name = p.name.trim().ifBlank { "Peserta ${idx + 1}" }.take(50),
                paid = p.paid,
                amount = p.amount.coerceAtLeast(0L),
                note = p.note.trim().take(100)
            )
        }

    suspend fun save(folder: BillFolder): Result<BillFolder> = runCatching {
        val user = FirebaseClient.ensureAnonymousAuth().getOrThrow()
        val groupId = user.uid
        val isNew = folder.id.isBlank()
        val cleanTitle = folder.title.trim().ifBlank { "Tanpa Judul" }.take(60)
        val cleanMode = folder.modeLabel.trim().ifBlank { "Bagi Rata" }.take(30)
        val cleanTotal = folder.totalAmount.coerceAtLeast(0L)
        val cleanPayers = sanitizePayers(folder.payers)
        require(cleanPayers.isNotEmpty()) { "Minimal 1 peserta wajib ada" }

        if (isNew) {
            val id = UUID.randomUUID().toString()
            val newFolder = BillFolder(
                id = id,
                groupId = groupId,
                authorUid = user.uid,
                title = cleanTitle,
                modeLabel = cleanMode,
                totalAmount = cleanTotal,
                payers = cleanPayers,
                createdAt = folder.createdAt.takeIf { it > 0L } ?: System.currentTimeMillis()
            )
            splitBillsCollection(groupId).document(id).set(newFolder).await()
            startObserving(groupId)
            newFolder
        } else {
            val updates = mapOf(
                "title" to cleanTitle,
                "modeLabel" to cleanMode,
                "totalAmount" to cleanTotal,
                "payers" to cleanPayers
            )
            splitBillsCollection(groupId).document(folder.id).update(updates).await()
            startObserving(groupId)
            folder.copy(
                title = cleanTitle,
                modeLabel = cleanMode,
                totalAmount = cleanTotal,
                payers = cleanPayers
            )
        }
    }

    suspend fun togglePaid(folder: BillFolder, payerIndex: Int): Result<BillFolder> = runCatching {
        val user = FirebaseClient.ensureAnonymousAuth().getOrThrow()
        val groupId = user.uid
        val updatedPayers = folder.payers.mapIndexed { idx, p ->
            if (idx == payerIndex) p.copy(paid = !p.paid) else p
        }
        val cleanPayers = sanitizePayers(updatedPayers)
        splitBillsCollection(groupId)
            .document(folder.id)
            .update("payers", cleanPayers)
            .await()
        startObserving(groupId)
        folder.copy(payers = cleanPayers)
    }

    suspend fun delete(
        id: String,
        groupId: String = ""
    ): Result<Unit> = runCatching {
        val user = FirebaseClient.ensureAnonymousAuth().getOrThrow()
        val effectiveGroupId = groupId.ifBlank { user.uid }
        splitBillsCollection(effectiveGroupId).document(id).delete().await()
    }

    suspend fun migrateLocalFoldersIfNeeded(
        store: SplitBillStore,
        groupId: String = ""
    ) {
        if (store.isMigratedToCloud) return
        val localFolders = store.load().folders
        if (localFolders.isEmpty()) {
            store.isMigratedToCloud = true
            return
        }

        val user = FirebaseClient.ensureAnonymousAuth().getOrNull() ?: return
        val effectiveGroupId = groupId.ifBlank { user.uid }
        runCatching {
            val collection = splitBillsCollection(effectiveGroupId)
            localFolders.forEach { local ->
                val cleanPayers = sanitizePayers(local.payers)
                if (cleanPayers.isEmpty()) return@forEach
                val docId = local.id.trim().take(128).ifBlank { UUID.randomUUID().toString() }
                val snap = collection.document(docId).get().await()
                if (!snap.exists()) {
                    val item = BillFolder(
                        id = docId,
                        groupId = effectiveGroupId,
                        authorUid = user.uid,
                        title = local.title.trim().ifBlank { "Tanpa Judul" }.take(60),
                        modeLabel = local.modeLabel.trim().ifBlank { "Bagi Rata" }.take(30),
                        totalAmount = local.totalAmount.coerceAtLeast(0L),
                        payers = cleanPayers,
                        createdAt = local.createdAt.takeIf { it > 0L } ?: System.currentTimeMillis()
                    )
                    collection.document(docId).set(item).await()
                }
            }
            store.isMigratedToCloud = true
        }.onFailure { err ->
            Log.w(TAG, "Failed migrating local split bill folders", err)
        }
    }
}

object SpinWheelRepository {
    private const val TAG = "SpinWheelRepository"
    private const val STATE_DOC_ID = "state"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(SpinWheelState())
    val state: StateFlow<SpinWheelState> = _state.asStateFlow()

    private val _hasRemoteState = MutableStateFlow(false)
    val hasRemoteState: StateFlow<Boolean> = _hasRemoteState.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    @Volatile
    private var started = false
    private var activeGroupId = ""
    private var registration: ListenerRegistration? = null

    private fun spinWheelDoc(groupId: String) =
        FirebaseClient.firestore
            .collection("groups")
            .document(groupId)
            .collection("spin_wheel")
            .document(STATE_DOC_ID)

    fun startObserving(
        groupId: String = "",
        forceRestart: Boolean = false
    ) {
        val resolvedGroupId = groupId.ifBlank { FirebaseClient.auth.currentUser?.uid.orEmpty() }
        if (started && !forceRestart && activeGroupId == resolvedGroupId && registration != null) return
        started = true
        activeGroupId = resolvedGroupId
        _isLoading.value = true
        _errorMessage.value = null

        scope.launch {
            val authResult = FirebaseClient.ensureAnonymousAuth()
            if (authResult.isFailure) {
                val err = authResult.exceptionOrNull()
                Log.w(TAG, "Anonymous auth failed before observing spin wheel", err)
                _isLoading.value = false
                _errorMessage.value = err?.localizedMessage ?: "Gagal terhubung ke Firebase"
                started = false
                return@launch
            }

            val effectiveGroupId = resolvedGroupId.ifBlank { authResult.getOrThrow().uid }
            activeGroupId = effectiveGroupId
            registration?.remove()
            registration = spinWheelDoc(effectiveGroupId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Firestore spin_wheel listener failed", error)
                        _isLoading.value = false
                        _errorMessage.value = error.localizedMessage
                            ?: "Gagal memuat Spin Wheel"
                        return@addSnapshotListener
                    }

                    if (snapshot != null && snapshot.exists()) {
                        val remote = snapshot.toObject(SpinWheelState::class.java)
                        if (remote != null) {
                            _state.value = remote.copy(
                                id = remote.id.ifBlank { STATE_DOC_ID },
                                groupId = remote.groupId.ifBlank { effectiveGroupId }
                            )
                            _hasRemoteState.value = true
                        }
                    } else {
                        _hasRemoteState.value = false
                    }
                    _isLoading.value = false
                    _errorMessage.value = null
                }
        }
    }

    suspend fun save(
        optionsText: String,
        results: List<String>,
        groupId: String = ""
    ): Result<SpinWheelState> = runCatching {
        val user = FirebaseClient.ensureAnonymousAuth().getOrThrow()
        val effectiveGroupId = groupId.ifBlank { user.uid }
        val cleanState = SpinWheelState(
            id = STATE_DOC_ID,
            groupId = effectiveGroupId,
            updatedByUid = user.uid,
            optionsText = optionsText.take(2000),
            results = results.map { it.trim().take(100) }.filter { it.isNotEmpty() }.take(50),
            updatedAt = System.currentTimeMillis()
        )
        spinWheelDoc(effectiveGroupId).set(cleanState).await()
        _state.value = cleanState
        _hasRemoteState.value = true
        startObserving(effectiveGroupId)
        cleanState
    }

    suspend fun migrateLocalIfNeeded(
        store: SpinStore,
        groupId: String = ""
    ) {
        if (store.isMigratedToCloud) return
        val localText = store.text
        val localResults = store.results
        val hasCustomLocal = localText != "Kafe\nBioskop\nTaman\nKaraoke" || localResults.isNotEmpty()
        if (!hasCustomLocal) {
            store.isMigratedToCloud = true
            return
        }

        val user = FirebaseClient.ensureAnonymousAuth().getOrNull() ?: return
        val effectiveGroupId = groupId.ifBlank { user.uid }
        runCatching {
            val doc = spinWheelDoc(effectiveGroupId)
            val snap = doc.get().await()
            if (!snap.exists()) {
                val initial = SpinWheelState(
                    id = STATE_DOC_ID,
                    groupId = effectiveGroupId,
                    updatedByUid = user.uid,
                    optionsText = localText.take(2000),
                    results = localResults.map { it.trim().take(100) }.filter { it.isNotEmpty() }.take(50),
                    updatedAt = System.currentTimeMillis()
                )
                doc.set(initial).await()
                _state.value = initial
                _hasRemoteState.value = true
            }
            store.isMigratedToCloud = true
        }.onFailure { err ->
            Log.w(TAG, "Failed migrating local spin wheel state", err)
        }
    }
}

val PlaceRepository = InMemoryRepository<Place>(
    listOf(
        Place(id = "p1", name = "Kopi Dago", location = "Dago, Bandung", note = "Coba menu baru"),
        Place(id = "p2", name = "Tahu Lembang", location = "Lembang", visited = true)
    ),
    { it.id }, { p, id -> p.copy(id = id) }
)
