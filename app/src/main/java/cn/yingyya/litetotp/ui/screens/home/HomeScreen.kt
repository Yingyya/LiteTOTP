@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package cn.yingyya.litetotp.ui.screens.home

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Output
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.material3.animateFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import cn.yingyya.litetotp.room.LiteTOTPDatabase
import cn.yingyya.litetotp.room.entities.OtpAccount
import cn.yingyya.litetotp.ui.components.otp.OtpCard
import cn.yingyya.litetotp.ui.router.RouteConfig
import cn.yingyya.litetotp.ui.screens.home.internal.FabMenuItem
import cn.yingyya.litetotp.ui.vm.OtpViewModel
import cn.yingyya.litetotp.ui.vm.OtpViewModelFactory
import cn.yingyya.litetotp.utils.LOTPDataFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen(navController: NavHostController) {
    val ctx = LocalContext.current
    val vm: OtpViewModel =
        viewModel(factory = OtpViewModelFactory(LiteTOTPDatabase.getDatabase(ctx).otpAccount()))
    val otpAccounts by vm.otpAccounts
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val listState = rememberLazyListState()
    val fabVisible by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 || !listState.canScrollForward
        }
    }

    val focusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    var progress by remember { mutableFloatStateOf(1f) }
    var timeRemaining by remember { mutableIntStateOf(30) }
    val timerColor by animateColorAsState(
        targetValue = if (timeRemaining <= 5) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        label = "TimerColor"
    )
    LaunchedEffect(Unit) {
        while (true) {
            val systemTime = System.currentTimeMillis()
            val period = 30000L
            val millisWithinPeriod = systemTime % period
            progress = 1f - (millisWithinPeriod.toFloat() / period.toFloat())
            timeRemaining = ((period - millisWithinPeriod) / 1000).toInt()
            delay(100)
        }
    }
    var deleteCurrentAccount by remember { mutableStateOf<OtpAccount?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    Box {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = timerColor
            )
            if (showDeleteDialog && deleteCurrentAccount != null) {
                AlertDialog(
                    onDismissRequest = {
                        showDeleteDialog = false
                    },
                    title = {
                        Text("删除确认")
                    },
                    text = {
                        Text("确定要删除该账户吗？")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showDeleteDialog = false
                                vm.viewModelScope.launch {
                                    if (deleteCurrentAccount != null) {
                                        vm.deleteOtpAccount(deleteCurrentAccount!!)
                                    }
                                }
                                deleteCurrentAccount = null
                            }
                        ) {
                            Text("删除")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showDeleteDialog = false
                                deleteCurrentAccount = null
                            }
                        ) {
                            Text("取消")
                        }
                    }
                )
            }
            LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                if (otpAccounts.isEmpty()) {
                    item { EmptyPage(modifier = Modifier.fillParentMaxSize()) }
                } else {
                    items(otpAccounts) {
                        OtpCard(
                            account = it,
                            timeRemaining = timeRemaining,
                            onLongClick = {
                                deleteCurrentAccount = it
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            }
        }
        val ctx = LocalContext.current

        // 导出
        val exportDataLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/octet-stream")
        ) { uri: Uri? ->
            uri?.let {
                vm.viewModelScope.launch {
                    withContext(Dispatchers.IO) {
                        LOTPDataFile.exportTo(ctx, uri, otpAccounts)
                    }
                    Toast.makeText(ctx, "导出成功", Toast.LENGTH_SHORT).show()
                }
            }
        }
        // 导入
        val importDataLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->
            uri?.let {
                LOTPDataFile.importFrom(ctx, uri).onFailure {
                    Toast.makeText(ctx, "导入失败", Toast.LENGTH_SHORT).show()
                }.onSuccess { list ->
                    vm.importAccounts(list) { imported, skipped ->
                        if (imported > 0) {
                            Toast.makeText(
                                ctx,
                                "导入成功：新增 $imported 条，跳过 $skipped 条重复项",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(
                                ctx,
                                "未发现新账号（$skipped 条数据已存在）",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }

        val items =
            listOf(
                FabMenuItem(Icons.Filled.Output, "导出") {
                    exportDataLauncher.launch("exported_data_${System.currentTimeMillis()}.dat")
                },
                FabMenuItem(Icons.Filled.Backup, "导入") {
                    importDataLauncher.launch(
                        arrayOf(
                            "*/*"
                        )
                    )
                },
                FabMenuItem(Icons.Filled.PhotoCamera, "扫码添加") {
                    // 申请权限
                    navController.navigate(RouteConfig.Camera.routeKey)
                }
            )

        var fabMenuExpanded by rememberSaveable { mutableStateOf(false) }

        BackHandler(fabMenuExpanded) { fabMenuExpanded = false }

        FloatingActionButtonMenu(
            modifier = Modifier.align(Alignment.BottomEnd),
            expanded = fabMenuExpanded,
            button = {
                ToggleFloatingActionButton(
                    modifier =
                        Modifier
                            .semantics {
                                traversalIndex = -1f
                                stateDescription = if (fabMenuExpanded) "展开" else "收起"
                            }
                            .animateFloatingActionButton(
                                visible = fabVisible || fabMenuExpanded,
                                alignment = Alignment.BottomEnd,
                            )
                            .focusRequester(focusRequester),
                    checked = fabMenuExpanded,
                    onCheckedChange = { fabMenuExpanded = !fabMenuExpanded },
                ) {
                    val imageVector by remember {
                        derivedStateOf {
                            if (checkedProgress > 0.5f) Icons.Filled.Close else Icons.Filled.MoreHoriz
                        }
                    }
                    Icon(
                        painter = rememberVectorPainter(imageVector),
                        contentDescription = null,
                        modifier = Modifier.animateIcon({ checkedProgress }),
                    )
                }
            },
        ) {
            items.forEachIndexed { i, item ->
                FloatingActionButtonMenuItem(
                    modifier =
                        Modifier
                            .semantics {
                                isTraversalGroup = true
                                if (i == items.size - 1) {
                                    customActions =
                                        listOf(
                                            CustomAccessibilityAction(
                                                label = "关闭菜单",
                                                action = {
                                                    fabMenuExpanded = false
                                                    true
                                                },
                                            )
                                        )
                                }
                            }
                            .then(
                                if (i == 0) {
                                    Modifier.onKeyEvent {
                                        if (
                                            it.type == KeyEventType.KeyDown &&
                                            (it.key == Key.DirectionUp ||
                                                    (it.isShiftPressed && it.key == Key.Tab))
                                        ) {
                                            focusRequester.requestFocus()
                                            return@onKeyEvent true
                                        }
                                        return@onKeyEvent false
                                    }
                                } else {
                                    Modifier
                                }
                            ),
                    onClick = {
                        fabMenuExpanded = false
                        scope.launch {
                            item.onClick.invoke()
                        }
                    },
                    icon = { Icon(item.icon, contentDescription = null) },
                    text = { Text(text = item.title) },
                )
            }
        }
    }
}

@Composable
fun EmptyPage(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.Inbox,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "暂无 OTP 账户",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}