package com.loopln.app.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.media.Image
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.core.graphics.createBitmap
import coil3.SingletonImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.size.Scale
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.time.format.DateTimeFormatter
import java.util.Locale

data class SlideFrameSource(
    val photo: DiaryPhoto,
    val bitmap: Bitmap,
    val dateLabel: String,
)

object RecapVideoExporter {
    private const val VIDEO_WIDTH = 720
    private const val VIDEO_HEIGHT = 720
    private const val FPS = 15
    private const val SECONDS_PER_SLIDE = 1.2f
    private const val BITRATE = 3_500_000
    private const val MIME_TYPE = MediaFormat.MIMETYPE_VIDEO_AVC
    private const val MAX_VIDEO_PHOTOS = 30

    private val indonesianLocale: Locale = Locale.forLanguageTag("id-ID")
    private val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", indonesianLocale)

    suspend fun exportSlideshowMp4(
        context: Context,
        photos: List<DiaryPhoto>,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            require(photos.size >= 5) { "Minimal 5 foto untuk membuat video recap" }

            onProgress(0.05f)

            // Urutkan dari terlama ke terbaru, lalu ambil maksimal MAX_VIDEO_PHOTOS secara merata
            val selected = photos.sortedBy { it.createdAt }.let { sorted ->
                if (sorted.size <= MAX_VIDEO_PHOTOS) {
                    sorted
                } else {
                    List(MAX_VIDEO_PHOTOS) { i ->
                        sorted[((i.toLong() * sorted.size) / MAX_VIDEO_PHOTOS).toInt()]
                    }
                }
            }

            val slides = loadSlides(context, selected) { loadedFraction ->
                onProgress(0.05f + loadedFraction * 0.25f)
            }
            require(slides.size >= 5) { "Gagal memuat minimal 5 foto dari Firebase" }

            val outputDir = File(context.cacheDir, "recap_videos").apply {
                if (!exists()) mkdirs()
                listFiles()?.forEach { old ->
                    if (System.currentTimeMillis() - old.lastModified() > 3_600_000L) {
                        old.delete()
                    }
                }
            }
            val outputFile = File(outputDir, "Loopln_Recap_${System.currentTimeMillis()}.mp4")
            if (outputFile.exists()) outputFile.delete()

            try {
                encodeSlidesToMp4(
                    slides = slides,
                    outputFile = outputFile
                ) { encodeFraction ->
                    onProgress(0.30f + encodeFraction * 0.70f)
                }
            } finally {
                slides.forEach { slide ->
                    if (!slide.bitmap.isRecycled) slide.bitmap.recycle()
                }
            }

            onProgress(1f)
            outputFile
        }
    }

    suspend fun saveVideoToGallery(context: Context, videoFile: File): Result<Uri> =
        withContext(Dispatchers.IO) {
            runCatching {
                val fileName = "Loopln_Recap_${System.currentTimeMillis()}.mp4"
                val resolver = context.contentResolver

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                        put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                        put(
                            MediaStore.Video.Media.RELATIVE_PATH,
                            "${Environment.DIRECTORY_MOVIES}/Loopln"
                        )
                        put(MediaStore.Video.Media.IS_PENDING, 1)
                    }
                    val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                        ?: error("Gagal membuat file di Galeri")
                    resolver.openOutputStream(uri)?.use { out ->
                        videoFile.inputStream().use { input -> input.copyTo(out) }
                    } ?: error("Gagal menulis video ke Galeri")

                    values.clear()
                    values.put(MediaStore.Video.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    uri
                } else {
                    @Suppress("DEPRECATION")
                    val moviesDir = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_MOVIES
                    )
                    val targetDir = File(moviesDir, "Loopln").apply { if (!exists()) mkdirs() }
                    val targetFile = File(targetDir, fileName)
                    videoFile.copyTo(targetFile, overwrite = true)

                    val values = ContentValues().apply {
                        put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                        put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                        put(MediaStore.Video.Media.DATA, targetFile.absolutePath)
                    }
                    resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                        ?: Uri.fromFile(targetFile)
                }
            }
        }

    fun buildShareIntent(
        context: Context,
        videoFile: File,
        targetPackage: String? = null
    ): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            videoFile
        )
        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        if (!targetPackage.isNullOrBlank()) {
            val targeted = Intent(baseIntent).apply {
                setPackage(targetPackage)
            }
            val canHandle = context.packageManager.resolveActivity(targeted, 0) != null
            if (canHandle) return targeted
        }

        return Intent.createChooser(baseIntent, "Bagikan Loopln Recap")
    }

    fun isAppInstalled(context: Context, packageName: String): Boolean {
        return runCatching {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        }.getOrDefault(defaultValue = false)
    }

    private suspend fun loadSlides(
        context: Context,
        photos: List<DiaryPhoto>,
        onProgress: (Float) -> Unit
    ): List<SlideFrameSource> {
        val imageLoader = SingletonImageLoader.get(context)
        val resultList = mutableListOf<SlideFrameSource>()

        photos.forEachIndexed { index, photo ->
            // Scale.FILL + toBitmap() tanpa ukuran paksa: rasio foto asli tetap terjaga
            // (sebelumnya toBitmap(640, 640) membuat foto non-kotak jadi gepeng).
            // Memory cache dimatikan karena bitmap ini nanti di-recycle sendiri.
            val request = ImageRequest.Builder(context)
                .data(photo.imageUrl)
                .size(VIDEO_WIDTH)
                .scale(Scale.FILL)
                .allowHardware(false)
                .memoryCachePolicy(CachePolicy.DISABLED)
                .build()
            val result = imageLoader.execute(request)
            if (result is SuccessResult) {
                val bmp = result.image.toBitmap()
                val dateLabel = photo.localDate().format(dateFormatter)
                resultList.add(SlideFrameSource(photo = photo, bitmap = bmp, dateLabel = dateLabel))
            }
            onProgress((index + 1).toFloat() / photos.size)
        }
        return resultList
    }

    private fun encodeSlidesToMp4(
        slides: List<SlideFrameSource>,
        outputFile: File,
        onProgress: (Float) -> Unit
    ) {
        val framesPerSlide = (FPS * SECONDS_PER_SLIDE).toInt().coerceAtLeast(1)
        val totalFrames = slides.size * framesPerSlide

        val format = MediaFormat.createVideoFormat(MIME_TYPE, VIDEO_WIDTH, VIDEO_HEIGHT).apply {
            setInteger(
                MediaFormat.KEY_COLOR_FORMAT,
                MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible
            )
            setInteger(MediaFormat.KEY_BIT_RATE, BITRATE)
            setInteger(MediaFormat.KEY_FRAME_RATE, FPS)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val codec = MediaCodec.createEncoderByType(MIME_TYPE)
        var muxer: MediaMuxer? = null
        var muxerStarted = false
        var trackIndex = -1

        val frameBitmap = createBitmap(VIDEO_WIDTH, VIDEO_HEIGHT)
        val canvas = Canvas(frameBitmap)
        val argbPixels = IntArray(VIDEO_WIDTH * VIDEO_HEIGHT)

        val renderer = FrameRenderer()

        try {
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val bufferInfo = MediaCodec.BufferInfo()

            var frameIndex = 0
            var lastRenderedSlide = -1
            var inputDone = false
            var outputDone = false

            while (!outputDone) {
                if (!inputDone) {
                    val inputBufferId = codec.dequeueInputBuffer(10_000)
                    if (inputBufferId >= 0) {
                        if (frameIndex >= totalFrames) {
                            codec.queueInputBuffer(
                                inputBufferId,
                                0,
                                0,
                                frameIndex * 1_000_000L / FPS,
                                MediaCodec.BUFFER_FLAG_END_OF_STREAM
                            )
                            inputDone = true
                        } else {
                            val slideIdx = (frameIndex / framesPerSlide).coerceAtMost(slides.lastIndex)

                            // Foto yang sama dipakai berulang selama 1,2 detik,
                            // jadi cukup digambar & dikonversi sekali per foto.
                            if (slideIdx != lastRenderedSlide) {
                                renderer.drawFrame(canvas, slides[slideIdx])
                                frameBitmap.getPixels(
                                    argbPixels,
                                    0,
                                    VIDEO_WIDTH,
                                    0,
                                    0,
                                    VIDEO_WIDTH,
                                    VIDEO_HEIGHT
                                )
                                lastRenderedSlide = slideIdx
                            }

                            val image = codec.getInputImage(inputBufferId)
                            if (image != null) {
                                fillYuv420Image(image, argbPixels)
                                image.close()
                                val yuvSize = VIDEO_WIDTH * VIDEO_HEIGHT * 3 / 2
                                codec.queueInputBuffer(
                                    inputBufferId,
                                    0,
                                    yuvSize,
                                    frameIndex * 1_000_000L / FPS,
                                    0
                                )
                            } else {
                                val buffer = codec.getInputBuffer(inputBufferId)
                                if (buffer != null) {
                                    val bytesWritten = fillNv12Buffer(
                                        buffer,
                                        argbPixels
                                    )
                                    codec.queueInputBuffer(
                                        inputBufferId,
                                        0,
                                        bytesWritten,
                                        frameIndex * 1_000_000L / FPS,
                                        0
                                    )
                                }
                            }

                            frameIndex++
                            if (frameIndex % 5 == 0 || frameIndex == totalFrames) {
                                onProgress(frameIndex.toFloat() / totalFrames.toFloat())
                            }
                        }
                    }
                }

                val outputBufferId = codec.dequeueOutputBuffer(bufferInfo, 10_000)
                when {
                    outputBufferId == MediaCodec.INFO_TRY_AGAIN_LATER -> Unit
                    outputBufferId == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        check(!muxerStarted) { "Format changed twice" }
                        trackIndex = muxer.addTrack(codec.outputFormat)
                        muxer.start()
                        muxerStarted = true
                    }
                    outputBufferId >= 0 -> {
                        val encodedData = codec.getOutputBuffer(outputBufferId)
                        if (encodedData != null) {
                            if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) {
                                bufferInfo.size = 0
                            }
                            if (bufferInfo.size > 0 && muxerStarted) {
                                encodedData.position(bufferInfo.offset)
                                encodedData.limit(bufferInfo.offset + bufferInfo.size)
                                muxer.writeSampleData(trackIndex, encodedData, bufferInfo)
                            }
                        }
                        codec.releaseOutputBuffer(outputBufferId, false)
                        if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                            outputDone = true
                        }
                    }
                }
            }
        } finally {
            runCatching { codec.stop() }
            runCatching { codec.release() }
            if (muxerStarted) {
                runCatching { muxer?.stop() }
            }
            runCatching { muxer?.release() }
            if (!frameBitmap.isRecycled) frameBitmap.recycle()
        }
    }

    private class FrameRenderer {
        private val photoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x73000000
        }
        private val dateTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        private val srcRect = Rect()
        private val dstRect = RectF(0f, 0f, VIDEO_WIDTH.toFloat(), VIDEO_HEIGHT.toFloat())
        private val pillBounds = RectF()

        fun drawFrame(canvas: Canvas, slide: SlideFrameSource) {
            canvas.drawColor(Color.BLACK)

            val bmp = slide.bitmap
            val side = minOf(bmp.width, bmp.height)
            val left = (bmp.width - side) / 2
            val top = (bmp.height - side) / 2
            srcRect.set(left, top, left + side, top + side)
            canvas.drawBitmap(bmp, srcRect, dstRect, photoPaint)

            val label = slide.dateLabel
            val fm = dateTextPaint.fontMetrics
            val padH = 28f
            val padV = 16f
            val margin = 28f
            val pillH = fm.descent - fm.ascent + padV * 2
            val pillW = dateTextPaint.measureText(label) + padH * 2
            val bottom = VIDEO_HEIGHT - margin
            pillBounds.set(margin, bottom - pillH, margin + pillW, bottom)
            canvas.drawRoundRect(pillBounds, pillH / 2f, pillH / 2f, pillPaint)
            canvas.drawText(
                label,
                pillBounds.left + padH,
                pillBounds.bottom - padV - fm.descent,
                dateTextPaint
            )
        }
    }

    private fun fillYuv420Image(
        image: Image,
        argb: IntArray
    ) {
        val yPlane = image.planes[0]
        val uPlane = image.planes[1]
        val vPlane = image.planes[2]

        val yBuf = yPlane.buffer
        val uBuf = uPlane.buffer
        val vBuf = vPlane.buffer

        val yRowStride = yPlane.rowStride
        val yPixelStride = yPlane.pixelStride
        val uRowStride = uPlane.rowStride
        val uPixelStride = uPlane.pixelStride
        val vRowStride = vPlane.rowStride
        val vPixelStride = vPlane.pixelStride

        for (j in 0 until VIDEO_HEIGHT) {
            val yRowOffset = j * yRowStride
            val uvRow = j shr 1
            val uRowOffset = uvRow * uRowStride
            val vRowOffset = uvRow * vRowStride
            val argbRowOffset = j * VIDEO_WIDTH

            for (i in 0 until VIDEO_WIDTH) {
                val px = argb[argbRowOffset + i]
                val r = (px ushr 16) and 0xFF
                val g = (px ushr 8) and 0xFF
                val b = px and 0xFF

                val y = ((66 * r + 129 * g + 25 * b + 128) shr 8) + 16
                yBuf.put(yRowOffset + i * yPixelStride, y.coerceIn(0, 255).toByte())

                if ((j and 1) == 0 && (i and 1) == 0) {
                    val u = ((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128
                    val v = ((112 * r - 94 * g - 18 * b + 128) shr 8) + 128
                    val uvCol = i shr 1
                    uBuf.put(uRowOffset + uvCol * uPixelStride, u.coerceIn(0, 255).toByte())
                    vBuf.put(vRowOffset + uvCol * vPixelStride, v.coerceIn(0, 255).toByte())
                }
            }
        }
    }

    private fun fillNv12Buffer(
        buffer: ByteBuffer,
        argb: IntArray
    ): Int {
        buffer.clear()
        val frameSize = VIDEO_WIDTH * VIDEO_HEIGHT
        var yIndex = 0
        var uvIndex = frameSize

        for (j in 0 until VIDEO_HEIGHT) {
            for (i in 0 until VIDEO_WIDTH) {
                val px = argb[j * VIDEO_WIDTH + i]
                val r = (px ushr 16) and 0xFF
                val g = (px ushr 8) and 0xFF
                val b = px and 0xFF

                val y = ((66 * r + 129 * g + 25 * b + 128) shr 8) + 16
                buffer.put(yIndex++, y.coerceIn(0, 255).toByte())

                if ((j and 1) == 0 && (i and 1) == 0) {
                    val u = ((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128
                    val v = ((112 * r - 94 * g - 18 * b + 128) shr 8) + 128
                    buffer.put(uvIndex++, u.coerceIn(0, 255).toByte())
                    buffer.put(uvIndex++, v.coerceIn(0, 255).toByte())
                }
            }
        }
        return frameSize * 3 / 2
    }
}