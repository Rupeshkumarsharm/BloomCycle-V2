package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

data class SavedAvatarResult(
  val localFilePath: String,
  val persistedUriString: String
)

/**
 * Offline-only profile avatar storage backed by Android's zero-permission Photo Picker.
 *
 * Strategy:
 * 1. Attempts to persist URI read permission when supported by the provider.
 * 2. Also decodes and downscales a private JPEG copy into `context.filesDir/profile_avatar.jpg`
 *    so the avatar remains reliably readable across app restarts even when the OS Photo Picker
 *    issues transient read-only grants.
 * 3. Gracefully returns null if a saved file or URI becomes unavailable so the UI falls back
 *    to the bundled BloomCycle default portrait (`R.drawable.avatar_default_bloom`).
 */
object ProfileAvatarStorage {
  private const val AVATAR_FILE_NAME = "profile_avatar.jpg"
  private const val AVATAR_TEMP_NAME = "profile_avatar.tmp.jpg"
  private const val MAX_AVATAR_DIMENSION_PX = 512

  fun avatarFile(context: Context): File = File(context.applicationContext.filesDir, AVATAR_FILE_NAME)

  fun savePickedAvatar(context: Context, sourceUri: Uri): SavedAvatarResult? {
    val appContext = context.applicationContext
    val persistedUri = runCatching {
      appContext.contentResolver.takePersistableUriPermission(
        sourceUri,
        Intent.FLAG_GRANT_READ_URI_PERMISSION
      )
      sourceUri.toString()
    }.getOrDefault(sourceUri.toString())

    val decoded = decodeDownsampledFromUri(appContext, sourceUri) ?: return null
    val target = avatarFile(appContext)
    val temp = File(appContext.filesDir, AVATAR_TEMP_NAME)

    val saved = runCatching {
      FileOutputStream(temp).use { out ->
        decoded.compress(Bitmap.CompressFormat.JPEG, 88, out)
        out.flush()
      }
      if (target.exists()) target.delete()
      if (!temp.renameTo(target)) {
        temp.copyTo(target, overwrite = true)
        temp.delete()
      }
      true
    }.getOrDefault(false)

    decoded.recycle()
    if (!saved || !target.exists()) {
      runCatching { temp.delete() }
      return null
    }
    return SavedAvatarResult(
      localFilePath = target.absolutePath,
      persistedUriString = persistedUri
    )
  }

  fun loadAvatarBitmap(
    context: Context,
    localPath: String,
    persistedUri: String
  ): Bitmap? {
    val appContext = context.applicationContext
    if (localPath.isNotBlank()) {
      val file = File(localPath)
      if (file.exists() && file.canRead() && file.length() > 0L) {
        val fromFile = runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
        if (fromFile != null) return fromFile
      }
    }

    val defaultFile = avatarFile(appContext)
    if (localPath.isBlank() && persistedUri.isNotBlank() && defaultFile.exists() && defaultFile.length() > 0L) {
      val fromDefault = runCatching { BitmapFactory.decodeFile(defaultFile.absolutePath) }.getOrNull()
      if (fromDefault != null) return fromDefault
    }

    if (persistedUri.isNotBlank()) {
      val uri = runCatching { Uri.parse(persistedUri) }.getOrNull()
      if (uri != null) {
        val fromUri = decodeDownsampledFromUri(appContext, uri)
        if (fromUri != null) return fromUri
      }
    }

    return null
  }

  fun clearSavedAvatar(context: Context) {
    val appContext = context.applicationContext
    runCatching { avatarFile(appContext).delete() }
    runCatching { File(appContext.filesDir, AVATAR_TEMP_NAME).delete() }
  }

  private fun decodeDownsampledFromUri(context: Context, uri: Uri): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    runCatching {
      context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, bounds)
      }
    }.getOrNull()

    val srcW = bounds.outWidth
    val srcH = bounds.outHeight
    if (srcW <= 0 || srcH <= 0) return null

    var sampleSize = 1
    while (max(srcW / sampleSize, srcH / sampleSize) > MAX_AVATAR_DIMENSION_PX * 2) {
      sampleSize *= 2
    }

    val decodeOptions = BitmapFactory.Options().apply {
      inSampleSize = sampleSize
      inPreferredConfig = Bitmap.Config.ARGB_8888
    }

    val raw = runCatching {
      context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, decodeOptions)
      }
    }.getOrNull() ?: return null

    val maxSide = max(raw.width, raw.height)
    if (maxSide <= MAX_AVATAR_DIMENSION_PX) return raw

    val scale = MAX_AVATAR_DIMENSION_PX.toFloat() / maxSide.toFloat()
    val dstW = (raw.width * scale).toInt().coerceAtLeast(1)
    val dstH = (raw.height * scale).toInt().coerceAtLeast(1)
    val scaled = Bitmap.createScaledBitmap(raw, dstW, dstH, true)
    if (scaled !== raw) raw.recycle()
    return scaled
  }
}
