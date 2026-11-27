package com.example.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.local.VideoRecordEntity
import com.example.ui.components.VideoPlayerDialog
import com.example.ui.components.shareVideoFile
import com.example.ui.screens.DownloadScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LogoStudioScreen
import com.example.ui.screens.VideoEditorScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SilverText
import com.example.ui.theme.WarmGoldBright
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.VideoEditorViewModel
import java.io.File

object Routes {
    const val DOWNLOAD = "download"
    const val LIBRARY = "library"
    const val LOGO_STUDIO = "logo_studio"
    const val EDITOR = "editor/{recordId}"

    fun editorRoute(recordId: Long): String = "editor/$recordId"
}

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun BinKamelStudioApp(
    sharedTextUrl: String?,
    onConsumedSharedUrl: () -> Unit,
    mainViewModel: MainViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val urlInput by mainViewModel.urlInput.collectAsStateWithLifecycle()
    val logoSettings by mainViewModel.logoSettings.collectAsStateWithLifecycle()
    val videos by mainViewModel.videos.collectAsStateWithLifecycle()
    val taskState by mainViewModel.taskState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var activePlayerRecord by remember { mutableStateOf<VideoRecordEntity?>(null) }
    val context = LocalContext.current

    LaunchedEffect(sharedTextUrl) {
        if (!sharedTextUrl.isNullOrBlank()) {
            mainViewModel.setUrlInput(sharedTextUrl)
            onConsumedSharedUrl()
        }
    }

    LaunchedEffect(Unit) {
        mainViewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val destinations = remember {
        listOf(
            TopLevelDestination(
                route = Routes.DOWNLOAD,
                labelRes = R.string.nav_download,
                selectedIcon = Icons.Rounded.Download,
                unselectedIcon = Icons.Outlined.Download,
                testTag = "nav_download"
            ),
            TopLevelDestination(
                route = Routes.LIBRARY,
                labelRes = R.string.nav_library,
                selectedIcon = Icons.Rounded.VideoLibrary,
                unselectedIcon = Icons.Outlined.VideoLibrary,
                testTag = "nav_library"
            ),
            TopLevelDestination(
                route = Routes.LOGO_STUDIO,
                labelRes = R.string.nav_logo_studio,
                selectedIcon = Icons.Rounded.AutoAwesome,
                unselectedIcon = Icons.Outlined.AutoAwesome,
                testTag = "nav_logo_studio"
            )
        )
    }

    val isTopLevel = currentRoute in destinations.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBg,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (isTopLevel && !useRail) {
                    NavigationBar(
                        containerColor = ObsidianSurface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = WarmGoldBright,
                                    selectedTextColor = WarmGoldBright,
                                    indicatorColor = GoldContainer,
                                    unselectedIconColor = SilverText,
                                    unselectedTextColor = SilverText
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .then(
                        if (isTopLevel) Modifier.windowInsetsPadding(WindowInsets.statusBars) else Modifier
                    )
            ) {
                if (isTopLevel && useRail) {
                    NavigationRail(containerColor = ObsidianSurface) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = WarmGoldBright,
                                    selectedTextColor = WarmGoldBright,
                                    indicatorColor = GoldContainer,
                                    unselectedIconColor = SilverText,
                                    unselectedTextColor = SilverText
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.DOWNLOAD,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.DOWNLOAD) {
                        DownloadScreen(
                            urlInput = urlInput,
                            logoSettings = logoSettings,
                            taskState = taskState,
                            onUrlChange = mainViewModel::setUrlInput,
                            onStartDownload = { mainViewModel.startDownloadFromUrl() },
                            onCancelTask = mainViewModel::cancelActiveTask,
                            onClearTask = mainViewModel::clearTaskState,
                            onToggleAutoMerge = mainViewModel::toggleAutoMerge,
                            onImportPickedVideo = mainViewModel::importVideoFromPicker,
                            onOpenLogoStudio = {
                                navController.navigate(Routes.LOGO_STUDIO) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onEditVideo = { record ->
                                navController.navigate(Routes.editorRoute(record.id))
                            },
                            onPlayVideo = { record ->
                                activePlayerRecord = record
                            }
                        )
                    }

                    composable(Routes.LIBRARY) {
                        LibraryScreen(
                            videos = videos,
                            loadThumbnail = mainViewModel.repository::extractThumbnail,
                            onPlayVideo = { record -> activePlayerRecord = record },
                            onEditVideo = { record ->
                                navController.navigate(Routes.editorRoute(record.id))
                            },
                            onSaveToGallery = mainViewModel::saveRecordToGallery,
                            onShareVideo = { record ->
                                val shareUri = mainViewModel.repository.getShareUri(File(record.filePath))
                                shareVideoFile(context, shareUri, record.title)
                            },
                            onDeleteVideo = mainViewModel::deleteRecord,
                            onImportPickedVideo = mainViewModel::importVideoFromPicker
                        )
                    }

                    composable(Routes.LOGO_STUDIO) {
                        LogoStudioScreen(
                            logoSettings = logoSettings,
                            onToggleAutoMerge = mainViewModel::toggleAutoMerge,
                            onSelectStyle = mainViewModel::updateLogoStyle,
                            onSelectCorner = mainViewModel::updateLogoCorner,
                            onOpacityChange = mainViewModel::updateLogoOpacity,
                            onScaleChange = mainViewModel::updateLogoScale,
                            onToggleTagline = mainViewModel::toggleTagline,
                            onSaveLogoPng = mainViewModel::saveLogoPngToGallery
                        )
                    }

                    composable(
                        route = Routes.EDITOR,
                        arguments = listOf(navArgument("recordId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val recordId = backStackEntry.arguments?.getLong("recordId") ?: 0L
                        val editorViewModel: VideoEditorViewModel = viewModel()
                        LaunchedEffect(recordId) {
                            editorViewModel.loadFromRecordId(recordId)
                        }
                        VideoEditorScreen(
                            viewModel = editorViewModel,
                            onNavigateBack = { navController.popBackStack() },
                            onExportFinishedAndPlay = { saved ->
                                activePlayerRecord = saved
                            },
                            onSaveToGallery = mainViewModel::saveRecordToGallery,
                            onShareVideo = { saved ->
                                val shareUri = mainViewModel.repository.getShareUri(File(saved.filePath))
                                shareVideoFile(context, shareUri, saved.title)
                            }
                        )
                    }
                }
            }
        }
    }

    activePlayerRecord?.let { record ->
        VideoPlayerDialog(
            record = record,
            onDismiss = { activePlayerRecord = null },
            onSaveToGallery = { mainViewModel.saveRecordToGallery(record) },
            onShare = {
                val shareUri = mainViewModel.repository.getShareUri(File(record.filePath))
                shareVideoFile(context, shareUri, record.title)
            }
        )
    }
}
