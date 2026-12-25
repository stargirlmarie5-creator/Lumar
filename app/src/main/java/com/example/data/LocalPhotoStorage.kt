package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import java.io.File
import java.util.UUID

object LocalPhotoStorage {
    private const val DIR_NAME = "frame_photos"
    private const val TAG = "LocalPhotoStorage"

    fun copyPhotoToAppStorage(context: Context, sourceUri: Uri, slotIndex: Long): String? {
        return try {
            val dir = File(context.applicationContext.filesDir, DIR_NAME).apply {
                if (!exists()) mkdirs()
            }
            val fileName = "frame_${slotIndex}_${UUID.randomUUID().toString().take(8)}.jpg"
            val target = File(dir, fileName)
            context.applicationContext.contentResolver.openInputStream(sourceUri)?.use { input ->
                target.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            fileName
        } catch (e: Exception) {
            Log.w(TAG, "Unable to copy picked photo: ${e.message}", e)
            null
        }
    }

    fun resolvePhotoFile(context: Context, fileName: String): File? {
        if (fileName.isBlank()) return null
        val safeName = fileName.substringAfterLast('/')
        val file = File(File(context.applicationContext.filesDir, DIR_NAME), safeName)
        return file.takeIf { it.exists() && it.length() > 0L }
    }

    fun shareTextMessage(context: Context, message: String, chooserTitle: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
    }

    fun sharePhotoWithCaption(context: Context, photoUri: Uri, caption: String, chooserTitle: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, photoUri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
    }
}
