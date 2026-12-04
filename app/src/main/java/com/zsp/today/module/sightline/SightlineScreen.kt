package com.zsp.today.module.sightline

import android.content.res.Configuration
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.zsp.core.R
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Created on 2026/12/3.
 * @author 郑少鹏
 * @desc
 */
private data class SightlinePalette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val dialFaceStart: Color,
    val dialFaceEnd: Color,
    val goldMain: Color,
    val goldLight: Color,
    val goldDark: Color,
    val redPointer: Color,
    val whiteNeedle: Color,
    val pivotHighlight: Color,
    val bannerGradient: List<Color>,
    val bannerPrimaryText: Color,
    val badgeBg: Color,
    val badgeBorder: Color,
    val panelBg: Color,
    val panelBorder: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val greenOk: Color,
    val blueMag: Color,
    val amberLight: Color,
    val barTrack: Color
)

private val DarkPalette = SightlinePalette(
    isDark = true,
    bgTop = Color(0xFF07161B),
    bgBottom = Color(0xFF0A2128),
    dialFaceStart = Color(0xFF0C2229),
    dialFaceEnd = Color(0xFF06151A),
    goldMain = Color(0xFFD6B26E),
    goldLight = Color(0xFFF0D396),
    goldDark = Color(0xFF8C7141),
    redPointer = Color(0xFFE53935),
    whiteNeedle = Color.White,
    pivotHighlight = Color(0xFFFFF3C4),
    bannerGradient = listOf(Color(0xFF0A1D23), Color(0xFF14313A), Color(0xFF0A1D23)),
    bannerPrimaryText = Color.White,
    badgeBg = Color(0xFFD6B26E).copy(alpha = 0.14f),
    badgeBorder = Color(0xFFD6B26E).copy(alpha = 0.45f),
    panelBg = Color(0xCC0D232A),
    panelBorder = Color(0x33D6B26E),
    inkPrimary = Color(0xFFF3F6F7),
    inkSecondary = Color(0xFF9BB0B7),
    greenOk = Color(0xFF34D399),
    blueMag = Color(0xFF38BDF8),
    amberLight = Color(0xFFFBBF24),
    barTrack = Color.White.copy(alpha = 0.10f)
)

private val LightPalette = SightlinePalette(
    isDark = false,
    bgTop = Color(0xFFF6F2E9),
    bgBottom = Color(0xFFECE5D5),
    dialFaceStart = Color(0xFFFCFBF7),
    dialFaceEnd = Color(0xFFEAE2D1),
    goldMain = Color(0xFF9A7228),
    goldLight = Color(0xFF6F4E14),
    goldDark = Color(0xFFC49E54),
    redPointer = Color(0xFFD32F2F),
    whiteNeedle = Color(0xFFFFFDF9),
    pivotHighlight = Color(0xFFFFF8E1),
    bannerGradient = listOf(Color(0xFFF3EEE3), Color(0xFFFAF6EE), Color(0xFFF3EEE3)),
    bannerPrimaryText = Color(0xFF152226),
    badgeBg = Color(0xFF9A7228).copy(alpha = 0.12f),
    badgeBorder = Color(0xFF9A7228).copy(alpha = 0.40f),
    panelBg = Color(0xE8FFFDF9),
    panelBorder = Color(0x4D9A7228),
    inkPrimary = Color(0xFF152226),
    inkSecondary = Color(0xFF566B72),
    greenOk = Color(0xFF059669),
    blueMag = Color(0xFF0284C7),
    amberLight = Color(0xFFD97706),
    barTrack = Color(0xFF152226).copy(alpha = 0.10f)
)

@Composable
private fun rememberSightlinePalette(isDark: Boolean = isSystemInDarkTheme()): SightlinePalette {
    return remember(isDark) { if (isDark) DarkPalette else LightPalette }
}

// 六张环境指标卡片对应的矢量图标类型枚举，供 MetricGlyph 根据类型绘制不同图形
private enum class MetricGlyphType {
    SOUND, MAGNET, SUN, TILT, MOUNTAIN, THERMO
}

/**
 * 风水罗盘单屏主界面
 * 采用固定比例纵向拆分（无滚动）
 * 依次承载罗盘转盘、当前朝向与卦象横幅以及 2x3 环境数据卡片网格
 *
 * @param modifier 外部传入的修饰符，用于控制根布局尺寸或额外定位。
 * @param data 罗盘与环境传感器聚合数据状态
 */
@Composable
fun FengShuiScreen(
    modifier: Modifier = Modifier, data: CompassData = CompassData()
) {
    val palette = rememberSightlinePalette()
    val padScreen = dimensionResource(R.dimen.dp_16)
    // 外层 Box 铺满全屏并绘制渐变背景，覆盖状态栏与导航栏区域；内层再叠加 systemBarsPadding() 避让系统栏
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.bgTop, palette.bgBottom, palette.bgTop
                    )
                )
            )
            .systemBarsPadding()
            .padding(padScreen)
    ) {
        // [Column] 垂直线性布局用法：子项按从上到下顺序排列
        // 重点：在 Column 中给子项设置 Modifier.weight(比例) 可按权重分配高度
        // verticalArrangement = Arrangement.SpaceBetween 会把未分配的剩余空间均分在子项之间
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 罗盘主体区域（约占 43% 高度，适度调大中间方框的同时保留充足罗盘比例）：
            // [BoxWithConstraints] 用法：当子项尺寸需要依赖父级实际分配到的 maxWidth / maxHeight 时使用
            // contentAlignment = Alignment.Center 让内部罗盘在可用空间内居中
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.43f),
                contentAlignment = Alignment.Center
            ) {
                // min(a, b) 取两者较小值：保证在窄屏或扁屏下表盘边长不会超出宽度或高度限制
                // Modifier.size(dialSize) 把宽和高同时设为正方形 dialSize
                val dialSize = min(maxWidth * 0.90f, maxHeight * 0.96f)
                CompassWheelSection(
                    azimuth = data.azimuth, palette = palette, modifier = Modifier.size(dialSize)
                )
            }

            // 朝向与卦象显示横幅（约占 19% 高度）：放大中间方框，承载方位、坐向与精简卦象信息
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.19f),
                contentAlignment = Alignment.Center
            ) {
                DirectionBannerSection(
                    azimuth = data.azimuth, palette = palette
                )
            }

            // 环境数据 2x3 网格：子卡片保持正方形，外层按内容高度自适应
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                contentAlignment = Alignment.Center
            ) {
                MetricsGridSection(
                    data = data, palette = palette, modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * 罗盘转盘组件：由外圈装饰环、随方位角旋转的表盘图层（刻度、四正/角度环、八卦爻象与卦名环）
 * 以及中心固定的双色指针与轴座组成。
 *
 * @param azimuth 当前方位角（单位：度，0° 为正北，顺时针递增）
 * @param palette 当前深浅色主题调色板
 * @param modifier 外部修饰符，通常传入计算后的正方形尺寸
 */
@Composable
private fun CompassWheelSection(
    azimuth: Float, palette: SightlinePalette, modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val spCardinal = with(density) { dimensionResource(R.dimen.sp_13).toSp() }
    val spDegree = with(density) { dimensionResource(R.dimen.sp_11).toSp() }
    val spBagua = with(density) { dimensionResource(R.dimen.sp_14).toSp() }
    // [animateFloatAsState] 状态动画用法：监听 targetValue（-azimuth）的变化，自动按阻尼弹簧参数平滑过渡成当前浮点值。
    // 传入 -azimuth 是为了让表盘逆时针旋转，从而让盘面上的“北”始终指向真实北向；阻尼接近 1.0 可抑制静止底噪引起的微摆。
    val rotationAngle by animateFloatAsState(
        targetValue = -azimuth, animationSpec = spring(
            dampingRatio = 0.98f, stiffness = Spring.StiffnessLow
        ), label = "wheel_angle"
    )
    // [rememberTextMeasurer] 用法：在 Canvas 中调用 drawText 前先测量文字宽高（px），以便把文字中心精确对齐圆环坐标。
    val textMeasurer = rememberTextMeasurer()
    // 按整度分桶后再解析当前高亮卦象，减少亚度级高频变化下的重复计算
    val degBucket = remember(azimuth) { normalizeAzimuthDeg(azimuth).roundToInt() % 360 }
    val activeSector = remember(degBucket) { resolveBaguaSector(degBucket.toFloat()) }

    // [remember] 用法：在 Composable 重组时缓存计算或集合结果，避免每次刷新界面都重新创建 Map。
    val cardinalLabels = remember(palette) {
        mapOf(
            0 to ("北" to palette.redPointer),
            90 to ("东" to palette.goldLight),
            180 to ("南" to palette.goldLight),
            270 to ("西" to palette.goldLight)
        )
    }
    // 30° 间隔的非四正角度数字列表
    val degreeTicks = remember { listOf(30, 60, 120, 150, 210, 240, 300, 330) }

    // 预测量四正字、角度数字与八卦卦名文本布局，避免每帧高频测量造成额外开销
    val cardinalLayouts = remember(textMeasurer, spCardinal, cardinalLabels) {
        cardinalLabels.mapValues { (_, pair) ->
            val (charText, charColor) = pair
            textMeasurer.measure(
                text = charText, style = TextStyle(
                    color = charColor, fontSize = spCardinal, fontWeight = FontWeight.Bold
                )
            )
        }
    }
    val degreeLayouts = remember(textMeasurer, spDegree, palette) {
        degreeTicks.associateWith { deg ->
            textMeasurer.measure(
                text = deg.toString(), style = TextStyle(
                    color = palette.goldLight.copy(alpha = 0.88f),
                    fontSize = spDegree,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
    val baguaLayouts = remember(textMeasurer, spBagua, palette) {
        BaguaSectors.associate { sector ->
            sector.name to textMeasurer.measure(
                text = sector.name, style = TextStyle(
                    color = palette.goldLight, fontSize = spBagua, fontWeight = FontWeight.Bold
                )
            )
        }
    }

    // 外层 [Box] 用法：把下面三层 [Canvas] 叠放在同一块正方形区域内，后绘制的图层会覆盖在先绘制的图层上方。
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // 第一层 [Canvas]（静态外圈装饰环）：
        // Canvas 内部单位是像素（px），dp 需调用 .toPx() 转成 px；size.minDimension / 2f 取短边一半作为半径。
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = palette.goldMain.copy(alpha = 0.22f),
                radius = radius * 0.995f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        // 第二层 [Canvas]（随方位角旋转的罗盘盘面主体）：
        Canvas(modifier = Modifier.fillMaxSize()) {
            // [rotate(degrees, pivot)] 用法：将内部所有绘制操作的坐标系绕圆心 pivot 旋转 degrees 度，旋转结束后自动恢复。
            rotate(degrees = rotationAngle) {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)

                // Brush.sweepGradient 围绕圆心按角度做环形渐变，配合 Stroke(...) 只描边不填充内部
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(
                            palette.goldDark,
                            palette.goldLight,
                            palette.goldMain,
                            palette.goldLight,
                            palette.goldDark
                        )
                    ),
                    radius = radius * 0.97f,
                    center = center,
                    style = Stroke(width = 3.2.dp.toPx())
                )
                // 外圈内侧细金线
                drawCircle(
                    color = palette.goldMain.copy(alpha = 0.45f),
                    radius = radius * 0.94f,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
                // Brush.radialGradient 从圆心向四周做径向渐变，不传 style 时默认填充实心圆
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.dialFaceStart, palette.dialFaceEnd),
                        center = center,
                        radius = radius * 0.94f
                    ), radius = radius * 0.94f, center = center
                )

                // 东西南北四正字与角度数字共用外侧环带（0.905R .. 0.755R），径向中心在 0.830R
                val labelRingCenterR = radius * 0.830f
                // 卦象环向内部扩张（0.755R .. 0.450R），径向中心在 0.6025R
                val guaRingCenterR = radius * 0.6025f
                // 内二圈（倒数第二个圆）与内一圈（最内部的圆）
                val innerTwoR = radius * 0.450f
                val innerOneR = radius * 0.330f

                // 各同心环边界线（从外到内依次为：文字环外沿 0.905R、文字环内沿/卦象环外沿 0.755R、内二圈 0.450R、内一圈 0.330R）
                drawCircle(
                    color = palette.goldMain.copy(alpha = 0.42f),
                    radius = radius * 0.905f,
                    center = center,
                    style = Stroke(width = 0.9.dp.toPx())
                )
                drawCircle(
                    color = palette.goldMain.copy(alpha = 0.72f),
                    radius = radius * 0.755f,
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawCircle(
                    color = palette.goldMain.copy(alpha = 0.68f),
                    radius = innerTwoR,
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawCircle(
                    color = palette.goldMain.copy(alpha = 0.35f),
                    radius = innerOneR,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )

                // 每隔 2° 绘制一根刻度线；三角函数 cos/sin 的 0 rad 在 3 点钟方向，减去 90° 后让 0° 落在 12 点钟正北方向
                for (deg in 0 until 360 step 2) {
                    val rad = Math.toRadians((deg - 90).toDouble())
                    val cosA = cos(rad).toFloat()
                    val sinA = sin(rad).toFloat()
                    val outerR = radius * 0.936f
                    // 30° 主刻度最长，10° 中刻度次之，其余 2° 细刻度最短
                    val innerR = when {
                        deg % 30 == 0 -> radius * 0.906f
                        deg % 10 == 0 -> radius * 0.916f
                        else -> radius * 0.923f
                    }
                    val widthPx = when {
                        deg % 30 == 0 -> 1.7.dp.toPx()
                        deg % 10 == 0 -> 1.0.dp.toPx()
                        else -> 0.7.dp.toPx()
                    }
                    // drawLine 通过 start 和 end 两个 Offset 坐标绘制线段
                    drawLine(
                        color = if (deg == 0) palette.redPointer else palette.goldLight.copy(alpha = 0.78f),
                        start = Offset(center.x + cosA * innerR, center.y + sinA * innerR),
                        end = Offset(center.x + cosA * outerR, center.y + sinA * outerR),
                        strokeWidth = widthPx,
                        cap = StrokeCap.Round
                    )
                }

                // 绘制四正方位字（北、东、南、西）：先绕圆心旋转到对应角度，再将测量后的文字中心对齐 labelRingCenterR
                cardinalLayouts.forEach { (deg, measured) ->
                    rotate(degrees = deg.toFloat(), pivot = center) {
                        // drawText 接收的是左上角 topLeft 坐标，因此需减去宽高的一半实现居中
                        drawText(
                            textLayoutResult = measured, topLeft = Offset(
                                center.x - measured.size.width / 2f,
                                center.y - labelRingCenterR - measured.size.height / 2f
                            )
                        )
                    }
                }

                // 绘制 30° 间隔角度数字，与四正字位于同一环带径向中心 labelRingCenterR
                degreeLayouts.forEach { (deg, measured) ->
                    rotate(degrees = deg.toFloat(), pivot = center) {
                        drawText(
                            textLayoutResult = measured, topLeft = Offset(
                                center.x - measured.size.width / 2f,
                                center.y - labelRingCenterR - measured.size.height / 2f
                            )
                        )
                    }
                }

                // 遍历八个八卦扇区：每个扇区占 45°（中心角前后各 22.5° 为扇区边界）
                BaguaSectors.forEach { sector ->
                    val isHighlighted = sector.name == activeSector.name
                    val boundaryDeg = sector.centerAngle - 22.5f
                    val boundaryRad = Math.toRadians((boundaryDeg - 90).toDouble())
                    // 绘制当前扇区逆时针侧的径向分隔线（横跨卦象环 innerTwoR .. 0.755R）
                    drawLine(
                        color = palette.goldMain.copy(alpha = 0.62f), start = Offset(
                            center.x + cos(boundaryRad).toFloat() * innerTwoR,
                            center.y + sin(boundaryRad).toFloat() * innerTwoR
                        ), end = Offset(
                            center.x + cos(boundaryRad).toFloat() * radius * 0.755f,
                            center.y + sin(boundaryRad).toFloat() * radius * 0.755f
                        ), strokeWidth = 1.dp.toPx()
                    )

                    // 旋转坐标系使当前八卦扇区正对上方（12 点钟方向），便于按竖直方向排布“三爻 + 间距 + 卦名”
                    rotate(degrees = sector.centerAngle, pivot = center) {
                        val yaoWidth = 24.dp.toPx()
                        val yaoGap = 5.6.dp.toPx()
                        val strokeH = 2.4.dp.toPx()
                        // 三爻视觉总高度：首爻上边缘到末爻下边缘（两段中心距 + 线宽）
                        val yaoVisualHeight = 2 * yaoGap + strokeH
                        // 三爻与下方卦名之间的视觉间距
                        val groupGap = 4.dp.toPx()

                        val guaMeasured = baguaLayouts.getValue(sector.name)
                        // 扣除字体行高自带上下留白，使汉字视觉高度与整体居中计算更贴合
                        val textVisualHeight = guaMeasured.size.height.toFloat() * 0.82f
                        val textTopOffset =
                            (guaMeasured.size.height.toFloat() - textVisualHeight) * 0.45f

                        // 将“三爻 + 间距 + 卦名”视为一个整体，使整体几何中心严格对齐 guaRingCenterR
                        val totalVisualHeight = yaoVisualHeight + groupGap + textVisualHeight
                        val targetCenterY = center.y - guaRingCenterR
                        val visualTopY = targetCenterY - totalVisualHeight / 2f

                        // 逐爻绘制：isYang == 1 为完整阳爻横线；否则拆分为左右两段并留出 22% 宽度的断开间隙绘制阴爻
                        val firstYaoCenterY = visualTopY + strokeH / 2f
                        val yaoColor =
                            if (isHighlighted) palette.goldLight else palette.goldMain.copy(alpha = 0.92f)
                        sector.linesFromBottom.forEachIndexed { idx, isYang ->
                            val y = firstYaoCenterY + idx * yaoGap
                            if (isYang == 1) {
                                drawLine(
                                    color = yaoColor,
                                    start = Offset(center.x - yaoWidth / 2f, y),
                                    end = Offset(center.x + yaoWidth / 2f, y),
                                    strokeWidth = strokeH,
                                    cap = StrokeCap.Square
                                )
                            } else {
                                val breakGap = yaoWidth * 0.22f
                                drawLine(
                                    color = yaoColor,
                                    start = Offset(center.x - yaoWidth / 2f, y),
                                    end = Offset(center.x - breakGap / 2f, y),
                                    strokeWidth = strokeH,
                                    cap = StrokeCap.Square
                                )
                                drawLine(
                                    color = yaoColor,
                                    start = Offset(center.x + breakGap / 2f, y),
                                    end = Offset(center.x + yaoWidth / 2f, y),
                                    strokeWidth = strokeH,
                                    cap = StrokeCap.Square
                                )
                            }
                        }

                        // 在三爻视觉底边下方空出 groupGap 后绘制卦名，并水平居中
                        val guaVisualTopY = visualTopY + yaoVisualHeight + groupGap
                        drawText(
                            textLayoutResult = guaMeasured, topLeft = Offset(
                                center.x - guaMeasured.size.width / 2f,
                                guaVisualTopY - textTopOffset
                            )
                        )
                    }
                }
            }
        }

        // 第三层 [Canvas]（中心固定指针：上半红针、下半白针、中间黄轴，无任何灰色）
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val innerOneR = radius * 0.330f
            val innerTwoR = radius * 0.450f
            val needleLen = (innerOneR + innerTwoR) / 2f
            val halfW = 7.dp.toPx()

            // 上半段：纯红色指针
            val redNeedle = Path().apply {
                moveTo(center.x, center.y - needleLen)
                lineTo(center.x + halfW, center.y)
                lineTo(center.x - halfW, center.y)
                close()
            }
            drawPath(redNeedle, color = palette.redPointer)

            // 下半段：纯白色指针
            val whiteNeedle = Path().apply {
                moveTo(center.x, center.y + needleLen)
                lineTo(center.x + halfW, center.y)
                lineTo(center.x - halfW, center.y)
                close()
            }
            drawPath(whiteNeedle, color = palette.whiteNeedle)

            // 中间：纯黄色中心轴
            drawCircle(
                color = palette.goldLight, radius = 11.dp.toPx(), center = center
            )
            drawCircle(
                color = palette.goldMain,
                radius = 11.dp.toPx(),
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = palette.pivotHighlight, radius = 3.5.dp.toPx(), center = center
            )
        }
    }
}

/**
 * 当前卦象微型三爻图标：按自下而上（初爻到三爻）绘制三根阴/阳短爻。
 */
@Composable
private fun MiniTrigramGlyph(
    linesFromBottom: IntArray, lineColor: Color, modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeH = 1.8.dp.toPx()
        val gap = (h - strokeH) / 2f
        val startCenterY = h - strokeH / 2f

        linesFromBottom.forEachIndexed { idx, isYang ->
            val y = startCenterY - idx * gap
            if (isYang == 1) {
                drawLine(
                    color = lineColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = strokeH,
                    cap = StrokeCap.Square
                )
            } else {
                val breakGap = w * 0.24f
                drawLine(
                    color = lineColor,
                    start = Offset(0f, y),
                    end = Offset(w / 2f - breakGap / 2f, y),
                    strokeWidth = strokeH,
                    cap = StrokeCap.Square
                )
                drawLine(
                    color = lineColor,
                    start = Offset(w / 2f + breakGap / 2f, y),
                    end = Offset(w, y),
                    strokeWidth = strokeH,
                    cap = StrokeCap.Square
                )
            }
        }
    }
}

/**
 * 朝向与卦象显示横幅组件：左右两侧配装饰箭头，中间胶囊卡片充分利用调高后的高度
 * 采用四行纵向排版：第一行主方位与高亮角度，第二行宜忌提示词，第三行微型三爻与卦位五行徽章，第四行坐向与象意短语。
 *
 * @param azimuth 当前方位角（度）
 * @param palette 当前深浅色主题调色板
 */
@Composable
private fun DirectionBannerSection(azimuth: Float, palette: SightlinePalette) {
    val density = LocalDensity.current
    val spArrow = with(density) { dimensionResource(R.dimen.sp_20).toSp() }
    val spDirName = with(density) { dimensionResource(R.dimen.sp_21).toSp() }
    val spDirAngle = with(density) { dimensionResource(R.dimen.sp_25).toSp() }
    val spSub = with(density) { dimensionResource(R.dimen.sp_11).toSp() }
    val spBadge = with(density) { dimensionResource(R.dimen.sp_12).toSp() }
    val padArrowEnd = dimensionResource(R.dimen.dp_6)
    val padArrowStart = dimensionResource(R.dimen.dp_6)
    val padBannerV = dimensionResource(R.dimen.dp_10)
    val padBannerH = dimensionResource(R.dimen.dp_18)
    // 按整度分桶缓存方位与卦象摘要，避免亚度级高频抖动导致横幅反复重组
    val degBucket = remember(azimuth) { normalizeAzimuthDeg(azimuth).roundToInt() % 360 }
    val summary = remember(degBucket) { calculateDirectionSummary(degBucket.toFloat()) }
    val parts = summary.directionText.split(" ")

    // [Row] 水平线性布局用法：子项按从左到右排列；
    // fillMaxWidth(0.92f) 让横幅宽度占父级宽度的 92%，提升中间方框视觉存在感；
    // verticalAlignment = Alignment.CenterVertically 让子项在水平条内垂直居中。
    Row(
        modifier = Modifier.fillMaxWidth(0.92f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // [Text] 文本控件用法：color 设文字颜色，fontSize 设字号（sp），fontWeight 设字重；
        // Modifier.padding(end = 6.dp) 在文字右侧留出 6dp 间距。
        Text(
            text = "‹",
            color = palette.goldMain.copy(alpha = 0.75f),
            fontSize = spArrow,
            fontWeight = FontWeight.Light,
            modifier = Modifier.padding(end = padArrowEnd)
        )

        // 中间圆角胶囊面板：
        // 修饰符链有先后顺序：先 clip(RoundedCornerShape(24.dp)) 裁切出 24dp 圆角，
        // 再 background(...) 与 border(...) 才会沿圆角生效，最后 padding(...) 控制内部文字离边框的距离。
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.horizontalGradient(palette.bannerGradient))
                .border(1.dp, palette.goldMain.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .padding(vertical = padBannerV, horizontal = padBannerH),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // 第一行：主方位与高亮角度
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = parts.firstOrNull().orEmpty(),
                        color = palette.bannerPrimaryText,
                        fontSize = spDirName,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    val angleText = parts.getOrNull(1)
                    if (!angleText.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = angleText,
                            color = palette.goldLight,
                            fontSize = spDirAngle,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // 第二行：宜忌提示词放在卦象徽章上方
                Text(
                    text = summary.advice,
                    color = palette.goldMain,
                    fontSize = spSub,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )

                // 第三行：微型三爻 + 卦位五行徽章
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.badgeBg)
                        .border(0.8.dp, palette.badgeBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 9.dp, vertical = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MiniTrigramGlyph(
                            linesFromBottom = summary.linesFromBottom,
                            lineColor = palette.goldLight,
                            modifier = Modifier.size(width = 14.dp, height = 11.dp)
                        )
                        Text(
                            text = "${summary.guaName} · 五行属${summary.element}",
                            color = palette.goldLight,
                            fontSize = spBadge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // 第四行：当前坐向与精简卦象断语独立成行
                Text(
                    text = "${summary.sittingAndFacing} · ${summary.motto}",
                    color = palette.inkSecondary,
                    fontSize = spSub,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 右侧装饰箭头
        Text(
            text = "›",
            color = palette.goldMain.copy(alpha = 0.75f),
            fontSize = spArrow,
            fontWeight = FontWeight.Light,
            modifier = Modifier.padding(start = padArrowStart)
        )
    }
}

/**
 * 2x3 环境数据网格：第一行展示声音、磁场、光照（带 8 段比例条）；
 * 第二行展示设备倾斜、海拔高度、设备温度；六张卡片均保持正方形。
 *
 * @param data 包含各项环境与传感器读数的状态对象
 * @param palette 当前深浅色主题调色板
 * @param modifier 外部修饰符
 */
@Composable
private fun MetricsGridSection(
    data: CompassData, palette: SightlinePalette, modifier: Modifier = Modifier
) {
    // 各指标阈值分级状态文本计算
    val soundLabel = when {
        data.soundDb < 50f -> "安静"
        data.soundDb < 70f -> "适中"
        else -> "嘈杂"
    }
    val magLabel = if (data.magneticField in 25f..65f) "正常" else "偏高"
    val lightLabel = when {
        data.lightLux < 100f -> "较暗"
        data.lightLux < 500f -> "明亮"
        else -> "强光"
    }
    val tiltLabel = when {
        data.tiltAngle <= 3f -> "水平良好"
        data.tiltAngle <= 10f -> "轻微倾斜"
        else -> "倾斜较大"
    }
    val tempLabel = if (data.temperatureC < 38f) "正常" else "偏热"

    // 根据网格可用宽度扣除两个 8dp 水平间距后三等分，使每张卡片宽高严格相等为正方形
    BoxWithConstraints(modifier = modifier) {
        val spacing = 8.dp
        val tileSize = (maxWidth - spacing * 2) / 3f

        // 外层 [Column] 垂直排列两行，每行高度与正方形卡片边长一致；
        // Arrangement.spacedBy(8.dp) 让上下两行之间固定留出 8dp 间距。
        Column(
            modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            // 第一行 [Row]：三张正方形卡片，spacedBy(8.dp) 控制卡片间水平间距
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                MetricTile(
                    glyphType = MetricGlyphType.SOUND,
                    iconColor = palette.greenOk,
                    accentColor = palette.redPointer,
                    label = "环境声音",
                    value = "%.1f".format(data.soundDb),
                    unit = "dB",
                    status = soundLabel,
                    statusColor = palette.greenOk,
                    ratio = ((data.soundDb - 20f) / 80f).coerceIn(0.1f, 1f),
                    barColor = palette.greenOk,
                    hasBar = true,
                    palette = palette,
                    modifier = Modifier.size(tileSize)
                )
                MetricTile(
                    glyphType = MetricGlyphType.MAGNET,
                    iconColor = palette.blueMag,
                    accentColor = palette.redPointer,
                    label = "磁场强度",
                    value = "%.1f".format(data.magneticField),
                    unit = "μT",
                    status = magLabel,
                    statusColor = palette.blueMag,
                    ratio = (data.magneticField / 100f).coerceIn(0.1f, 1f),
                    barColor = palette.blueMag,
                    hasBar = true,
                    palette = palette,
                    modifier = Modifier.size(tileSize)
                )
                MetricTile(
                    glyphType = MetricGlyphType.SUN,
                    iconColor = palette.amberLight,
                    accentColor = palette.redPointer,
                    label = "环境光照",
                    value = "${data.lightLux.roundToInt()}",
                    unit = "lx",
                    status = lightLabel,
                    statusColor = palette.amberLight,
                    ratio = (data.lightLux / 600f).coerceIn(0.1f, 1f),
                    barColor = palette.amberLight,
                    hasBar = true,
                    palette = palette,
                    modifier = Modifier.size(tileSize)
                )
            }

            // 第二行 [Row]：设备倾斜、海拔高度、设备温度
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                MetricTile(
                    glyphType = MetricGlyphType.TILT,
                    iconColor = palette.greenOk,
                    accentColor = palette.redPointer,
                    label = "设备倾斜",
                    value = "%.1f".format(data.tiltAngle),
                    unit = "°",
                    status = tiltLabel,
                    statusColor = palette.greenOk,
                    ratio = 0.5f,
                    barColor = palette.greenOk,
                    hasBar = false,
                    palette = palette,
                    modifier = Modifier.size(tileSize)
                )
                MetricTile(
                    glyphType = MetricGlyphType.MOUNTAIN,
                    iconColor = palette.inkSecondary,
                    accentColor = palette.redPointer,
                    label = "海拔高度",
                    value = "${data.altitudeMeters}",
                    unit = "m",
                    status = "参考值",
                    statusColor = palette.inkSecondary,
                    ratio = 0.4f,
                    barColor = palette.inkSecondary,
                    hasBar = false,
                    palette = palette,
                    modifier = Modifier.size(tileSize)
                )
                MetricTile(
                    glyphType = MetricGlyphType.THERMO,
                    iconColor = palette.redPointer,
                    accentColor = palette.redPointer,
                    label = "设备温度",
                    value = "%.1f".format(data.temperatureC),
                    unit = "℃",
                    status = tempLabel,
                    statusColor = palette.greenOk,
                    ratio = 0.6f,
                    barColor = palette.amberLight,
                    hasBar = false,
                    palette = palette,
                    modifier = Modifier.size(tileSize)
                )
            }
        }
    }
}

/**
 * 指标图标绘制组件：使用 [Canvas] 矢量绘制声音、磁铁、太阳、水平仪、山峰、温度计六种图标。
 * 不依赖外部 PNG/SVG 图片资源，放大缩小不模糊，且可随 tint 颜色参数复用。
 *
 * @param type 图标类型枚举
 * @param tint 图标主色调
 * @param accentColor 磁铁两极高亮色
 * @param modifier 图标尺寸与布局修饰符
 */
@Composable
private fun MetricGlyph(
    type: MetricGlyphType, tint: Color, accentColor: Color, modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.8.dp.toPx()

        when (type) {
            MetricGlyphType.SOUND -> {
                // drawRect 绘制矩形底座；Path + drawPath 绘制锥形喇叭；drawArc 绘制圆弧声波
                drawRect(
                    color = tint,
                    topLeft = Offset(w * 0.15f, h * 0.38f),
                    size = Size(w * 0.2f, h * 0.24f)
                )
                val cone = Path().apply {
                    moveTo(w * 0.35f, h * 0.38f)
                    lineTo(w * 0.56f, h * 0.20f)
                    lineTo(w * 0.56f, h * 0.80f)
                    lineTo(w * 0.35f, h * 0.62f)
                    close()
                }
                drawPath(cone, color = tint)
                drawArc(
                    color = tint,
                    startAngle = -45f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(w * 0.45f, h * 0.25f),
                    size = Size(w * 0.35f, h * 0.50f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }

            MetricGlyphType.MAGNET -> {
                // U 形磁铁主体与自带两端分割区域：上移圆弧使视觉重心对齐文本，左右顶端自带分割区域直接用 accentColor
                val armW = 3.2.dp.toPx()
                drawArc(
                    color = tint,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.14f),
                    size = Size(w * 0.64f, h * 0.64f),
                    style = Stroke(width = armW, cap = StrokeCap.Butt)
                )
                drawArc(
                    color = accentColor,
                    startAngle = 180f,
                    sweepAngle = 32f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.14f),
                    size = Size(w * 0.64f, h * 0.64f),
                    style = Stroke(width = armW, cap = StrokeCap.Butt)
                )
                drawArc(
                    color = accentColor,
                    startAngle = -32f,
                    sweepAngle = 32f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.14f),
                    size = Size(w * 0.64f, h * 0.64f),
                    style = Stroke(width = armW, cap = StrokeCap.Butt)
                )
            }

            MetricGlyphType.SUN -> {
                // 太阳中心圆环与循环 rotate 旋转绘制的 8 条等距光芒线段
                val c = Offset(w * 0.5f, h * 0.5f)
                drawCircle(
                    color = tint, radius = w * 0.22f, center = c, style = Stroke(width = stroke)
                )
                for (i in 0 until 8) {
                    rotate(degrees = i * 45f, pivot = c) {
                        drawLine(
                            color = tint,
                            start = Offset(c.x, h * 0.08f),
                            end = Offset(c.x, h * 0.20f),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            MetricGlyphType.TILT -> {
                // 倾斜/水平气泡图标：外圆框与中心实心圆点
                val c = Offset(w * 0.5f, h * 0.5f)
                drawCircle(
                    color = tint, radius = w * 0.36f, center = c, style = Stroke(width = stroke)
                )
                drawCircle(color = tint, radius = w * 0.10f, center = c)
            }

            MetricGlyphType.MOUNTAIN -> {
                // 双峰山峦折线路径
                val peak = Path().apply {
                    moveTo(w * 0.10f, h * 0.80f)
                    lineTo(w * 0.42f, h * 0.26f)
                    lineTo(w * 0.62f, h * 0.58f)
                    lineTo(w * 0.72f, h * 0.42f)
                    lineTo(w * 0.92f, h * 0.80f)
                    close()
                }
                drawPath(peak, color = tint)
            }

            MetricGlyphType.THERMO -> {
                // drawRoundRect 绘制带圆角的温度计管身，再在底部 drawCircle 绘制液泡
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.38f, h * 0.15f),
                    size = Size(w * 0.24f, h * 0.52f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = Stroke(width = stroke)
                )
                drawCircle(
                    color = tint, radius = w * 0.20f, center = Offset(w * 0.50f, h * 0.72f)
                )
            }
        }
    }
}

/**
 * 单个指标卡片组件：上下分布图标标题、主数值与单位、可选 8 段进度条以及右下状态标签。
 *
 * @param glyphType 指标图标类型
 * @param iconColor 图标颜色
 * @param accentColor 磁铁两极高亮色
 * @param label 指标名称
 * @param value 格式化后的主数值文本
 * @param unit 单位文本
 * @param status 状态提示文本
 * @param statusColor 状态文本颜色
 * @param ratio 0..1 归一化比例，用于计算进度条点亮段数
 * @param barColor 进度条点亮段颜色
 * @param hasBar 是否显示底部 8 段横向分段条
 * @param palette 当前深浅色主题调色板
 * @param modifier 卡片布局修饰符
 */
@Composable
private fun MetricTile(
    glyphType: MetricGlyphType,
    iconColor: Color,
    accentColor: Color,
    label: String,
    value: String,
    unit: String,
    status: String,
    statusColor: Color,
    ratio: Float,
    barColor: Color,
    hasBar: Boolean,
    palette: SightlinePalette,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val spLabel = with(density) { dimensionResource(R.dimen.sp_11).toSp() }
    val spValue = with(density) { dimensionResource(R.dimen.sp_20).toSp() }
    val spUnit = with(density) { dimensionResource(R.dimen.sp_11).toSp() }
    val spStatus = with(density) { dimensionResource(R.dimen.sp_11).toSp() }
    val padTileH = dimensionResource(R.dimen.dp_9)
    val padTileV = dimensionResource(R.dimen.dp_8)
    // 将 0..1 比例换算为 8 段分段条中应点亮的段数；coerceIn(1, totalBars) 保证至少点亮 1 段且不超过总段数
    val totalBars = 8
    val litBars = (ratio * totalBars).roundToInt().coerceIn(1, totalBars)

    // 卡片外层 [Column] 垂直排列四部分信息，Arrangement.SpaceBetween 让内容在卡片内上下拉开层次；
    // clip + background + border 组合出 14dp 圆角的半透明金边卡片外观
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.panelBg)
            .border(1.dp, palette.panelBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = padTileH, vertical = padTileV),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 顶部 [Row]：15dp 矢量图标 + 4dp 间距 + 指标名称；maxLines = 1 防止窄卡片下文字折行挤压其他元素
        Row(verticalAlignment = Alignment.CenterVertically) {
            MetricGlyph(
                type = glyphType,
                tint = iconColor,
                accentColor = accentColor,
                modifier = Modifier
                    .size(15.dp)
                    .align(Alignment.CenterVertically)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = palette.inkSecondary,
                fontSize = spLabel,
                maxLines = 1,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
        }

        // 中部 [Row]：20sp 加粗主数值 + 3dp 间距 + 11sp 单位文本
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = value,
                color = palette.inkPrimary,
                fontSize = spValue,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(text = unit, color = palette.inkSecondary, fontSize = spUnit)
        }

        // 可选分段进度条：repeat(8) 生成 8 个等宽小方块（每个用 Box + weight(1f) 均分一行宽度），
        // index < litBars 时显示高亮 barColor，否则显示底槽色
        if (hasBar) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                repeat(totalBars) { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (index < litBars) barColor else palette.barTrack)
                    )
                }
            }
        }

        // 底部右对齐状态文案：fillMaxWidth() 占满一行后配合 TextAlign.End 让文字靠右对齐
        Text(
            text = status,
            color = statusColor,
            fontSize = spStatus,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// 放在文件底部
@Preview(
    name = "Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 390,
    heightDp = 844,
    device = "spec:width=1080px,height=2340px,dpi=440",
    showSystemUi = false
)
@Composable
private fun FengShuiScreenDarkPreview() {
    FengShuiScreen(data = CompassData())
}

@Preview(
    name = "Light",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    widthDp = 390,
    heightDp = 844,
    device = "spec:width=1080px,height=2340px,dpi=440",
    showSystemUi = false
)
@Composable
private fun FengShuiScreenLightPreview() {
    FengShuiScreen(data = CompassData())
}