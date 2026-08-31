package com.example.stickydebugger.logging

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "LogManager"
private const val ROOT_DIR_NAME = "StickyDebugger"

/**
 * Manages per-session research log directories in shared storage.
 *
 * Creates directories under: /storage/emulated/0/Documents/StickyDebugger/{timestamp}/
 * Survives app uninstall. Accessible via Files app or adb pull.
 */
class LogManager(private val context: Context) {

    private var sessionDir: File? = null

    fun hasStoragePermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            true
        }
    }

    fun getPermissionIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Intent(
                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:${context.packageName}")
            )
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
            }
        }
    }

    fun initSessionDirectory(): File? {
        if (!hasStoragePermission()) {
            Log.w(TAG, "Storage permission not granted")
            return null
        }
        try {
            val documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            val rootDir = File(documentsDir, ROOT_DIR_NAME)
            if (!rootDir.exists() && !rootDir.mkdirs()) {
                Log.e(TAG, "Failed to create root directory: ${rootDir.absolutePath}")
                return null
            }
            val timestamp = SimpleDateFormat("yyyy-MM-dd'T'HH-mm-ss", Locale.US).format(Date())
            val dir = File(rootDir, timestamp)
            if (!dir.exists() && !dir.mkdirs()) {
                Log.e(TAG, "Failed to create session directory: ${dir.absolutePath}")
                return null
            }
            sessionDir = dir
            Log.d(TAG, "Session directory created: ${dir.absolutePath}")
            return dir
        } catch (e: Exception) {
            Log.e(TAG, "Error creating session directory", e)
            return null
        }
    }

    fun getSessionDir(): File? = sessionDir
}
