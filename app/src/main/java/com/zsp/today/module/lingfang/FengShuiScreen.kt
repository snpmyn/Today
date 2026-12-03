package com.zsp.today.module.lingfang

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Created on 2026/12/3.
 * @author 郑少鹏
 * @desc
 */
private val BgTop = Color(0xFF07161B)
private val BgBottom = Color(0xFF0A2128)
private val GoldMain = Color(0xFFD6B26E)
private val GoldLight = Color(0xFFF0D396)
private val GoldDark = Color(0xFF8C7141)
private val RedPointer = Color(0xFFE53935)
private val PanelBg = Color(0xCC0D232A)
private val PanelBorder = Color(0x33D6B26E)
private val InkPrimary = Color(0xFFF3F6F7)
private val InkSecondary = Color(0xFF9BB0B7)
private val GreenOk = Color(0xFF34D399)
private val BlueMag = Color(0xFF38BDF8)
private val AmberLight = Color(0xFFFBBF24)

private enum class MetricGlyphType {
    SOUND, MAGNET, SUN, TILT, MOUNTAIN, THERMO
}

@Composable
fun FengShuiScreen(
    modifier: Modifier = Modifier, data: CompassData = CompassData()
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgTop, BgBottom, BgTop)))
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 罗盘主体区域（约占 48% 高度）
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.48f),
                contentAlignment = Alignment.Center
            ) {
                val dialSize = min(maxWidth * 0.90f, maxHeight * 0.96f)
                CompassWheelSection(
                    azimuth = data.azimuth, modifier = Modifier.size(dialSize)
                )
            }

            // 朝向显示横幅（约占 12% 高度）
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.12f),
                contentAlignment = Alignment.Center
            ) {
                DirectionBannerSection(azimuth = data.azimuth)
            }

            // 环境数据 2x3 网格（约占 31% 高度）
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.31f),
                contentAlignment = Alignment.Center
            ) {
                MetricsGridSection(
                    data = data, modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 底部传感器状态条（约占 9% 高度）
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.09f),
                contentAlignment = Alignment.Center
            ) {
                StatusFooterSection(
                    healthy = data.sensorHealthy, modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun CompassWheelSection(
    azimuth: Float, modifier: Modifier = Modifier
) {
    val rotationAngle by animateFloatAsState(
        targetValue = -azimuth, animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow
        ), label = "wheel_angle"
    )
    val textMeasurer = rememberTextMeasurer()

    val cardinalLabels = remember {
        mapOf(
            0 to ("北" to RedPointer),
            90 to ("东" to GoldLight),
            180 to ("南" to GoldLight),
            270 to ("西" to GoldLight)
        )
    }
    val degreeTicks = remember { listOf(30, 60, 120, 150, 210, 240, 300, 330) }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = GoldMain.copy(alpha = 0.22f),
                radius = radius * 0.995f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            rotate(degrees = rotationAngle) {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)

                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(GoldDark, GoldLight, GoldMain, GoldLight, GoldDark)
                    ),
                    radius = radius * 0.97f,
                    center = center,
                    style = Stroke(width = 3.2.dp.toPx())
                )
                drawCircle(
                    color = GoldMain.copy(alpha = 0.45f),
                    radius = radius * 0.94f,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF0C2229), Color(0xFF06151A)),
                        center = center,
                        radius = radius * 0.94f
                    ), radius = radius * 0.94f, center = center
                )

                // 东西南北四正字与角度数字共用外侧环带（0.905R .. 0.755R），径向中心在 0.830R
                val labelRingCenterR = radius * 0.830f
                // 卦象环向内部扩张（0.755R .. 0.450R），径向中心在 0.6025R
                val guaRingCenterR = radius * 0.6025f
                drawCircle(
                    color = GoldMain.copy(alpha = 0.42f),
                    radius = radius * 0.905f,
                    center = center,
                    style = Stroke(width = 0.9.dp.toPx())
                )
                drawCircle(
                    color = GoldMain.copy(alpha = 0.72f),
                    radius = radius * 0.755f,
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawCircle(
                    color = GoldMain.copy(alpha = 0.68f),
                    radius = radius * 0.450f,
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawCircle(
                    color = GoldMain.copy(alpha = 0.35f),
                    radius = radius * 0.330f,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )

                for (deg in 0 until 360 step 2) {
                    val rad = Math.toRadians((deg - 90).toDouble())
                    val cosA = cos(rad).toFloat()
                    val sinA = sin(rad).toFloat()
                    val outerR = radius * 0.936f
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
                    drawLine(
                        color = if (deg == 0) RedPointer else GoldLight.copy(alpha = 0.78f),
                        start = Offset(center.x + cosA * innerR, center.y + sinA * innerR),
                        end = Offset(center.x + cosA * outerR, center.y + sinA * outerR),
                        strokeWidth = widthPx,
                        cap = StrokeCap.Round
                    )
                }

                cardinalLabels.forEach { (deg, pair) ->
                    val (charText, charColor) = pair
                    rotate(degrees = deg.toFloat(), pivot = center) {
                        val measured = textMeasurer.measure(
                            text = charText, style = TextStyle(
                                color = charColor, fontSize = 13.sp, fontWeight = FontWeight.Bold
                            )
                        )
                        drawText(
                            textLayoutResult = measured, topLeft = Offset(
                                center.x - measured.size.width / 2f,
                                center.y - labelRingCenterR - measured.size.height / 2f
                            )
                        )
                    }
                }

                degreeTicks.forEach { deg ->
                    rotate(degrees = deg.toFloat(), pivot = center) {
                        val measured = textMeasurer.measure(
                            text = deg.toString(), style = TextStyle(
                                color = GoldLight.copy(alpha = 0.88f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                        drawText(
                            textLayoutResult = measured, topLeft = Offset(
                                center.x - measured.size.width / 2f,
                                center.y - labelRingCenterR - measured.size.height / 2f
                            )
                        )
                    }
                }

                BaguaSectors.forEach { sector ->
                    val boundaryDeg = sector.centerAngle - 22.5f
                    val boundaryRad = Math.toRadians((boundaryDeg - 90).toDouble())
                    drawLine(
                        color = GoldMain.copy(alpha = 0.62f), start = Offset(
                            center.x + cos(boundaryRad).toFloat() * radius * 0.450f,
                            center.y + sin(boundaryRad).toFloat() * radius * 0.450f
                        ), end = Offset(
                            center.x + cos(boundaryRad).toFloat() * radius * 0.755f,
                            center.y + sin(boundaryRad).toFloat() * radius * 0.755f
                        ), strokeWidth = 1.dp.toPx()
                    )

                    rotate(degrees = sector.centerAngle, pivot = center) {
                        val yaoWidth = 24.dp.toPx()
                        val yaoGap = 5.6.dp.toPx()
                        val strokeH = 2.4.dp.toPx()
                        // 三爻视觉总高度：第一爻上边缘到第三爻下边缘
                        val yaoVisualHeight = 2 * yaoGap + strokeH
                        // 卦象与卦名之间的视觉间距
                        val groupGap = 4.dp.toPx()

                        val guaMeasured = textMeasurer.measure(
                            text = sector.name, style = TextStyle(
                                color = if (sector.name == "坎") GoldLight else GoldMain,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        // 补偿字体行高上下留白，使中文字形视觉中心与整体对齐
                        val textVisualHeight = guaMeasured.size.height.toFloat() * 0.82f
                        val textTopOffset =
                            (guaMeasured.size.height.toFloat() - textVisualHeight) * 0.45f

                        // 整体视觉高度与整体视觉中心（严格对齐 guaRingCenterR）
                        val totalVisualHeight = yaoVisualHeight + groupGap + textVisualHeight
                        val targetCenterY = center.y - guaRingCenterR
                        val visualTopY = targetCenterY - totalVisualHeight / 2f

                        // 第一爻中心线位置
                        val firstYaoCenterY = visualTopY + strokeH / 2f
                        sector.linesFromBottom.forEachIndexed { idx, isYang ->
                            val y = firstYaoCenterY + idx * yaoGap
                            if (isYang == 1) {
                                drawLine(
                                    color = GoldLight,
                                    start = Offset(center.x - yaoWidth / 2f, y),
                                    end = Offset(center.x + yaoWidth / 2f, y),
                                    strokeWidth = strokeH,
                                    cap = StrokeCap.Square
                                )
                            } else {
                                val breakGap = yaoWidth * 0.22f
                                drawLine(
                                    color = GoldLight,
                                    start = Offset(center.x - yaoWidth / 2f, y),
                                    end = Offset(center.x - breakGap / 2f, y),
                                    strokeWidth = strokeH,
                                    cap = StrokeCap.Square
                                )
                                drawLine(
                                    color = GoldLight,
                                    start = Offset(center.x + breakGap / 2f, y),
                                    end = Offset(center.x + yaoWidth / 2f, y),
                                    strokeWidth = strokeH,
                                    cap = StrokeCap.Square
                                )
                            }
                        }

                        // 卦名紧跟在三爻视觉底边下方 groupGap 处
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

        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val needleLen = size.minDimension * 0.26f
            val halfW = 7.dp.toPx()

            val northNeedle = Path().apply {
                moveTo(center.x, center.y - needleLen)
                lineTo(center.x + halfW, center.y)
                lineTo(center.x, center.y - 4.dp.toPx())
                close()
            }
            drawPath(northNeedle, color = RedPointer)

            val northNeedleHighlight = Path().apply {
                moveTo(center.x, center.y - needleLen)
                lineTo(center.x, center.y - 4.dp.toPx())
                lineTo(center.x - halfW, center.y)
                close()
            }
            drawPath(northNeedleHighlight, color = Color(0xFFFF6B6B))

            val southNeedle = Path().apply {
                moveTo(center.x, center.y + needleLen)
                lineTo(center.x + halfW, center.y)
                lineTo(center.x, center.y + 4.dp.toPx())
                close()
            }
            drawPath(southNeedle, color = Color(0xFFD8E2E6))

            val southNeedleHighlight = Path().apply {
                moveTo(center.x, center.y + needleLen)
                lineTo(center.x, center.y + 4.dp.toPx())
                lineTo(center.x - halfW, center.y)
                close()
            }
            drawPath(southNeedleHighlight, color = Color(0xFFFFFFFF))

            drawCircle(
                color = Color.Black.copy(alpha = 0.45f),
                radius = 13.dp.toPx(),
                center = center + Offset(0f, 2.dp.toPx())
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GoldLight, GoldMain, GoldDark),
                    center = center - Offset(3.dp.toPx(), 3.dp.toPx()),
                    radius = 13.dp.toPx()
                ), radius = 12.dp.toPx(), center = center
            )
            drawCircle(
                color = GoldDark,
                radius = 12.dp.toPx(),
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = Color(0xFF4A3714), radius = 4.dp.toPx(), center = center
            )
        }
    }
}

@Composable
private fun DirectionBannerSection(azimuth: Float) {
    val (mainText, subText) = remember(azimuth) { calculateDirectionInfo(azimuth) }
    val parts = mainText.split(" ")

    Row(
        modifier = Modifier.fillMaxWidth(0.88f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "‹",
            color = GoldMain.copy(alpha = 0.75f),
            fontSize = 20.sp,
            fontWeight = FontWeight.Light,
            modifier = Modifier.padding(end = 6.dp)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF0A1D23), Color(0xFF14313A), Color(0xFF0A1D23))
                    )
                )
                .border(1.dp, GoldMain.copy(alpha = 0.55f), RoundedCornerShape(28.dp))
                .padding(vertical = 8.dp, horizontal = 18.dp), contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = parts.firstOrNull().orEmpty(),
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (parts.size > 1) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = parts[1],
                            color = GoldLight,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(text = subText, color = InkSecondary, fontSize = 11.sp)
            }
        }

        Text(
            text = "›",
            color = GoldMain.copy(alpha = 0.75f),
            fontSize = 20.sp,
            fontWeight = FontWeight.Light,
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}

@Composable
private fun MetricsGridSection(
    data: CompassData, modifier: Modifier = Modifier
) {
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

    Column(
        modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricTile(
                glyphType = MetricGlyphType.SOUND,
                iconColor = GreenOk,
                label = "环境声音",
                value = "%.1f".format(data.soundDb),
                unit = "dB",
                status = soundLabel,
                statusColor = GreenOk,
                ratio = ((data.soundDb - 20f) / 80f).coerceIn(0.1f, 1f),
                barColor = GreenOk,
                hasBar = true,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            MetricTile(
                glyphType = MetricGlyphType.MAGNET,
                iconColor = BlueMag,
                label = "磁场强度",
                value = "%.1f".format(data.magneticField),
                unit = "μT",
                status = magLabel,
                statusColor = BlueMag,
                ratio = (data.magneticField / 100f).coerceIn(0.1f, 1f),
                barColor = BlueMag,
                hasBar = true,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            MetricTile(
                glyphType = MetricGlyphType.SUN,
                iconColor = AmberLight,
                label = "环境光照",
                value = "${data.lightLux.roundToInt()}",
                unit = "lx",
                status = lightLabel,
                statusColor = AmberLight,
                ratio = (data.lightLux / 600f).coerceIn(0.1f, 1f),
                barColor = AmberLight,
                hasBar = true,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricTile(
                glyphType = MetricGlyphType.TILT,
                iconColor = GreenOk,
                label = "设备倾斜",
                value = "%.1f".format(data.tiltAngle),
                unit = "°",
                status = tiltLabel,
                statusColor = GreenOk,
                ratio = 0.5f,
                barColor = GreenOk,
                hasBar = false,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            MetricTile(
                glyphType = MetricGlyphType.MOUNTAIN,
                iconColor = InkSecondary,
                label = "海拔高度",
                value = "${data.altitudeMeters}",
                unit = "m",
                status = "参考值",
                statusColor = InkSecondary,
                ratio = 0.4f,
                barColor = InkSecondary,
                hasBar = false,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            MetricTile(
                glyphType = MetricGlyphType.THERMO,
                iconColor = RedPointer,
                label = "设备温度",
                value = "%.1f".format(data.temperatureC),
                unit = "℃",
                status = tempLabel,
                statusColor = GreenOk,
                ratio = 0.6f,
                barColor = AmberLight,
                hasBar = false,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }
    }
}

@Composable
private fun MetricGlyph(
    type: MetricGlyphType, tint: Color, modifier: Modifier = Modifier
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
                drawArc(
                    color = tint,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.18f),
                    size = Size(w * 0.64f, h * 0.64f),
                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Butt)
                )
                drawLine(
                    tint,
                    Offset(w * 0.18f, h * 0.50f),
                    Offset(w * 0.18f, h * 0.22f),
                    strokeWidth = 3.2.dp.toPx()
                )
                drawLine(
                    tint,
                    Offset(w * 0.82f, h * 0.50f),
                    Offset(w * 0.82f, h * 0.22f),
                    strokeWidth = 3.2.dp.toPx()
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

@Composable
private fun MetricTile(
    glyphType: MetricGlyphType,
    iconColor: Color,
    label: String,
    value: String,
    unit: String,
    status: String,
    statusColor: Color,
    ratio: Float,
    barColor: Color,
    hasBar: Boolean,
    modifier: Modifier = Modifier
) {
    val totalBars = 8
    val litBars = (ratio * totalBars).roundToInt().coerceIn(1, totalBars)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(PanelBg)
            .border(1.dp, PanelBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 9.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MetricGlyph(
                type = glyphType, tint = iconColor, modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = label, color = InkSecondary, fontSize = 11.sp, maxLines = 1)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = value, color = InkPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(3.dp))
            Text(text = unit, color = InkSecondary, fontSize = 11.sp)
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
                            .background(if (index < litBars) barColor else Color.White.copy(alpha = 0.10f))
                    )
                }
            }
        }

        Text(
            text = status,
            color = statusColor,
            fontSize = 11.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun StatusFooterSection(
    healthy: Boolean, modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(PanelBg)
            .border(1.dp, PanelBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (healthy) GreenOk.copy(alpha = 0.18f) else AmberLight.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (healthy) "✓" else "!",
                color = if (healthy) GreenOk else AmberLight,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = if (healthy) "传感器运行正常" else "传感器信号较弱，请远离磁干扰源",
                color = if (healthy) GreenOk else AmberLight,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "以上数据仅供参考，不构成专业建议。", color = InkSecondary, fontSize = 10.sp
            )
        }
    }
}