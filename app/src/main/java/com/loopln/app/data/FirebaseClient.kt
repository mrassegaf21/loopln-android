package com.loopln.app.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.storage
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await

object FirebaseClient {
    const val DEFAULT_GROUP_ID = "grup1"

    val auth get() = Firebase.auth
    val firestore: FirebaseFirestore get() = Firebase.firestore
    val storage: FirebaseStorage get() = Firebase.storage

    private val authMutex = Mutex()

    suspend fun ensureAnonymousAuth(): Result<FirebaseUser> = authMutex.withLock {
        runCatching {
            auth.currentUser ?: auth.signInAnonymously().await().user
                ?: error("Anonymous sign-in returned null user")
        }
    }
}
