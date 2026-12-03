package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AndroidGreen
import com.example.ui.theme.IosBlue
import com.example.ui.theme.WindowsCyan

enum class TargetPlatform(
    val id: String,
    val displayName: String,
    val extension: String,
    val mimeType: String,
    val descriptionUz: String,
    val deviceFrameLabel: String,
    val accentColor: Color
) {
    ANDROID(
        id = "android",
        displayName = "Android",
        extension = ".apk",
        mimeType = "application/vnd.android.package-archive",
        descriptionUz = "Android telefon va planshetlar uchun tayyor ilova (.apk)",
        deviceFrameLabel = "Android Mobil Ekran",
        accentColor = AndroidGreen
    ),
    IPHONE(
        id = "iphone",
        displayName = "iPhone (iOS)",
        extension = ".ipa",
        mimeType = "application/octet-stream",
        descriptionUz = "iPhone o'qiydigan iOS ilova paketi (.ipa)",
        deviceFrameLabel = "iPhone iOS Ekran",
        accentColor = IosBlue
    ),
    WINDOWS(
        id = "windows",
        displayName = "Windows Kompyuter",
        extension = ".exe",
        mimeType = "application/x-msdownload",
        descriptionUz = "Windows kompyuterlar uchun ish stoli dasturi (.exe)",
        deviceFrameLabel = "Windows 11 Oyna",
        accentColor = WindowsCyan
    );

    companion object {
        fun fromId(id: String): TargetPlatform =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: ANDROID
    }
}
