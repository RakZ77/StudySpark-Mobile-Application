package kh.edu.rupp.studyspark.feature.folder.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kh.edu.rupp.studyspark.feature.folder.data.FolderRepository
import kh.edu.rupp.studyspark.feature.folder.data.FolderResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FolderUiState(
    val isLoading: Boolean = true,
    val folders: List<FolderResponse> = emptyList(),
    /** Problem loading the list. */
    val errorMessage: String? = null,
    /** A creation, rename or delete is in progress. */
    val isSaving: Boolean = false,
    /** Problem with the last create, rename or delete. Shown inside the dialog. */
    val actionError: String? = null
)

private const val GENERIC_ERROR = "Something went wrong. Please try again."

@HiltViewModel
class FolderViewModel @Inject constructor(
    private val folderRepository: FolderRepository
): ViewModel(){

    private val _uiState = MutableStateFlow(FolderUiState())
    val uiState: StateFlow<FolderUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            fetchFolders()
        }
    }

    fun createFolder(name: String, onDone: () -> Unit) {
        if (!isValidName(name)) return
        runAction(onDone) { folderRepository.createFolder(name) }
    }

    fun renameFolder(id: String, name: String, onDone: () -> Unit) {
        if (!isValidName(name)) return
        runAction(onDone) { folderRepository.renameFolder(id, name) }
    }

    fun deleteFolder(id: String, onDone: () -> Unit) {
        runAction(onDone) { folderRepository.deleteFolder(id) }
    }

    fun clearActionError() {
        _uiState.update { it.copy(actionError = null) }
    }

    /** Reloads quietly, without the full-screen spinner. */
    fun refresh() {
        viewModelScope.launch { fetchFolders() }
    }

    private fun <T> runAction(
        onDone: () -> Unit,
        call: suspend () -> Result<T>
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, actionError = null) }
            call()
                .onSuccess {
                    _uiState.update { it.copy(isSaving = false) }
                    onDone()
                    fetchFolders()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isSaving = false, actionError = error.message ?: GENERIC_ERROR) }
                }
        }
    }

    private fun isValidName(name: String): Boolean {
        val problem = when {
            name.isBlank() -> "Enter a folder name"
            name.trim().length > 100 -> "A folder name can have at most 100 characters"
            else -> null
        }
        _uiState.update { it.copy(actionError = problem) }
        return problem == null
    }

    private suspend fun fetchFolders() {
        folderRepository.getFolders()
            .onSuccess { folders ->
                _uiState.update { it.copy(isLoading = false, folders = folders, errorMessage = null) }
            }
            .onFailure { error ->
                _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: GENERIC_ERROR) }
            }
    }
}