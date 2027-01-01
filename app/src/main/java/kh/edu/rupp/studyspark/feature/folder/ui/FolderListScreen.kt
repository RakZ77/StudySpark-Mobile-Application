package kh.edu.rupp.studyspark.feature.folder.ui

import android.widget.Space
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kh.edu.rupp.studyspark.R
import kh.edu.rupp.studyspark.core.ui.StudySparkBottomBar
import kh.edu.rupp.studyspark.core.ui.theme.*
import kh.edu.rupp.studyspark.feature.auth.ui.LoginScreen
import kh.edu.rupp.studyspark.feature.folder.data.FolderResponse
import java.nio.file.WatchEvent

private sealed interface FolderDialog {
    data object Create : FolderDialog
    data class Rename(val folder: FolderResponse) : FolderDialog
    data class Delete(val folder: FolderResponse) : FolderDialog
}

/** Connects the screen to its ViewModel. The screen itself below knows nothing about ViewModels. */
@Composable
fun FolderListRoute(
    onTabSelected: (String) -> Unit,
    onOpenFolder: (FolderResponse) -> Unit,
    viewModel: FolderViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.refresh() }

    FolderListScreen(
        state = state,
        onRetry = viewModel::load,
        onCreate = viewModel::createFolder,
        onRename = viewModel::renameFolder,
        onDelete = viewModel::deleteFolder,
        onClearActionError = viewModel::clearActionError,
        onOpenFolder = onOpenFolder,
        onTabSelected = onTabSelected
    )
}

@Composable
fun FolderListScreen (
    state: FolderUiState,
    onRetry: () -> Unit = {},
    onCreate: (name: String, onDone: () -> Unit) -> Unit = { _, _ -> },
    onRename: (id: String, name: String, onDone: () -> Unit) -> Unit = { _, _, _ -> },
    onDelete: (id: String, onDone: () -> Unit) -> Unit = { _, _ -> },
    onClearActionError: () -> Unit = {},
    onOpenFolder: (FolderResponse) -> Unit = {},
    onTabSelected: (String) -> Unit = {}
){
    var dialog by remember { mutableStateOf<FolderDialog?>(null) }
    fun closeDialog() {
        dialog = null
        onClearActionError()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "My Folders",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = InkBlack
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Organise your study materials by subject.",
                        fontSize = 12.sp,
                        color = Muted
                    )
                }
                Spacer(Modifier.width(12.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(DeepGreen)
                        .clickable {dialog = FolderDialog.Create }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "New\nFolder",
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            Spacer(Modifier.height(20.dp))

            when {
                state.isLoading -> CenteredMessage {
                    CircularProgressIndicator(color = DeepGreen)
                }

                state.errorMessage != null -> CenteredMessage {
                    Text(
                        text = state.errorMessage,
                        color = ErrorRed,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = onRetry) { Text("Try again", color = DeepGreen) }
                }

                state.folders.isEmpty() -> CenteredMessage {
                    Text(
                        text = "No folders yet",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = InkBlack
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Create a folder, then add your PDFs, photos and notes to it.",
                        fontSize = 13.sp,
                        color = Muted,
                        textAlign = TextAlign.Center
                    )
                }

                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.folders, key = { it.id }) { folder ->
                        FolderCard(
                            folder = folder,
                            onClick = { onOpenFolder(folder) },
                            onRename = { dialog = FolderDialog.Rename(folder) },
                            onDelete = { dialog = FolderDialog.Delete(folder) }
                        )
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }

        StudySparkBottomBar(selectedTab = "Materials", onTabSelected = onTabSelected)
    }

    when (val current = dialog) {
        FolderDialog.Create -> FolderNameDialog(
            title = "New folder",
            confirmLabel = "Create",
            initialName = "",
            isSaving = state.isSaving,
            error = state.actionError,
            onDismiss = ::closeDialog,
            onConfirm = { name -> onCreate(name) { closeDialog() } }
        )

        is FolderDialog.Rename -> FolderNameDialog(
            title = "Rename folder",
            confirmLabel = "Save",
            initialName = current.folder.name,
            isSaving = state.isSaving,
            error = state.actionError,
            onDismiss = ::closeDialog,
            onConfirm = { name -> onRename(current.folder.id, name) { closeDialog() } }
        )

        is FolderDialog.Delete -> DeleteFolderDialog(
            folder = current.folder,
            isSaving = state.isSaving,
            error = state.actionError,
            onDismiss = ::closeDialog,
            onConfirm = { onDelete(current.folder.id) { closeDialog() } }
        )

        null -> Unit

    }
}

@Composable
private fun ColumnScope.CenteredMessage(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        content = content
    )
}

@Composable
private fun FolderCard(
    folder: FolderResponse,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    var menuOpen by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CardBg)
            .border(1.dp, CardBorder, shape)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(LightGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_folder),
                contentDescription = null,
                tint = DeepGreen,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = folder.name,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = InkBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(text = materialCountLabel(folder.materialCount), fontSize = 12.sp, color = Muted)
        }

        Box {
            Icon(
                painter = painterResource(R.drawable.ic_more_vert),
                contentDescription = "More options",
                tint = Muted,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { menuOpen = true }
            )
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text("Rename") },
                    onClick = {
                        menuOpen = false
                        onRename()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Delete", color = ErrorRed) },
                    onClick = {
                        menuOpen = false
                        onDelete()
                    }
                )
            }
        }
    }
}

@Composable
private fun FolderNameDialog(
    title: String,
    confirmLabel: String,
    initialName: String,
    isSaving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = Cream,
        title = { Text(title, color = InkBlack) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Folder name") },
                    singleLine = true,
                    enabled = !isSaving
                )
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(text = error, color = ErrorRed, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }, enabled = !isSaving) {
                Text(if (isSaving) "Saving..." else confirmLabel, color = DeepGreen)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Cancel", color = Muted) }
        }
    )
}

@Composable
private fun DeleteFolderDialog(
    folder: FolderResponse,
    isSaving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = Cream,
        title = { Text("Delete folder?", color = InkBlack) },
        text = {
            Column {
                Text(
                    text = "\"${folder.name}\" and everything inside it, including its materials and their " +
                            "files, will be permanently deleted.",
                    color = InkBlack
                )
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(text = error, color = ErrorRed, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !isSaving) {
                Text(if (isSaving) "Deleting..." else "Delete", color = ErrorRed)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Cancel", color = Muted) }
        }
    )
}
private fun materialCountLabel(count: Long): String = when (count) {
    0L -> "No materials yet"
    1L -> "1 material"
    else -> "$count materials"
}


@Preview(
    name = "Pixel 9 Pro",
    device = "id:pixel_9_pro",
    showSystemUi = true
)
@Composable
private fun FolderListScreenPreview() {
    FolderListScreen(
        state = FolderUiState()
    )
}