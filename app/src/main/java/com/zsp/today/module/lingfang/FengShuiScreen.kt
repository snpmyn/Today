package com.zsp.today.module.lingfang

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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

private enum class NavGlyphType {
    COMPASS, CHART, TOOLS, BOOK
}

@Composable
fun FengShuiScreen(
    modifier: Modifier = Modifier,
    data: CompassData = CompassData(),
    onSettingsClick: () -> Unit = {}
) {
    var currentTab by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgTop, BgBottom, BgTop)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 70.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            HeaderSection(onSettingsClick = onSettingsClick)

            Spacer(modifier = Modifier.height(10.dp))
            CompassWheelSection(
                azimuth = data.azimuth, modifier = Modifier.size(310.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))
            DirectionBannerSection(azimuth = data.azimuth)

            Spacer(modifier = Modifier.height(14.dp))
            MetricsGridSection(data = data)

            Spacer(modifier = Modifier.height(12.dp))
            StatusFooterSection(healthy = data.sensorHealthy)

            Spacer(modifier = Modifier.height(16.dp))
        }

        BottomTabBar(
            selectedTab = currentTab,
            onTabSelected = { currentTab = it },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun HeaderSection(onSettingsClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TaijiIcon(modifier = Modifier.size(44.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "风水罗盘",
                    color = GoldLight,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "环境检测 · 方位参考",
                    color = InkSecondary,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp
                )
            }
        }

        // 设置按钮（用 Canvas 绘制齿轮，避免依赖 material-icons-extended）
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable { onSettingsClick() },
            contentAlignment = Alignment.Center
        ) {
            GearGlyph(tint = GoldMain, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun GearGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val outerR = size.minDimension * 0.42f
        val innerR = size.minDimension * 0.28f
        val holeR = size.minDimension * 0.13f

        for (i in 0 until 8) {
            rotate(degrees = i * 45f, pivot = c) {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(
                        c.x - size.minDimension * 0.08f, c.y - outerR - size.minDimension * 0.05f
                    ),
                    size = Size(size.minDimension * 0.16f, size.minDimension * 0.18f),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
            }
        }
        drawCircle(color = tint, radius = innerR, center = c, style = Stroke(width = 2.2.dp.toPx()))
        drawCircle(color = BgTop, radius = holeR, center = c)
        drawCircle(color = tint, radius = holeR, center = c, style = Stroke(width = 1.6.dp.toPx()))
    }
}

@Composable
private fun TaijiIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        drawCircle(
            color = GoldMain, radius = radius, center = center, style = Stroke(width = 2.dp.toPx())
        )

        val r = radius * 0.86f
        drawArc(
            color = GoldLight,
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(center.x - r, center.y - r),
            size = Size(r * 2f, r * 2f)
        )
        drawArc(
            color = Color(0xFF0A1B20),
            startAngle = 90f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(center.x - r, center.y - r),
            size = Size(r * 2f, r * 2f)
        )

        val halfR = r / 2f
        drawCircle(
            color = Color(0xFF0A1B20), radius = halfR, center = Offset(center.x, center.y - halfR)
        )
        drawCircle(color = GoldLight, radius = halfR, center = Offset(center.x, center.y + halfR))
        drawCircle(
            color = GoldLight, radius = halfR * 0.28f, center = Offset(center.x, center.y - halfR)
        )
        drawCircle(
            color = Color(0xFF0A1B20),
            radius = halfR * 0.28f,
            center = Offset(center.x, center.y + halfR)
        )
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

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            rotate(degrees = rotationAngle) {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)

                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(GoldDark, GoldLight, GoldMain, GoldLight, GoldDark)
                    ), radius = radius * 0.98f, center = center, style = Stroke(width = 3.dp.toPx())
                )
                drawCircle(color = Color(0xFF08191E), radius = radius * 0.95f, center = center)
                drawCircle(
                    color = GoldMain.copy(alpha = 0.7f),
                    radius = radius * 0.78f,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawCircle(
                    color = GoldMain.copy(alpha = 0.7f),
                    radius = radius * 0.56f,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )

                for (deg in 0 until 360 step 2) {
                    val rad = Math.toRadians((deg - 90).toDouble())
                    val cosA = cos(rad).toFloat()
                    val sinA = sin(rad).toFloat()
                    val outerR = radius * 0.94f
                    val innerR = when {
                        deg % 30 == 0 -> radius * 0.84f
                        deg % 10 == 0 -> radius * 0.88f
                        else -> radius * 0.91f
                    }
                    val widthPx = when {
                        deg % 30 == 0 -> 2.dp.toPx()
                        deg % 10 == 0 -> 1.2.dp.toPx()
                        else -> 0.8.dp.toPx()
                    }
                    drawLine(
                        color = if (deg == 0) RedPointer else GoldLight.copy(alpha = 0.85f),
                        start = Offset(center.x + cosA * innerR, center.y + sinA * innerR),
                        end = Offset(center.x + cosA * outerR, center.y + sinA * outerR),
                        strokeWidth = widthPx,
                        cap = StrokeCap.Round
                    )
                }

                BaguaSectors.forEach { sector ->
                    val boundaryDeg = sector.centerAngle - 22.5f
                    val boundaryRad = Math.toRadians((boundaryDeg - 90).toDouble())
                    drawLine(
                        color = GoldMain.copy(alpha = 0.6f), start = Offset(
                            center.x + cos(boundaryRad).toFloat() * radius * 0.56f,
                            center.y + sin(boundaryRad).toFloat() * radius * 0.56f
                        ), end = Offset(
                            center.x + cos(boundaryRad).toFloat() * radius * 0.78f,
                            center.y + sin(boundaryRad).toFloat() * radius * 0.78f
                        ), strokeWidth = 1.dp.toPx()
                    )

                    rotate(degrees = sector.centerAngle, pivot = center) {
                        val baseY = center.y - radius * 0.63f
                        val yaoWidth = 26.dp.toPx()
                        val yaoGap = 6.dp.toPx()
                        val strokeH = 2.6.dp.toPx()

                        sector.linesFromBottom.forEachIndexed { idx, isYang ->
                            val y = baseY - idx * yaoGap
                            if (isYang == 1) {
                                drawLine(
                                    color = GoldLight,
                                    start = Offset(center.x - yaoWidth / 2f, y),
                                    end = Offset(center.x + yaoWidth / 2f, y),
                                    strokeWidth = strokeH,
                                    cap = StrokeCap.Square
                                )
                            } else {
                                val breakGap = yaoWidth * 0.2f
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
                    }
                }
            }
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val needleLen = size.minDimension * 0.34f
            val halfW = 8.dp.toPx()

            val northNeedle = Path().apply {
                moveTo(center.x, center.y - needleLen)
                lineTo(center.x + halfW, center.y)
                lineTo(center.x - halfW, center.y)
                close()
            }
            drawPath(northNeedle, color = RedPointer)

            val southNeedle = Path().apply {
                moveTo(center.x, center.y + needleLen)
                lineTo(center.x + halfW, center.y)
                lineTo(center.x - halfW, center.y)
                close()
            }
            drawPath(southNeedle, color = Color(0xFFF8FAFC))

            drawCircle(color = GoldLight, radius = 12.dp.toPx(), center = center)
            drawCircle(
                color = GoldDark,
                radius = 12.dp.toPx(),
                center = center,
                style = Stroke(2.dp.toPx())
            )
            drawCircle(color = Color(0xFF4A3714), radius = 4.dp.toPx(), center = center)
        }
    }
}

@Composable
private fun DirectionBannerSection(azimuth: Float) {
    val (mainText, subText) = remember(azimuth) { calculateDirectionInfo(azimuth) }
    val parts = mainText.split(" ")

    Box(
        modifier = Modifier
            .fillMaxWidth(0.82f)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF0A1D23), Color(0xFF14313A), Color(0xFF0A1D23))
                )
            )
            .border(1.dp, GoldMain.copy(alpha = 0.55f), RoundedCornerShape(28.dp))
            .padding(vertical = 10.dp, horizontal = 20.dp), contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = parts.firstOrNull().orEmpty(),
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (parts.size > 1) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = parts[1],
                        color = GoldLight,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subText, color = InkSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
private fun MetricsGridSection(data: CompassData) {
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

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                modifier = Modifier.weight(1f)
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
                modifier = Modifier.weight(1f)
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
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                modifier = Modifier.weight(1f)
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
                modifier = Modifier.weight(1f)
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
                modifier = Modifier.weight(1f)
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
            .padding(horizontal = 10.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MetricGlyph(
                type = glyphType, tint = iconColor, modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = label, color = InkSecondary, fontSize = 12.sp, maxLines = 1)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = value, color = InkPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(3.dp))
            Text(text = unit, color = InkSecondary, fontSize = 12.sp)
        }

        if (hasBar) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                repeat(totalBars) { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (index < litBars) barColor else Color.White.copy(alpha = 0.10f))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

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
private fun StatusFooterSection(healthy: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PanelBg)
            .border(1.dp, PanelBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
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
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "以上数据仅供参考，不构成专业建议。", color = InkSecondary, fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun NavGlyph(
    type: NavGlyphType, tint: Color, modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.8.dp.toPx()

        when (type) {
            NavGlyphType.COMPASS -> {
                drawCircle(
                    tint,
                    radius = w * 0.38f,
                    center = Offset(w * 0.5f, h * 0.5f),
                    style = Stroke(stroke)
                )
                val diamond = Path().apply {
                    moveTo(w * 0.50f, h * 0.24f)
                    lineTo(w * 0.62f, h * 0.50f)
                    lineTo(w * 0.50f, h * 0.76f)
                    lineTo(w * 0.38f, h * 0.50f)
                    close()
                }
                drawPath(diamond, color = tint)
            }

            NavGlyphType.CHART -> {
                drawRoundRect(
                    tint,
                    Offset(w * 0.18f, h * 0.52f),
                    Size(w * 0.14f, h * 0.28f),
                    CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
                drawRoundRect(
                    tint,
                    Offset(w * 0.43f, h * 0.24f),
                    Size(w * 0.14f, h * 0.56f),
                    CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
                drawRoundRect(
                    tint,
                    Offset(w * 0.68f, h * 0.38f),
                    Size(w * 0.14f, h * 0.42f),
                    CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
            }

            NavGlyphType.TOOLS -> {
                val cell = w * 0.26f
                val gap = w * 0.10f
                val startX = (w - cell * 2 - gap) / 2f
                val startY = (h - cell * 2 - gap) / 2f
                for (r in 0..1) {
                    for (c in 0..1) {
                        drawRoundRect(
                            color = tint,
                            topLeft = Offset(startX + c * (cell + gap), startY + r * (cell + gap)),
                            size = Size(cell, cell),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                            style = Stroke(stroke)
                        )
                    }
                }
            }

            NavGlyphType.BOOK -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.18f, h * 0.20f),
                    size = Size(w * 0.64f, h * 0.60f),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                    style = Stroke(stroke)
                )
                drawLine(
                    tint,
                    Offset(w * 0.50f, h * 0.20f),
                    Offset(w * 0.50f, h * 0.80f),
                    strokeWidth = stroke
                )
            }
        }
    }
}

@Composable
private fun BottomTabBar(
    selectedTab: Int, onTabSelected: (Int) -> Unit, modifier: Modifier = Modifier
) {
    val tabs = listOf(
        Triple("罗盘", NavGlyphType.COMPASS, 0),
        Triple("数据", NavGlyphType.CHART, 1),
        Triple("工具", NavGlyphType.TOOLS, 2),
        Triple("知识", NavGlyphType.BOOK, 3)
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
            .background(Color(0xF2061216))
            .border(1.dp, Color.White.copy(alpha = 0.06f))
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { (title, glyph, index) ->
            val isSelected = selectedTab == index
            val contentColor = if (isSelected) GoldLight else InkSecondary
            Column(modifier = Modifier
                .weight(1f)
                .clickable { onTabSelected(index) }
                .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                NavGlyph(
                    type = glyph, tint = contentColor, modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = title,
                    color = contentColor,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}