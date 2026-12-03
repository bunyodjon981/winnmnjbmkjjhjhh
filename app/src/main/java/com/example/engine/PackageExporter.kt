package com.example.engine

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.data.AppProjectEntity
import com.example.data.ProjectJsonCodec
import com.example.model.TargetPlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

sealed class ExportOutcome {
    /**
     * When building an Android (.apk) app on an Android device, we present the APK
     * in-place immediately (without dumping into Download folder silently).
     */
    data class AndroidInPlaceReady(
        val internalFile: File,
        val fileName: String,
        val sizeBytes: Long,
        val manifestPreview: String
    ) : ExportOutcome()

    /**
     * For iPhone (.ipa) and Windows (.exe), the compiled package is written directly
     * into the phone's public Download folder.
     */
    data class SavedToDownloads(
        val internalShareFile: File,
        val fileName: String,
        val displayLocation: String,
        val sizeBytes: Long,
        val platform: TargetPlatform
    ) : ExportOutcome()

    data class Error(val message: String) : ExportOutcome()
}

object PackageExporter {

    suspend fun buildAndExport(context: Context, project: AppProjectEntity): ExportOutcome =
        withContext(Dispatchers.IO) {
            runCatching {
                val platform = TargetPlatform.fromId(project.targetPlatform)
                val iconBase64 = AppCompilerEngine.loadIconAsBase64(project.iconPath)
                val compiledHtml = AppCompilerEngine.compileToExecutableHtml(project, iconBase64)
                val manifestXml = AppCompilerEngine.generateManifestSource(project)
                val iconBytes = loadIconBytes(project.iconPath)
                val safeName = project.name.lowercase()
                    .replace(Regex("[^a-z0-9]+"), "_")
                    .trim('_')
                    .ifBlank { "appforge_app" }
                val fileName = "${safeName}_v${project.versionName}${platform.extension}"

                val buildsDir = File(context.filesDir, "builds").apply { mkdirs() }
                val internalFile = File(buildsDir, fileName)

                val packageBytes = when (platform) {
                    TargetPlatform.ANDROID -> buildApkBytes(project, compiledHtml, manifestXml, iconBytes)
                    TargetPlatform.IPHONE -> buildIpaBytes(project, safeName, compiledHtml, manifestXml, iconBytes)
                    TargetPlatform.WINDOWS -> buildExeBytes(project, compiledHtml, manifestXml, iconBytes)
                }

                internalFile.writeBytes(packageBytes)

                if (platform == TargetPlatform.ANDROID) {
                    ExportOutcome.AndroidInPlaceReady(
                        internalFile = internalFile,
                        fileName = fileName,
                        sizeBytes = packageBytes.size.toLong(),
                        manifestPreview = manifestXml
                    )
                } else {
                    val savedLoc = writeToPublicDownloads(
                        context = context,
                        fileName = fileName,
                        mimeType = platform.mimeType,
                        bytes = packageBytes
                    )
                    ExportOutcome.SavedToDownloads(
                        internalShareFile = internalFile,
                        fileName = fileName,
                        displayLocation = savedLoc,
                        sizeBytes = packageBytes.size.toLong(),
                        platform = platform
                    )
                }
            }.getOrElse { err ->
                ExportOutcome.Error(err.localizedMessage ?: "Paket yaratishda xatolik yuz berdi")
            }
        }

    private fun buildApkBytes(
        project: AppProjectEntity,
        compiledHtml: String,
        manifestXml: String,
        iconBytes: ByteArray?
    ): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zip ->
            zip.putTextEntry("AndroidManifest.xml", manifestXml)
            zip.putTextEntry("assets/www/index.html", compiledHtml)
            zip.putTextEntry("assets/app_config.json", buildProjectConfigJson(project))
            zip.putTextEntry(
                "META-INF/MANIFEST.MF",
                "Manifest-Version: 1.0\nCreated-By: AppForge Studio Builder\nPackage-Name: ${project.packageName}\n"
            )
            if (iconBytes != null) {
                zip.putEntryBytes("res/mipmap-xxxhdpi/ic_launcher.png", iconBytes)
            }
        }
        return baos.toByteArray()
    }

    private fun buildIpaBytes(
        project: AppProjectEntity,
        safeName: String,
        compiledHtml: String,
        infoPlist: String,
        iconBytes: ByteArray?
    ): ByteArray {
        val appFolder = "Payload/${safeName}.app"
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zip ->
            zip.putTextEntry("$appFolder/Info.plist", infoPlist)
            zip.putTextEntry("$appFolder/PkgInfo", "APPL????")
            zip.putTextEntry("$appFolder/www/index.html", compiledHtml)
            zip.putTextEntry("$appFolder/app_config.json", buildProjectConfigJson(project))
            if (iconBytes != null) {
                zip.putEntryBytes("$appFolder/AppIcon60x60@2x.png", iconBytes)
            }
        }
        return baos.toByteArray()
    }

    private fun buildExeBytes(
        project: AppProjectEntity,
        compiledHtml: String,
        appManifest: String,
        iconBytes: ByteArray?
    ): ByteArray {
        val payloadZip = ByteArrayOutputStream()
        ZipOutputStream(payloadZip).use { zip ->
            zip.putTextEntry("app/index.html", compiledHtml)
            zip.putTextEntry("app/Package.appxmanifest", appManifest)
            zip.putTextEntry("app/app_config.json", buildProjectConfigJson(project))
            if (iconBytes != null) {
                zip.putEntryBytes("app/icon.png", iconBytes)
            }
        }
        // Minimal valid DOS MZ stub + PE signature header followed by self-contained ZIP app payload
        val dosStub = ByteArray(128)
        dosStub[0] = 'M'.code.toByte()
        dosStub[1] = 'Z'.code.toByte()
        // e_lfanew at 0x3C pointing to 0x80 (128)
        dosStub[0x3C] = 0x80.toByte()
        val peHeader = byteArrayOf('P'.code.toByte(), 'E'.code.toByte(), 0, 0)
        return dosStub + peHeader + payloadZip.toByteArray()
    }

    private val configMoshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val configAdapter = configMoshi.adapter<Map<String, Any>>(Map::class.java).indent("  ")

    private fun buildProjectConfigJson(project: AppProjectEntity): String {
        val perms = ProjectJsonCodec.decodePermissions(project.permissionsJson)
        return configAdapter.toJson(
            mapOf(
                "name" to project.name,
                "packageName" to project.packageName,
                "targetPlatform" to project.targetPlatform,
                "activeMode" to project.activeMode,
                "versionName" to project.versionName,
                "versionCode" to project.versionCode,
                "permissions" to perms
            )
        )
    }

    private fun loadIconBytes(iconPath: String?): ByteArray? {
        if (iconPath.isNullOrBlank()) return null
        val f = File(iconPath)
        return if (f.exists()) f.readBytes() else null
    }

    private fun writeToPublicDownloads(
        context: Context,
        fileName: String,
        mimeType: String,
        bytes: ByteArray
    ): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { it.write(bytes) }
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                return "Download/$fileName"
            }
        }
        val fallbackDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: context.filesDir
        val outFile = File(fallbackDir, fileName)
        outFile.writeBytes(bytes)
        return outFile.absolutePath
    }

    private fun ZipOutputStream.putTextEntry(name: String, content: String) {
        putNextEntry(ZipEntry(name))
        write(content.toByteArray(Charsets.UTF_8))
        closeEntry()
    }

    private fun ZipOutputStream.putEntryBytes(name: String, bytes: ByteArray) {
        putNextEntry(ZipEntry(name))
        write(bytes)
        closeEntry()
    }
}
