package com.zsp.today.module.sightline

/**
 * Created on 2026/12/3.
 * @author 郑少鹏
 * @desc
 */
import kotlin.math.roundToInt

data class CompassData(
    val azimuth: Float = 12f,
    val tiltAngle: Float? = 1.8f,
    val magneticField: Float? = 48.3f,
    val lightLux: Float? = 326f,
    val altitudeMeters: Int? = 0,
    val temperatureC: Float? = 34.2f,
    val soundDb: Float? = 42.6f,
    val hasAudioPermission: Boolean = true,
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

data class TwentyFourMountain(
    val name: String, val centerAngle: Float, val guaName: String, val element: String
)

data class DirectionSummary(
    val directionText: String,
    val sittingAndFacing: String,
    val guaName: String,
    val mountainName: String,
    val element: String,
    val linesFromBottom: IntArray,
    val motto: String,
    val advice: String
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DirectionSummary) return false
        return directionText == other.directionText && sittingAndFacing == other.sittingAndFacing && guaName == other.guaName && mountainName == other.mountainName && element == other.element && linesFromBottom.contentEquals(
            other.linesFromBottom
        ) && motto == other.motto && advice == other.advice
    }

    override fun hashCode(): Int {
        var result = directionText.hashCode()
        result = 31 * result + sittingAndFacing.hashCode()
        result = 31 * result + guaName.hashCode()
        result = 31 * result + mountainName.hashCode()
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

// 二十四山顺时针排布（0°子山起每15°一山，每山覆盖 [centerAngle - 7.5°, centerAngle + 7.5°)）
val TwentyFourMountains: List<TwentyFourMountain> = listOf(
    TwentyFourMountain("子", 0f, "坎", "水"),
    TwentyFourMountain("癸", 15f, "坎", "水"),
    TwentyFourMountain("丑", 30f, "艮", "土"),
    TwentyFourMountain("艮", 45f, "艮", "土"),
    TwentyFourMountain("寅", 60f, "艮", "木"),
    TwentyFourMountain("甲", 75f, "震", "木"),
    TwentyFourMountain("卯", 90f, "震", "木"),
    TwentyFourMountain("乙", 105f, "震", "木"),
    TwentyFourMountain("辰", 120f, "巽", "土"),
    TwentyFourMountain("巽", 135f, "巽", "木"),
    TwentyFourMountain("巳", 150f, "巽", "火"),
    TwentyFourMountain("丙", 165f, "离", "火"),
    TwentyFourMountain("午", 180f, "离", "火"),
    TwentyFourMountain("丁", 195f, "离", "火"),
    TwentyFourMountain("未", 210f, "坤", "土"),
    TwentyFourMountain("坤", 225f, "坤", "土"),
    TwentyFourMountain("申", 240f, "坤", "金"),
    TwentyFourMountain("庚", 255f, "兑", "金"),
    TwentyFourMountain("酉", 270f, "兑", "金"),
    TwentyFourMountain("辛", 285f, "兑", "金"),
    TwentyFourMountain("戌", 300f, "乾", "土"),
    TwentyFourMountain("乾", 315f, "乾", "金"),
    TwentyFourMountain("亥", 330f, "乾", "水"),
    TwentyFourMountain("壬", 345f, "坎", "水")
)

fun normalizeAzimuthDeg(rawAzimuth: Float): Float = (((rawAzimuth % 360f) + 360f) % 360f)

fun resolveBaguaSector(rawAzimuth: Float): BaguaSector {
    val norm = normalizeAzimuthDeg(rawAzimuth)
    // 每个扇区覆盖 [centerAngle - 22.5°, centerAngle + 22.5°)，0°扇区需处理 337.5°..360° 环绕
    val shifted = (norm + 22.5f) % 360f
    val index = (shifted / 45f).toInt().coerceIn(0, BaguaSectors.lastIndex)
    return BaguaSectors[index]
}

fun resolveTwentyFourMountain(rawAzimuth: Float): TwentyFourMountain {
    val norm = normalizeAzimuthDeg(rawAzimuth)
    // 每山覆盖 [centerAngle - 7.5°, centerAngle + 7.5°)，0°子山需处理 352.5°..360° 环绕
    val shifted = (norm + 7.5f) % 360f
    val index = (shifted / 15f).toInt().coerceIn(0, TwentyFourMountains.lastIndex)
    return TwentyFourMountains[index]
}

/*fun calculateDirectionInfo(rawAzimuth: Float): Pair<String, String> {
    val summary = calculateDirectionSummary(rawAzimuth)
    return summary.directionText to summary.sittingAndFacing
}*/

fun calculateDirectionSummary(rawAzimuth: Float): DirectionSummary {
    val norm = normalizeAzimuthDeg(rawAzimuth)
    val deg = norm.roundToInt() % 360

    // 四正与四隅采用带容差的连续角度区间判定，避免浮点 / 取整边界抖动
    val directionText = when {
        norm !in 5.5f..<354.5f -> "正北 ${deg}°"
        norm in 43f..47f -> "东北 ${deg}°"
        norm < 43f -> "北偏东 ${deg}°"
        norm < 84.5f -> "东偏北 ${(90f - norm).roundToInt().coerceAtLeast(1)}°"
        norm in 84.5f..95.5f -> "正东 ${deg}°"
        norm < 133f -> "东偏南 ${(norm - 90f).roundToInt().coerceAtLeast(1)}°"
        norm in 133f..137f -> "东南 ${deg}°"
        norm < 174.5f -> "南偏东 ${(180f - norm).roundToInt().coerceAtLeast(1)}°"
        norm in 174.5f..185.5f -> "正南 ${deg}°"
        norm < 223f -> "南偏西 ${(norm - 180f).roundToInt().coerceAtLeast(1)}°"
        norm in 223f..227f -> "西南 ${deg}°"
        norm < 264.5f -> "西偏南 ${(270f - norm).roundToInt().coerceAtLeast(1)}°"
        norm in 264.5f..275.5f -> "正西 ${deg}°"
        norm < 313f -> "西偏北 ${(315f - norm).roundToInt().coerceAtLeast(1)}°"
        norm in 313f..317f -> "西北 ${deg}°"
        else -> "北偏西 ${(360f - norm).roundToInt().coerceAtLeast(1)}°"
    }

    val sittingAndFacing = when {
        norm !in 45f..<315f -> "坐南朝北"
        norm < 135f -> "坐西朝东"
        norm < 225f -> "坐北朝南"
        else -> "坐东朝西"
    }

    val sector = resolveBaguaSector(rawAzimuth)
    val mountain = resolveTwentyFourMountain(rawAzimuth)
    return DirectionSummary(
        directionText = directionText,
        sittingAndFacing = "当前朝向 · $sittingAndFacing",
        guaName = "${sector.name}卦",
        mountainName = "${mountain.name}山",
        element = sector.element,
        linesFromBottom = sector.linesFromBottom,
        motto = sector.motto,
        advice = sector.advice
    )
}