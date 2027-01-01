package kh.edu.rupp.studyspark.feature.material.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay

@Composable
fun ProcessingRoute(
    materialId: String,
    onFinished: () -> Unit,
    onBack: () -> Unit,
    onProfile: () -> Unit,
    viewModel: ProcessingViewModel = hiltViewModel()
) {
    LaunchedEffect(materialId) { viewModel.start(materialId) }

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val status = state.extractionStatus
    val finished = status == "completed" || status == "not_required"

    // When reading finishes, pause briefly so the student sees it complete, then go back to the list.
    LaunchedEffect(finished) {
        if (finished) {
            delay(1200)
            onFinished()
        }
    }

    val failed = status == "failed"

    ProcessingScreen(
        fileName = state.fileName.ifEmpty { "Your material" },
        fileMeta = if (state.fileSize.isEmpty()) "" else "Size: ${state.fileSize}",
        progress = when {
            finished -> 1f
            status == "processing" || failed -> 0.66f
            else -> 0.33f
        },
        steps = stepsFor(status),
        tip = "You can create a summary, quiz or flashcards as soon as reading finishes.",
        errorMessage = when {
            failed -> "We couldn't read this document. You can try again."
            else -> state.errorMessage
        },
        onRetry = if (failed) viewModel::retry else null,
        onBack = onBack,
        onProfile = onProfile
    )
}

private fun stepsFor(status: String): List<ProcessingStep> {
    val uploaded = ProcessingStep("Uploading document", "Completed", StepState.DONE)

    return when (status) {
        "completed", "not_required" -> listOf(
            uploaded,
            ProcessingStep("Reading your document", "Text extracted", StepState.DONE),
            ProcessingStep("Ready to study", "Your material is ready", StepState.DONE)
        )
        "failed" -> listOf(
            uploaded,
            ProcessingStep("Reading your document", "Could not read this file", StepState.ACTIVE),
            ProcessingStep("Ready to study", "Waiting for the document to be read", StepState.PENDING)
        )
        "processing" -> listOf(
            uploaded,
            ProcessingStep("Reading your document", "Extracting the text...", StepState.ACTIVE),
            ProcessingStep("Ready to study", "Waiting for the document to be read", StepState.PENDING)
        )
        else -> listOf(
            uploaded,
            ProcessingStep("Reading your document", "Waiting to start...", StepState.ACTIVE),
            ProcessingStep("Ready to study", "Waiting for the document to be read", StepState.PENDING)
        )
    }
}