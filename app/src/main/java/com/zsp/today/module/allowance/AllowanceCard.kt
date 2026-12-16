package com.zsp.today.module.allowance

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

/**
 * @decs 度支卡片
 * @author 郑少鹏
 * @date 2026/12/11 11:00
 * @version v 1.0
 *
 * 1. @Composable 注解标记可组合函数，只能在其他 @Composable 函数或 Compose 宿主中被调用。
 * 2. 遵循 Compose 组件命名规范：PascalCase (大驼峰)，组件参数习惯将 modifier: Modifier = Modifier 放在末尾并提供默认值。
 */
@Composable
fun AllowanceHeroCard(
    uiState: AllowanceUiState, modifier: Modifier = Modifier
) {
    // 语法规则：属性委托 `by` + `getValue` 操作符
    // `animateFloatAsState` 返回 `State<Float>`；`by` 将属性读写委托给该 State 对象。
    // 需要显式导入 `androidx.compose.runtime.getValue` 才能在 `val` 上使用 `by` 委托
    // 当 `uiState.remainingRatio` 变化时，Compose 自动触发重组并按 spring 物理曲线插值更新。
    val animatedRatio by animateFloatAsState(
        targetValue = uiState.remainingRatio, animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy, // 低阻尼：带有轻微回弹效果
            stiffness = Spring.StiffnessLow // 低刚度：动画速度较舒缓
        ), label = "water_level" // 动画调试标签（用于 Layout Inspector / Animation Preview）
    )

    // 使用 `tween` 补间动画平滑过渡剩余金额数值 (Double / Float 转 Float 参与动画插值)
    val animatedRemaining by animateFloatAsState(
        targetValue = uiState.remainingAmount.toFloat(), animationSpec = tween(
            durationMillis = 450, easing = FastOutSlowInEasing // 先快后慢的缓动曲线
        ), label = "remaining_amount"
    )

    // 语法规则：`when` 表达式穷举
    // 当 `AllowanceLevel` 为 `enum class` 或 `sealed` 类型时，`when` 作为表达式必须覆盖所有分支，无需额外写 `else`。
    val targetPrimaryColor = when (uiState.level) {
        AllowanceLevel.ABUNDANT -> Color(0xFF2E7D6B) // 充足：青绿色 (ARGB 十六进制字面量)
        AllowanceLevel.MODERATE -> Color(0xFFD9822B) // 适中：琥珀橙
        AllowanceLevel.LOW -> Color(0xFFC94A4A)      // 偏低：警示红
    }

    // 颜色状态动画
    // 在 600ms 内平滑过渡主色调，避免水位等级切换时颜色跳变。
    val themeColor by animateColorAsState(
        targetValue = targetPrimaryColor,
        animationSpec = tween(durationMillis = 600),
        label = "theme_color"
    )

    // 语法规则：无限循环过渡状态
    // `rememberInfiniteTransition` 在重组间记忆无限动画实例，组件离开组合树时会自动停止并释放。
    val infiniteTransition = rememberInfiniteTransition(label = "wave")

    // 波浪相位 (弧度)
    // 从 0 到 2π 循环递增，驱动正弦波水平滚动。
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(), // PI 为 Double，需显式 `.toFloat()` 匹配 Float 动画类型。
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing), // 匀速流动
            repeatMode = RepeatMode.Restart // 到达 2π 后从 0 重新开始，实现无缝周期衔接。
        ),
        label = "wave_phase"
    )

    // 外层容器：Material 3 Surface
    // 提供圆角裁剪、背景色与海拔阴影 (tonalElevation)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(dimenDp(com.zsp.core.R.dimen.dp_210)),
        shape = RoundedCornerShape(dimenDp(com.zsp.core.R.dimen.dp_24)),
        color = themeColor.copy(alpha = 0.08f), // 复用 themeColor 并调整透明度作为浅色底板
        tonalElevation = dimenDp(com.zsp.core.R.dimen.dp_2)
    ) {
        // 语法规则：层叠布局 `Box`
        // `Box` 中的子组件按声明顺序从下到上叠加绘制：先画波浪 Canvas，再画前景文字 Column
        Box(modifier = Modifier.fillMaxSize()) {
            // 语法规则：DrawScope 作用域与单位转换
            // `Canvas` 内部处于 `DrawScope` 上下文，可直接访问 `size` (像素宽高) 及 `.toPx()` 扩展函数，但不能直接调用需要 `@Composable` 上下文的函数。
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height

                // 水面基准线 Y 坐标：比例越高 (接近 1f)，`waterTop` 越靠近顶部 (0f)
                val waterTop = height * (1f - animatedRatio)

                // 阈值判断：比例极小时跳过绘制，避免底部出现微小锯齿或多余路径计算。
                if (animatedRatio > 0.005f) {
                    // 语法规则：作用域函数 `Path().apply { ... }`
                    // `apply` 以接收者 `Path` 作为 `this`，配置完路径后返回该 `Path` 实例本身。
                    val wavePath = Path().apply {
                        moveTo(0f, height)      // 移动到左下角
                        lineTo(0f, waterTop)    // 沿左边缘向上到水面基准线

                        // 振幅随剩余比例动态缩放，水位越低波浪越平缓。
                        val waveAmplitude = 6.dp.toPx() * animatedRatio
                        val step = 12f          // 采样步长 (像素)，越小曲线越平滑但顶点越多
                        var x = 0f

                        // 语法规则：可变局部变量 `var`
                        // 仅在局部路径构建循环中修改 `x`，不暴露到外部状态，符合 Compose 状态管理最佳实践。
                        while (x <= width + step) {
                            // 正弦波公式：y = 基准线 + sin(空间频率 * x + 时间相位) * 振幅
                            val y =
                                waterTop + sin((x / width) * 2 * PI + wavePhase).toFloat() * waveAmplitude
                            lineTo(x, y)
                            x += step
                        }

                        lineTo(width, height)   // 连接到右下角
                        close()                 // 闭合路径回到起点 (0f, height)
                    }

                    // 使用垂直线性渐变填充波浪封闭区域
                    drawPath(
                        path = wavePath, brush = Brush.verticalGradient(
                            colors = listOf(
                                themeColor.copy(alpha = 0.28f), themeColor.copy(alpha = 0.14f)
                            ), startY = waterTop, endY = height
                        )
                    )
                }
            }

            // 前景信息层：垂直三段式分布 (顶部标题与百分比、中部核心余量、底部已支与定额)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(dimenDp(com.zsp.core.R.dimen.dp_20)),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 顶部栏：左侧额度名称 + 右侧剩余百分比胶囊徽章
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // 胶囊徽章：RoundedCornerShape(50) 在宽高适配时形成圆角胶囊形态
                    Surface(
                        shape = RoundedCornerShape(50), color = themeColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            // 语法规则：字符串模板 `${...}`
                            // 表达式在字符串插值中求值；`(animatedRatio * 100).toInt()` 将比例转为整数百分比
                            text = "余 ${(animatedRatio * 100).toInt()}%",
                            modifier = Modifier.padding(
                                horizontal = dimenDp(com.zsp.core.R.dimen.dp_10),
                                vertical = dimenDp(com.zsp.core.R.dimen.dp_4)
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = themeColor
                        )
                    }
                }

                // 中部核心区：当前度支余量标签 + 大字号金额展示
                Column {
                    Text(
                        text = "当前度支余量",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        // 语法规则：显式指定 `Locale.US` 格式化金额
                        // 避免因系统区域设置差异导致小数点分隔符或数字格式不一致
                        text = "¥ ${String.format(Locale.US, "%.2f", animatedRemaining)}",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                }

                // 底部明细栏：左右两端分别展示已支金额与总额度定额
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "已支 ¥${String.format(Locale.US, "%.2f", uiState.spentAmount)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "定额 ¥${String.format(Locale.US, "%.2f", uiState.totalAllowance)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}