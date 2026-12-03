package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppBlueprint
import com.example.model.TargetPlatform
import com.example.ui.components.DeviceModelPickerSheet
import com.example.ui.components.ProjectAvatar
import com.example.ui.components.iconVector
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MintAccent
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateProjectSheet(
    onPersistIcon: suspend (Uri) -> String?,
    onCreateProject: (name: String, packageName: String, platform: TargetPlatform, iconPath: String?, blueprint: AppBlueprint) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    var projectName by remember { mutableStateOf("") }
    var packageName by remember { mutableStateOf("com.my.app") }
    var packageEditedManually by remember { mutableStateOf(false) }
    var selectedPlatform by remember { mutableStateOf(TargetPlatform.ANDROID) }
    var selectedBlueprint by remember { mutableStateOf(AppBlueprint.BLANK) }
    var selectedIconPath by remember { mutableStateOf<String?>(null) }
    var showPlatformPicker by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = onPersistIcon(uri)
                if (savedPath != null) {
                    selectedIconPath = savedPath
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Yangi ilova yaratish",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Loyiha nomi, qurilma modeli va ilova turini tanlang",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Yopish")
                }
            }

            // App Icon Picker Section
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProjectAvatar(
                        iconPath = selectedIconPath,
                        appName = projectName.ifBlank { "App" },
                        size = 64.dp,
                        cornerRadius = 16.dp
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ilova rasmi (Ikonka)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Telefon xotirasidan rasm tanlang",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("pick_icon_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (selectedIconPath == null) "Rasm tanlash" else "O'zgartirish")
                            }
                            if (selectedIconPath != null) {
                                IconButton(onClick = { selectedIconPath = null }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Rasmni olib tashlash"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Project Name Input
            OutlinedTextField(
                value = projectName,
                onValueChange = { input ->
                    projectName = input
                    nameError = null
                    if (!packageEditedManually) {
                        val slug = input.lowercase()
                            .replace(Regex("[^a-z0-9]+"), "")
                            .ifBlank { "app" }
                        packageName = "com.my.$slug"
                    }
                },
                label = { Text("Loyiha nomi") },
                placeholder = { Text("Masalan: Mening Ilovam") },
                isError = nameError != null,
                supportingText = nameError?.let { { Text(it) } },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("project_name_input")
            )

            // Package Name (com.my.app)
            OutlinedTextField(
                value = packageName,
                onValueChange = { input ->
                    packageEditedManually = true
                    packageName = input.lowercase().replace(Regex("[^a-z0-9._]"), "")
                },
                label = { Text("Paket nomi (Package ID)") },
                placeholder = { Text("com.my.app") },
                supportingText = {
                    Text(
                        text = "Standart format: com.my.ilovangiz",
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("package_name_input")
            )

            // App Blueprint / Type Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Ilova turi (Shablon)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppBlueprint.entries.forEach { bp ->
                        val active = bp == selectedBlueprint
                        Surface(
                            modifier = Modifier
                                .width(164.dp)
                                .clickable { selectedBlueprint = bp },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) MintAccent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) MintAccent else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = bp.titleUz,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (active) MintAccent else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = bp.subtitleUz,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }

            // Device Model Selector (Starts on Android, clickable to switch between Android .apk, iPhone .ipa, Windows .exe)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Qurilma modeli (Chiqish fayli)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPlatformPicker = true }
                        .testTag("device_model_selector"),
                    shape = RoundedCornerShape(16.dp),
                    color = selectedPlatform.accentColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.5.dp, selectedPlatform.accentColor.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = selectedPlatform.accentColor.copy(alpha = 0.2f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = selectedPlatform.iconVector(),
                                    contentDescription = selectedPlatform.displayName,
                                    tint = selectedPlatform.accentColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = selectedPlatform.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = selectedPlatform.accentColor.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = selectedPlatform.extension,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = selectedPlatform.accentColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = selectedPlatform.descriptionUz,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Modelni o'zgartirish",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val trimmed = projectName.trim()
                    if (trimmed.isEmpty()) {
                        nameError = "Iltimos, loyiha nomini kiriting"
                    } else {
                        val validPkg = packageName.trim().ifEmpty { "com.my.app" }
                        onCreateProject(trimmed, validPkg, selectedPlatform, selectedIconPath, selectedBlueprint)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("start_project_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricCobalt,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Rounded.RocketLaunch, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Boshlash",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showPlatformPicker) {
        DeviceModelPickerSheet(
            selectedPlatform = selectedPlatform,
            onSelect = { selectedPlatform = it },
            onDismiss = { showPlatformPicker = false }
        )
    }
}
