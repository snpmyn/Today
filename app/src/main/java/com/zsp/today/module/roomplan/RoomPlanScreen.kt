package com.zsp.today.module.roomplan // 声明当前文件所属包名

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zsp.core.R
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Created on 2026/12/9.
 * @author 郑少鹏
 * @desc 纯本地精细尺寸房间空间图主界面
 */
private data class RoomPlanPalette( // 空间图页面主题调色板
    val isDark: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val canvasBg: Color,
    val gridMinor: Color,
    val gridMajor: Color,
    val wallFill: Color,
    val wallStroke: Color,
    val wallSelected: Color,
    val doorColor: Color,
    val windowColor: Color,
    val dimLine: Color,
    val dimText: Color,
    val panelBg: Color,
    val panelBorder: Color,
    val accentGold: Color,
    val accentGreen: Color,
    val accentWarn: Color,
    val inkPrimary: Color,
    val inkSecondary: Color
)

private val DarkRoomPlanPalette = RoomPlanPalette( // 深色模式调色板
    isDark = true,
    bgTop = Color(0xFF07161B),
    bgBottom = Color(0xFF0B2229),
    canvasBg = Color(0xFF091C22),
    gridMinor = Color(0x14D6B26E),
    gridMajor = Color(0x2ED6B26E),
    wallFill = Color(0xFF284650),
    wallStroke = Color(0xFFD6B26E),
    wallSelected = Color(0xFF38BDF8),
    doorColor = Color(0xFFFBBF24),
    windowColor = Color(0xFF38BDF8),
    dimLine = Color(0x99F0D396),
    dimText = Color(0xFFF3F6F7),
    panelBg = Color(0xE60D232A),
    panelBorder = Color(0x38D6B26E),
    accentGold = Color(0xFFD6B26E),
    accentGreen = Color(0xFF34D399),
    accentWarn = Color(0xFFF87171),
    inkPrimary = Color(0xFFF3F6F7),
    inkSecondary = Color(0xFF9BB0B7)
)

private val LightRoomPlanPalette = RoomPlanPalette( // 浅色模式调色板
    isDark = false,
    bgTop = Color(0xFFF6F2E9),
    bgBottom = Color(0xFFECE5D5),
    canvasBg = Color(0xFFFCFBF7),
    gridMinor = Color(0x1A9A7228),
    gridMajor = Color(0x369A7228),
    wallFill = Color(0xFFD9CEB8),
    wallStroke = Color(0xFF7A581B),
    wallSelected = Color(0xFF0284C7),
    doorColor = Color(0xFFD97706),
    windowColor = Color(0xFF0284C7),
    dimLine = Color(0x996F4E14),
    dimText = Color(0xFF152226),
    panelBg = Color(0xF0FFFDF9),
    panelBorder = Color(0x4D9A7228),
    accentGold = Color(0xFF9A7228),
    accentGreen = Color(0xFF059669),
    accentWarn = Color(0xFFDC2626),
    inkPrimary = Color(0xFF152226),
    inkSecondary = Color(0xFF566B72)
)

@Composable // 按深浅色状态缓存返回调色板
private fun rememberRoomPlanPalette(isDark: Boolean = isSystemInDarkTheme()): RoomPlanPalette {
    return remember(isDark) { if (isDark) DarkRoomPlanPalette else LightRoomPlanPalette }
}

@Composable // 房间空间图主界面 Composable
fun RoomPlanScreen(
    modifier: Modifier = Modifier, initialState: RoomPlanState = RoomPlanState()
) {
    val palette = rememberRoomPlanPalette() // 获取当前主题调色板
    val padScreen = dimensionResource(R.dimen.dp_16) // 读取页面外边距资源
    var planState by remember(initialState) { mutableStateOf(initialState) } // 维护纯本地空间图状态

    val selectedWall = remember(planState.walls, planState.selectedWallId) { // 查找当前选中的墙段
        planState.walls.find { it.id == planState.selectedWallId } ?: planState.walls.firstOrNull()
    }

    Box( // 根容器，铺满全屏并绘制垂直渐变背景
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
        Column( // 主体垂直结构：顶部面积统计栏 + 中部 2D 空间图画布 + 底部尺寸精细微调面板
            modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoomSummaryHeader( // 顶部统计信息栏
                state = planState, palette = palette, onToggleOrtho = {
                    val nextOrtho = !planState.orthoSnapEnabled
                    val updatedWalls = if (nextOrtho) {
                        planState.walls.fold(emptyList()) { acc, wall ->
                            val snappedAngle = snapAngleToOrtho(wall.angleDeg)
                            val newStart = acc.lastOrNull()?.end ?: wall.start
                            acc + wall.copy(start = newStart, angleDeg = snappedAngle)
                        }
                    } else {
                        planState.walls
                    }
                    planState = planState.copy(orthoSnapEnabled = nextOrtho, walls = updatedWalls)
                }, onCloseLoop = {
                    planState = planState.copy(
                        walls = closeLastWallToFirst(planState.walls, planState.orthoSnapEnabled)
                    )
                })

            Box( // 中部自适应 2D 空间图画布区域
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.canvasBg)
                    .border(1.dp, palette.panelBorder, RoundedCornerShape(18.dp))
            ) {
                RoomPlanCanvas( // 绘制 2D 空间图、门窗与尺寸标注
                    state = planState, palette = palette, onSelectWall = { wallId ->
                        planState = planState.copy(selectedWallId = wallId)
                    }, modifier = Modifier.fillMaxSize()
                )
            }

            WallDimensionControlCard( // 底部选中墙体精细尺寸微调卡片
                wall = selectedWall,
                stepMeters = planState.stepMeters,
                palette = palette,
                onStepChange = { newStep ->
                    planState = planState.copy(stepMeters = newStep)
                },
                onAdjustLength = { deltaM ->
                    val target = selectedWall ?: return@WallDimensionControlCard
                    planState = planState.copy(
                        walls = recalculateChainFromWall(
                            walls = planState.walls,
                            targetWallId = target.id,
                            newLengthM = target.lengthM + deltaM,
                            orthoSnap = planState.orthoSnapEnabled
                        )
                    )
                })
        }
    }
}

@Composable // 顶部房间面积、周长与正交/闭合快捷栏
private fun RoomSummaryHeader(
    state: RoomPlanState,
    palette: RoomPlanPalette,
    onToggleOrtho: () -> Unit,
    onCloseLoop: () -> Unit
) {
    val density = LocalDensity.current
    val spTitle = with(density) { dimensionResource(R.dimen.sp_16).toSp() }
    val spSub = with(density) { dimensionResource(R.dimen.sp_11).toSp() }
    val closureCm = (state.closureGapM * 100f).roundToInt()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.panelBg)
            .border(1.dp, palette.panelBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = state.roomName,
                color = palette.inkPrimary,
                fontSize = spTitle,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "净面积 ${"%.2f".format(state.totalAreaSqM)} ㎡",
                color = palette.accentGold,
                fontSize = spTitle,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "周长 ${formatDimensionCm(state.perimeterM)} · 闭合差 $closureCm cm",
                color = if (closureCm <= 1) palette.accentGreen else palette.accentWarn,
                fontSize = spSub
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionPillButton(
                    text = if (state.orthoSnapEnabled) "正交: 开" else "正交: 关",
                    active = state.orthoSnapEnabled,
                    palette = palette,
                    onClick = onToggleOrtho
                )
                ActionPillButton(
                    text = "一键闭合",
                    active = closureCm > 0,
                    palette = palette,
                    onClick = onCloseLoop
                )
            }
        }
    }
}

@Composable // 紧凑操作胶囊按钮
private fun ActionPillButton(
    text: String, active: Boolean, palette: RoomPlanPalette, onClick: () -> Unit
) {
    val density = LocalDensity.current
    val spText = with(density) { dimensionResource(R.dimen.sp_11).toSp() }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) palette.accentGold.copy(alpha = 0.18f) else palette.canvasBg)
            .border(
                1.dp,
                if (active) palette.accentGold else palette.panelBorder,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (active) palette.accentGold else palette.inkSecondary,
            fontSize = spText,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable // 2D 空间图绘制画布（支持点击选墙、双指缩放与平移）
private fun RoomPlanCanvas(
    state: RoomPlanState,
    palette: RoomPlanPalette,
    onSelectWall: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val spDim = with(density) { dimensionResource(R.dimen.sp_11).toSp() }
    val textMeasurer = rememberTextMeasurer()

    var userScale by remember { mutableFloatStateOf(1f) } // 用户双指缩放倍率
    var userPan by remember { mutableStateOf(Offset.Zero) } // 用户双指平移偏移（px）

    // 预计算当前房间外接包围盒，用于自动适配屏幕中心缩放
    val bounds = remember(state.walls) {
        val pts = state.walls.flatMap { listOf(it.start, it.end) }
        if (pts.isEmpty()) {
            listOf(Vec2M(-2f, -2f), Vec2M(2f, 2f))
        } else {
            val minX = pts.minOf { it.x }
            val maxX = pts.maxOf { it.x }
            val minY = pts.minOf { it.y }
            val maxY = pts.maxOf { it.y }
            listOf(Vec2M(minX, minY), Vec2M(maxX, maxY))
        }
    }

    val dimTextLayouts = remember(state.walls, spDim, palette) { // 预测量每段墙的尺寸标注文本
        state.walls.associate { wall ->
            wall.id to textMeasurer.measure(
                text = formatDimensionCm(wall.lengthM), style = TextStyle(
                    color = palette.dimText, fontSize = spDim, fontWeight = FontWeight.SemiBold
                )
            )
        }
    }

    // 保存每段墙最近一帧的屏幕线段坐标，供点击墙体时命中检测
    val screenSegments = remember { mutableMapOf<String, Pair<Offset, Offset>>() }

    Canvas(modifier = modifier
        .pointerInput(Unit) {
            detectTransformGestures { _, pan, zoom, _ ->
                userScale = (userScale * zoom).coerceIn(0.5f, 3.5f)
                userPan += pan
            }
        }
        .pointerInput(state.walls) {
            detectTapGestures { tapOffset ->
                val hitWallId = screenSegments.entries.minByOrNull { (_, seg) ->
                    pointToSegmentDistancePx(tapOffset, seg.first, seg.second)
                }?.takeIf { (_, seg) ->
                    pointToSegmentDistancePx(tapOffset, seg.first, seg.second) <= 28.dp.toPx()
                }?.key
                if (hitWallId != null) {
                    onSelectWall(hitWallId)
                }
            }
        }) {
        screenSegments.clear()

        val roomMinX = bounds[0].x
        val roomMinY = bounds[0].y
        val roomMaxX = bounds[1].x
        val roomMaxY = bounds[1].y
        val roomW = (roomMaxX - roomMinX).coerceAtLeast(0.5f)
        val roomH = (roomMaxY - roomMinY).coerceAtLeast(0.5f)

        val padPx = 56.dp.toPx()
        val availW = (size.width - padPx * 2f).coerceAtLeast(100f)
        val availH = (size.height - padPx * 2f).coerceAtLeast(100f)
        val basePxPerMeter = min(availW / roomW, availH / roomH) * userScale

        val roomCenterScreen = Offset(
            x = size.width / 2f + userPan.x, y = size.height / 2f + userPan.y
        )
        val roomCenterWorld = Vec2M(
            x = (roomMinX + roomMaxX) * 0.5f, y = (roomMinY + roomMaxY) * 0.5f
        )

        fun worldToScreen(pt: Vec2M): Offset = Offset(
            x = roomCenterScreen.x + (pt.x - roomCenterWorld.x) * basePxPerMeter,
            y = roomCenterScreen.y + (pt.y - roomCenterWorld.y) * basePxPerMeter
        )

        // 1. 绘制参考网格（每 0.5m 次网格，每 1.0m 主网格）
        if (state.showGrid) {
            val minorStepPx = (0.5f * basePxPerMeter).coerceAtLeast(14f)
            val majorStepPx = minorStepPx * 2f
            var gx = roomCenterScreen.x % minorStepPx
            while (gx < size.width) {
                val isMajor =
                    kotlin.math.abs(((gx - roomCenterScreen.x) / majorStepPx) - ((gx - roomCenterScreen.x) / majorStepPx).roundToInt()) < 0.02f
                drawLine(
                    color = if (isMajor) palette.gridMajor else palette.gridMinor,
                    start = Offset(gx, 0f),
                    end = Offset(gx, size.height),
                    strokeWidth = if (isMajor) 1.dp.toPx() else 0.6.dp.toPx()
                )
                gx += minorStepPx
            }
            var gy = roomCenterScreen.y % minorStepPx
            while (gy < size.height) {
                val isMajor =
                    kotlin.math.abs(((gy - roomCenterScreen.y) / majorStepPx) - ((gy - roomCenterScreen.y) / majorStepPx).roundToInt()) < 0.02f
                drawLine(
                    color = if (isMajor) palette.gridMajor else palette.gridMinor,
                    start = Offset(0f, gy),
                    end = Offset(size.width, gy),
                    strokeWidth = if (isMajor) 1.dp.toPx() else 0.6.dp.toPx()
                )
                gy += minorStepPx
            }
        }

        // 2. 绘制墙体线、墙厚带与门窗开口
        state.walls.forEach { wall ->
            val sPt = worldToScreen(wall.start)
            val ePt = worldToScreen(wall.end)
            screenSegments[wall.id] = sPt to ePt

            val isSelected = wall.id == state.selectedWallId
            val strokePx = (wall.thicknessM * basePxPerMeter).coerceIn(6.dp.toPx(), 24.dp.toPx())

            drawLine( // 墙体主体带
                color = if (isSelected) palette.wallSelected.copy(alpha = 0.35f) else palette.wallFill,
                start = sPt,
                end = ePt,
                strokeWidth = strokePx,
                cap = StrokeCap.Square
            )
            drawLine( // 墙体中心轴线
                color = if (isSelected) palette.wallSelected else palette.wallStroke,
                start = sPt,
                end = ePt,
                strokeWidth = if (isSelected) 2.6.dp.toPx() else 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )

            // 绘制当前墙上的门窗标记
            val rad = Math.toRadians(wall.angleDeg.toDouble())
            val ux = cos(rad).toFloat()
            val uy = sin(rad).toFloat()
            wall.openings.forEach { opening ->
                val oStart = Vec2M(
                    x = wall.start.x + ux * opening.offsetFromStartM,
                    y = wall.start.y + uy * opening.offsetFromStartM
                )
                val oEnd = Vec2M(
                    x = wall.start.x + ux * (opening.offsetFromStartM + opening.widthM),
                    y = wall.start.y + uy * (opening.offsetFromStartM + opening.widthM)
                )
                val os = worldToScreen(oStart)
                val oe = worldToScreen(oEnd)
                val openingColor = when (opening.type) {
                    OpeningType.DOOR -> palette.doorColor
                    OpeningType.WINDOW -> palette.windowColor
                }
                drawLine(
                    color = openingColor,
                    start = os,
                    end = oe,
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 3. 绘制墙长尺寸标注线与数字
            if (state.showDimensions) {
                val nx = -uy
                val ny = ux
                val offsetPx = 18.dp.toPx()
                val dStart = Offset(sPt.x + nx * offsetPx, sPt.y + ny * offsetPx)
                val dEnd = Offset(ePt.x + nx * offsetPx, ePt.y + ny * offsetPx)
                drawLine(
                    color = palette.dimLine, start = dStart, end = dEnd, strokeWidth = 1.dp.toPx()
                )

                val measured = dimTextLayouts[wall.id]
                if (measured != null) {
                    val midX = (dStart.x + dEnd.x) * 0.5f
                    val midY = (dStart.y + dEnd.y) * 0.5f
                    drawRoundRect(
                        color = palette.canvasBg.copy(alpha = 0.90f), topLeft = Offset(
                            midX - measured.size.width * 0.5f - 4.dp.toPx(),
                            midY - measured.size.height * 0.5f - 2.dp.toPx()
                        ), size = Size(
                            measured.size.width + 8.dp.toPx(), measured.size.height + 4.dp.toPx()
                        ), cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                            6.dp.toPx(), 6.dp.toPx()
                        )
                    )
                    drawText(
                        textLayoutResult = measured, topLeft = Offset(
                            midX - measured.size.width * 0.5f, midY - measured.size.height * 0.5f
                        )
                    )
                }
            }
        }
    }
}

@Composable // 底部选中墙体精细尺寸微调卡片
private fun WallDimensionControlCard(
    wall: WallSegment?,
    stepMeters: Float,
    palette: RoomPlanPalette,
    onStepChange: (Float) -> Unit,
    onAdjustLength: (Float) -> Unit
) {
    val density = LocalDensity.current
    val spTitle = with(density) { dimensionResource(R.dimen.sp_14).toSp() }
    val spSub = with(density) { dimensionResource(R.dimen.sp_11).toSp() }
    val steps = listOf(0.005f to "5mm", 0.01f to "1cm", 0.05f to "5cm")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.panelBg)
            .border(1.dp, palette.panelBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = wall?.let { "墙体 ${it.id.uppercase()} · ${formatDimensionCm(it.lengthM)}" }
                ?: "未选中墙体",
                color = palette.inkPrimary,
                fontSize = spTitle,
                fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                steps.forEach { (stepVal, stepLabel) ->
                    ActionPillButton(
                        text = stepLabel,
                        active = stepMeters == stepVal,
                        palette = palette,
                        onClick = { onStepChange(stepVal) })
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.canvasBg)
                    .border(1.dp, palette.panelBorder, RoundedCornerShape(10.dp))
                    .clickable { onAdjustLength(-stepMeters) }, contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "- ${formatDimensionCm(stepMeters)}",
                    color = palette.inkPrimary,
                    fontSize = spSub,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.accentGold.copy(alpha = 0.16f))
                    .border(1.dp, palette.accentGold, RoundedCornerShape(10.dp))
                    .clickable { onAdjustLength(stepMeters) }, contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+ ${formatDimensionCm(stepMeters)}",
                    color = palette.accentGold,
                    fontSize = spSub,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun pointToSegmentDistancePx(p: Offset, a: Offset, b: Offset): Float { // 点到线段最短距离（px）
    val abx = b.x - a.x
    val aby = b.y - a.y
    val lenSq = abx * abx + aby * aby
    if (lenSq <= 0.0001f) return hypot(p.x - a.x, p.y - a.y)
    val t = (((p.x - a.x) * abx + (p.y - a.y) * aby) / lenSq).coerceIn(0f, 1f)
    val projX = a.x + t * abx
    val projY = a.y + t * aby
    return hypot(p.x - projX, p.y - projY)
}

@Preview(
    name = "RoomPlanDark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 390,
    heightDp = 844
)
@Composable
private fun RoomPlanScreenDarkPreview() {
    RoomPlanScreen()
}

@Preview(
    name = "RoomPlanLight",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    widthDp = 390,
    heightDp = 844
)
@Composable
private fun RoomPlanScreenLightPreview() {
    RoomPlanScreen()
}