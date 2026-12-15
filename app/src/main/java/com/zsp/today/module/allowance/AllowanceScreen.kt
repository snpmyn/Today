package com.zsp.today.module.allowance

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zsp.core.R
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * @decs: 度支主界面
 * @author: 郑少鹏
 * @date: 2026/12/11 14:38
 * @version: v 1.0
 *
 * 无状态 / 受控 UI 层
 *
 * 职责范围：
 * 1. 页面框架与导航栏：基于 [Scaffold] + [androidx.compose.material3.TopAppBar] 承载标题与返回动作，并通过右下角悬浮按钮触发录入弹窗；
 * 2. 核心信息展示：渲染顶部 [AllowanceHeroCard] 概览卡片与下方可滚动的支出明细 [LazyColumn]；
 * 3. 快捷录入交互：点击右下角悬浮按钮弹出 [ModalBottomSheet]，上下排列用途、金额与支出按钮，校验金额合法性后通过 [onAddExpense] 上报；
 * 4. 滑动撤销交互：通过 [SwipeToDismissBox] 支持单条支出记录从右向左滑动撤销，并通过 [onDeleteExpense] 通知外部状态更新。
 *
 * 数据流规范：
 * 遵循 Jetpack Compose 单向数据流 (UDF)
 * [uiState] 自上而下传入，用户行为 (新增、左滑删除、返回) 通过高阶函数回调自下而上分发
 * 不在界面层直接读写仓库或执行复杂业务计算
 *
 * @param uiState 度支界面状态模型 [AllowanceUiState]，包含预算 / 结余汇总及 [ExpenseItem] 列表。
 * @param onAddExpense 新增支出事件回调；`title` 为清洗 / 兜底后的用途名称，`amount` 为大于 `0.0` 的有效金额。
 * @param onDeleteExpense 删除 / 撤销支出事件回调；`id` 为待移除支出项的唯一标识符。
 * @param onBackClick 点击顶部导航栏返回按钮的事件回调
 * @param modifier 外部修饰符，用于控制根容器布局与样式，默认为 [Modifier]。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllowanceScreen(
    uiState: AllowanceUiState,
    onAddExpense: (title: String, amount: Double) -> Unit,
    onDeleteExpense: (id: String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 局部弹窗显隐状态：控制新增支出底部弹窗是否显示
    var showAddSheet by remember { mutableStateOf(false) }
    // Material 3 底部弹窗状态：初始隐藏，仅启用 Hidden 与 Expanded 状态以跳过半展开态
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    // 协程作用域：用于在提交或取消时驱动底部弹窗平滑收起
    val coroutineScope = rememberCoroutineScope()

    // 收起底部弹窗统一方法：先执行隐藏动画，完成后再卸载弹窗组合树
    val dismissSheet: () -> Unit = {
        coroutineScope.launch {
            sheetState.hide()
        }.invokeOnCompletion {
            if (!sheetState.isVisible) {
                showAddSheet = false
            }
        }
    }

    // Material 3 页面脚手架：协调顶部栏、内容区 Insets / 内边距分配

    // Scaffold 是页面级骨架
    // 统筹 bottomBar、snackbarHost 与主内容区
    // 并把避让系统栏和顶部栏后的 innerPadding 传给内容 lambda
    Scaffold(
        // 根容器接住外部传进来的 modifier
        modifier = modifier.fillMaxSize(),
        // 页面右下角悬浮按钮：点击后展开新增支出底部弹窗
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true }) {
                Icon(
                    imageVector = Icons.Rounded.Add, contentDescription = "新增支出"
                )
            }
        }) { innerPadding ->
        // 主体垂直布局：innerPadding 避让 TopAppBar 及系统栏，再叠加页面统一外边距 (水平 16.dp，垂直 8.dp)
        Column(
            // 内部容器新建自己的 Modifier
            // 不再重复挂外部的 modifier
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(dimenDp(R.dimen.dp_16)),
            verticalArrangement = Arrangement.spacedBy(dimenDp(R.dimen.dp_12))
        ) {
            // 1. 顶部概览卡片：展示当前度支核心数据 (如总额、已支出、剩余额度等)
            AllowanceHeroCard(uiState = uiState)

            // 2. 明细分组标题：说明支持左滑手势撤销记录
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimenDp(R.dimen.dp_8)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "度支明细",
                    maxLines = 1,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "左滑可撤销",
                    maxLines = 1,
                    style = MaterialTheme.typography.titleSmall,
                    color = colorResource(id = R.color.color_FFEE6002)
                )
            }

            // 3. 支出明细滚动列表：weight(1f) 占据 Column 剩余高度，仅渲染可见项以保证滚动性能
            LazyColumn(
                modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 指定稳定 key = { it.id }：确保列表插入、删除或排序时 Compose 能准确追踪每一项的组件与状态
                items(
                    items = uiState.expenses, key = { it.id }) { item ->
                    // 为当前条目创建滑动消失状态 (当前 Material 3 版本无具名 key 参数)
                    val dismissState = rememberSwipeToDismissBoxState()

                    // 副作用监听：当滑动状态确认停留在 EndToStart (从右向左滑动触发消失) 时，通知外部删除该记录
                    LaunchedEffect(dismissState.currentValue) {
                        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
                            onDeleteExpense(item.id)
                        }
                    }

                    // 左滑删除容器：包装单条卡片，提供底层背景与前景卡片滑动交互
                    SwipeToDismissBox(
                        state = dismissState,
                        // 禁用从左向右滑动 (StartToEnd)，仅保留从右向左滑动 (EndToStart) 用于撤销 / 删除
                        enableDismissFromStartToEnd = false, backgroundContent = {
                            // 处于从右向左滑动方向时显示红色提示底色，便于滑动过程中及时看到删除反馈
                            val isSwipingLeft =
                                dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart
                            // 底层背景色随滑动方向状态平滑过渡
                            val bgColor by animateColorAsState(
                                targetValue = if (isSwipingLeft) {
                                    Color(0xFFE57373)
                                } else {
                                    Color.Transparent
                                }, label = "swipe_bg"
                            )
                            // 底层容器与前景卡片保持相同圆角裁剪，避免滑动过程中边角露出直角底色
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(bgColor)
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                // 右侧删除图标：提示左滑撤销 / 删除操作
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "撤销支出",
                                    tint = Color.White
                                )
                            }
                        }) {
                        // 前景支出卡片：展示单条支出的用途与金额
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // 左侧显示支出用途
                                Text(
                                    text = item.title, style = MaterialTheme.typography.bodyLarge
                                )
                                // 右侧显示支出金额：固定两位小数并使用负号标识支出
                                Text(
                                    text = "- ¥${String.format(Locale.US, "%.2f", item.amount)}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // 快捷录入底部弹窗：点击右下角悬浮按钮后弹出
        if (showAddSheet) {
            ModalBottomSheet(
                onDismissRequest = dismissSheet, sheetState = sheetState
            ) {
                AddExpenseSheetContent(
                    onDismiss = dismissSheet, onSubmit = { title, amount ->
                        onAddExpense(title, amount)
                        dismissSheet()
                    })
            }
        }
    }
}

/**
 * 新增支出弹窗内容组件
 *
 * 维护用途与金额的局部草稿状态，配合从右下角延伸展开的动画，
 * 上下排列“用途输入框”、“金额输入框”与下方“支出提交按钮”。
 *
 * @param onSubmit 校验金额合法后触发的提交回调
 */
@Composable
private fun AddExpenseSheetContent(
    onDismiss: () -> Unit, onSubmit: (title: String, amount: Double) -> Unit
) {
    // 局部草稿状态：支出用途文本；仅用于输入框交互，成功提交后立即重置为空串
    var expenseTitle by remember { mutableStateOf("") }
    // 局部草稿状态：支出金额原始输入字符串；保留 String 类型以便用户顺畅输入小数点及删除字符
    var expenseAmountText by remember { mutableStateOf("") }
    // 局部动画开关：进入组合后触发从右下角延伸展开的动画
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        expanded = true
    }

    // 从右下角锚点 TransformOrigin(1f, 1f) 延伸展开内容区域
    AnimatedVisibility(
        visible = expanded, enter = scaleIn(
            initialScale = 0.85f,
            transformOrigin = TransformOrigin(1f, 1f),
            animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
        ) + fadeIn(
            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
        )
    ) {
        // 快捷录入区域：上下排列“用途输入框”、“金额输入框”与下方“支出提交按钮”
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = dimenDp(R.dimen.dp_16),
                    end = dimenDp(R.dimen.dp_16),
                    bottom = dimenDp(R.dimen.dp_16)
                ), verticalArrangement = Arrangement.spacedBy(dimenDp(R.dimen.dp_12))
        ) {
            // 用途输入框：撑满弹窗宽度，限制单行避免撑高表单
            OutlinedTextField(
                // 输入框当前显示的文本内容 (绑定状态变量)
                value = expenseTitle,
                // 文本发生变化时的回调，实时更新状态
                onValueChange = { expenseTitle = it },
                // 浮动标签 (未输入时在框内提示，获得焦点或有内容时上浮到边框左上角)
                label = {
                    Text(
                        text = "用途",
                        // 从 dimens.xml 读取标签字号 (dimensionResource 返回 Dp，通过 .value.sp 转为 TextUnit)
                        fontSize = dimenSp(R.dimen.sp_12)
                    )
                },
                // 限制为单行输入，禁止回车换行
                singleLine = true,
                // 继承当前默认文本样式，仅覆盖输入内容的字体大小
                textStyle = LocalTextStyle.current.copy(
                    fontSize = dimenSp(R.dimen.sp_14)
                ),
                // 设置输入框外边框为 12dp 的圆角矩形
                shape = RoundedCornerShape(dimenDp(R.dimen.dp_12)),
                modifier = Modifier.fillMaxWidth()
            )

            // 金额输入框：撑满弹窗宽度，指定 Decimal 键盘方便输入带小数的金额
            OutlinedTextField(
                // 输入框当前显示的文本内容 (绑定状态变量)
                value = expenseAmountText,
                // 文本发生变化时的回调，实时更新状态
                onValueChange = { expenseAmountText = it },
                // 浮动标签 (未输入时在框内提示，获得焦点或有内容时上浮到边框左上角)
                label = {
                    Text(
                        text = "金额",
                        // 从 dimens.xml 读取标签字号 (dimensionResource 返回 Dp，通过 .value.sp 转为 TextUnit)
                        fontSize = dimenSp(R.dimen.sp_12)
                    )
                },
                // 限制为单行输入，禁止回车换行
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                // 设置输入框外边框为 12dp 的圆角矩形
                shape = RoundedCornerShape(dimenDp(R.dimen.dp_12)),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimenDp(R.dimen.dp_8))
            ) {

                // 关闭按钮：清空草稿并收起底部弹窗
                Button(
                    onClick = {
                        expenseTitle = ""
                        expenseAmountText = ""
                        onDismiss()
                    },
                    shape = RoundedCornerShape(12.dp),
                    // 增大垂直内边距使按钮高度与 OutlinedTextField 视觉对齐
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "关闭",
                        // 从 dimens.xml 读取标签字号 (dimensionResource 返回 Dp，通过 .value.sp 转为 TextUnit)
                        fontSize = dimensionResource(R.dimen.sp_12).value.sp
                    )
                }

                // 提交按钮：解析并校验金额后触发新增回调，随后清空两个输入框
                Button(
                    onClick = {
                        // 尝试将输入转换为 Double；若格式非法 (如空串、多个小数点、非数字) 则为 null
                        val amount = expenseAmountText.toDoubleOrNull()
                        // 仅允许严格大于 0.0 的正数金额提交
                        if (amount != null && amount > 0.0) {
                            // 用途为空白时回退至默认名称“日常度支”
                            onSubmit(expenseTitle.ifBlank { "日常度支" }, amount)
                            // 重置本地草稿状态，准备下一笔录入
                            expenseTitle = ""
                            expenseAmountText = ""
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    // 增大垂直内边距使按钮高度与 OutlinedTextField 视觉对齐
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "支出",
                        // 从 dimens.xml 读取标签字号 (dimensionResource 返回 Dp，通过 .value.sp 转为 TextUnit)
                        fontSize = dimensionResource(R.dimen.sp_12).value.sp
                    )
                }
            }

        }
    }
}

/**
 * [AllowanceScreen] 的 Compose 预览组件
 *
 * 在预览面板中构造内存态 [AllowanceUiState]，支持直接在 Interactive Preview 中测试添加支出与左滑删除。
 */
@Preview(showBackground = true)
@Composable
private fun AllowanceScreenPreview() {
    MaterialTheme {
        // 预览内维护可变状态，模拟 ViewModel / 外层状态容器行为
        var state by remember { mutableStateOf(AllowanceUiState()) }
        AllowanceScreen(uiState = state, onAddExpense = { title, amount ->
            // 将新支出插入列表头部，便于用户添加后立即在顶部看到最新记录
            state = state.copy(
                expenses = listOf(ExpenseItem(title = title, amount = amount)) + state.expenses
            )
        }, onDeleteExpense = { id ->
            // 根据 id 过滤掉被左滑移除的支出条目
            state = state.copy(
                expenses = state.expenses.filterNot { it.id == id })
        }, onBackClick = {})
    }
}