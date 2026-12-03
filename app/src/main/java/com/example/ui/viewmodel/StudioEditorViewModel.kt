package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppProjectEntity
import com.example.data.ProjectJsonCodec
import com.example.data.ProjectRepository
import com.example.engine.AppCompilerEngine
import com.example.engine.ExportOutcome
import com.example.engine.PackageExporter
import com.example.model.AppPermissionsCatalog
import com.example.model.AppScreen
import com.example.model.BuilderWidget
import com.example.model.ButtonAction
import com.example.model.TargetPlatform
import com.example.model.WidgetType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class EditorTab {
    VISUAL,
    HTML,
    PERMISSIONS
}

data class StudioEditorUiState(
    val project: AppProjectEntity? = null,
    val screens: List<AppScreen> = emptyList(),
    val activeScreenId: String = "",
    val htmlDraft: String = "",
    val enabledPermissions: Set<String> = emptySet(),
    val activeTab: EditorTab = EditorTab.VISUAL,
    val selectedWidgetId: String? = null,
    val isBuilding: Boolean = false,
    val buildStatusText: String = "",
    val exportOutcome: ExportOutcome? = null,
    val snackbarMessage: String? = null
) {
    val activeWidgets: List<BuilderWidget>
        get() = screens.firstOrNull { it.id == activeScreenId }?.widgets
            ?: screens.firstOrNull()?.widgets.orEmpty()
}

class StudioEditorViewModel(
    private val projectId: Long,
    private val repository: ProjectRepository,
    private val appContext: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudioEditorUiState())
    val uiState: StateFlow<StudioEditorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = repository.getProject(projectId)
            if (loaded != null) {
                val decodedScreens = ProjectJsonCodec.decodeScreens(loaded.widgetsJson)
                _uiState.update {
                    it.copy(
                        project = loaded,
                        screens = decodedScreens,
                        activeScreenId = decodedScreens.firstOrNull()?.id.orEmpty(),
                        htmlDraft = loaded.htmlCode,
                        enabledPermissions = ProjectJsonCodec.decodePermissions(loaded.permissionsJson).toSet()
                    )
                }
            }
        }
    }

    fun selectTab(tab: EditorTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectScreen(screenId: String) {
        _uiState.update { it.copy(activeScreenId = screenId, selectedWidgetId = null) }
    }

    fun addScreen(title: String) {
        val cleanTitle = title.trim().ifEmpty { "Sahifa ${_uiState.value.screens.size + 1}" }
        val newScreen = AppScreen(
            id = "scr_${UUID.randomUUID().toString().take(6)}",
            title = cleanTitle,
            widgets = listOf(
                BuilderWidget(
                    id = UUID.randomUUID().toString().take(8),
                    type = WidgetType.HEADER,
                    text = cleanTitle,
                    secondaryText = "Yangi sahifa kontenti",
                    bgColorHex = "#EEF3FF",
                    textColorHex = "#101726"
                )
            )
        )
        val updatedScreens = _uiState.value.screens + newScreen
        _uiState.update { it.copy(activeScreenId = newScreen.id, selectedWidgetId = null) }
        persistScreens(updatedScreens, switchToVisual = true)
    }

    fun deleteScreen(screenId: String) {
        val currentScreens = _uiState.value.screens
        if (currentScreens.size <= 1) return
        val updatedScreens = currentScreens.filterNot { it.id == screenId }
        val nextActive = if (_uiState.value.activeScreenId == screenId) {
            updatedScreens.first().id
        } else {
            _uiState.value.activeScreenId
        }
        _uiState.update { it.copy(activeScreenId = nextActive, selectedWidgetId = null) }
        persistScreens(updatedScreens, switchToVisual = true)
    }

    fun selectWidget(widgetId: String?) {
        _uiState.update { it.copy(selectedWidgetId = widgetId) }
    }

    fun addWidget(type: WidgetType) {
        val newWidget = when (type) {
            WidgetType.HEADER -> BuilderWidget(
                id = UUID.randomUUID().toString().take(8),
                type = WidgetType.HEADER,
                text = "Yangi Sarlavha",
                secondaryText = "Qo'shimcha izoh",
                bgColorHex = "#EEF3FF",
                textColorHex = "#101726",
                fontSizeSp = 20
            )
            WidgetType.TEXT -> BuilderWidget(
                id = UUID.randomUUID().toString().take(8),
                type = WidgetType.TEXT,
                text = "Bu yerga ilova matnini yozing.",
                textColorHex = "#334155",
                fontSizeSp = 15
            )
            WidgetType.BUTTON -> BuilderWidget(
                id = UUID.randomUUID().toString().take(8),
                type = WidgetType.BUTTON,
                text = "Bosish",
                action = ButtonAction.TOAST,
                actionValue = "Tugma muvaffaqiyatli ishladi!",
                bgColorHex = "#4F7CFF",
                textColorHex = "#FFFFFF",
                fontSizeSp = 16,
                cornerRadiusDp = 14
            )
            WidgetType.INPUT -> BuilderWidget(
                id = UUID.randomUUID().toString().take(8),
                type = WidgetType.INPUT,
                text = "Matn kiriting...",
                secondaryText = "Maydon nomi",
                bgColorHex = "#FFFFFF",
                textColorHex = "#101726",
                fontSizeSp = 15
            )
            WidgetType.CARD -> BuilderWidget(
                id = UUID.randomUUID().toString().take(8),
                type = WidgetType.CARD,
                text = "Ma'lumot kartasi",
                secondaryText = "Karta ichidagi tavsif matni",
                bgColorHex = "#FFFFFF",
                textColorHex = "#101726",
                fontSizeSp = 15
            )
            WidgetType.IMAGE_CARD -> BuilderWidget(
                id = UUID.randomUUID().toString().take(8),
                type = WidgetType.IMAGE_CARD,
                text = "Banner sarlavhasi",
                secondaryText = "Rasm URL kiriting yoki gradient ishlating",
                bgColorHex = "#4F7CFF",
                textColorHex = "#FFFFFF",
                fontSizeSp = 18
            )
            WidgetType.LIST_ITEM -> BuilderWidget(
                id = UUID.randomUUID().toString().take(8),
                type = WidgetType.LIST_ITEM,
                text = "Ro'yxat bandi",
                secondaryText = "Batafsil ko'rish uchun bosing",
                bgColorHex = "#FFFFFF",
                textColorHex = "#101726",
                fontSizeSp = 15
            )
            WidgetType.DYNAMIC_LIST -> BuilderWidget(
                id = UUID.randomUUID().toString().take(8),
                type = WidgetType.DYNAMIC_LIST,
                text = "Dinamik ro'yxat",
                secondaryText = "Kiritish + Qo'shish tugmasi orqali to'ldiriladi",
                bgColorHex = "#FFFFFF",
                textColorHex = "#101726"
            )
            WidgetType.SWITCH -> BuilderWidget(
                id = UUID.randomUUID().toString().take(8),
                type = WidgetType.SWITCH,
                text = "Bildirishnomalarni yoqish",
                bgColorHex = "#4F7CFF",
                textColorHex = "#101726",
                fontSizeSp = 15,
                checkedDefault = true
            )
            WidgetType.SLIDER -> BuilderWidget(
                id = UUID.randomUUID().toString().take(8),
                type = WidgetType.SLIDER,
                text = "Ovoz / Miqdor",
                bgColorHex = "#4F7CFF",
                textColorHex = "#101726"
            )
            WidgetType.PROGRESS -> BuilderWidget(
                id = UUID.randomUUID().toString().take(8),
                type = WidgetType.PROGRESS,
                text = "Jarayon bajarilmoqda",
                bgColorHex = "#4F7CFF",
                textColorHex = "#101726",
                fontSizeSp = 14
            )
            WidgetType.DIVIDER -> BuilderWidget(
                id = UUID.randomUUID().toString().take(8),
                type = WidgetType.DIVIDER,
                text = "Ajratgich"
            )
            WidgetType.WEB_EMBED -> BuilderWidget(
                id = UUID.randomUUID().toString().take(8),
                type = WidgetType.WEB_EMBED,
                text = "Veb sahifa",
                actionValue = "https://example.com"
            )
        }
        val currentScreens = _uiState.value.screens
        val targetId = _uiState.value.activeScreenId
        val updatedScreens = currentScreens.map { screen ->
            if (screen.id == targetId) screen.copy(widgets = screen.widgets + newWidget) else screen
        }
        persistScreens(updatedScreens, switchToVisual = true)
        _uiState.update { it.copy(selectedWidgetId = newWidget.id) }
    }

    fun updateWidget(updated: BuilderWidget) {
        val targetId = _uiState.value.activeScreenId
        val updatedScreens = _uiState.value.screens.map { screen ->
            if (screen.id == targetId) {
                screen.copy(widgets = screen.widgets.map { if (it.id == updated.id) updated else it })
            } else {
                screen
            }
        }
        persistScreens(updatedScreens, switchToVisual = true)
    }

    fun deleteWidget(widgetId: String) {
        val targetId = _uiState.value.activeScreenId
        val updatedScreens = _uiState.value.screens.map { screen ->
            if (screen.id == targetId) {
                screen.copy(widgets = screen.widgets.filterNot { it.id == widgetId })
            } else {
                screen
            }
        }
        _uiState.update {
            it.copy(selectedWidgetId = if (it.selectedWidgetId == widgetId) null else it.selectedWidgetId)
        }
        persistScreens(updatedScreens, switchToVisual = true)
    }

    fun moveWidget(widgetId: String, delta: Int) {
        val targetId = _uiState.value.activeScreenId
        val updatedScreens = _uiState.value.screens.map { screen ->
            if (screen.id == targetId) {
                val list = screen.widgets.toMutableList()
                val index = list.indexOfFirst { it.id == widgetId }
                if (index != -1) {
                    val newIndex = (index + delta).coerceIn(0, list.lastIndex)
                    if (index != newIndex) {
                        val item = list.removeAt(index)
                        list.add(newIndex, item)
                    }
                }
                screen.copy(widgets = list)
            } else {
                screen
            }
        }
        persistScreens(updatedScreens, switchToVisual = true)
    }

    private fun persistScreens(screens: List<AppScreen>, switchToVisual: Boolean) {
        val current = _uiState.value.project ?: return
        val updatedProject = current.copy(
            widgetsJson = ProjectJsonCodec.encodeScreens(screens),
            activeMode = if (switchToVisual) "VISUAL" else current.activeMode
        )
        _uiState.update { it.copy(project = updatedProject, screens = screens) }
        viewModelScope.launch { repository.updateProject(updatedProject) }
    }

    fun updateHtmlDraft(code: String) {
        _uiState.update { it.copy(htmlDraft = code) }
    }

    fun replaceHtmlWithTemplate(templateCode: String) {
        _uiState.update {
            it.copy(
                htmlDraft = templateCode,
                snackbarMessage = "Tayyor ilova kodi yuklandi — Saqlashni bosing"
            )
        }
    }

    fun insertHtmlSnippet(snippet: String) {
        val current = _uiState.value.htmlDraft
        val updated = if (current.contains("</body>", ignoreCase = true)) {
            current.replace("</body>", "  $snippet\n</body>", ignoreCase = true)
        } else {
            "$current\n$snippet"
        }
        _uiState.update { it.copy(htmlDraft = updated) }
    }

    fun saveHtmlAndCloseEditor() {
        val current = _uiState.value.project ?: return
        val html = _uiState.value.htmlDraft
        val updatedProject = current.copy(
            htmlCode = html,
            activeMode = "HTML"
        )
        _uiState.update {
            it.copy(
                project = updatedProject,
                activeTab = EditorTab.VISUAL,
                snackbarMessage = "HTML kod saqlandi! Run yoki Yuklab olishda avtomatik yig'iladi."
            )
        }
        viewModelScope.launch { repository.updateProject(updatedProject) }
    }

    fun activateVisualMode() {
        val current = _uiState.value.project ?: return
        val updated = current.copy(activeMode = "VISUAL")
        _uiState.update {
            it.copy(
                project = updated,
                snackbarMessage = "Vizual dizayn rejimi faollashtirildi"
            )
        }
        viewModelScope.launch { repository.updateProject(updated) }
    }

    fun togglePermission(permissionId: String) {
        val current = _uiState.value.project ?: return
        val updatedSet = _uiState.value.enabledPermissions.toMutableSet().apply {
            if (contains(permissionId)) remove(permissionId) else add(permissionId)
        }
        val updatedProject = current.copy(
            permissionsJson = ProjectJsonCodec.encodePermissions(updatedSet.toList())
        )
        _uiState.update {
            it.copy(
                project = updatedProject,
                enabledPermissions = updatedSet
            )
        }
        viewModelScope.launch { repository.updateProject(updatedProject) }
    }

    fun enableAllPermissions() {
        val current = _uiState.value.project ?: return
        val allIds = AppPermissionsCatalog.all.map { it.id }.toSet()
        val updatedProject = current.copy(
            permissionsJson = ProjectJsonCodec.encodePermissions(allIds.toList())
        )
        _uiState.update {
            it.copy(project = updatedProject, enabledPermissions = allIds)
        }
        viewModelScope.launch { repository.updateProject(updatedProject) }
    }

    fun clearAllPermissions() {
        val current = _uiState.value.project ?: return
        val updatedProject = current.copy(
            permissionsJson = ProjectJsonCodec.encodePermissions(emptyList())
        )
        _uiState.update {
            it.copy(project = updatedProject, enabledPermissions = emptySet())
        }
        viewModelScope.launch { repository.updateProject(updatedProject) }
    }

    fun changeTargetPlatform(platform: TargetPlatform) {
        val current = _uiState.value.project ?: return
        val updated = current.copy(targetPlatform = platform.id)
        _uiState.update {
            it.copy(
                project = updated,
                snackbarMessage = "Qurilma modeli: ${platform.displayName} (${platform.extension})"
            )
        }
        viewModelScope.launch { repository.updateProject(updated) }
    }

    fun updateIconFromPicker(uri: Uri) {
        val current = _uiState.value.project ?: return
        viewModelScope.launch {
            val path = repository.persistPickedIcon(uri)
            if (path != null) {
                val updated = current.copy(iconPath = path)
                _uiState.update {
                    it.copy(project = updated, snackbarMessage = "Ilova rasmi yangilandi")
                }
                repository.updateProject(updated)
            }
        }
    }

    fun generateManifestPreview(): String {
        val project = _uiState.value.project ?: return ""
        return AppCompilerEngine.generateManifestSource(project)
    }

    fun buildAndExportApp() {
        val project = _uiState.value.project ?: return
        if (_uiState.value.isBuilding) return
        viewModelScope.launch {
            val platform = TargetPlatform.fromId(project.targetPlatform)
            _uiState.update {
                it.copy(
                    isBuilding = true,
                    buildStatusText = "Kod va resurslar yig'ilmoqda..."
                )
            }
            delay(350)
            _uiState.update {
                it.copy(buildStatusText = "${platform.displayName} (${platform.extension}) paketi tayyorlanmoqda...")
            }
            val outcome = PackageExporter.buildAndExport(appContext, project)
            _uiState.update {
                it.copy(
                    isBuilding = false,
                    buildStatusText = "",
                    exportOutcome = outcome
                )
            }
        }
    }

    fun dismissExportOutcome() {
        _uiState.update { it.copy(exportOutcome = null) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    class Factory(
        private val projectId: Long,
        private val repository: ProjectRepository,
        private val appContext: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudioEditorViewModel(projectId, repository, appContext) as T
        }
    }
}
