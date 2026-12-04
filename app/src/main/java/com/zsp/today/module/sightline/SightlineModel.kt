package com.zsp.today.module.sightline

/**
 * Created on 2026/12/3.
 * @author 郑少鹏
 * @desc
 */
import kotlin.math.roundToInt

data class CompassData(
    val azimuth: Float = 12f,
    val tiltAngle: Float = 1.8f,
    val magneticField: Float = 48.3f,
    val lightLux: Float = 326f,
    val altitudeMeters: Int = 86,
    val temperatureC: Float = 34.2f,
    val soundDb: Float = 42.6f,
    val sensorHealthy: Boolean = true
)

data class BaguaSector(
    val name: String, val centerAngle: Float, val linesFromBottom: IntArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BaguaSector) return false
        return name == other.name && centerAngle == other.centerAngle && linesFromBottom.contentEquals(
            other.linesFromBottom
        )
    }

    override fun hashCode(): Int {
        var result = name.hashCode()
        result = 31 * result + centerAngle.hashCode()
        result = 31 * result + linesFromBottom.contentHashCode()
        return result
    }
}

val BaguaSectors: List<BaguaSector> = listOf(
    BaguaSector("坎", 0f, intArrayOf(0, 1, 0)),
    BaguaSector("艮", 45f, intArrayOf(0, 0, 1)),
    BaguaSector("震", 90f, intArrayOf(1, 0, 0)),
    BaguaSector("巽", 135f, intArrayOf(1, 1, 0)),
    BaguaSector("离", 180f, intArrayOf(1, 0, 1)),
    BaguaSector("坤", 225f, intArrayOf(0, 0, 0)),
    BaguaSector("兑", 270f, intArrayOf(1, 1, 0)),
    BaguaSector("乾", 315f, intArrayOf(1, 1, 1))
)

fun calculateDirectionInfo(rawAzimuth: Float): Pair<String, String> {
    val deg = (((rawAzimuth % 360f) + 360f) % 360f).roundToInt() % 360

    val directionText = when {
        deg in 0..5 || deg >= 355 -> "正北 ${deg}°"
        deg < 45 -> "北偏东 ${deg}°"
        deg == 45 -> "东北 45°"
        deg < 85 -> "东偏北 ${90 - deg}°"
        deg in 85..95 -> "正东 ${deg}°"
        deg < 135 -> "东偏南 ${deg - 90}°"
        deg == 135 -> "东南 135°"
        deg < 175 -> "南偏东 ${180 - deg}°"
        deg in 175..185 -> "正南 ${deg}°"
        deg < 225 -> "南偏西 ${deg - 180}°"
        deg == 225 -> "西南 225°"
        deg < 265 -> "西偏南 ${270 - deg}°"
        deg in 265..275 -> "正西 ${deg}°"
        deg < 315 -> "西偏北 ${315 - deg}°"
        deg == 315 -> "西北 315°"
        else -> "北偏西 ${360 - deg}°"
    }

    val sittingAndFacing = when {
        deg !in 45..<315 -> "坐北朝南"
        deg < 135 -> "坐东朝西"
        deg < 225 -> "坐南朝北"
        else -> "坐西朝东"
    }

    return directionText to "当前朝向 · $sittingAndFacing"
}