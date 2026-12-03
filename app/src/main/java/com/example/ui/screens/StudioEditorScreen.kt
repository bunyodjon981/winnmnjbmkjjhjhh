package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.engine.ExportOutcome
import com.example.model.TargetPlatform
import com.example.ui.components.DeviceModelPickerSheet
import com.example.ui.components.PlatformBadge
import com.example.ui.components.ProjectAvatar
import com.example.ui.screens.editor.HtmlCodeSection
import com.example.ui.screens.editor.PermissionsSection
import com.example.ui.screens.editor.VisualCanvasSection
import com.example.ui.theme.AndroidGreen
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MintAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.viewmodel.EditorTab
import com.example.ui.viewmodel.StudioEditorViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioEditorScreen(
    viewModel: StudioEditorViewModel,
    onBack: () -> Unit,
    onRunApp: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showPlatformPicker by remember { mutableStateOf(false) }
    var pendingAndroidFile by remember { mutableStateOf<File?>(null) }

    val iconPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.updateIconFromPicker(uri)
        }
    }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.android.package-archive")
    ) { destUri ->
        val srcFile = pendingAndroidFile
        if (destUri != null && srcFile != null && srcFile.exists()) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(destUri)?.use { out ->
                        srcFile.inputStream().use { input -> input.copyTo(out) }
                    }
                }.onSuccess {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "APK fayl muvaffaqiyatli yuklab olindi!", Toast.LENGTH_LONG).show()
                    }
                }.onFailure { err ->
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Xatolik: ${err.localizedMessage}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val project = uiState.project
    if (project == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = ElectricCobalt)
        }
        return
    }

    val platform = TargetPlatform.fromId(project.targetPlatform)

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Ortga"
                            )
                        }
                        Box(
                            modifier = Modifier.clickable {
                                iconPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            ProjectAvatar(
                                iconPath = project.iconPath,
                                appName = project.name,
                                size = 40.dp,
                                cornerRadius = 11.dp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = project.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = project.packageName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        PlatformBadge(
                            platform = platform,
                            modifier = Modifier
                                .clickable { showPlatformPicker = true }
                                .testTag("editor_platform_badge")
                        )
                    }

                    // Top Navigation Tabs: Vizual Dizayn | HTML Kod | Ruxsatlar
                    val tabIndex = uiState.activeTab.ordinal
                    TabRow(
                        selectedTabIndex = tabIndex,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = ElectricCobalt,
                        indicator = { tabPositions ->
                            if (tabIndex < tabPositions.size) {
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[tabIndex]),
                                    color = ElectricCobalt
                                )
                            }
                        }
                    ) {
                        Tab(
                            selected = uiState.activeTab == EditorTab.VISUAL,
                            onClick = { viewModel.selectTab(EditorTab.VISUAL) },
                            modifier = Modifier.testTag("tab_visual"),
                            text = { Text("Dizayn", maxLines = 1) },
                            icon = { Icon(Icons.Rounded.DesignServices, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                        Tab(
                            selected = uiState.activeTab == EditorTab.HTML,
                            onClick = { viewModel.selectTab(EditorTab.HTML) },
                            modifier = Modifier.testTag("tab_html"),
                            text = { Text("HTML Kod", maxLines = 1) },
                            icon = { Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                        Tab(
                            selected = uiState.activeTab == EditorTab.PERMISSIONS,
                            onClick = { viewModel.selectTab(EditorTab.PERMISSIONS) },
                            modifier = Modifier.testTag("tab_permissions"),
                            text = { Text("Ruxsatlar (${uiState.enabledPermissions.size})", maxLines = 1) },
                            icon = { Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { viewModel.buildAndExportApp() },
                        modifier = Modifier
                            .weight(1.25f)
                            .height(50.dp)
                            .testTag("download_app_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, ElectricCobalt)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            tint = ElectricCobalt,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Ilovani yuklab olish",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = { onRunApp(project.id) },
                        modifier = Modifier
                            .weight(0.85f)
                            .height(50.dp)
                            .testTag("run_app_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MintAccent,
                            contentColor = ObsidianBg
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Run",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.activeTab) {
                EditorTab.VISUAL -> VisualCanvasSection(
                    project = project,
                    screens = uiState.screens,
                    activeScreenId = uiState.activeScreenId,
                    widgets = uiState.activeWidgets,
                    selectedWidgetId = uiState.selectedWidgetId,
                    onSelectScreen = viewModel::selectScreen,
                    onAddScreen = viewModel::addScreen,
                    onDeleteScreen = viewModel::deleteScreen,
                    onSelectWidget = viewModel::selectWidget,
                    onAddWidget = viewModel::addWidget,
                    onUpdateWidget = viewModel::updateWidget,
                    onDeleteWidget = viewModel::deleteWidget,
                    onMoveWidget = viewModel::moveWidget,
                    onOpenHtmlEditor = { viewModel.selectTab(EditorTab.HTML) },
                    onActivateVisualMode = viewModel::activateVisualMode
                )
                EditorTab.HTML -> HtmlCodeSection(
                    appName = project.name,
                    htmlCode = uiState.htmlDraft,
                    isHtmlModeActive = project.activeMode.equals("HTML", ignoreCase = true),
                    onHtmlChange = viewModel::updateHtmlDraft,
                    onLoadTemplate = viewModel::replaceHtmlWithTemplate,
                    onInsertSnippet = viewModel::insertHtmlSnippet,
                    onSaveAndClose = viewModel::saveHtmlAndCloseEditor
                )
                EditorTab.PERMISSIONS -> PermissionsSection(
                    platform = platform,
                    enabledPermissions = uiState.enabledPermissions,
                    manifestPreview = viewModel.generateManifestPreview(),
                    onTogglePermission = viewModel::togglePermission,
                    onEnableAll = viewModel::enableAllPermissions,
                    onClearAll = viewModel::clearAllPermissions
                )
            }

            if (uiState.isBuilding) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBg.copy(alpha = 0.78f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, ElectricCobalt)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator(color = MintAccent)
                            Text(
                                text = uiState.buildStatusText,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPlatformPicker) {
        DeviceModelPickerSheet(
            selectedPlatform = platform,
            onSelect = viewModel::changeTargetPlatform,
            onDismiss = { showPlatformPicker = false }
        )
    }

    uiState.exportOutcome?.let { outcome ->
        ModalBottomSheet(
            onDismissRequest = viewModel::dismissExportOutcome,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            ExportOutcomeContent(
                outcome = outcome,
                projectName = project.name,
                packageName = project.packageName,
                permissionsCount = uiState.enabledPermissions.size,
                onSaveAndroidApkInPlace = { file, fileName ->
                    pendingAndroidFile = file
                    createDocumentLauncher.launch(fileName)
                },
                onShareFile = { file, mime ->
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = mime
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Ilovani ulashish"))
                },
                onRunNow = {
                    viewModel.dismissExportOutcome()
                    onRunApp(project.id)
                },
                onDismiss = viewModel::dismissExportOutcome
            )
        }
    }
}

@Composable
private fun ExportOutcomeContent(
    outcome: ExportOutcome,
    projectName: String,
    packageName: String,
    permissionsCount: Int,
    onSaveAndroidApkInPlace: (File, String) -> Unit,
    onShareFile: (File, String) -> Unit,
    onRunNow: () -> Unit,
    onDismiss: () -> Unit
) {
    var showManifest by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .navigationBarsPadding()
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        when (outcome) {
            is ExportOutcome.AndroidInPlaceReady -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = AndroidGreen,
                        modifier = Modifier.size(34.dp)
                    )
                    Column {
                        Text(
                            text = "Android APK tayyor!",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Shu joyning o'zida APK faylni yuklab oling yoki ishga tushiring",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, AndroidGreen.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Fayl: ${outcome.fileName}", style = MaterialTheme.typography.titleSmall)
                        Text("Paket: $packageName", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "Hajmi: ${formatFileSize(outcome.sizeBytes)} • $permissionsCount ta ruxsat",
                            style = MaterialTheme.typography.bodySmall,
                            color = AndroidGreen
                        )
                    }
                }

                Button(
                    onClick = { onSaveAndroidApkInPlace(outcome.internalFile, outcome.fileName) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AndroidGreen,
                        contentColor = ObsidianBg
                    )
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("APK ni yuklab olish (Saqlash)", fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onShareFile(outcome.internalFile, TargetPlatform.ANDROID.mimeType)
                        },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ulashish")
                    }
                    OutlinedButton(
                        onClick = onRunNow,
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Run")
                    }
                }

                TextButton(onClick = { showManifest = !showManifest }) {
                    Text(if (showManifest) "AndroidManifest.xml ni yopish" else "AndroidManifest.xml ni ko'rish")
                }
                if (showManifest) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianBg
                    ) {
                        Text(
                            text = outcome.manifestPreview,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp
                            ),
                            color = Color(0xFF93C5FD),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            is ExportOutcome.SavedToDownloads -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FolderOpen,
                        contentDescription = null,
                        tint = outcome.platform.accentColor,
                        modifier = Modifier.size(34.dp)
                    )
                    Column {
                        Text(
                            text = "${outcome.platform.displayName} paketi yuklandi!",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Fayl telefoningizning Download papkasiga saqlandi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, outcome.platform.accentColor.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Ilova: $projectName", style = MaterialTheme.typography.titleSmall)
                        Text("Fayl nomi: ${outcome.fileName}", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "Joylashuv: ${outcome.displayLocation}",
                            style = MaterialTheme.typography.labelSmall,
                            color = outcome.platform.accentColor
                        )
                        Text(
                            text = "Hajmi: ${formatFileSize(outcome.sizeBytes)} • $permissionsCount ta ruxsat",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onShareFile(outcome.internalShareFile, outcome.platform.mimeType) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ulashish")
                    }
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt)
                    ) {
                        Text("Tayyor")
                    }
                }
            }

            is ExportOutcome.Error -> {
                Text("Xatolik yuz berdi", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.error)
                Text(outcome.message, style = MaterialTheme.typography.bodyMedium)
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Yopish")
                }
            }
        }
    }
}

private fun formatFileSize(bytes: Long): String {
    return if (bytes < 1024) "$bytes B" else "${(bytes / 1024.0).let { String.format("%.1f", it) }} KB"
}
