package com.example.data

import android.content.Context
import android.net.Uri
import com.example.model.AppBlueprint
import com.example.model.AppPermissionsCatalog
import com.example.model.AppScreen
import com.example.model.BuilderWidget
import com.example.model.ButtonAction
import com.example.model.DefaultProjectTemplates
import com.example.model.TargetPlatform
import com.example.model.WidgetType
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

private data class WidgetDto(
    val id: String = "",
    val type: String = "text",
    val text: String = "",
    val secondaryText: String = "",
    val action: String = "toast",
    val actionValue: String = "",
    val targetScreenId: String = "",
    val imageUrl: String = "",
    val bgColorHex: String = "#4F7CFF",
    val textColorHex: String = "#FFFFFF",
    val fontSizeSp: Int = 16,
    val cornerRadiusDp: Int = 14,
    val fullWidth: Boolean = true,
    val checkedDefault: Boolean = false
)

private data class ScreenDto(
    val id: String = "",
    val title: String = "Sahifa",
    val widgets: List<WidgetDto> = emptyList()
)

private data class ScreensWrapperDto(
    val screens: List<ScreenDto> = emptyList()
)

object ProjectJsonCodec {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val widgetListType = Types.newParameterizedType(List::class.java, WidgetDto::class.java)
    private val widgetAdapter = moshi.adapter<List<WidgetDto>>(widgetListType)
    private val screensWrapperAdapter = moshi.adapter(ScreensWrapperDto::class.java)

    private val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
    private val stringListAdapter = moshi.adapter<List<String>>(stringListType)

    private fun BuilderWidget.toDto() = WidgetDto(
        id = id,
        type = type.id,
        text = text,
        secondaryText = secondaryText,
        action = action.id,
        actionValue = actionValue,
        targetScreenId = targetScreenId,
        imageUrl = imageUrl,
        bgColorHex = bgColorHex,
        textColorHex = textColorHex,
        fontSizeSp = fontSizeSp,
        cornerRadiusDp = cornerRadiusDp,
        fullWidth = fullWidth,
        checkedDefault = checkedDefault
    )

    private fun WidgetDto.toModel() = BuilderWidget(
        id = id.ifBlank { UUID.randomUUID().toString().take(8) },
        type = WidgetType.fromId(type),
        text = text,
        secondaryText = secondaryText,
        action = ButtonAction.fromId(action),
        actionValue = actionValue,
        targetScreenId = targetScreenId,
        imageUrl = imageUrl,
        bgColorHex = bgColorHex,
        textColorHex = textColorHex,
        fontSizeSp = fontSizeSp,
        cornerRadiusDp = cornerRadiusDp,
        fullWidth = fullWidth,
        checkedDefault = checkedDefault
    )

    fun encodeWidgets(widgets: List<BuilderWidget>): String =
        widgetAdapter.toJson(widgets.map { it.toDto() })

    fun decodeWidgets(json: String): List<BuilderWidget> {
        return try {
            val trimmed = json.trim()
            if (trimmed.startsWith("{")) {
                decodeScreens(trimmed).firstOrNull()?.widgets.orEmpty()
            } else {
                widgetAdapter.fromJson(trimmed).orEmpty().map { it.toModel() }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun encodeScreens(screens: List<AppScreen>): String {
        val dto = ScreensWrapperDto(
            screens = screens.map { s ->
                ScreenDto(
                    id = s.id,
                    title = s.title,
                    widgets = s.widgets.map { it.toDto() }
                )
            }
        )
        return screensWrapperAdapter.toJson(dto)
    }

    fun decodeScreens(json: String): List<AppScreen> {
        return try {
            val trimmed = json.trim()
            if (trimmed.startsWith("{")) {
                val wrapper = screensWrapperAdapter.fromJson(trimmed)
                val parsed = wrapper?.screens.orEmpty().map { s ->
                    AppScreen(
                        id = s.id.ifBlank { UUID.randomUUID().toString().take(8) },
                        title = s.title.ifBlank { "Bosh sahifa" },
                        widgets = s.widgets.map { it.toModel() }
                    )
                }
                parsed.ifEmpty {
                    listOf(AppScreen(id = "scr_home", title = "Bosh sahifa", widgets = emptyList()))
                }
            } else {
                val legacyWidgets = widgetAdapter.fromJson(trimmed).orEmpty().map { it.toModel() }
                listOf(AppScreen(id = "scr_home", title = "Bosh sahifa", widgets = legacyWidgets))
            }
        } catch (_: Exception) {
            listOf(AppScreen(id = "scr_home", title = "Bosh sahifa", widgets = emptyList()))
        }
    }

    fun encodePermissions(ids: List<String>): String =
        stringListAdapter.toJson(ids.distinct())

    fun decodePermissions(json: String): List<String> {
        return try {
            stringListAdapter.fromJson(json) ?: AppPermissionsCatalog.defaultEnabledIds
        } catch (_: Exception) {
            AppPermissionsCatalog.defaultEnabledIds
        }
    }
}

class ProjectRepository(
    private val dao: AppProjectDao,
    private val appContext: Context
) {
    val allProjects: Flow<List<AppProjectEntity>> = dao.observeAllProjects()

    fun observeProject(id: Long): Flow<AppProjectEntity?> = dao.observeProjectById(id)

    suspend fun getProject(id: Long): AppProjectEntity? = dao.getProjectById(id)

    suspend fun createProject(
        name: String,
        packageName: String,
        platform: TargetPlatform,
        iconPath: String?,
        blueprint: AppBlueprint = AppBlueprint.BLANK
    ): Long {
        val cleanName = name.trim().ifEmpty { "Mening Ilovam" }
        val cleanPkg = packageName.trim().ifEmpty { "com.my.app" }
        val starterScreens = DefaultProjectTemplates.starterScreens(cleanName, blueprint)
        val starterHtml = DefaultProjectTemplates.starterHtml(cleanName, cleanPkg, platform, blueprint)
        val now = System.currentTimeMillis()
        val entity = AppProjectEntity(
            name = cleanName,
            packageName = cleanPkg,
            targetPlatform = platform.id,
            iconPath = iconPath,
            widgetsJson = ProjectJsonCodec.encodeScreens(starterScreens),
            htmlCode = starterHtml,
            activeMode = "VISUAL",
            permissionsJson = ProjectJsonCodec.encodePermissions(AppPermissionsCatalog.defaultEnabledIds),
            createdAt = now,
            updatedAt = now
        )
        return dao.insertProject(entity)
    }

    suspend fun updateProject(project: AppProjectEntity) {
        dao.updateProject(project.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteProject(id: Long) {
        val existing = dao.getProjectById(id)
        existing?.iconPath?.let { path ->
            runCatching { File(path).delete() }
        }
        dao.deleteProjectById(id)
    }

    suspend fun persistPickedIcon(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val iconsDir = File(appContext.filesDir, "project_icons").apply { mkdirs() }
            val outFile = File(iconsDir, "icon_${System.currentTimeMillis()}.png")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            outFile.absolutePath
        }.getOrNull()
    }
}
