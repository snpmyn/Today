package com.zsp.today.module.roomplan // 声明当前文件所属包名

import kotlin.math.abs // 导入绝对值函数
import kotlin.math.atan2 // 导入反正切函数，用于计算线段角度
import kotlin.math.cos // 导入余弦函数
import kotlin.math.hypot // 导入二维欧氏距离函数
import kotlin.math.roundToInt // 导入四舍五入取整函数
import kotlin.math.sin // 导入正弦函数

/**
 * Created on 2026/12/9.
 * @author 郑少鹏
 * @desc 房间空间图领域模型与纯本地精细尺寸几何计算
 */
data class Vec2M( // 二维空间坐标点（单位：米 m，内部高精度计算，展示时可转 cm / mm）
    val x: Float, // X 坐标（向右为正，单位 m）
    val y: Float  // Y 坐标（向下为正，单位 m）
) {
    fun distanceTo(other: Vec2M): Float = hypot(other.x - x, other.y - y) // 计算两点间直线距离（m）
}

enum class OpeningType(val label: String) { // 墙体开口类型枚举
    DOOR("门"), // 房门/入户门
    WINDOW("窗") // 窗户/飘窗
}

data class WallOpening( // 墙体上的门窗开口参数
    val id: String, // 开口唯一标识
    val type: OpeningType, // 门或窗
    val offsetFromStartM: Float, // 距离墙体起点的定位尺寸（单位 m）
    val widthM: Float, // 门窗洞口宽度（单位 m）
    val sillHeightM: Float = 0f, // 窗台离地高度（门为 0f，单位 m）
    val openingHeightM: Float = 2.1f // 门窗洞口高度（单位 m）
)

data class WallSegment( // 单段墙体参数化模型（支持精确长度与正交角度约束）
    val id: String, // 墙段 ID
    val start: Vec2M, // 起点坐标（m）
    val angleDeg: Float, // 墙体走向角度（0° 向右，90° 向下，180° 向左，270° 向上）
    val lengthM: Float, // 精细墙长（单位 m，如 3.65f 表示 365 cm）
    val thicknessM: Float = 0.20f, // 墙体厚度（单位 m，默认 200 mm）
    val heightM: Float = 2.85f, // 层高/墙高（单位 m）
    val openings: List<WallOpening> = emptyList() // 当前墙段上的门窗列表
) {
    val end: Vec2M // 根据起点、角度与精确长度实时推导终点坐标，保证尺寸驱动几何
        get() {
            val rad = Math.toRadians(angleDeg.toDouble()) // 角度转弧度
            return Vec2M(
                x = start.x + (cos(rad) * lengthM).toFloat(), // 计算终点 X
                y = start.y + (sin(rad) * lengthM).toFloat()  // 计算终点 Y
            )
        }
}

data class RoomPlanState( // 房间空间图整体状态模型
    val roomName: String = "主卧空间图", // 空间名称
    val walls: List<WallSegment> = defaultSampleWalls(), // 墙体列表
    val selectedWallId: String? = "w1", // 当前选中编辑的墙段 ID
    val orthoSnapEnabled: Boolean = true, // 是否开启正交角度吸附（0° / 90° / 180° / 270°）
    val stepMeters: Float = 0.01f, // 微调步进（默认 0.01m = 1cm，可切 0.005m = 5mm 或 0.10m = 10cm）
    val showDimensions: Boolean = true, // 是否显示尺寸标注线
    val showGrid: Boolean = true // 是否显示参考网格
) {
    val totalAreaSqM: Float // 多边形鞋带公式计算房间围合面积（单位 ㎡）
        get() = calculatePolygonAreaSqM(walls.map { it.start })

    val perimeterM: Float // 墙体中心线总周长（单位 m）
        get() = walls.sumOf { it.lengthM.toDouble() }.toFloat()

    val closureGapM: Float // 首尾闭合偏差（末墙终点到首墙起点的距离，0 表示严丝合缝）
        get() {
            val firstStart = walls.firstOrNull()?.start ?: return 0f
            val lastEnd = walls.lastOrNull()?.end ?: return 0f
            return firstStart.distanceTo(lastEnd)
        }
}

fun snapAngleToOrtho(rawAngleDeg: Float, thresholdDeg: Float = 6f): Float { // 将接近正交的角度吸附到 90° 倍数
    val norm = (((rawAngleDeg % 360f) + 360f) % 360f) // 归一化到 [0, 360)
    val nearestOrtho = ((norm / 90f).roundToInt() * 90f) % 360f // 最近的 0°/90°/180°/270°
    val diff = abs(angleDiffDeg(norm, nearestOrtho)) // 计算与最近正交角的差值
    return if (diff <= thresholdDeg) nearestOrtho else norm // 在阈值内吸附，否则保留原角度
}

fun angleDiffDeg(a: Float, b: Float): Float = // 计算两角度间的最短有向差值（-180°..180°）
    (((a - b + 540f) % 360f) - 180f)

fun calculatePolygonAreaSqM(points: List<Vec2M>): Float { // 鞋带公式计算简单多边形面积（㎡）
    if (points.size < 3) return 0f // 少于 3 个顶点无法围成面积
    var sum = 0.0
    for (i in points.indices) { // 遍历每条边
        val p1 = points[i]
        val p2 = points[(i + 1) % points.size]
        sum += (p1.x.toDouble() * p2.y.toDouble()) - (p2.x.toDouble() * p1.y.toDouble())
    }
    return (abs(sum) * 0.5).toFloat() // 取绝对值一半作为面积
}

fun recalculateChainFromWall( // 修改某段墙的长度或角度后，顺次重算后续墙体起点，保持空间连通
    walls: List<WallSegment>,
    targetWallId: String,
    newLengthM: Float? = null,
    newAngleDeg: Float? = null,
    orthoSnap: Boolean = true
): List<WallSegment> {
    if (walls.isEmpty()) return walls // 空列表直接返回
    val mutable = walls.toMutableList() // 复制可修改列表
    val targetIndex = mutable.indexOfFirst { it.id == targetWallId } // 查找目标墙段索引
    if (targetIndex < 0) return walls // 未找到则返回原列表

    val current = mutable[targetIndex]
    val safeLength = (newLengthM ?: current.lengthM).coerceAtLeast(0.10f) // 限制最小墙长 10cm，防负值/零长
    val rawAngle = newAngleDeg ?: current.angleDeg
    val finalAngle =
        if (orthoSnap) snapAngleToOrtho(rawAngle) else (((rawAngle % 360f) + 360f) % 360f)

    mutable[targetIndex] = current.copy( // 更新目标墙段
        lengthM = (safeLength * 1000f).roundToInt() / 1000f, // 保留毫米级（3 位小数）精度
        angleDeg = finalAngle
    )

    for (i in (targetIndex + 1) until mutable.size) { // 依次更新后续墙段的起点为前一段终点
        val prevEnd = mutable[i - 1].end
        mutable[i] = mutable[i].copy(start = prevEnd)
    }
    return mutable // 返回重算后的墙体链
}

fun closeLastWallToFirst(
    walls: List<WallSegment>, orthoSnap: Boolean = true
): List<WallSegment> { // 将最后一段墙闭合回首段起点
    if (walls.size < 2) return walls
    val firstStart = walls.first().start
    val lastIndex = walls.lastIndex
    val lastWall = walls[lastIndex]
    val dx = firstStart.x - lastWall.start.x
    val dy = firstStart.y - lastWall.start.y
    val dist = hypot(dx, dy).coerceAtLeast(0.10f)
    val rawDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
    val angle = if (orthoSnap) snapAngleToOrtho(rawDeg) else (((rawDeg % 360f) + 360f) % 360f)

    return walls.toMutableList().apply {
        this[lastIndex] = lastWall.copy(
            lengthM = (dist * 1000f).roundToInt() / 1000f, angleDeg = angle
        )
    }
}

fun formatDimensionCm(meters: Float): String { // 将米格式化为精细厘米/毫米文案（如 365.0 cm / 365.5 cm）
    val cm = meters * 100f
    return if (abs(cm - cm.roundToInt()) < 0.05f) {
        "${cm.roundToInt()} cm"
    } else {
        "${"%.1f".format(cm)} cm"
    }
}

fun defaultSampleWalls(): List<WallSegment> { // 默认示例房间（4.20m x 3.60m 矩形空间，带门与窗）
    val p0 = Vec2M(0f, 0f)
    val w1 = WallSegment(
        id = "w1", start = p0, angleDeg = 0f, lengthM = 4.20f, openings = listOf(
            WallOpening(
                id = "o1", type = OpeningType.DOOR, offsetFromStartM = 0.65f, widthM = 0.90f
            )
        )
    )
    val w2 = WallSegment(
        id = "w2", start = w1.end, angleDeg = 90f, lengthM = 3.60f
    )
    val w3 = WallSegment(
        id = "w3", start = w2.end, angleDeg = 180f, lengthM = 4.20f, openings = listOf(
            WallOpening(
                id = "o2",
                type = OpeningType.WINDOW,
                offsetFromStartM = 1.10f,
                widthM = 1.80f,
                sillHeightM = 0.85f
            )
        )
    )
    val w4 = WallSegment(
        id = "w4", start = w3.end, angleDeg = 270f, lengthM = 3.60f
    )
    return listOf(w1, w2, w3, w4)
}