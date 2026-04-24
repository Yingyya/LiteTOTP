package cn.yingyya.litetotp.ui.screens.home.internal

import androidx.compose.ui.graphics.vector.ImageVector

data class FabMenuItem(
    val icon: ImageVector,
    val title: String,
    val onClick: () -> Unit
)
