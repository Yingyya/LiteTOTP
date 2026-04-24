package cn.yingyya.litetotp.ui.camera

import android.graphics.*
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.zxing.*
import com.google.zxing.common.HybridBinarizer
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicBoolean

class BarcodeAnalyzer(
    private val onBarcodeDetected: (barcode: String) -> Unit
) : ImageAnalysis.Analyzer {

    private val isScanning = AtomicBoolean(false)

    private val reader: MultiFormatReader = MultiFormatReader().apply {
        val hints = mapOf(
            DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
            DecodeHintType.TRY_HARDER to true
        )
        setHints(hints)
    }

    override fun analyze(imageProxy: ImageProxy) {
        if (!isScanning.compareAndSet(false, true)) {
            imageProxy.close()
            return
        }

        try {
            val bitmap = imageProxyToBitmap(imageProxy) ?: run {
                imageProxy.close()
                isScanning.set(false)
                return
            }

            // 中间裁剪区域
            val cropWidth = (bitmap.width * 0.7f).toInt()
            val cropHeight = (bitmap.height * 0.3f).toInt()

            val left = (bitmap.width - cropWidth) / 2
            val top = (bitmap.height - cropHeight) / 2

            val cropped = Bitmap.createBitmap(bitmap, left, top, cropWidth, cropHeight)

            val result = decodeBitmap(cropped)
            result?.let {
                onBarcodeDetected(it.text)
            }

        } catch (_: Exception) {
        } finally {
            imageProxy.close()
            isScanning.set(false)
        }
    }

    private fun decodeBitmap(bitmap: Bitmap): Result? {
        val intArray = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(intArray, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)

        val source = RGBLuminanceSource(bitmap.width, bitmap.height, intArray)
        val binaryBitmap = BinaryBitmap(HybridBinarizer(source))

        return try {
            reader.decodeWithState(binaryBitmap)
        } catch (e: NotFoundException) {
            null
        } finally {
            reader.reset()
        }
    }

    /**
     * YUV_420_888 → Bitmap
     */
    private fun imageProxyToBitmap(image: ImageProxy): Bitmap? {
        val yBuffer: ByteBuffer = image.planes[0].buffer
        val vuBuffer: ByteBuffer = image.planes[2].buffer

        val ySize = yBuffer.remaining()
        val vuSize = vuBuffer.remaining()

        val nv21 = ByteArray(ySize + vuSize)

        yBuffer.get(nv21, 0, ySize)
        vuBuffer.get(nv21, ySize, vuSize)

        val yuvImage = YuvImage(nv21, ImageFormat.NV21, image.width, image.height, null)

        val out = ByteArrayOutputStream()
        yuvImage.compressToJpeg(
            Rect(0, 0, image.width, image.height),
            75, // 压缩质量（性能关键）
            out
        )

        val yuv = out.toByteArray()
        return BitmapFactory.decodeByteArray(yuv, 0, yuv.size)
    }
}