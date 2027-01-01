package kh.edu.rupp.studyspark.feature.material.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kh.edu.rupp.studyspark.feature.material.data.MaterialRepository
import kh.edu.rupp.studyspark.feature.material.data.MaterialResponse
import kh.edu.rupp.studyspark.feature.material.data.isInProgress
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val GENERIC_ERROR = "Something went wrong. Please try again."

// ---------- The materials in one folder ----------

data class MaterialListUiState(
    val isLoading: Boolean = true,
    val materials: List<MaterialResponse> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class MaterialListViewModel @Inject constructor(
    private val materialRepository: MaterialRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MaterialListUiState())
    val uiState: StateFlow<MaterialListUiState> = _uiState.asStateFlow()

    private var folderId: String? = null
    private var refreshJob: Job? = null

    /** Called every time the screen appears, so returning from another screen shows fresh data. */
    fun load(id: String) {
        if (folderId != id) {
            folderId = id
            _uiState.value = MaterialListUiState()
        }
        refresh()
    }

    fun retryExtraction(materialId: String) {
        viewModelScope.launch {
            materialRepository.retryExtraction(materialId)
                .onSuccess { refresh() }
                .onFailure { error -> _uiState.update { it.copy(errorMessage = error.message ?: GENERIC_ERROR) } }
        }
    }

    /** Loads the list, and keeps reloading every few seconds while any file is still being read. */
    private fun refresh() {
        val id = folderId ?: return
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            while (isActive) {
                val result = materialRepository.getMaterials(id)

                val materials = result.getOrNull()
                if (materials == null) {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.exceptionOrNull()?.message ?: GENERIC_ERROR)
                    }
                    return@launch
                }

                _uiState.update { it.copy(isLoading = false, materials = materials, errorMessage = null) }
                if (materials.none { it.isInProgress() }) return@launch
                delay(4000)
            }
        }
    }
}

// ---------- Choosing and uploading a file ----------

data class AddMaterialUiState(
    val isUploading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class AddMaterialViewModel @Inject constructor(
    private val materialRepository: MaterialRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddMaterialUiState())
    val uiState: StateFlow<AddMaterialUiState> = _uiState.asStateFlow()

    fun upload(folderId: String, uri: Uri, onUploaded: (MaterialResponse) -> Unit) {
        if (_uiState.value.isUploading) return
        viewModelScope.launch {
            _uiState.value = AddMaterialUiState(isUploading = true)
            materialRepository.upload(folderId, uri)
                .onSuccess {
                    _uiState.value = AddMaterialUiState()
                    onUploaded(it)
                }
                .onFailure { _uiState.value = AddMaterialUiState(errorMessage = it.message ?: GENERIC_ERROR) }
        }
    }
}

// ---------- Watching a file being read ----------

data class ProcessingUiState(
    val fileName: String = "",
    val fileSize: String = "",
    /** pending, processing, completed, not_required or failed */
    val extractionStatus: String = "pending",
    val errorMessage: String? = null
)

@HiltViewModel
class ProcessingViewModel @Inject constructor(
    private val materialRepository: MaterialRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProcessingUiState())
    val uiState: StateFlow<ProcessingUiState> = _uiState.asStateFlow()

    private var materialId: String? = null
    private var pollJob: Job? = null

    fun start(id: String) {
        if (materialId == id) return
        materialId = id
        poll()
    }

    fun retry() {
        val id = materialId ?: return
        viewModelScope.launch {
            materialRepository.retryExtraction(id)
                .onSuccess {
                    _uiState.update { it.copy(extractionStatus = "pending", errorMessage = null) }
                    poll()
                }
                .onFailure { error -> _uiState.update { it.copy(errorMessage = error.message ?: GENERIC_ERROR) } }
        }
    }

    private fun poll() {
        val id = materialId ?: return
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            while (isActive) {
                val result = materialRepository.getMaterial(id)
                val material = result.getOrNull()

                if (material != null) {
                    _uiState.update {
                        it.copy(
                            fileName = material.title,
                            fileSize = kh.edu.rupp.studyspark.core.util.formatFileSize(material.fileSizeBytes),
                            extractionStatus = material.extractionStatus,
                            errorMessage = null
                        )
                    }
                    if (!material.isInProgress()) return@launch
                } else {
                    // A network hiccup: show it, but keep trying.
                    _uiState.update { it.copy(errorMessage = result.exceptionOrNull()?.message ?: GENERIC_ERROR) }
                }
                delay(2500)
            }
        }
    }
}