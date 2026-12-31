package kh.edu.rupp.studyspark.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object LoginKey: NavKey
@Serializable data object RegisterKey: NavKey
@Serializable data object HomeKey: NavKey
@Serializable data object ProfileKey: NavKey
@Serializable data object FolderListKey : NavKey