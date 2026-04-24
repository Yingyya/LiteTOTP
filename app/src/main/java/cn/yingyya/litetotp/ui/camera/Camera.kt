package cn.yingyya.litetotp.ui.camera

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BarcodeScannerScreen(modifier: Modifier = Modifier) {
    // 用于存储扫描结果的状态
    var barcodeResult by remember { mutableStateOf("请对准二维码进行扫描...") }

    Box(modifier = modifier.then(Modifier.fillMaxSize())) {
        // 放置相机预览画面
        CameraPreview(
            onBarcodeDetected = { result ->
                barcodeResult = "扫描结果: $result"
            }
        )
        Text(
            text = barcodeResult,
            color = Color.White,
            fontSize = 20.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(32.dp)
                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .padding(8.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewCamera() {
    MaterialTheme {
        Scaffold { paddingValues ->
            BarcodeScannerScreen(Modifier.padding(paddingValues))
        }
    }
}