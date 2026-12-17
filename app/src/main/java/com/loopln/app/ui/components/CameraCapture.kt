package com.loopln.app.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.scale
import androidx.exifinterface.media.ExifInterface
import androidx.lifecycle.LifecycleOwner
import com.loopln.app.data.DiaryRepository
import com.loopln.app.data.LocalPhotoStore
import com.loopln.app.data.ProfileStore
import com.loopln.app.ui.theme.Surface
import com.loopln.app.ui.theme.TextSecondary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min

private const val MAX_CAPTURED_PHOTO_SIDE = 1280
private const val CAPTURED_PHOTO_JPEG_QUALITY = 85

private fun processSquareUprightPhoto(file: File, mirrorFront: Boolean) {
    // Decode tersampel agar tidak alokasi bitmap full-res (OOM di kamera high-MP)
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    val rawMaxDim = maxOf(bounds.outWidth, bounds.outHeight)
    if (rawMaxDim <= 0) return
    var sampleSize = 1
    while (rawMaxDim / (sampleSize * 2) >= MAX_CAPTURED_PHOTO_SIDE) {
        sampleSize *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    val raw = BitmapFactory.decodeFile(file.absolutePath, decodeOpts) ?: return
    val exif = ExifInterface(file.absolutePath)
    val rotationDeg = when (
        exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
    ) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }

    val matrix = Matrix().apply {
        if (rotationDeg != 0f) postRotate(rotationDeg)
        if (mirrorFront) postScale(-1f, 1f)
    }

    val oriented = Bitmap.createBitmap(
        raw,
        0,
        0,
        raw.width,
        raw.height,
        matrix,
        true
    )
    if (oriented != raw) raw.recycle()

    val side = min(oriented.width, oriented.height)
    val cropX = (oriented.width - side) / 2
    val cropY = (oriented.height - side) / 2
    val squared = Bitmap.createBitmap(oriented, cropX, cropY, side, side)
    if (squared != oriented) oriented.recycle()

    val outputBitmap = if (side > MAX_CAPTURED_PHOTO_SIDE) {
        val scaled = squared.scale(MAX_CAPTURED_PHOTO_SIDE, MAX_CAPTURED_PHOTO_SIDE)
        if (scaled != squared) squared.recycle()
        scaled
    } else {
        squared
    }

    FileOutputStream(file).use { out ->
        outputBitmap.compress(Bitmap.CompressFormat.JPEG, CAPTURED_PHOTO_JPEG_QUALITY, out)
        out.flush()
    }
    outputBitmap.recycle()

    ExifInterface(file.absolutePath).apply {
        setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL.toString())
        saveAttributes()
    }
}

class CameraController(private val context: Context) {
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val imageCapture: ImageCapture = ImageCapture.Builder().build()
    var useFront by mutableStateOf(true)
    var flashKey by mutableIntStateOf(0)
        private set

    fun flip() {
        useFront = !useFront
    }

    fun takePhoto() {
        flashKey++
        val frontCamera = useFront
        val dir = File(context.filesDir, "loopln_photos").apply {
            if (!exists()) mkdirs()
        }
        val file = File(dir, "Loopln_${System.currentTimeMillis()}.jpg")
        val options = ImageCapture.OutputFileOptions.Builder(file).build()

        imageCapture.takePicture(
            options,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    DiaryRepository.notifyPreparingUpload()
                    ioScope.launch {
                        val processed = runCatching {
                            processSquareUprightPhoto(file, mirrorFront = frontCamera)
                        }.isSuccess

                        if (!processed) {
                            if (file.exists()) file.delete()
                            DiaryRepository.notifyUploadError("Gagal memproses foto")
                            return@launch
                        }

                        withContext(Dispatchers.Main) {
                            LocalPhotoStore.addPhoto(context, file)
                        }

                        val authorName = ProfileStore(context.applicationContext).name.value
                        DiaryRepository.uploadPhoto(
                            file = file,
                            authorName = authorName,
                            context = context.applicationContext
                        )
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    if (file.exists()) file.delete()
                    DiaryRepository.notifyUploadError(
                        exception.localizedMessage ?: "Gagal mengambil foto"
                    )
                }
            }
        )
    }
}

@Composable
fun rememberCameraController(): CameraController {
    val context = LocalContext.current
    return remember { CameraController(context) }
}

@Composable
fun CameraCapture(
    modifier: Modifier = Modifier,
    controller: CameraController = rememberCameraController()
) {
    val context = LocalContext.current
    val lifecycleOwner = context as LifecycleOwner

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasPermission = it
    }
    LaunchedEffect(Unit) {
        if (!hasPermission) launcher.launch(Manifest.permission.CAMERA)
    }

    val previewView = remember { PreviewView(context) }
    val flashAlpha = remember { Animatable(0f) }

    LaunchedEffect(controller.flashKey) {
        if (controller.flashKey > 0) {
            flashAlpha.snapTo(0f)
            flashAlpha.animateTo(
                targetValue = 0.65f,
                animationSpec = tween(durationMillis = 70, easing = LinearOutSlowInEasing)
            )
            flashAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 180, easing = FastOutLinearInEasing)
            )
        }
    }

    DisposableEffect(hasPermission, controller.useFront) {
        var provider: ProcessCameraProvider? = null
        if (hasPermission) {
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener({
                provider = future.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val selector = if (controller.useFront) CameraSelector.DEFAULT_FRONT_CAMERA
                else CameraSelector.DEFAULT_BACK_CAMERA
                provider?.unbindAll()
                provider?.bindToLifecycle(lifecycleOwner, selector, preview, controller.imageCapture)
            }, ContextCompat.getMainExecutor(context))
        }
        onDispose { provider?.unbindAll() }
    }

    Box(modifier = modifier.background(Surface)) {
        if (hasPermission) {
            AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

            if (flashAlpha.value > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = flashAlpha.value))
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Izin kamera diperlukan", color = TextSecondary)
                PrimaryButton(
                    text = "Izinkan kamera",
                    onClick = { launcher.launch(Manifest.permission.CAMERA) },
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
    }
}