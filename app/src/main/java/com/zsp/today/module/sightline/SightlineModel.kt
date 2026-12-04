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
    val altitudeMeters: Int = 0,
    val temperatureC: Float = 34.2f,
    val soundDb: Float = 42.6f,
    val sensorHealthy: Boolean = true
)

data class BaguaSector(
    val name: String,
    val centerAngle: Float,
    val linesFromBottom: IntArray,
    val element: String,
    val motto: String,
    val advice: String
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BaguaSector) return false
        return name == other.name && centerAngle == other.centerAngle && linesFromBottom.contentEquals(
            other.linesFromBottom
        ) && element == other.element && motto == other.motto && advice == other.advice
    }

    override fun hashCode(): Int {
        var result = name.hashCode()
        result = 31 * result + centerAngle.hashCode()
        result = 31 * result + linesFromBottom.contentHashCode()
        result = 31 * result + element.hashCode()
        result = 31 * result + motto.hashCode()
        result = 31 * result + advice.hashCode()
        return result
    }
}

data class DirectionSummary(
    val directionText: String,
    val sittingAndFacing: String,
    val guaName: String,
    val element: String,
    val linesFromBottom: IntArray,
    val motto: String,
    val advice: String
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DirectionSummary) return false
        return directionText == other.directionText && sittingAndFacing == other.sittingAndFacing && guaName == other.guaName && element == other.element && linesFromBottom.contentEquals(
            other.linesFromBottom
        ) && motto == other.motto && advice == other.advice
    }

    override fun hashCode(): Int {
        var result = directionText.hashCode()
        result = 31 * result + sittingAndFacing.hashCode()
        result = 31 * result + guaName.hashCode()
        result = 31 * result + element.hashCode()
        result = 31 * result + linesFromBottom.contentHashCode()
        result = 31 * result + motto.hashCode()
        result = 31 * result + advice.hashCode()
        return result
    }
}

// 后天八卦八方排布（0°正北起顺时针每45°一宫，爻序自下而上：1为阳爻，0为阴爻）
val BaguaSectors: List<BaguaSector> = listOf(
    BaguaSector("坎", 0f, intArrayOf(0, 1, 0), "水", "险中藏智 · 静水流深", "宜静守 · 忌冒进"),
    BaguaSector("艮", 45f, intArrayOf(0, 0, 1), "山", "止静安神 · 厚积稳行", "宜蓄势 · 忌躁动"),
    BaguaSector("震", 90f, intArrayOf(1, 0, 0), "雷", "阳动生发 · 破局前行", "宜启程 · 忌犹豫"),
    BaguaSector("巽", 135f, intArrayOf(0, 1, 1), "风", "顺势入微 · 柔韧致远", "宜顺势 · 忌强硬"),
    BaguaSector("离", 180f, intArrayOf(1, 0, 1), "火", "光明丽正 · 明察秋毫", "宜显明 · 忌暗昧"),
    BaguaSector("坤", 225f, intArrayOf(0, 0, 0), "地", "厚德载物 · 包容成事", "宜纳容 · 忌刚愎"),
    BaguaSector("兑", 270f, intArrayOf(1, 1, 0), "泽", "和悦通达 · 交流生辉", "宜沟通 · 忌孤执"),
    BaguaSector("乾", 315f, intArrayOf(1, 1, 1), "天", "刚健自强 · 统御全局", "宜决断 · 忌懈怠")
)

fun normalizeAzimuthDeg(rawAzimuth: Float): Float = (((rawAzimuth % 360f) + 360f) % 360f)

fun resolveBaguaSector(rawAzimuth: Float): BaguaSector {
    val norm = normalizeAzimuthDeg(rawAzimuth)
    // 每个扇区覆盖 [centerAngle - 22.5°, centerAngle + 22.5°)，0°扇区需处理 337.5°..360° 环绕
    val shifted = (norm + 22.5f) % 360f
    val index = (shifted / 45f).toInt().coerceIn(0, BaguaSectors.lastIndex)
    return BaguaSectors[index]
}

/*fun calculateDirectionInfo(rawAzimuth: Float): Pair<String, String> {
    val summary = calculateDirectionSummary(rawAzimuth)
    return summary.directionText to summary.sittingAndFacing
}*/

fun calculateDirectionSummary(rawAzimuth: Float): DirectionSummary {
    val deg = normalizeAzimuthDeg(rawAzimuth).roundToInt() % 360

    val directionText = when {
        deg !in 6..<355 -> "正北 ${deg}°"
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

    val sector = resolveBaguaSector(rawAzimuth)
    return DirectionSummary(
        directionText = directionText,
        sittingAndFacing = "当前朝向 · $sittingAndFacing",
        guaName = "${sector.name}卦",
        element = sector.element,
        linesFromBottom = sector.linesFromBottom,
        motto = sector.motto,
        advice = sector.advice
    )
}