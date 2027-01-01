package kh.edu.rupp.studyspark.feature.material.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kh.edu.rupp.studyspark.core.util.formatFileSize
import kh.edu.rupp.studyspark.core.util.relativeTime
import kh.edu.rupp.studyspark.feature.material.data.MaterialResponse
import kh.edu.rupp.studyspark.feature.material.data.isReady

@Composable
fun MaterialListRoute(
    folderId: String,
    folderName: String,
    onBack: () -> Unit,
    onAddMaterial: () -> Unit,
    onOpenMaterial: (MaterialResponse) -> Unit,
    onTabSelected: (String) -> Unit,
    viewModel: MaterialListViewModel = hiltViewModel()
) {
    // Runs each time this screen appears, including when coming back from the upload screens.
    LaunchedEffect(folderId) { viewModel.load(folderId) }

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val byId = state.materials.associateBy { it.id }

    val emptyMessage = when {
        state.isLoading -> "Loading your materials..."
        state.errorMessage != null -> state.errorMessage!!
        else -> "No materials yet. Tap \"Add Material\" to upload your first file."
    }

    MaterialsScreen(
        title = folderName,
        emptyMessage = emptyMessage,
        materials = state.materials.map { it.toItem() },
        onBack = onBack,
        onAddMaterial = onAddMaterial,
        onDropZone = onAddMaterial,
        onOpenMaterial = { item -> byId[item.id]?.let(onOpenMaterial) },
        onAction = { item, label -> if (label == "Retry") viewModel.retryExtraction(item.id) },
        onTabSelected = onTabSelected
    )
}

private fun MaterialResponse.toItem(): MaterialItem {
    val typeLabel = when (materialType) {
        "pdf" -> "PDF"
        "image" -> "Image"
        else -> "Note"
    }
    val uploaded = relativeTime(createdAt).takeIf { it.isNotEmpty() }?.let { "Uploaded $it" }

    return MaterialItem(
        id = id,
        type = materialType,
        title = title,
        meta = listOfNotNull(typeLabel, formatFileSize(fileSizeBytes).takeIf { it.isNotEmpty() }, uploaded)
            .joinToString(" • "),
        statusLabel = when {
            isReady() -> "Ready"
            extractionStatus == "failed" -> "Processing failed"
            extractionStatus == "processing" -> "Processing..."
            else -> "Waiting to process"
        },
        actionLabel = if (extractionStatus == "failed") "Retry" else "",
        featured = false
    )
}