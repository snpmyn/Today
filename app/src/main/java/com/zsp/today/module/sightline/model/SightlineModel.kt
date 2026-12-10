package com.zsp.today.module.sightline.model // 声明当前文件所属的包名
import kotlin.math.abs // 导入绝对值函数，用于计算山位偏转角度
import kotlin.math.roundToInt // 导入浮点数四舍五入为 Int 的函数

/**
 * Created on 2026/12/3.
 * @author 郑少鹏
 * @desc 参象模型
 */
data class CompassData( // 聚合罗盘姿态与环境传感器读数的数据类
    val azimuth: Float = 12f, // 方位角（0°~360°，0° 为正北，顺时针递增）
    val tiltAngle: Float? = 1.8f, // 设备综合倾斜角（0°~90°），未获取到时为 null
    val magneticField: Float? = 48.3f, // 周围合磁场强度（单位 μT），未获取到时为 null
    val lightLux: Float? = 326f, // 环境光照度（单位 lx），未获取到时为 null
    val altitudeMeters: Int? = 0, // 海拔高度（单位 m），未获取到时为 null
    val temperatureC: Float? = 34.2f, // 温度（单位 ℃），未获取到时为 null
    val soundDb: Float? = 42.6f, // 环境声音响度（单位 dB），未获取到时为 null
    val hasAudioPermission: Boolean = true, // 是否已授予录音权限
    val sensorHealthy: Boolean = true // 传感器精度/可用状态是否正常
)

data class BaguaSector( // 表示后天八卦某一宫位的数据模型
    val name: String, // 卦名（如“坎”、“艮”）
    val centerAngle: Float, // 宫位中心角度（单位：度，0° 起每 45° 一宫）
    val linesFromBottom: IntArray, // 自下而上的三爻数组（初爻到上爻）：1 表示阳爻（实线），0 表示阴爻（断线）
    val element: String, // 五行属性（如“水”、“山”）
    val motto: String, // 方位箴言/象义说明
    val advice: String // 宜忌提示文案
) {
    override fun equals(other: Any?): Boolean { // 因包含 IntArray，需重写 equals 按数组内容比较
        if (this === other) return true // 引用相同直接返回 true
        if (other !is BaguaSector) return false // 类型不符返回 false
        return name == other.name && centerAngle == other.centerAngle && linesFromBottom.contentEquals( // 逐个比较字段及爻数组元素
            other.linesFromBottom
        ) && element == other.element && motto == other.motto && advice == other.advice
    }

    override fun hashCode(): Int { // 与 equals 保持一致，重写 hashCode
        var result = name.hashCode() // 卦名哈希
        result = 31 * result + centerAngle.hashCode() // 中心角哈希
        result = 31 * result + linesFromBottom.contentHashCode() // 按爻数组内容计算哈希
        result = 31 * result + element.hashCode() // 五行哈希
        result = 31 * result + motto.hashCode() // 箴言哈希
        result = 31 * result + advice.hashCode() // 宜忌哈希
        return result // 返回组合哈希值
    }
}

data class TwentyFourMountain( // 表示二十四山中某一山的数据模型
    val name: String,
    val centerAngle: Float,
    val guaName: String,
    val element: String // 山名、中心角度（每 15° 一山）、所属卦名、五行
)

data class DirectionSummary( // 表示当前方位计算结果的汇总数据模型
    val directionText: String, // 朝向与角度文本（如“北偏东 12°”）
    val sittingAndFacing: String, // 坐向与山位偏转说明（如“坐午向子 · 偏东 3°”）
    val guaName: String, // 当前所处卦名（如“坎卦”）
    val mountainName: String, // 当前所处山名（如“子山”）
    val element: String, // 当前卦象五行（如“水”）
    val linesFromBottom: IntArray, // 当前卦象自下而上的三爻数组
    val motto: String, // 山卦五行对照或参象象义说明
    val advice: String // 宜忌提示文案
) {
    override fun equals(other: Any?): Boolean { // 因包含 IntArray，重写 equals 按内容比较
        if (this === other) return true // 同一实例返回 true
        if (other !is DirectionSummary) return false // 非 DirectionSummary 返回 false
        return directionText == other.directionText && sittingAndFacing == other.sittingAndFacing && guaName == other.guaName && mountainName == other.mountainName && element == other.element && linesFromBottom.contentEquals( // 比较所有字段及爻数组
            other.linesFromBottom
        ) && motto == other.motto && advice == other.advice
    }

    override fun hashCode(): Int { // 与 equals 配套重写 hashCode
        var result = directionText.hashCode() // 方向文本哈希
        result = 31 * result + sittingAndFacing.hashCode() // 坐向文本哈希
        result = 31 * result + guaName.hashCode() // 卦名哈希
        result = 31 * result + mountainName.hashCode() // 山名哈希
        result = 31 * result + element.hashCode() // 五行哈希
        result = 31 * result + linesFromBottom.contentHashCode() // 爻数组内容哈希
        result = 31 * result + motto.hashCode() // 箴言哈希
        result = 31 * result + advice.hashCode() // 宜忌哈希
        return result // 返回最终哈希值
    }
}

// 后天八卦八方排布（0°正北起顺时针每45°一宫，爻序自下而上：1为阳爻，0为阴爻）
val BaguaSectors: List<BaguaSector> = listOf( // 八卦八宫静态配置列表
    BaguaSector(
        "坎", 0f, intArrayOf(0, 1, 0), "水", "险中藏智 · 静水流深", "宜静守 · 忌冒进"
    ), // 0° 坎宫（下阴、中阳、上阴）
    BaguaSector(
        "艮", 45f, intArrayOf(0, 0, 1), "山", "止静安神 · 厚积稳行", "宜蓄势 · 忌躁动"
    ), // 45° 艮宫（下阴、中阴、上阳）
    BaguaSector(
        "震", 90f, intArrayOf(1, 0, 0), "雷", "阳动生发 · 破局前行", "宜启程 · 忌犹豫"
    ), // 90° 震宫（下阳、中阴、上阴）
    BaguaSector(
        "巽", 135f, intArrayOf(0, 1, 1), "风", "顺势入微 · 柔韧致远", "宜顺势 · 忌强硬"
    ), // 135° 巽宫（下阴、中阳、上阳）
    BaguaSector(
        "离", 180f, intArrayOf(1, 0, 1), "火", "光明丽正 · 明察秋毫", "宜显明 · 忌暗昧"
    ), // 180° 离宫（下阳、中阴、上阳）
    BaguaSector(
        "坤", 225f, intArrayOf(0, 0, 0), "地", "厚德载物 · 包容成事", "宜纳容 · 忌刚愎"
    ), // 225° 坤宫（三阴爻）
    BaguaSector(
        "兑", 270f, intArrayOf(1, 1, 0), "泽", "和悦通达 · 交流生辉", "宜沟通 · 忌孤执"
    ), // 270° 兑宫（下阳、中阳、上阴）
    BaguaSector(
        "乾", 315f, intArrayOf(1, 1, 1), "天", "刚健自强 · 统御全局", "宜决断 · 忌懈怠"
    ) // 315° 乾宫（三阳爻）
)

// 二十四山顺时针排布（0°子山起每15°一山，每山覆盖 [centerAngle - 7.5°, centerAngle + 7.5°)）
val TwentyFourMountains: List<TwentyFourMountain> = listOf( // 二十四山静态配置列表（360° / 24 = 15°）
    TwentyFourMountain("子", 0f, "坎", "水"), // 0° 子山
    TwentyFourMountain("癸", 15f, "坎", "水"), // 15° 癸山
    TwentyFourMountain("丑", 30f, "艮", "土"), // 30° 丑山
    TwentyFourMountain("艮", 45f, "艮", "土"), // 45° 艮山
    TwentyFourMountain("寅", 60f, "艮", "木"), // 60° 寅山
    TwentyFourMountain("甲", 75f, "震", "木"), // 75° 甲山
    TwentyFourMountain("卯", 90f, "震", "木"), // 90° 卯山
    TwentyFourMountain("乙", 105f, "震", "木"), // 105° 乙山
    TwentyFourMountain("辰", 120f, "巽", "土"), // 120° 辰山
    TwentyFourMountain("巽", 135f, "巽", "木"), // 135° 巽山
    TwentyFourMountain("巳", 150f, "巽", "火"), // 150° 巳山
    TwentyFourMountain("丙", 165f, "离", "火"), // 165° 丙山
    TwentyFourMountain("午", 180f, "离", "火"), // 180° 午山
    TwentyFourMountain("丁", 195f, "离", "火"), // 195° 丁山
    TwentyFourMountain("未", 210f, "坤", "土"), // 210° 未山
    TwentyFourMountain("坤", 225f, "坤", "土"), // 225° 坤山
    TwentyFourMountain("申", 240f, "坤", "金"), // 240° 申山
    TwentyFourMountain("庚", 255f, "兑", "金"), // 255° 庚山
    TwentyFourMountain("酉", 270f, "兑", "金"), // 270° 酉山
    TwentyFourMountain("辛", 285f, "兑", "金"), // 285° 辛山
    TwentyFourMountain("戌", 300f, "乾", "土"), // 300° 戌山
    TwentyFourMountain("乾", 315f, "乾", "金"), // 315° 乾山
    TwentyFourMountain("亥", 330f, "乾", "水"), // 330° 亥山
    TwentyFourMountain("壬", 345f, "坎", "水") // 345° 壬山
)

fun normalizeAzimuthDeg(rawAzimuth: Float): Float =
    (((rawAzimuth % 360f) + 360f) % 360f) // 将任意角度映射到 [0f, 360f)

fun resolveBaguaSector(rawAzimuth: Float): BaguaSector { // 根据方位角解析所属八卦宫位
    val norm = normalizeAzimuthDeg(rawAzimuth) // 先将输入角度归一化到 0..360°
    // 每个扇区覆盖 [centerAngle - 22.5°, centerAngle + 22.5°)，0°扇区需处理 337.5°..360° 环绕
    val shifted = (norm + 22.5f) % 360f // 平移半个扇区宽（22.5°），使每个扇区变为整段 [k*45°, (k+1)*45°)
    val index = (shifted / 45f).toInt().coerceIn(0, BaguaSectors.lastIndex) // 除以 45° 得到索引并限制在合法范围
    return BaguaSectors[index] // 返回对应卦象扇区
}

fun resolveTwentyFourMountain(rawAzimuth: Float): TwentyFourMountain { // 根据方位角解析所属二十四山
    val norm = normalizeAzimuthDeg(rawAzimuth) // 归一化方位角到 0..360°
    // 每山覆盖 [centerAngle - 7.5°, centerAngle + 7.5°)，0°子山需处理 352.5°..360° 环绕
    val shifted = (norm + 7.5f) % 360f // 平移半山宽（7.5°），消除 0° 跨界分段问题
    val index =
        (shifted / 15f).toInt().coerceIn(0, TwentyFourMountains.lastIndex) // 除以 15° 得到索引并限制越界
    return TwentyFourMountains[index] // 返回对应山位信息
}

/*fun calculateDirectionInfo(rawAzimuth: Float): Pair<String, String> { // 保留的历史注释接口
    val summary = calculateDirectionSummary(rawAzimuth)
    return summary.directionText to summary.sittingAndFacing
}*/

fun calculateDirectionSummary(rawAzimuth: Float): DirectionSummary { // 计算完整朝向、卦象与山位汇总信息
    val norm = normalizeAzimuthDeg(rawAzimuth) // 归一化浮点方位角
    val deg = norm.roundToInt() % 360 // 四舍五入为整数角度（360 折回 0）

    // 四正与四隅采用带容差的连续角度区间判定，避免浮点 / 取整边界抖动
    val directionText = when { // 按角度区间生成朝向描述
        norm !in 5.5f..<354.5f -> "正北 ${deg}°" // 354.5°..360° 与 0°..5.5° 判定为正北
        norm in 43f..47f -> "东北 ${deg}°" // 43°..47° 判定为东北
        norm < 43f -> "北偏东 ${deg}°" // 5.5°..<43° 判定为北偏东
        norm < 84.5f -> "东偏北 ${
            (90f - norm).roundToInt().coerceAtLeast(1)
        }°" // 47°..<84.5° 判定为东偏北多少度
        norm in 84.5f..95.5f -> "正东 ${deg}°" // 84.5°..95.5° 判定为正东
        norm < 133f -> "东偏南 ${
            (norm - 90f).roundToInt().coerceAtLeast(1)
        }°" // 95.5°..<133° 判定为东偏南多少度
        norm in 133f..137f -> "东南 ${deg}°" // 133°..137° 判定为东南
        norm < 174.5f -> "南偏东 ${
            (180f - norm).roundToInt().coerceAtLeast(1)
        }°" // 137°..<174.5° 判定为南偏东多少度
        norm in 174.5f..185.5f -> "正南 ${deg}°" // 174.5°..185.5° 判定为正南
        norm < 223f -> "南偏西 ${
            (norm - 180f).roundToInt().coerceAtLeast(1)
        }°" // 185.5°..<223° 判定为南偏西多少度
        norm in 223f..227f -> "西南 ${deg}°" // 223°..227° 判定为西南
        norm < 264.5f -> "西偏南 ${
            (270f - norm).roundToInt().coerceAtLeast(1)
        }°" // 227°..<264.5° 判定为西偏南多少度
        norm in 264.5f..275.5f -> "正西 ${deg}°" // 264.5°..275.5° 判定为正西
        norm < 313f -> "西偏北 ${
            (315f - norm).roundToInt().coerceAtLeast(1)
        }°" // 275.5°..<313° 判定为西偏北多少度
        norm in 313f..317f -> "西北 ${deg}°" // 313°..317° 判定为西北
        else -> "北偏西 ${(360f - norm).roundToInt().coerceAtLeast(1)}°" // 317°..<354.5° 判定为北偏西多少度
    }

    val sector = resolveBaguaSector(rawAzimuth) // 解析当前八卦宫位
    val mountain = resolveTwentyFourMountain(rawAzimuth) // 解析当前二十四山
    val oppositeMountain = resolveTwentyFourMountain(norm + 180f) // 解析 180° 对向山位作为坐山
    // 计算当前方位相对所在山位中心线的有向偏移角（-7.5°..+7.5°，正数为顺时针偏东，负数为逆时针偏西）
    val signedOffset = ((norm - mountain.centerAngle + 540f) % 360f) - 180f // 跨 0° 安全的有向角差
    val offsetDeg = abs(signedOffset).roundToInt() // 取整后的偏转绝对度数
    val offsetText = when { // 按偏转角生成当前山位内的居中/偏转描述
        offsetDeg == 0 -> "正中" // 接近山位中心线时显示正中
        signedOffset > 0f -> "偏东 ${offsetDeg}°" // 顺时针偏离中心线为偏东
        else -> "偏西 ${offsetDeg}°" // 逆时针偏离中心线为偏西
    }
    val elementRelationText = "山属${mountain.element} · 卦属${sector.element}" // 山位五行与卦象五行对照说明

    return DirectionSummary( // 组装并返回 DirectionSummary
        directionText = directionText,
        sittingAndFacing = "坐${oppositeMountain.name}向${mountain.name} · $offsetText",
        guaName = "${sector.name}卦",
        mountainName = "${mountain.name}山",
        element = sector.element,
        linesFromBottom = sector.linesFromBottom,
        motto = elementRelationText,
        advice = sector.advice
    )
}