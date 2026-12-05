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
    val redPointerHighlight: Color,
    val whiteNeedle: Color,
    val whiteNeedleShadow: Color,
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
    redPointerHighlight = Color(0xFFFF7961),
    whiteNeedle = Color.White,
    whiteNeedleShadow = Color(0xFFDDE6EA),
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
    redPointerHighlight = Color(0xFFEF6C68),
    whiteNeedle = Color(0xFFFFFDF9),
    whiteNeedleShadow = Color(0xFFE3D8C3),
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
 * 上方罗盘占用剩余空间自适应，中间朝向与卦象横幅按内容自适应撑开，底部维持 2x3 正方形环境数据卡片网格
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
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f), contentAlignment = Alignment.Center
            ) {
                // 为罗盘上方外部指示标、外圈光晕内边距及外边距留出纵向空间余量
                val availH = (maxHeight - 20.dp).coerceAtLeast(0.dp)
                val dialSize = min(maxWidth * 0.88f, availH * 0.86f)
                CompassWheelSection(
                    azimuth = data.azimuth, palette = palette, modifier = Modifier.size(dialSize)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                contentAlignment = Alignment.Center
            ) {
                DirectionBannerSection(
                    azimuth = data.azimuth, palette = palette
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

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
 * 罗盘转盘组件：由外圈双金环及金属刻槽修饰、随方位角旋转的表盘图层（1° 细刻度、四正/角度环、二十四山环、自下而上三爻与卦名环）
 * 以及中心固定的立体双色指针（含轻微投影）与轴座组成。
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
    val spMountain = with(density) { dimensionResource(R.dimen.sp_11).toSp() }
    val spBagua = with(density) { dimensionResource(R.dimen.sp_11).toSp() }

    val rotationAngle by animateFloatAsState(
        targetValue = -azimuth, animationSpec = spring(
            dampingRatio = 0.98f, stiffness = Spring.StiffnessLow
        ), label = "wheel_angle"
    )
    val textMeasurer = rememberTextMeasurer()
    val normalizedAzimuth = remember(azimuth) { normalizeAzimuthDeg(azimuth) }
    val activeSector = remember(normalizedAzimuth) { resolveBaguaSector(normalizedAzimuth) }
    val activeMountain =
        remember(normalizedAzimuth) { resolveTwentyFourMountain(normalizedAzimuth) }

    val cardinalLabels = remember(palette) {
        mapOf(
            0 to ("北" to palette.redPointer),
            90 to ("东" to palette.goldLight),
            180 to ("南" to palette.goldLight),
            270 to ("西" to palette.goldLight)
        )
    }
    val degreeTicks = remember { listOf(30, 60, 120, 150, 210, 240, 300, 330) }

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
                    color = palette.goldLight.copy(alpha = 0.90f),
                    fontSize = spDegree,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
    val mountainLayouts = remember(textMeasurer, spMountain, palette, activeMountain) {
        TwentyFourMountains.associate { mountain ->
            val isActive = mountain.centerAngle == activeMountain.centerAngle
            mountain.centerAngle to textMeasurer.measure(
                text = mountain.name, style = TextStyle(
                    color = if (isActive) palette.goldLight else palette.goldMain.copy(alpha = 0.88f),
                    fontSize = spMountain,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                )
            )
        }
    }
    val baguaLayouts = remember(textMeasurer, spBagua, palette, activeSector) {
        BaguaSectors.associate { sector ->
            val isActive = sector.name == activeSector.name
            sector.name to textMeasurer.measure(
                text = sector.name, style = TextStyle(
                    color = if (isActive) palette.goldLight else palette.goldMain.copy(alpha = 0.92f),
                    fontSize = spBagua,
                    fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Bold
                )
            )
        }
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // 第一层：静态外圈细环与罗盘上方外部精致锋芒指示标
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = palette.goldMain.copy(alpha = 0.25f),
                radius = radius * 0.995f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            // 位于罗盘外圈上方并留出 10dp 间距的精致菱形锋芒指示标：
            // 菱形上下顶点与外部小圆圈圆心居中对齐，圆圈半径留出充足内边距
            val outerGap = 10.dp.toPx()
            val pointerLen = 9.5.dp.toPx()
            val halfSpan = 3.6.dp.toPx()
            val tipY = center.y - radius * 0.97f - outerGap
            val topPeakY = tipY - pointerLen
            val diamondCenterY = (topPeakY + tipY) / 2f

            drawCircle(
                color = palette.goldLight.copy(alpha = 0.16f),
                radius = 8.2.dp.toPx(),
                center = Offset(center.x, diamondCenterY)
            )
            val markerDiamond = Path().apply {
                moveTo(center.x, tipY)
                lineTo(center.x - halfSpan, diamondCenterY)
                lineTo(center.x, topPeakY)
                lineTo(center.x + halfSpan, diamondCenterY)
                close()
            }
            drawPath(
                path = markerDiamond, brush = Brush.verticalGradient(
                    colors = listOf(palette.goldLight, palette.goldMain),
                    startY = topPeakY,
                    endY = tipY
                )
            )
            drawPath(
                path = markerDiamond,
                color = palette.pivotHighlight.copy(alpha = 0.72f),
                style = Stroke(width = 0.75.dp.toPx())
            )
            drawCircle(
                color = palette.pivotHighlight,
                radius = 1.3.dp.toPx(),
                center = Offset(center.x, diamondCenterY)
            )
        }

        // 第二层：随方位角旋转的罗盘盘面主体
        Canvas(modifier = Modifier.fillMaxSize()) {
            rotate(degrees = rotationAngle) {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)

                // 外环渐变描边 + 外侧高光细边与内侧暗金刻槽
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
                drawCircle(
                    color = palette.pivotHighlight.copy(alpha = 0.35f),
                    radius = radius * 0.983f,
                    center = center,
                    style = Stroke(width = 0.65.dp.toPx())
                )
                drawCircle(
                    color = palette.goldDark.copy(alpha = 0.65f),
                    radius = radius * 0.954f,
                    center = center,
                    style = Stroke(width = 0.85.dp.toPx())
                )
                // 刻度环外侧细金线
                drawCircle(
                    color = palette.goldMain.copy(alpha = 0.55f),
                    radius = radius * 0.942f,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
                // 表盘底面径向渐变
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.dialFaceStart, palette.dialFaceEnd),
                        center = center,
                        radius = radius * 0.942f
                    ), radius = radius * 0.942f, center = center
                )

                // 环带半径定义：
                // 0.942R .. 0.908R：刻度环
                // 0.908R .. 0.785R：方位字与角度数字环（径向中心 0.8465R）
                // 0.785R .. 0.675R：二十四山环（径向中心 0.730R）
                // 0.675R .. 0.450R：八卦爻象与卦名环（径向中心 0.5625R）
                // 0.450R .. 0.330R：内二环；0.330R 以内：内一环
                val tickOuterR = radius * 0.938f
                val labelRingCenterR = radius * 0.8465f
                val mountainOuterR = radius * 0.785f
                val mountainRingCenterR = radius * 0.730f
                val guaRingCenterR = radius * 0.5625f
                val innerTwoR = radius * 0.450f
                val innerOneR = radius * 0.330f

                drawCircle(
                    color = palette.goldMain.copy(alpha = 0.48f),
                    radius = radius * 0.908f,
                    center = center,
                    style = Stroke(width = 0.9.dp.toPx())
                )
                // 补充刻度环内缘微光，增强刻度嵌合层次
                drawCircle(
                    color = palette.goldLight.copy(alpha = 0.22f),
                    radius = radius * 0.905f,
                    center = center,
                    style = Stroke(width = 0.6.dp.toPx())
                )
                drawCircle(
                    color = palette.goldMain.copy(alpha = 0.62f),
                    radius = mountainOuterR,
                    center = center,
                    style = Stroke(width = 1.1.dp.toPx())
                )
                drawCircle(
                    color = palette.goldMain.copy(alpha = 0.76f),
                    radius = radius * 0.675f,
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawCircle(
                    color = palette.goldMain.copy(alpha = 0.70f),
                    radius = innerTwoR,
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                // 补充八卦环内缘柔和微光
                drawCircle(
                    color = palette.goldLight.copy(alpha = 0.18f),
                    radius = innerTwoR * 1.015f,
                    center = center,
                    style = Stroke(width = 0.6.dp.toPx())
                )
                drawCircle(
                    color = palette.goldMain.copy(alpha = 0.38f),
                    radius = innerOneR,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )

                // 每隔 1° 绘制刻度：30° 主刻度、10° 中刻度、5° 次刻度、1° 细微刻度
                for (deg in 0 until 360) {
                    val rad = Math.toRadians((deg - 90).toDouble())
                    val cosA = cos(rad).toFloat()
                    val sinA = sin(rad).toFloat()
                    val innerR = when {
                        deg % 30 == 0 -> radius * 0.910f
                        deg % 10 == 0 -> radius * 0.919f
                        deg % 5 == 0 -> radius * 0.925f
                        else -> radius * 0.930f
                    }
                    val widthPx = when {
                        deg % 30 == 0 -> 1.7.dp.toPx()
                        deg % 10 == 0 -> 1.0.dp.toPx()
                        deg % 5 == 0 -> 0.8.dp.toPx()
                        else -> 0.55.dp.toPx()
                    }
                    drawLine(
                        color = when {
                            deg == 0 -> palette.redPointer
                            deg % 10 == 0 -> palette.goldLight.copy(alpha = 0.82f)
                            else -> palette.goldMain.copy(alpha = 0.52f)
                        },
                        start = Offset(center.x + cosA * innerR, center.y + sinA * innerR),
                        end = Offset(center.x + cosA * tickOuterR, center.y + sinA * tickOuterR),
                        strokeWidth = widthPx,
                        cap = StrokeCap.Round
                    )
                }

                // 四正方位字（北、东、南、西）
                cardinalLayouts.forEach { (deg, measured) ->
                    rotate(degrees = deg.toFloat(), pivot = center) {
                        drawText(
                            textLayoutResult = measured, topLeft = Offset(
                                center.x - measured.size.width / 2f,
                                center.y - labelRingCenterR - measured.size.height / 2f
                            )
                        )
                    }
                }

                // 30° 间隔角度数字：旋转对齐圆周方向，使数字朝向圆心/外沿更贴合环带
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

                // 二十四山二十四格：每15°一山，绘制分隔线与山名
                TwentyFourMountains.forEach { mountain ->
                    val isActiveMountain = mountain.centerAngle == activeMountain.centerAngle
                    val boundaryDeg = mountain.centerAngle - 7.5f
                    val boundaryRad = Math.toRadians((boundaryDeg - 90).toDouble())
                    drawLine(
                        color = if (isActiveMountain) palette.goldLight.copy(alpha = 0.78f)
                        else palette.goldMain.copy(alpha = 0.42f), start = Offset(
                            center.x + cos(boundaryRad).toFloat() * radius * 0.675f,
                            center.y + sin(boundaryRad).toFloat() * radius * 0.675f
                        ), end = Offset(
                            center.x + cos(boundaryRad).toFloat() * mountainOuterR,
                            center.y + sin(boundaryRad).toFloat() * mountainOuterR
                        ), strokeWidth = if (isActiveMountain) 1.1.dp.toPx() else 0.75.dp.toPx()
                    )

                    val mountainMeasured = mountainLayouts.getValue(mountain.centerAngle)
                    rotate(degrees = mountain.centerAngle, pivot = center) {
                        drawText(
                            textLayoutResult = mountainMeasured, topLeft = Offset(
                                center.x - mountainMeasured.size.width / 2f,
                                center.y - mountainRingCenterR - mountainMeasured.size.height / 2f
                            )
                        )
                    }
                }

                // 八卦八宫：径向分隔线 + 自下而上三爻 + 卦名
                BaguaSectors.forEach { sector ->
                    val isHighlighted = sector.name == activeSector.name
                    val boundaryDeg = sector.centerAngle - 22.5f
                    val boundaryRad = Math.toRadians((boundaryDeg - 90).toDouble())
                    drawLine(
                        color = if (isHighlighted) palette.goldLight.copy(alpha = 0.85f)
                        else palette.goldMain.copy(alpha = 0.62f), start = Offset(
                            center.x + cos(boundaryRad).toFloat() * innerTwoR,
                            center.y + sin(boundaryRad).toFloat() * innerTwoR
                        ), end = Offset(
                            center.x + cos(boundaryRad).toFloat() * radius * 0.785f,
                            center.y + sin(boundaryRad).toFloat() * radius * 0.785f
                        ), strokeWidth = if (isHighlighted) 1.3.dp.toPx() else 1.dp.toPx()
                    )

                    rotate(degrees = sector.centerAngle, pivot = center) {
                        val yaoWidth = 17.dp.toPx()
                        val yaoGap = 3.8.dp.toPx()
                        val strokeH = 1.7.dp.toPx()
                        val yaoVisualHeight = 2 * yaoGap + strokeH
                        val groupGap = 2.4.dp.toPx()

                        val guaMeasured = baguaLayouts.getValue(sector.name)
                        val textVisualHeight = guaMeasured.size.height.toFloat() * 0.80f
                        val textTopOffset =
                            (guaMeasured.size.height.toFloat() - textVisualHeight) * 0.50f

                        val totalVisualHeight = yaoVisualHeight + groupGap + textVisualHeight
                        val targetCenterY = center.y - guaRingCenterR
                        val visualTopY = targetCenterY - totalVisualHeight / 2f

                        // 严格自下而上绘制三爻：idx = 0（初爻）在最下方，idx = 2（上爻）在最上方
                        val bottomYaoCenterY = visualTopY + yaoVisualHeight - strokeH / 2f
                        val yaoColor =
                            if (isHighlighted) palette.goldLight else palette.goldMain.copy(alpha = 0.90f)
                        sector.linesFromBottom.forEachIndexed { idx, isYang ->
                            val y = bottomYaoCenterY - idx * yaoGap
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

                        // 卦名位于三爻下方，水平居中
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

        // 第三层：中心固定双色指针、轻微投影与轴座
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val innerOneR = radius * 0.330f
            val innerTwoR = radius * 0.450f
            val needleLen = (innerOneR + innerTwoR) / 2f
            val halfW = 7.2.dp.toPx()
            val shadowOffset = Offset(0f, 2.2.dp.toPx())

            // 补充磁针轻微投影，增强立体悬空感
            val fullNeedleShadow = Path().apply {
                moveTo(center.x + shadowOffset.x, center.y - needleLen + shadowOffset.y)
                lineTo(center.x + halfW + shadowOffset.x, center.y + shadowOffset.y)
                lineTo(center.x + shadowOffset.x, center.y + needleLen + shadowOffset.y)
                lineTo(center.x - halfW + shadowOffset.x, center.y + shadowOffset.y)
                close()
            }
            drawPath(fullNeedleShadow, color = Color.Black.copy(alpha = 0.28f))

            // 上半段红针：左右分面体现中脊层次
            val redLeft = Path().apply {
                moveTo(center.x, center.y - needleLen)
                lineTo(center.x, center.y)
                lineTo(center.x - halfW, center.y)
                close()
            }
            val redRight = Path().apply {
                moveTo(center.x, center.y - needleLen)
                lineTo(center.x + halfW, center.y)
                lineTo(center.x, center.y)
                close()
            }
            drawPath(redLeft, color = palette.redPointerHighlight)
            drawPath(redRight, color = palette.redPointer)

            // 下半段白针：左右分面体现立体层次
            val whiteLeft = Path().apply {
                moveTo(center.x, center.y + needleLen)
                lineTo(center.x, center.y)
                lineTo(center.x - halfW, center.y)
                close()
            }
            val whiteRight = Path().apply {
                moveTo(center.x, center.y + needleLen)
                lineTo(center.x + halfW, center.y)
                lineTo(center.x, center.y)
                close()
            }
            drawPath(whiteLeft, color = palette.whiteNeedle)
            drawPath(whiteRight, color = palette.whiteNeedleShadow)

            // 中心金属黄轴 + 外缘微光环
            drawCircle(
                color = palette.goldLight.copy(alpha = 0.35f),
                radius = 12.8.dp.toPx(),
                center = center
            )
            drawCircle(
                color = palette.goldLight, radius = 11.dp.toPx(), center = center
            )
            drawCircle(
                color = palette.goldMain,
                radius = 11.dp.toPx(),
                center = center,
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawCircle(
                color = palette.pivotHighlight, radius = 3.6.dp.toPx(), center = center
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
 * 横幅两侧极简金饰组件：竖刻线搭配中心微型菱形，无箭头指向且自适应昼夜调色板
 */
@Composable
private fun BannerSideOrnament(
    palette: SightlinePalette, modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(width = 8.dp, height = 28.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        drawLine(
            color = palette.goldMain.copy(alpha = 0.45f),
            start = Offset(cx, 2.dp.toPx()),
            end = Offset(cx, size.height - 2.dp.toPx()),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round
        )
        val diamond = Path().apply {
            moveTo(cx, cy - 3.2.dp.toPx())
            lineTo(cx + 2.6.dp.toPx(), cy)
            lineTo(cx, cy + 3.2.dp.toPx())
            lineTo(cx - 2.6.dp.toPx(), cy)
            close()
        }
        drawPath(diamond, color = palette.goldLight.copy(alpha = 0.85f))
    }
}

/**
 * 朝向与卦象显示横幅组件，按内容高度自适应撑开避免小屏或大字号下末行裁切
 */
@Composable
private fun DirectionBannerSection(azimuth: Float, palette: SightlinePalette) {
    val density = LocalDensity.current
    val spDirName = with(density) { dimensionResource(R.dimen.sp_21).toSp() }
    val spDirAngle = with(density) { dimensionResource(R.dimen.sp_25).toSp() }
    val spSub = with(density) { dimensionResource(R.dimen.sp_11).toSp() }
    val spBadge = with(density) { dimensionResource(R.dimen.sp_12).toSp() }
    val padArrowEnd = dimensionResource(R.dimen.dp_6)
    val padArrowStart = dimensionResource(R.dimen.dp_6)
    val padBannerH = dimensionResource(R.dimen.dp_18)

    val normalizedAzimuth = remember(azimuth) { normalizeAzimuthDeg(azimuth) }
    val summary = remember(normalizedAzimuth) { calculateDirectionSummary(normalizedAzimuth) }
    val parts = summary.directionText.split(" ")

    Row(
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .wrapContentHeight(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        BannerSideOrnament(
            palette = palette, modifier = Modifier.padding(end = padArrowEnd)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .wrapContentHeight()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.horizontalGradient(palette.bannerGradient))
                .border(1.dp, palette.goldMain.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .padding(vertical = 8.dp, horizontal = padBannerH),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.wrapContentHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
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
                            text = "${summary.guaName} · ${summary.mountainName} · 五行属${summary.element}",
                            color = palette.goldLight,
                            fontSize = spBadge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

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

        BannerSideOrnament(
            palette = palette, modifier = Modifier.padding(start = padArrowStart)
        )
    }
}

/**
 * 2x3 环境数据网格
 */
@Composable
private fun MetricsGridSection(
    data: CompassData, palette: SightlinePalette, modifier: Modifier = Modifier
) {
    val soundValueText = data.soundDb?.let { "%.1f".format(it) } ?: "--"
    val soundLabel: String
    val soundRatio: Float?
    when {
        !data.hasAudioPermission -> {
            soundLabel = "未授权"
            soundRatio = null
        }

        data.soundDb == null -> {
            soundLabel = "--"
            soundRatio = null
        }

        data.soundDb < 50f -> {
            soundLabel = "安静"
            soundRatio = ((data.soundDb - 20f) / 80f).coerceIn(0.1f, 1f)
        }

        data.soundDb < 70f -> {
            soundLabel = "适中"
            soundRatio = ((data.soundDb - 20f) / 80f).coerceIn(0.1f, 1f)
        }

        else -> {
            soundLabel = "嘈杂"
            soundRatio = ((data.soundDb - 20f) / 80f).coerceIn(0.1f, 1f)
        }
    }

    val magValueText = data.magneticField?.let { "%.1f".format(it) } ?: "--"
    val magLabel = when {
        data.magneticField == null -> "--"
        data.magneticField < 25f -> "偏低"
        data.magneticField <= 65f -> "正常"
        else -> "偏高"
    }
    val magRatio = data.magneticField?.let { (it / 100f).coerceIn(0.1f, 1f) }

    val lightValueText = data.lightLux?.let { "${it.roundToInt()}" } ?: "--"
    val lightLabel = when {
        data.lightLux == null -> "--"
        data.lightLux < 100f -> "较暗"
        data.lightLux < 500f -> "明亮"
        else -> "强光"
    }
    val lightRatio = data.lightLux?.let { (it / 600f).coerceIn(0.1f, 1f) }

    val tiltValueText = data.tiltAngle?.let { "%.1f".format(it) } ?: "--"
    val tiltLabel = when {
        data.tiltAngle == null -> "--"
        data.tiltAngle <= 3f -> "水平良好"
        data.tiltAngle <= 10f -> "轻微倾斜"
        else -> "倾斜较大"
    }

    val altitudeValueText = data.altitudeMeters?.toString() ?: "--"
    val altitudeLabel = if (data.altitudeMeters != null) "参考值" else "--"

    val tempValueText = data.temperatureC?.let { "%.1f".format(it) } ?: "--"
    val tempLabel = when {
        data.temperatureC == null -> "--"
        data.temperatureC < 38f -> "正常"
        else -> "偏热"
    }

    BoxWithConstraints(modifier = modifier) {
        val spacing = 8.dp
        val tileSize = (maxWidth - spacing * 2) / 3f

        Column(
            modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                MetricTile(
                    glyphType = MetricGlyphType.SOUND,
                    iconColor = palette.greenOk,
                    accentColor = palette.redPointer,
                    label = "环境声音",
                    value = soundValueText,
                    unit = "dB",
                    status = soundLabel,
                    statusColor = if (soundRatio != null) palette.greenOk else palette.inkSecondary,
                    ratio = soundRatio,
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
                    value = magValueText,
                    unit = "μT",
                    status = magLabel,
                    statusColor = if (magRatio != null) palette.blueMag else palette.inkSecondary,
                    ratio = magRatio,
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
                    value = lightValueText,
                    unit = "lx",
                    status = lightLabel,
                    statusColor = if (lightRatio != null) palette.amberLight else palette.inkSecondary,
                    ratio = lightRatio,
                    barColor = palette.amberLight,
                    hasBar = true,
                    palette = palette,
                    modifier = Modifier.size(tileSize)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                MetricTile(
                    glyphType = MetricGlyphType.TILT,
                    iconColor = palette.greenOk,
                    accentColor = palette.redPointer,
                    label = "设备倾斜",
                    value = tiltValueText,
                    unit = "°",
                    status = tiltLabel,
                    statusColor = if (data.tiltAngle != null) palette.greenOk else palette.inkSecondary,
                    hasBar = false,
                    palette = palette,
                    modifier = Modifier.size(tileSize)
                )
                MetricTile(
                    glyphType = MetricGlyphType.MOUNTAIN,
                    iconColor = palette.inkSecondary,
                    accentColor = palette.redPointer,
                    label = "海拔高度",
                    value = altitudeValueText,
                    unit = "m",
                    status = altitudeLabel,
                    statusColor = palette.inkSecondary,
                    hasBar = false,
                    palette = palette,
                    modifier = Modifier.size(tileSize)
                )
                MetricTile(
                    glyphType = MetricGlyphType.THERMO,
                    iconColor = palette.redPointer,
                    accentColor = palette.redPointer,
                    label = "设备温度",
                    value = tempValueText,
                    unit = "℃",
                    status = tempLabel,
                    statusColor = if (data.temperatureC != null) palette.greenOk else palette.inkSecondary,
                    hasBar = false,
                    palette = palette,
                    modifier = Modifier.size(tileSize)
                )
            }
        }
    }
}

/**
 * 指标图标绘制组件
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
                val c = Offset(w * 0.5f, h * 0.5f)
                drawCircle(
                    color = tint, radius = w * 0.36f, center = c, style = Stroke(width = stroke)
                )
                drawCircle(color = tint, radius = w * 0.10f, center = c)
            }

            MetricGlyphType.MOUNTAIN -> {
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
 * 单个指标卡片组件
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
    hasBar: Boolean,
    palette: SightlinePalette,
    modifier: Modifier = Modifier,
    ratio: Float? = null,
    barColor: Color = Color.Transparent
) {
    val density = LocalDensity.current
    val spLabel = with(density) { dimensionResource(R.dimen.sp_11).toSp() }
    val spValue = with(density) { dimensionResource(R.dimen.sp_20).toSp() }
    val spUnit = with(density) { dimensionResource(R.dimen.sp_11).toSp() }
    val spStatus = with(density) { dimensionResource(R.dimen.sp_11).toSp() }
    val padTileH = dimensionResource(R.dimen.dp_9)
    val padTileV = dimensionResource(R.dimen.dp_8)

    val totalBars = 8
    val litBars = ratio?.let { (it * totalBars).roundToInt().coerceIn(1, totalBars) } ?: 0

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.panelBg)
            .border(1.dp, palette.panelBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = padTileH, vertical = padTileV),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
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

        Text(
            text = status,
            color = statusColor,
            fontSize = spStatus,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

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

@Preview(
    name = "CompactLargeFont",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 360,
    heightDp = 640,
    fontScale = 1.25f,
    showSystemUi = false
)
@Composable
private fun FengShuiScreenCompactLargeFontPreview() {
    FengShuiScreen(data = CompassData(azimuth = 45f))
}