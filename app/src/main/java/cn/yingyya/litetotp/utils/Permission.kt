package cn.yingyya.litetotp.utils

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale


@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraPermissionWrapper(
    content: @Composable () -> Unit
) {
    val permissionState = rememberPermissionState(
        android.Manifest.permission.CAMERA
    )

    when {
        permissionState.status.isGranted -> {
            content()
        }

        permissionState.status.shouldShowRationale -> {
            Column {
                Text("需要相机权限来扫码")
                Button(onClick = {
                    permissionState.launchPermissionRequest()
                }) {
                    Text("授权")
                }
            }
        }

        else -> {
            LaunchedEffect(Unit) {
                permissionState.launchPermissionRequest()
            }

            Text("请求权限中...")
        }
    }
}