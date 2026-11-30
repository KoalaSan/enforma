package com.koalasa.enforma.util

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL

data class ReleaseInfo(
    val tagName: String,
    val name: String,
    val body: String,
    val apkUrl: String?
)

object UpdateManager {
    private const val TAG = "UpdateManager"
    private const val GITHUB_REPO = "KoalaSan/enforma"
    private const val UPDATE_CHANNEL_ID = "update_channel"
    private const val DOWNLOAD_CHANNEL_ID = "download_channel"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = NotificationManagerCompat.from(context)
            
            // Channel for update notifications
            val updateChannel = android.app.NotificationChannel(
                UPDATE_CHANNEL_ID,
                "Actualizaciones de EnForma",
                NotificationManagerCompat.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones sobre nuevas versiones de la app"
            }
            
            // Channel for download progress
            val downloadChannel = android.app.NotificationChannel(
                DOWNLOAD_CHANNEL_ID,
                "Descarga de actualización",
                NotificationManagerCompat.IMPORTANCE_LOW
            ).apply {
                description = "Progreso de descarga de actualizaciones"
            }
            
            manager.createNotificationChannel(updateChannel)
            manager.createNotificationChannel(downloadChannel)
        }
    }

    suspend fun checkForUpdates(context: Context, currentVersion: String, callback: (updateInfo: ReleaseInfo?) -> Unit) {
        withContext(Dispatchers.IO) {
            try {
                val url = URL("https://api.github.com/repos/$GITHUB_REPO/releases/latest")
                val connection = url.openConnection() as java.net.HttpURLConnection
                connection.setRequestProperty("User-Agent", "EnForma-Android")
                connection.setRequestProperty("Accept", "application/vnd.github.v3+json")
                connection.connectTimeout = 10000
                connection.readTimeout = 15000
                
                val responseCode = connection.responseCode
                if (responseCode == 200) {
                    val response = connection.getInputStream().bufferedReader().use { it.readText() }
                    val updateInfo = parseReleaseInfo(response)
                    
                    if (updateInfo != null) {
                        val isUpdateAvailable = isNewerVersion(updateInfo.tagName, currentVersion)
                        if (isUpdateAvailable) {
                            Log.d(TAG, "Update available: ${updateInfo.tagName}")
                            withContext(Dispatchers.Main) {
                                callback(updateInfo)
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                callback(null)
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            callback(null)
                        }
                    }
                } else {
                    Log.w(TAG, "GitHub API returned $responseCode")
                    withContext(Dispatchers.Main) {
                        callback(null)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error checking for updates", e)
                withContext(Dispatchers.Main) {
                    callback(null)
                }
            }
        }
    }

    private fun parseReleaseInfo(json: String): ReleaseInfo? {
        return try {
            val tagName = extractString(json, "\"tag_name\":")
            val name = extractString(json, "\"name\":")
            val body = extractString(json, "\"body\":")
            
            // Find APK asset URL
            var apkUrl: String? = null
            val assetsStart = json.indexOf("\"assets\":")
            if (assetsStart > 0) {
                val assetsSection = json.substring(assetsStart)
                val nameIdx = assetsSection.indexOf("\"name\":")
                if (nameIdx > 0) {
                    val assetName = extractString(assetsSection.substring(nameIdx), "\"name\":")
                    if (assetName?.contains("apk") == true || assetName?.endsWith(".apk") == true) {
                        apkUrl = extractString(assetsSection, "\"browser_download_url\":")
                    }
                }
            }
            
            if (tagName != null && name != null) {
                ReleaseInfo(tagName, name, body, apkUrl)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing release info", e)
            null
        }
    }

    private fun extractString(json: String, key: String): String? {
        val idx = json.indexOf(key)
        if (idx < 0) return null
        val start = json.indexOf('"', idx + key.length) + 1
        val end = json.indexOf('"', start)
        if (start < 0 || end < 0) return null
        return json.substring(start, end)
    }

    private fun isNewerVersion(latest: String, current: String): Boolean {
        val cleanLatest = latest.trimStart('v')
        val cleanCurrent = current.trimStart('v')
        
        val latestParts = cleanLatest.split(".").map { it.toIntOrNull() ?: 0 }
        val currentParts = cleanCurrent.split(".").map { it.toIntOrNull() ?: 0 }
        
        for (i in 0 until maxOf(latestParts.size, currentParts.size)) {
            val latestPart = latestParts.getOrNull(i) ?: 0
            val currentPart = currentParts.getOrNull(i) ?: 0
            if (latestPart > currentPart) return true
            if (latestPart < currentPart) return false
        }
        return false
    }

    suspend fun downloadApk(context: Context, apkUrl: String, onProgress: (progress: Int) -> Unit) {
        withContext(Dispatchers.IO) {
            try {
                val apkFile = File(context.getExternalFilesDir(null), "update.apk")
                val connection = URL(apkUrl).openConnection()
                connection.setRequestProperty("User-Agent", "EnForma-Android")
                connection.connectTimeout = 30000
                connection.readTimeout = 60000
                
                val totalSize = connection.contentLength
                val inputStream = connection.getInputStream()
                val outputStream = FileOutputStream(apkFile)
                
                val buffer = ByteArray(8192)
                var bytesRead = 0
                var downloaded = 0
                
                while (bytesRead >= 0) {
                    bytesRead = inputStream.read(buffer)
                    if (bytesRead >= 0) {
                        outputStream.write(buffer, 0, bytesRead)
                        downloaded += bytesRead
                        val progress = if (totalSize > 0) (downloaded * 100 / totalSize) else 0
                        onProgress(progress)
                    }
                }
                
                outputStream.close()
                inputStream.close()
                
                onProgress(100)
                installApk(context, apkFile)
            } catch (e: Exception) {
                Log.e(TAG, "Error downloading APK", e)
            }
        }
    }

    private fun installApk(context: Context, apkFile: File) {
        val apkUri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        
        context.startActivity(intent)
    }

    fun getVersionCode(context: Context): Int {
        return try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionCode
        } catch (e: PackageManager.NameNotFoundException) {
            1
        }
    }

    fun getVersionName(context: Context): String {
        return try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        } catch (e: PackageManager.NameNotFoundException) {
            "1.0"
        }
    }
}