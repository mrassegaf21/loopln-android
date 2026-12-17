package com.loopln.app.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.core.graphics.scale
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

data class CloudinaryUploadResult(
    val secureUrl: String,
    val publicId: String
)

object CloudinaryUploader {
    private const val CLOUD_NAME = "tlzcfc3q"
    private const val UPLOAD_PRESET = "LoopIn"
    private const val UPLOAD_URL = "https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload"
    private const val MAX_UPLOAD_DIMENSION = 1280
    private const val JPEG_UPLOAD_QUALITY = 84
    private const val SKIP_RECOMPRESS_MAX_BYTES = 350_000L

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    suspend fun uploadImage(file: File): CloudinaryUploadResult = withContext(Dispatchers.IO) {
        require(file.exists() && file.length() > 0L) {
            "File foto tidak ditemukan atau kosong"
        }

        val mediaType = "image/jpeg".toMediaType()
        val imagePartBody = buildOptimizedImageBody(file, mediaType)

        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("upload_preset", UPLOAD_PRESET)
            .addFormDataPart("file", file.name, imagePartBody)
            .build()

        val request = Request.Builder()
            .url(UPLOAD_URL)
            .post(requestBody)
            .build()

        var lastNetworkError: IOException? = null
        for (attempt in 1..2) {
            try {
                client.newCall(request).execute().use { response ->
                    val rawBody = response.body?.string().orEmpty()
                    val json = runCatching { JSONObject(rawBody) }.getOrNull()

                    if (!response.isSuccessful) {
                        val apiError = json?.optJSONObject("error")?.optString("message")
                            ?.takeIf { it.isNotBlank() }
                            ?: "HTTP ${response.code}"
                        error("Cloudinary upload gagal: $apiError")
                    }

                    val secureUrl = json?.optString("secure_url")
                        ?.takeIf { it.isNotBlank() }
                        ?: json?.optString("url")
                            ?.takeIf { it.isNotBlank() }
                            ?.replaceFirst("http://", "https://")
                        ?: error("Cloudinary tidak mengembalikan URL foto")

                    val publicId = json?.optString("public_id").orEmpty()

                    return@withContext CloudinaryUploadResult(
                        secureUrl = secureUrl,
                        publicId = publicId
                    )
                }
            } catch (e: IOException) {
                lastNetworkError = e
                if (attempt == 1) delay(1000)
            }
        }
        throw lastNetworkError ?: IOException("Upload foto gagal karena masalah jaringan")
    }

    private fun buildOptimizedImageBody(
        file: File,
        mediaType: okhttp3.MediaType
    ): RequestBody {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        val rawMaxDim = max(bounds.outWidth, bounds.outHeight)
        if (rawMaxDim <= 0) {
            return file.asRequestBody(mediaType)
        }

        if (rawMaxDim <= MAX_UPLOAD_DIMENSION && file.length() <= SKIP_RECOMPRESS_MAX_BYTES) {
            return file.asRequestBody(mediaType)
        }

        var sampleSize = 1
        while (rawMaxDim / (sampleSize * 2) >= MAX_UPLOAD_DIMENSION) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
            ?: return file.asRequestBody(mediaType)

        val rotationDeg = runCatching {
            val exif = ExifInterface(file.absolutePath)
            when (
                exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            ) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        }.getOrDefault(0f)

        val oriented = if (rotationDeg != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDeg) }
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
                .also { if (it != decoded) decoded.recycle() }
        } else {
            decoded
        }

        val maxDim = max(oriented.width, oriented.height)
        val finalBitmap = if (maxDim > MAX_UPLOAD_DIMENSION) {
            val ratio = MAX_UPLOAD_DIMENSION.toFloat() / maxDim.toFloat()
            val targetW = (oriented.width * ratio).roundToInt().coerceAtLeast(1)
            val targetH = (oriented.height * ratio).roundToInt().coerceAtLeast(1)
            oriented.scale(targetW, targetH).also {
                if (it != oriented) oriented.recycle()
            }
        } else {
            oriented
        }

        return try {
            val baos = ByteArrayOutputStream()
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_UPLOAD_QUALITY, baos)
            val bytes = baos.toByteArray()
            if (bytes.isNotEmpty() && (bytes.size < file.length() || maxDim > MAX_UPLOAD_DIMENSION)) {
                bytes.toRequestBody(mediaType)
            } else {
                file.asRequestBody(mediaType)
            }
        } finally {
            if (!finalBitmap.isRecycled) finalBitmap.recycle()
        }
    }
}
