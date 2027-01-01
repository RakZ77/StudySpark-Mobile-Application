package kh.edu.rupp.studyspark.feature.material.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kh.edu.rupp.studyspark.feature.material.data.MaterialResponse

@Composable
fun AddMaterialRoute(
    folderId: String,
    folderName: String,
    onClose: () -> Unit,
    onChangeFolder: () -> Unit,
    onUploaded: (MaterialResponse) -> Unit,
    viewModel: AddMaterialViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val documentPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.upload(folderId, uri, onUploaded)
    }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.upload(folderId, uri, onUploaded)
    }

    AddMaterialScreen(
        contextName = folderName,
        isUploading = state.isUploading,
        errorMessage = state.errorMessage,
        onClose = onClose,
        onCancel = onClose,
        onChangeContext = onChangeFolder,
        onContinue = { source ->
            when (source) {
                MaterialSource.PDF -> documentPicker.launch(arrayOf("application/pdf"))
                MaterialSource.IMAGE -> photoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
                MaterialSource.TEXT -> Toast.makeText(
                    context, "Text notes are coming in the next step", Toast.LENGTH_SHORT
                ).show()
            }
        }
    )
}