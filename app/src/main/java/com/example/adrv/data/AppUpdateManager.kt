package com.example.adrv.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.adrv.BuildConfig
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val latestVersion: String,
    val releaseTitle: String,
    val changelog: String,
    val downloadUrl: String,
    val isUpdateAvailable: Boolean
)

object AppUpdateManager {

    private const val GITHUB_LATEST_RELEASE_URL = "https://api.github.com/repos/Aaronnn17/ADRV/releases/latest"

    suspend fun checkForUpdates(): AppUpdateInfo = withContext(Dispatchers.IO) {
        val currentVersion = BuildConfig.VERSION_NAME

        try {
            val url = URL(GITHUB_LATEST_RELEASE_URL)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "ADRV-Android-App")
            connection.setRequestProperty("Accept", "application/vnd.github.v3+json")
            connection.connectTimeout = 8000
            connection.readTimeout = 8000

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val jsonStr = connection.inputStream.bufferedReader().use { it.readText() }
                val gson = Gson()
                val jsonObject = gson.fromJson(jsonStr, JsonObject::class.java)

                val tagName = jsonObject.get("tag_name")?.asString?.trim() ?: ""
                val releaseName = jsonObject.get("name")?.asString?.trim() ?: tagName
                val changelog = jsonObject.get("body")?.asString?.trim() ?: "Nuevas mejoras y corrección de errores."

                var apkUrl = ""
                val assets = jsonObject.getAsJsonArray("assets")
                if (assets != null) {
                    for (asset in assets) {
                        val assetObj = asset.asJsonObject
                        val name = assetObj.get("name")?.asString?.lowercase() ?: ""
                        if (name.endsWith(".apk")) {
                            apkUrl = assetObj.get("browser_download_url")?.asString ?: ""
                            break
                        }
                    }
                }

                val cleanLatestVersion = extractVersionNumber(tagName.ifBlank { releaseName })
                val cleanCurrentVersion = extractVersionNumber(currentVersion)

                val updateAvailable = isVersionGreater(cleanLatestVersion, cleanCurrentVersion) && apkUrl.isNotBlank()

                return@withContext AppUpdateInfo(
                    latestVersion = if (cleanLatestVersion.isNotBlank()) "v$cleanLatestVersion" else tagName,
                    releaseTitle = releaseName,
                    changelog = changelog,
                    downloadUrl = apkUrl,
                    isUpdateAvailable = updateAvailable
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return@withContext AppUpdateInfo(
            latestVersion = currentVersion,
            releaseTitle = "Sin conexión",
            changelog = "",
            downloadUrl = "",
            isUpdateAvailable = false
        )
    }

    private fun extractVersionNumber(rawVersion: String): String {
        val regex = Regex("""\d+(\.\d+)+""")
        return regex.find(rawVersion)?.value ?: rawVersion.replace(Regex("""[^\d.]"""), "")
    }

    private fun isVersionGreater(latest: String, current: String): Boolean {
        if (latest.isBlank()) return false
        val latestParts = latest.split(".").mapNotNull { it.toIntOrNull() }
        val currentParts = current.split(".").mapNotNull { it.toIntOrNull() }

        val maxParts = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxParts) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    suspend fun downloadAndInstallApk(
        context: Context,
        downloadUrl: String,
        onProgress: (Float) -> Unit,
        onError: (String) -> Unit
    ) = withContext(Dispatchers.IO) {
        try {
            val cacheDir = context.externalCacheDir ?: context.cacheDir
            val apkFile = File(cacheDir, "ADRV_update.apk")
            if (apkFile.exists()) {
                apkFile.delete()
            }

            val url = URL(downloadUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "ADRV-Android-App")
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.connect()

            val fileLength = connection.contentLength
            val inputStream: InputStream = connection.inputStream
            val outputStream = FileOutputStream(apkFile)

            val data = ByteArray(4096)
            var total: Long = 0
            var count: Int

            while (inputStream.read(data).also { count = it } != -1) {
                total += count.toLong()
                if (fileLength > 0) {
                    onProgress(total.toFloat() / fileLength.toFloat())
                }
                outputStream.write(data, 0, count)
            }

            outputStream.flush()
            outputStream.close()
            inputStream.close()

            withContext(Dispatchers.Main) {
                promptInstallApk(context, apkFile, onError)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                onError("Error al descargar la actualización: ${e.localizedMessage}")
            }
        }
    }

    fun promptInstallApk(context: Context, apkFile: File, onError: (String) -> Unit) {
        if (!apkFile.exists()) {
            onError("No se encontró el archivo de instalación descargado.")
            return
        }

        // On Android 8.0+ (Oreo / API 26+), check if app can request package installs
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!context.packageManager.canRequestPackageInstalls()) {
                val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                onError("Por favor, permite la instalación de apps desde esta fuente e inténtalo de nuevo.")
                return
            }
        }

        try {
            val apkUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )

            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(installIntent)
        } catch (e: Exception) {
            e.printStackTrace()
            onError("Error al abrir el instalador del paquete: ${e.localizedMessage}")
        }
    }
}