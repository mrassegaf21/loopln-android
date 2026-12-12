package com.loopln.app.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.loopln.app.data.DiaryPhoto
import com.loopln.app.data.DiaryRepository
import com.loopln.app.data.FirebaseClient
import com.loopln.app.data.UploadStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class DiaryUiState(
    val photos: List<DiaryPhoto> = emptyList(),
    val photosByDate: Map<LocalDate, List<DiaryPhoto>> = emptyMap(),
    val months: List<YearMonth> = listOf(YearMonth.now()),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val uploadStatus: UploadStatus = UploadStatus.Idle,
    val currentUid: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class DiaryViewModel(application: Application) : AndroidViewModel(application) {
    private val refreshTrigger = MutableStateFlow(0)

    private val _uiState = MutableStateFlow(
        DiaryUiState(currentUid = FirebaseClient.auth.currentUser?.uid)
    )
    val uiState: StateFlow<DiaryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            refreshTrigger
                .flatMapLatest { DiaryRepository.observePhotos() }
                .collect { result ->
                    result.onSuccess { rawPhotos ->
                        val photos = rawPhotos.sortedWith(
                            compareBy<DiaryPhoto> { it.localDate() }.thenBy { it.createdAt }
                        )
                        val grouped = photos.groupBy { it.localDate() }
                        val monthList = grouped.keys
                            .map { YearMonth.from(it) }
                            .ifEmpty { listOf(YearMonth.now()) }
                            .distinct()
                            .sorted()

                        _uiState.update {
                            it.copy(
                                photos = photos,
                                photosByDate = grouped,
                                months = monthList,
                                isLoading = false,
                                errorMessage = null,
                                currentUid = FirebaseClient.auth.currentUser?.uid
                            )
                        }
                    }.onFailure { error ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = error.localizedMessage
                                    ?: "Gagal memuat Diary dari Firebase"
                            )
                        }
                    }
                }
        }

        viewModelScope.launch {
            DiaryRepository.uploadStatus.collect { status ->
                _uiState.update { it.copy(uploadStatus = status) }
            }
        }
    }

    fun retry() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        refreshTrigger.update { it + 1 }
    }

    fun retrySync(authorName: String) {
        val appContext = getApplication<Application>().applicationContext
        viewModelScope.launch {
            DiaryRepository.syncPendingLocalPhotos(
                context = appContext,
                authorName = authorName
            )
        }
    }

    fun deletePhoto(photo: DiaryPhoto) {
        val appContext = getApplication<Application>().applicationContext
        viewModelScope.launch {
            DiaryRepository.deletePhoto(photo = photo, context = appContext)
        }
    }
}
