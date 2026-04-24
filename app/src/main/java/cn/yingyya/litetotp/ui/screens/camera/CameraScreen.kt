package cn.yingyya.litetotp.ui.screens.camera

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.yingyya.litetotp.room.LiteTOTPDatabase
import cn.yingyya.litetotp.ui.camera.CameraPreview
import cn.yingyya.litetotp.ui.vm.OtpViewModel
import cn.yingyya.litetotp.ui.vm.OtpViewModelFactory

@Composable
fun CameraScreen(
    onBack: () -> Unit
) {
    val ctx = LocalContext.current
    val hapticFeedback = LocalHapticFeedback.current
    val vm: OtpViewModel =
        viewModel(factory = OtpViewModelFactory(LiteTOTPDatabase.getDatabase(ctx).otpAccount()))
    var scanned by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {

        CameraPreview(
            onBarcodeDetected = { result ->
                if (scanned) return@CameraPreview

                scanned = true

                hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)

                vm.handleQrResult(
                    result,
                    onSuccess = {
                        onBack()
                    },
                    onFailure = {
                        Toast.makeText(ctx, "请重新扫描二维码！", Toast.LENGTH_LONG).show()
                        scanned = false // 恢复扫描
                    }
                )
            }
        )

        if (scanned) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f))
            )
        }

        ScannerOverlay()
    }
}

@Composable
fun ScannerOverlay(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition()
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )
    Canvas(modifier = Modifier.fillMaxSize()) {

        val width = size.width
        val height = size.height

        val scanSize = minOf(width, height) * 0.7f
        val rectWidth = scanSize
        val rectHeight = scanSize

        val left = (width - rectWidth) / 2
        val top = (height - rectHeight) / 2

        // 半透明遮罩
        drawRect(
            color = Color.Black.copy(alpha = 0.6f)
        )

        // 挖空中间区域
        drawRect(
            color = Color.Transparent,
            topLeft = androidx.compose.ui.geometry.Offset(left, top),
            size = androidx.compose.ui.geometry.Size(rectWidth, rectHeight),
            blendMode = androidx.compose.ui.graphics.BlendMode.Clear
        )

        // 🟩 边框
        drawRect(
            color = Color.Green,
            topLeft = androidx.compose.ui.geometry.Offset(left, top),
            size = androidx.compose.ui.geometry.Size(rectWidth, rectHeight),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
        )

        // 扫描线
        val scanLineHeight = 4.dp.toPx()
        val scanLineTop = top + scanLineY * (rectHeight - scanLineHeight)
        drawRect(
            color = Color.Green,
            topLeft = androidx.compose.ui.geometry.Offset(left, scanLineTop),
            size = androidx.compose.ui.geometry.Size(rectWidth, scanLineHeight)
        )
    }
}