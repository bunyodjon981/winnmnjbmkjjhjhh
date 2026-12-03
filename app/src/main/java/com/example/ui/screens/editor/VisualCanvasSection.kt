package com.example.ui.screens.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LinearScale
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SmartButton
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppProjectEntity
import com.example.model.AppScreen
import com.example.model.BuilderWidget
import com.example.model.ButtonAction
import com.example.model.TargetPlatform
import com.example.model.WidgetType
import com.example.ui.components.ProjectAvatar
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.MintAccent

@Composable
fun VisualCanvasSection(
    project: AppProjectEntity,
    screens: List<AppScreen>,
    activeScreenId: String,
    widgets: List<BuilderWidget>,
    selectedWidgetId: String?,
    onSelectScreen: (String) -> Unit,
    onAddScreen: (String) -> Unit,
    onDeleteScreen: (String) -> Unit,
    onSelectWidget: (String?) -> Unit,
    onAddWidget: (WidgetType) -> Unit,
    onUpdateWidget: (BuilderWidget) -> Unit,
    onDeleteWidget: (String) -> Unit,
    onMoveWidget: (String, Int) -> Unit,
    onOpenHtmlEditor: () -> Unit,
    onActivateVisualMode: () -> Unit
) {
    val platform = TargetPlatform.fromId(project.targetPlatform)
    val selectedWidget = remember(widgets, selectedWidgetId) {
        widgets.firstOrNull { it.id == selectedWidgetId }
    }
    var showAddScreenDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        if (project.activeMode.equals("HTML", ignoreCase = true)) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                color = MintAccent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Code,
                            contentDescription = null,
                            tint = MintAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "HTML rejim faol",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Run va Yuklab olishda HTML kodingiz avtomatik yig'iladi",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        TextButton(onClick = onOpenHtmlEditor) {
                            Text("HTML", color = MintAccent)
                        }
                        TextButton(onClick = onActivateVisualMode) {
                            Text("Vizualga")
                        }
                    }
                }
            }
        }

        // Multi-Screen Switcher Bar
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(screens, key = { it.id }) { scr ->
                val active = scr.id == activeScreenId
                Surface(
                    modifier = Modifier
                        .clickable { onSelectScreen(scr.id) }
                        .testTag("screen_chip_${scr.id}"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) ElectricCobalt else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, if (active) ElectricCobalt else MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = scr.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        if (screens.size > 1 && active) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Sahifani o'chirish",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { onDeleteScreen(scr.id) }
                            )
                        }
                    }
                }
            }
            item {
                Surface(
                    modifier = Modifier
                        .clickable { showAddScreenDialog = true }
                        .testTag("add_screen_button"),
                    shape = RoundedCornerShape(10.dp),
                    color = MintAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = MintAccent, modifier = Modifier.size(15.dp))
                        Text("Sahifa", style = MaterialTheme.typography.labelMedium, color = MintAccent)
                    }
                }
            }
        }

        // Component Palette (Sketchware-style)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 8.dp)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(WidgetType.entries) { widgetType ->
                    Surface(
                        modifier = Modifier
                            .clickable { onAddWidget(widgetType) }
                            .testTag("palette_${widgetType.id}"),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = widgetType.icon(),
                                contentDescription = widgetType.shortLabel,
                                tint = ElectricCobalt,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = widgetType.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Adaptive Target Device Frame
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            AdaptiveDeviceCanvas(
                project = project,
                platform = platform,
                activeScreenTitle = screens.firstOrNull { it.id == activeScreenId }?.title ?: project.packageName,
                widgets = widgets,
                selectedWidgetId = selectedWidgetId,
                onSelectWidget = onSelectWidget,
                onMoveWidget = onMoveWidget,
                onDeleteWidget = onDeleteWidget
            )
        }
    }

    if (selectedWidget != null) {
        WidgetPropertySheet(
            widget = selectedWidget,
            screens = screens,
            onUpdate = onUpdateWidget,
            onDelete = { onDeleteWidget(selectedWidget.id) },
            onDismiss = { onSelectWidget(null) }
        )
    }

    if (showAddScreenDialog) {
        var newScreenName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddScreenDialog = false },
            title = { Text("Yangi sahifa qo'shish") },
            text = {
                OutlinedTextField(
                    value = newScreenName,
                    onValueChange = { newScreenName = it },
                    label = { Text("Sahifa nomi") },
                    placeholder = { Text("Masalan: Profil, Sozlamalar, Savat") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddScreen(newScreenName)
                        showAddScreenDialog = false
                    }
                ) {
                    Text("Qo'shish")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddScreenDialog = false }) {
                    Text("Bekor qilish")
                }
            }
        )
    }
}

@Composable
private fun AdaptiveDeviceCanvas(
    project: AppProjectEntity,
    platform: TargetPlatform,
    activeScreenTitle: String,
    widgets: List<BuilderWidget>,
    selectedWidgetId: String?,
    onSelectWidget: (String?) -> Unit,
    onMoveWidget: (String, Int) -> Unit,
    onDeleteWidget: (String) -> Unit
) {
    val frameCorner = when (platform) {
        TargetPlatform.ANDROID -> 24.dp
        TargetPlatform.IPHONE -> 34.dp
        TargetPlatform.WINDOWS -> 12.dp
    }
    val maxCanvasWidth = when (platform) {
        TargetPlatform.ANDROID -> 380.dp
        TargetPlatform.IPHONE -> 365.dp
        TargetPlatform.WINDOWS -> 640.dp
    }
    val canvasBg = when (platform) {
        TargetPlatform.ANDROID -> Color(0xFFF7F9FC)
        TargetPlatform.IPHONE -> Color(0xFFF2F2F7)
        TargetPlatform.WINDOWS -> Color(0xFFF3F3F3)
    }

    Surface(
        modifier = Modifier
            .widthIn(max = maxCanvasWidth)
            .fillMaxSize()
            .padding(bottom = 8.dp),
        shape = RoundedCornerShape(frameCorner),
        color = canvasBg,
        border = BorderStroke(
            width = if (platform == TargetPlatform.WINDOWS) 2.dp else 3.dp,
            color = platform.accentColor.copy(alpha = 0.55f)
        )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            when (platform) {
                TargetPlatform.ANDROID -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFFFFF))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProjectAvatar(project.iconPath, project.name, size = 30.dp, cornerRadius = 8.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = project.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF101726),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activeScreenTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF64748B),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "APK",
                            style = MaterialTheme.typography.labelSmall,
                            color = platform.accentColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    HorizontalDivider(color = Color(0xFFE2E8F0))
                }
                TargetPlatform.IPHONE -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFFFFF))
                            .padding(top = 8.dp, bottom = 10.dp, start = 16.dp, end = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .width(84.dp)
                                .height(20.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0xFF0E1117))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ProjectAvatar(project.iconPath, project.name, size = 26.dp, cornerRadius = 7.dp)
                            Text(
                                text = "${project.name} • $activeScreenTitle",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF101726),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "IPA",
                                style = MaterialTheme.typography.labelSmall,
                                color = platform.accentColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    HorizontalDivider(color = Color(0xFFD1D1D6))
                }
                TargetPlatform.WINDOWS -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFFFFF))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ProjectAvatar(project.iconPath, project.name, size = 22.dp, cornerRadius = 5.dp)
                            Text(
                                text = "${project.name} — $activeScreenTitle (.exe)",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF101726),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFCBD5E1)))
                            Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF94A3B8)))
                            Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                        }
                    }
                    HorizontalDivider(color = Color(0xFF0078D4), thickness = 2.dp)
                }
            }

            if (widgets.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "Sahifa bo'sh",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF334155)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Yuqoridagi komponentlardan tugma, dinamik ro'yxat, rasm yoki karta qo'shing",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(widgets, key = { it.id }) { widget ->
                        val isSelected = widget.id == selectedWidgetId
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            2.dp,
                                            ElectricCobalt,
                                            RoundedCornerShape(12.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { onSelectWidget(widget.id) }
                                .padding(if (isSelected) 4.dp else 0.dp)
                        ) {
                            Column {
                                WidgetCanvasPreviewItem(widget)
                                if (isSelected) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { onMoveWidget(widget.id, -1) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Rounded.ArrowUpward, "Yuqoriga", tint = ElectricCobalt, modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = { onMoveWidget(widget.id, 1) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Rounded.ArrowDownward, "Pastga", tint = ElectricCobalt, modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = { onDeleteWidget(widget.id) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Rounded.DeleteOutline, "O'chirish", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetCanvasPreviewItem(widget: BuilderWidget) {
    val bgColor = parseHexColor(widget.bgColorHex, Color(0xFF4F7CFF))
    val fgColor = parseHexColor(widget.textColorHex, Color(0xFF101726))

    when (widget.type) {
        WidgetType.HEADER -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = bgColor
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = widget.text,
                        fontSize = widget.fontSizeSp.sp,
                        fontWeight = FontWeight.Bold,
                        color = fgColor
                    )
                    if (widget.secondaryText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = widget.secondaryText,
                            fontSize = 12.sp,
                            color = fgColor.copy(alpha = 0.75f)
                        )
                    }
                }
            }
        }
        WidgetType.TEXT -> {
            Text(
                text = widget.text,
                fontSize = widget.fontSizeSp.sp,
                color = fgColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            )
        }
        WidgetType.BUTTON -> {
            Surface(
                modifier = if (widget.fullWidth) Modifier.fillMaxWidth() else Modifier,
                shape = RoundedCornerShape(widget.cornerRadiusDp.dp),
                color = bgColor
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = widget.text,
                        fontSize = widget.fontSizeSp.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = fgColor
                    )
                }
            }
        }
        WidgetType.INPUT -> {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (widget.secondaryText.isNotBlank()) {
                    Text(
                        text = widget.secondaryText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF475569),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                ) {
                    Text(
                        text = widget.text,
                        fontSize = widget.fontSizeSp.sp,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }
        }
        WidgetType.CARD -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = bgColor,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = widget.text,
                        fontSize = widget.fontSizeSp.sp,
                        fontWeight = FontWeight.Bold,
                        color = fgColor
                    )
                    if (widget.secondaryText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = widget.secondaryText,
                            fontSize = 13.sp,
                            color = fgColor.copy(alpha = 0.72f)
                        )
                    }
                }
            }
        }
        WidgetType.IMAGE_CARD -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(bgColor, MintAccent)))
                    .padding(14.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Column {
                    Text(
                        text = widget.text,
                        fontSize = widget.fontSizeSp.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (widget.secondaryText.isNotBlank()) {
                        Text(
                            text = widget.secondaryText,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }
        WidgetType.LIST_ITEM -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(widget.text, fontWeight = FontWeight.SemiBold, fontSize = widget.fontSizeSp.sp, color = Color(0xFF101726))
                        if (widget.secondaryText.isNotBlank()) {
                            Text(widget.secondaryText, fontSize = 12.sp, color = Color(0xFF64748B))
                        }
                    }
                    Text("›", fontSize = 20.sp, color = Color(0xFF94A3B8))
                }
            }
        }
        WidgetType.DYNAMIC_LIST -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, ElectricCobalt.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.DynamicFeed, contentDescription = null, tint = ElectricCobalt, modifier = Modifier.size(16.dp))
                        Text(widget.text, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF101726))
                    }
                    if (widget.secondaryText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(widget.secondaryText, fontSize = 12.sp, color = Color(0xFF64748B))
                    }
                }
            }
        }
        WidgetType.SWITCH -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(widget.text, fontWeight = FontWeight.Medium, fontSize = widget.fontSizeSp.sp, color = Color(0xFF101726))
                    Switch(checked = widget.checkedDefault, onCheckedChange = null)
                }
            }
        }
        WidgetType.SLIDER -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(widget.text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF101726))
                        Text("50%", fontSize = 12.sp, color = ElectricCobalt)
                    }
                    Slider(value = 0.5f, onValueChange = {})
                }
            }
        }
        WidgetType.PROGRESS -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(widget.text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF101726))
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { 0.68f },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp))
                    )
                }
            }
        }
        WidgetType.DIVIDER -> {
            HorizontalDivider(color = Color(0xFFCBD5E1), modifier = Modifier.padding(vertical = 6.dp))
        }
        WidgetType.WEB_EMBED -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFCBD5E1))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = ElectricCobalt)
                    Column {
                        Text(widget.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color(0xFF101726))
                        Text(widget.actionValue.ifBlank { "https://example.com" }, fontSize = 12.sp, color = Color(0xFF64748B))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WidgetPropertySheet(
    widget: BuilderWidget,
    screens: List<AppScreen>,
    onUpdate: (BuilderWidget) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var text by remember(widget.id) { mutableStateOf(widget.text) }
    var secondary by remember(widget.id) { mutableStateOf(widget.secondaryText) }
    var action by remember(widget.id) { mutableStateOf(widget.action) }
    var actionValue by remember(widget.id) { mutableStateOf(widget.actionValue) }
    var targetScreenId by remember(widget.id) {
        mutableStateOf(widget.targetScreenId.ifBlank { screens.firstOrNull()?.id.orEmpty() })
    }
    var imageUrl by remember(widget.id) { mutableStateOf(widget.imageUrl) }
    var bgHex by remember(widget.id) { mutableStateOf(widget.bgColorHex) }
    var textHex by remember(widget.id) { mutableStateOf(widget.textColorHex) }
    var fontSize by remember(widget.id) { mutableStateOf(widget.fontSizeSp.toFloat()) }

    val colorSwatches = listOf("#4F7CFF", "#00B894", "#FF7B54", "#8B5CF6", "#101726", "#EEF3FF", "#FFFFFF")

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Komponentni tahrirlash: ${widget.type.shortLabel}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (widget.type != WidgetType.DIVIDER) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Asosiy matn") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            if (widget.type in setOf(
                    WidgetType.HEADER,
                    WidgetType.CARD,
                    WidgetType.IMAGE_CARD,
                    WidgetType.INPUT,
                    WidgetType.LIST_ITEM,
                    WidgetType.DYNAMIC_LIST
                )
            ) {
                OutlinedTextField(
                    value = secondary,
                    onValueChange = { secondary = it },
                    label = { Text("Qo'shimcha matn / Izoh") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            if (widget.type == WidgetType.IMAGE_CARD) {
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Rasm URL manzili (ixtiyoriy)") },
                    placeholder = { Text("https://...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            if (widget.type == WidgetType.BUTTON) {
                Text("Bosilganda amali (onClick):", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ButtonAction.entries.forEach { act ->
                        FilterChip(
                            selected = action == act,
                            onClick = { action = act },
                            label = { Text(act.labelUz) }
                        )
                    }
                }
                if (action == ButtonAction.NAVIGATE_SCREEN) {
                    Text("Qaysi sahifaga o'tsin:", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        screens.forEach { scr ->
                            FilterChip(
                                selected = targetScreenId == scr.id,
                                onClick = { targetScreenId = scr.id },
                                label = { Text(scr.title) }
                            )
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = actionValue,
                        onValueChange = { actionValue = it },
                        label = {
                            Text(
                                when (action) {
                                    ButtonAction.OPEN_URL -> "Veb manzil (URL)"
                                    ButtonAction.SHARE_TEXT -> "Ulashiladigan matn"
                                    else -> "Xabar / Natija matni"
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            if (widget.type == WidgetType.WEB_EMBED) {
                OutlinedTextField(
                    value = actionValue,
                    onValueChange = { actionValue = it },
                    label = { Text("WebView URL manzili") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            if (widget.type in setOf(WidgetType.BUTTON, WidgetType.HEADER, WidgetType.CARD, WidgetType.IMAGE_CARD)) {
                Text("Fon rangi:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colorSwatches.forEach { hex ->
                        val c = parseHexColor(hex, ElectricCobalt)
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    width = if (bgHex.equals(hex, true)) 3.dp else 1.dp,
                                    color = if (bgHex.equals(hex, true)) MintAccent else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable {
                                    bgHex = hex
                                    textHex = if (hex == "#FFFFFF" || hex == "#EEF3FF") "#101726" else "#FFFFFF"
                                }
                        )
                    }
                }
            }

            Column {
                Text("Shrift o'lchami: ${fontSize.toInt()} sp", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = fontSize,
                    onValueChange = { fontSize = it },
                    valueRange = 12f..28f
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onDelete()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("O'chirish", color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = {
                        onUpdate(
                            widget.copy(
                                text = text,
                                secondaryText = secondary,
                                action = action,
                                actionValue = actionValue,
                                targetScreenId = targetScreenId,
                                imageUrl = imageUrl,
                                bgColorHex = bgHex,
                                textColorHex = textHex,
                                fontSizeSp = fontSize.toInt()
                            )
                        )
                        onDismiss()
                    },
                    modifier = Modifier.weight(1.4f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt)
                ) {
                    Text("Saqlash", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun WidgetType.icon(): ImageVector = when (this) {
    WidgetType.HEADER -> Icons.Rounded.Title
    WidgetType.TEXT -> Icons.Rounded.TextFields
    WidgetType.BUTTON -> Icons.Rounded.SmartButton
    WidgetType.INPUT -> Icons.Rounded.EditNote
    WidgetType.CARD -> Icons.Rounded.CreditCard
    WidgetType.IMAGE_CARD -> Icons.Rounded.Image
    WidgetType.LIST_ITEM -> Icons.Rounded.List
    WidgetType.DYNAMIC_LIST -> Icons.Rounded.DynamicFeed
    WidgetType.SWITCH -> Icons.Rounded.ToggleOn
    WidgetType.SLIDER -> Icons.Rounded.Tune
    WidgetType.PROGRESS -> Icons.Rounded.LinearScale
    WidgetType.DIVIDER -> Icons.Rounded.HorizontalRule
    WidgetType.WEB_EMBED -> Icons.Rounded.Public
}

private fun parseHexColor(hex: String, fallback: Color): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}
