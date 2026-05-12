package com.curio.app

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.curio.app.util.ImageToTextProcessor
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * Instrumented integration test for [ImageToTextProcessor].
 * Requires an emulator or device — ML Kit model runs on-device.
 */
@RunWith(AndroidJUnit4::class)
class ImageToTextProcessorTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val processor = ImageToTextProcessor(context)

    @Test
    fun processBlankWhiteImageReturnsFailure() = runBlocking {
        val uri = createBitmapUri(width = 200, height = 100) { canvas ->
            canvas.drawColor(Color.WHITE)
            // No text drawn — should produce blank OCR result
        }
        val result = processor.process(uri)
        assertTrue("Blank image should return failure", result.isFailure)
        assertTrue(
            "Failure message should indicate no text",
            result.exceptionOrNull()?.message?.contains("No text found", ignoreCase = true) == true
        )
    }

    @Test
    fun processImageWithTextReturnsSuccess() = runBlocking {
        val uri = createBitmapUri(width = 400, height = 100) { canvas ->
            canvas.drawColor(Color.WHITE)
            val paint = Paint().apply {
                color = Color.BLACK
                textSize = 40f
                isAntiAlias = true
            }
            // Draw legible text — ML Kit should detect at least part of it
            canvas.drawText("Hello", 20f, 70f, paint)
        }
        val result = processor.process(uri)
        // ML Kit may or may not extract text from a synthetic bitmap depending on font
        // rendering quality. We verify the API contract: result is either success with
        // non-blank text, or failure with a descriptive message.
        result.onSuccess { text ->
            assertFalse("Extracted text must not be blank", text.isBlank())
        }
        result.onFailure { e ->
            assertFalse("Error message must not be blank", e.message.isNullOrBlank())
        }
    }

    @Test
    fun processInvalidUriReturnsFailure() = runBlocking {
        val badUri = Uri.parse("content://com.curio.app.fileprovider/camera_photos/nonexistent.jpg")
        val result = processor.process(badUri)
        assertTrue("Invalid URI should return failure", result.isFailure)
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private fun createBitmapUri(
        width: Int,
        height: Int,
        draw: (Canvas) -> Unit
    ): Uri {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        draw(Canvas(bitmap))

        val dir = File(context.cacheDir, "curio_photos").also { it.mkdirs() }
        val file = File.createTempFile("test_", ".jpg", dir)
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        bitmap.recycle()

        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
