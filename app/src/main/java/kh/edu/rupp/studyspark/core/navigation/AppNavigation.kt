package kh.edu.rupp.studyspark.core.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import kh.edu.rupp.studyspark.core.storage.Session
import kh.edu.rupp.studyspark.core.storage.SessionState
import kh.edu.rupp.studyspark.feature.auth.ui.LoginViewModel
import kh.edu.rupp.studyspark.feature.auth.ui.RegisterViewModel
import kh.edu.rupp.studyspark.feature.auth.ui.SessionViewModel
import kh.edu.rupp.studyspark.feature.home.ui.HomeScreen
import kh.edu.rupp.studyspark.feature.auth.ui.LoginScreen
import kh.edu.rupp.studyspark.feature.profile.ui.ProfileScreen
import kh.edu.rupp.studyspark.feature.auth.ui.RegisterScreen
import kh.edu.rupp.studyspark.feature.folder.ui.FolderListRoute
import kh.edu.rupp.studyspark.feature.material.data.isInProgress
import kh.edu.rupp.studyspark.feature.material.ui.AddMaterialRoute
import kh.edu.rupp.studyspark.feature.material.ui.MaterialListRoute
import kh.edu.rupp.studyspark.feature.material.ui.ProcessingRoute
import kh.edu.rupp.studyspark.feature.splash.SplashScreen

/** Chooses which part of the app to show, based only on the login session. */
@Composable
fun AppNavigation(sessionViewModel: SessionViewModel = hiltViewModel()) {
    val sessionState by sessionViewModel.sessionState.collectAsStateWithLifecycle()

    when (val state = sessionState) {
        SessionState.Loading -> SplashScreen()
        SessionState.LoggedOut -> AuthNavigation()
        is SessionState.LoggedIn -> MainNavigation(
            session = state.session,
            onLogOut = sessionViewModel::logOut
        )
    }
}

@Composable
private fun AuthNavigation() {
    val backStack = rememberNavBackStack(LoginKey)
    val context = LocalContext.current

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<LoginKey> {
                val viewModel: LoginViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                LoginScreen(
                    isLoading = state.isLoading,
                    errorMessage = state.errorMessage,
                    onSignIn = viewModel::signIn,
                    onForgotPassword = {
                        Toast.makeText(context, "Password reset is not available yet", Toast.LENGTH_SHORT).show()
                    },
                    onCreateAccount = { backStack.add(RegisterKey) }
                )
            }
            entry<RegisterKey> {
                val viewModel: RegisterViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                RegisterScreen(
                    isLoading = state.isLoading,
                    errorMessage = state.errorMessage,
                    onCreateAccount = viewModel::register,
                    onSignIn = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}

@Composable
private fun MainNavigation(session: Session, onLogOut: () -> Unit) {
    val backStack = rememberNavBackStack(HomeKey)
    val context = LocalContext.current

    fun switchTo(key: NavKey) {
        if (backStack.lastOrNull() != key) {
            backStack.clear()
            backStack.add(key)
        }
    }

    // Each screen draws its own bottom bar and reports the tapped tab by name.
    val onTabSelected: (String) -> Unit = { tab ->
        when (tab) {
            "Home" -> switchTo(HomeKey)
            "Materials" -> switchTo(FolderListKey)
            "ME" -> switchTo(ProfileKey)
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<HomeKey> {
                HomeScreen(userName = session.displayName, onTabSelected = onTabSelected)
            }
            entry<ProfileKey> {
                ProfileScreen(
                    userName = session.displayName,
                    onLogOut = onLogOut,
                    onTabSelected = onTabSelected
                )
            }
            entry<FolderListKey> {
                FolderListRoute(
                    onTabSelected = onTabSelected,
                    onOpenFolder = { folder -> backStack.add(MaterialListKey(folder.id, folder.name)) }
                )
            }
            entry<MaterialListKey> { key ->
                MaterialListRoute(
                    folderId = key.folderId,
                    folderName = key.folderName,
                    onBack = { backStack.removeLastOrNull() },
                    onAddMaterial = { backStack.add(AddMaterialKey(key.folderId, key.folderName)) },
                    onOpenMaterial = { material ->
                        if (material.isInProgress()) {
                            backStack.add(ProcessingKey(material.id))
                        } else {
                            Toast.makeText(context, "Material details come in the next step", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onTabSelected = onTabSelected
                )
            }
            entry<AddMaterialKey> { key ->
                AddMaterialRoute(
                    folderId = key.folderId,
                    folderName = key.folderName,
                    onClose = { backStack.removeLastOrNull() },
                    onChangeFolder = { switchTo(FolderListKey) },
                    onUploaded = { material ->
                        // Replace the upload screen with the processing screen, so Back returns to the list.
                        backStack.removeLastOrNull()
                        backStack.add(ProcessingKey(material.id))
                    }
                )
            }
            entry<ProcessingKey> { key ->
                ProcessingRoute(
                    materialId = key.materialId,
                    onFinished = { backStack.removeLastOrNull() },
                    onBack = { backStack.removeLastOrNull() },
                    onProfile = { switchTo(ProfileKey) }
                )
            }
        }
    )
}