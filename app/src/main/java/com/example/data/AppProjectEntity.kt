package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_projects")
data class AppProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val packageName: String,
    val targetPlatform: String,
    val iconPath: String? = null,
    val widgetsJson: String,
    val htmlCode: String,
    val activeMode: String = "VISUAL", // "VISUAL" or "HTML"
    val permissionsJson: String,
    val versionName: String = "1.0.0",
    val versionCode: Int = 1,
    val canvasBgHex: String = "#FFFFFF",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
