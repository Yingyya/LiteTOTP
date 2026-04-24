@file:OptIn(ExperimentalMaterial3Api::class)

package cn.yingyya.litetotp.ui.router

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import cn.yingyya.litetotp.ui.screens.about.AboutScreen
import cn.yingyya.litetotp.ui.screens.camera.CameraScreen
import cn.yingyya.litetotp.ui.screens.home.HomeScreen
import cn.yingyya.litetotp.utils.CameraPermissionWrapper

@Composable
fun RouteView() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = RouteConfig.fromRoute(navBackStackEntry?.destination?.route)
    var expanded by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentRoute?.title ?: "LiteTOTP") },
                actions = {
                    if (currentRoute?.routeKey == RouteConfig.Home.routeKey) {
                        Box {
                            IconButton(
                                onClick = {
                                    expanded = true
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "更多"
                                )
                            }
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("关于") },
                                    onClick = {
                                        expanded = false
                                        navController.navigate(RouteConfig.About.routeKey)
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Info, null)
                                    }
                                )
                            }
                        }
                    }
                }
            )
        }) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = RouteConfig.Home.routeKey,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(RouteConfig.Home.routeKey) {
                HomeScreen(navController)
            }
            composable(RouteConfig.Camera.routeKey) {
                CameraPermissionWrapper {
                    CameraScreen {
                        navController.navigate(RouteConfig.Home.routeKey)
                    }
                }
            }
            composable(RouteConfig.About.routeKey) {
                AboutScreen()
            }
        }
    }
}