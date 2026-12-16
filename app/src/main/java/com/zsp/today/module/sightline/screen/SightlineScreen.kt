package com.zsp.today.module.sightline.screen // 声明当前文件所属的包名
import android.content.res.Configuration // 导入配置类，用于预览与夜间模式设置
import androidx.compose.animation.core.Spring // 导入弹簧动画参数类
import androidx.compose.animation.core.animateFloatAsState // 导入单值浮点数动画状态 Hook
import androidx.compose.animation.core.spring // 导入弹簧动画规范构造函数
import androidx.compose.foundation.Canvas // 导入自定义 2D 绘图画布 Composable
import androidx.compose.foundation.background // 导入背景修饰符
import androidx.compose.foundation.border // 导入边框修饰符
import androidx.compose.foundation.isSystemInDarkTheme // 导入读取系统深浅色模式的 Hook
import androidx.compose.foundation.layout.Arrangement // 导入间距与排列方式定义
import androidx.compose.foundation.layout.Box // 导入层叠容器 Composable
import androidx.compose.foundation.layout.BoxWithConstraints // 导入带可用尺寸约束的层叠容器 Composable
import androidx.compose.foundation.layout.Column // 导入垂直布局容器 Composable
import androidx.compose.foundation.layout.Row // 导入水平布局容器 Composable
import androidx.compose.foundation.layout.Spacer // 导入空白占位间距组件
import androidx.compose.foundation.layout.fillMaxSize // 导入占满父容器最大宽高修饰符
import androidx.compose.foundation.layout.fillMaxWidth // 导入占满父容器宽度修饰符
import androidx.compose.foundation.layout.height // 导入指定高度修饰符
import androidx.compose.foundation.layout.padding // 导入边距修饰符
import androidx.compose.foundation.layout.size // 导入同时指定宽高修饰符
import androidx.compose.foundation.layout.systemBarsPadding // 导入系统栏安全区边距修饰符
import androidx.compose.foundation.layout.width // 导入指定宽度修饰符
import androidx.compose.foundation.layout.wrapContentHeight // 导入高度按内容自适应修饰符
import androidx.compose.foundation.shape.RoundedCornerShape // 导入圆角矩形形状
import androidx.compose.material3.Text // 导入 Material 3 文本组件
import androidx.compose.runtime.Composable // 导入 Composable 注解
import androidx.compose.runtime.getValue // 导入状态委托取值扩展
import androidx.compose.runtime.remember // 导入组合期缓存函数
import androidx.compose.ui.Alignment // 导入对齐方式常量
import androidx.compose.ui.Modifier // 导入修饰符链接口
import androidx.compose.ui.draw.clip // 导入按形状裁剪修饰符
import androidx.compose.ui.geometry.CornerRadius // 导入圆角矩形角半径对象
import androidx.compose.ui.geometry.Offset // 导入二维坐标点/偏移对象 (x, y)
import androidx.compose.ui.geometry.Size // 导入二维尺寸对象 (width, height)
import androidx.compose.ui.graphics.Brush // 导入渐变画刷类（线性、径向、扫掠渐变）
import androidx.compose.ui.graphics.Color // 导入颜色类
import androidx.compose.ui.graphics.Path // 导入自定义矢量路径类
import androidx.compose.ui.graphics.StrokeCap // 导入线段端点样式（Round、Square、Butt）
import androidx.compose.ui.graphics.drawscope.Stroke // 导入描边绘制样式类
import androidx.compose.ui.graphics.drawscope.rotate // 导入画布旋转作用域函数
import androidx.compose.ui.platform.LocalDensity // 导入获取屏幕像素密度的 CompositionLocal
import androidx.compose.ui.res.dimensionResource // 导入读取 XML 尺寸资源的 Hook
import androidx.compose.ui.text.TextStyle // 导入文本样式类
import androidx.compose.ui.text.drawText // 导入在 Canvas 上绘制测量后文本的扩展函数
import androidx.compose.ui.text.font.FontWeight // 导入字重枚举
import androidx.compose.ui.text.rememberTextMeasurer // 导入缓存文本测量器的 Hook
import androidx.compose.ui.text.style.TextAlign // 导入文本对齐方式枚举
import androidx.compose.ui.text.style.TextOverflow // 导入文本溢出处理枚举
import androidx.compose.ui.tooling.preview.Preview // 导入预览注解
import androidx.compose.ui.unit.dp // 导入 dp 单位
import androidx.compose.ui.unit.min // 导入取较小 Dp 值的工具函数
import com.zsp.core.R // 导入 core 模块资源 R 类（用于 dimensionResource）
import com.zsp.today.module.allowance.dimenDp
import com.zsp.today.module.allowance.dimenSp
import com.zsp.today.module.sightline.model.BaguaSectors
import com.zsp.today.module.sightline.model.CompassData
import com.zsp.today.module.sightline.model.TwentyFourMountains
import com.zsp.today.module.sightline.model.calculateDirectionSummary
import com.zsp.today.module.sightline.model.normalizeAzimuthDeg
import com.zsp.today.module.sightline.model.resolveBaguaSector
import com.zsp.today.module.sightline.model.resolveTwentyFourMountain
import kotlin.math.cos // 导入余弦函数
import kotlin.math.roundToInt // 导入浮点数四舍五入为 Int 函数
import kotlin.math.sin // 导入正弦函数

/**
 * Created on 2026/12/3.
 * @author 郑少鹏
 * @desc 参象主界面
 */
private data class SightlinePalette( // 参象页主题调色板数据类，统一管理深浅色配色
    val isDark: Boolean, // 是否为深色主题
    val bgTop: Color, // 页面背景顶部/底部渐变色
    val bgBottom: Color, // 页面背景中部渐变色
    val dialFaceStart: Color, // 罗盘表盘径向渐变中心色
    val dialFaceEnd: Color, // 罗盘表盘径向渐变边缘色
    val goldMain: Color, // 主金色（刻度、环线、次要金饰）
    val goldLight: Color, // 亮金色（未激活或常规金饰高亮）
    val goldDark: Color, // 暗金色（外环刻槽、渐变两端）
    val dopamineActive: Color, // 罗盘转动时指向角度与当前激活卦象/山位的多巴胺高亮色（昼夜适配）
    val dopamineBadgeBg: Color, // 卦象徽章多巴胺底色（昼夜适配）
    val dopamineBadgeBorder: Color, // 卦象徽章多巴胺边框色（昼夜适配）
    val redPointer: Color, // 指针北端红色主色
    val redPointerHighlight: Color, // 指针北端高光红色
    val whiteNeedle: Color, // 指针南端亮白/暖白色
    val whiteNeedleShadow: Color, // 指针南端阴影侧颜色
    val pivotHighlight: Color, // 中心轴心高光色
    val bannerGradient: List<Color>, // 朝向横幅水平渐变色列表
    val bannerPrimaryText: Color, // 朝向主标题文字色（如“正北”、“北偏东”）
    val badgeBg: Color, // 卦象徽章背景色
    val badgeBorder: Color, // 卦象徽章边框色
    val panelBg: Color, // 环境指标卡片背景色
    val panelBorder: Color, // 环境指标卡片边框色
    val inkPrimary: Color, // 主数值文字色
    val inkSecondary: Color, // 辅助说明/单位文字色
    val greenOk: Color, // 正常/良好状态绿色
    val blueMag: Color, // 磁场指标蓝色
    val amberLight: Color, // 光照指标琥珀色
    val barTrack: Color // 分段进度条未点亮轨道色
)

private val DarkPalette = SightlinePalette( // 深色模式调色板配置
    isDark = true,
    bgTop = Color(0xFF07161B),
    bgBottom = Color(0xFF0A2128),
    dialFaceStart = Color(0xFF0C2229),
    dialFaceEnd = Color(0xFF06151A),
    goldMain = Color(0xFFD6B26E),
    goldLight = Color(0xFFF0D396),
    goldDark = Color(0xFF8C7141),
    dopamineActive = Color(0xFF00F5D4), // 黑夜多巴胺琉璃青，深色盘面上通透发光且与鎏金冷暖和谐
    dopamineBadgeBg = Color(0xFF00F5D4).copy(alpha = 0.16f), // 黑夜多巴胺卦象徽章半透明底色
    dopamineBadgeBorder = Color(0xFF00F5D4).copy(alpha = 0.55f), // 黑夜多巴胺卦象徽章边框色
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

private val LightPalette = SightlinePalette( // 浅色模式调色板配置
    isDark = false,
    bgTop = Color(0xFFF6F2E9),
    bgBottom = Color(0xFFECE5D5),
    dialFaceStart = Color(0xFFFCFBF7),
    dialFaceEnd = Color(0xFFEAE2D1),
    goldMain = Color(0xFF9A7228),
    goldLight = Color(0xFF6F4E14),
    goldDark = Color(0xFFC49E54),
    dopamineActive = Color(0xFF008F7A), // 白天多巴胺孔雀绿，高饱和清透且在暖浅底面上对比度清晰
    dopamineBadgeBg = Color(0xFF008F7A).copy(alpha = 0.11f), // 白天多巴胺卦象徽章半透明底色
    dopamineBadgeBorder = Color(0xFF008F7A).copy(alpha = 0.45f), // 白天多巴胺卦象徽章边框色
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

@Composable // 按深浅色状态缓存返回对应的 SightlinePalette
private fun rememberSightlinePalette(isDark: Boolean = isSystemInDarkTheme()): SightlinePalette {
    return remember(isDark) { if (isDark) DarkPalette else LightPalette } // isDark 变化时切换调色板
}

// 六张环境指标卡片对应的矢量图标类型枚举，供 MetricGlyph 根据类型绘制不同图形
private enum class MetricGlyphType {
    SOUND, MAGNET, SUN, TILT, MOUNTAIN, THERMO // 声音、磁场、光照、倾斜、海拔、温度六种图标类型
}

/**
 * 风水罗盘单屏主界面
 * 上方罗盘占用剩余空间自适应，中间朝向与卦象横幅按内容自适应撑开，底部维持 2x3 正方形环境数据卡片网格
 *
 * @param modifier 外部传入的修饰符，用于控制根布局尺寸或额外定位。
 * @param data 罗盘与环境传感器聚合数据状态
 */
@Composable // 参象页主界面 Composable
fun FengShuiScreen(
    modifier: Modifier = Modifier, data: CompassData = CompassData() // 外部修饰符与默认示例数据
) {
    val palette = rememberSightlinePalette() // 获取当前主题调色板
    val padScreen = dimenDp(R.dimen.dp_16) // 读取页面外边距资源（16.dp）
    // 【空间与布局说明】根 `Box` `fillMaxSize()` 铺满屏幕，`systemBarsPadding()` 避让系统状态栏与导航栏，`padding(padScreen)` 为整页统一留出 `16.dp` 边距。
    Box( // 根容器，铺满全屏并绘制垂直渐变背景
        modifier = modifier
            .fillMaxSize() // 占满整个可用区域
            .background( // 绘制上下对称的三段式垂直背景渐变
                Brush.verticalGradient(
                    listOf(
                        palette.bgTop, palette.bgBottom, palette.bgTop
                    )
                )
            )
            .systemBarsPadding() // 避让状态栏与导航栏
            .padding(padScreen) // 设置页面四周内边距
    ) {
        // 【空间与布局说明】`Column` 垂直串联罗盘、横幅、2x3 网格；`verticalArrangement = Arrangement.Top` 从上往下排布，由各区块的 `weight` 与 `Spacer` 分配空间。
        Column( // 主体垂直列布局：上罗盘、中横幅、下网格
            modifier = Modifier.fillMaxSize(), // 占满内边距后剩余空间
            horizontalAlignment = Alignment.CenterHorizontally, // 子项水平居中
            verticalArrangement = Arrangement.Top // 从顶部依次向下排布
        ) {
            // 【空间与布局说明】`BoxWithConstraints` 拿到当前剩余的 `maxWidth` 与 `maxHeight`（因 `.weight(1f)` 吃掉中间和底部占用后的全部剩余高度）；先扣 `20.dp` 上下余量，再用 `min(maxWidth * 0.88f, availH * 0.86f)` 算出安全正方形边长，防止横竖屏或小屏溢出。
            BoxWithConstraints( // 罗盘自适应容器，根据可用宽高计算最佳正方形表盘尺寸
                modifier = Modifier
                    .fillMaxWidth() // 宽度占满
                    .weight(1f), contentAlignment = Alignment.Center // 占用剩余全部垂直空间，内部居中
            ) {
                // 为罗盘上方外部指示标、外圈光晕内边距及外边距留出纵向空间余量
                val availH =
                    (maxHeight - dimenDp(R.dimen.dp_20)).coerceAtLeast(dimenDp(R.dimen.dp_0)) // 扣除上下余量后的可用高度，最小为 0.dp
                val dialSize = min(maxWidth * 0.88f, availH * 0.86f) // 取宽高的较小比例作为罗盘边长，保证不超界且为正方形
                CompassWheelSection( // 渲染罗盘转盘组件
                    azimuth = data.azimuth,
                    palette = palette,
                    modifier = Modifier.size(dialSize) // 传入方位角、调色板与正方形尺寸
                )
            }

            // 【空间与布局说明】用 `8.dp` 高度的 `Spacer` 分隔上方自适应罗盘与中间朝向横幅。
            Spacer(modifier = Modifier.height(dimenDp(R.dimen.dp_8))) // 罗盘与朝向横幅之间的纵向间距 8.dp

            // 【空间与布局说明】`fillMaxWidth()` + `wrapContentHeight()` 让横幅外层高度随文字和徽章内容自然撑开，避免小屏或大字号下末行裁切。
            Box( // 朝向与卦象横幅外层容器
                modifier = Modifier
                    .fillMaxWidth() // 宽度占满
                    .wrapContentHeight(), // 高度随横幅内容自适应
                contentAlignment = Alignment.Center // 内部居中
            ) {
                DirectionBannerSection( // 渲染朝向与卦象横幅
                    data = data, palette = palette // 传入当前传感器数据与调色板
                )
            }

            // 【空间与布局说明】用 `16.dp` 高度的 `Spacer` 拉开中间横幅与底部 2x3 网格的呼吸间距。
            Spacer(modifier = Modifier.height(dimenDp(R.dimen.dp_16))) // 横幅与底部 2x3 数据网格之间的间距 16.dp

            Box( // 底部环境指标网格外层容器
                modifier = Modifier
                    .fillMaxWidth() // 宽度占满
                    .wrapContentHeight(), // 高度随网格内容自适应
                contentAlignment = Alignment.Center // 内部居中
            ) {
                MetricsGridSection( // 渲染 2x3 环境数据卡片网格
                    data = data,
                    palette = palette,
                    modifier = Modifier.fillMaxWidth() // 传入传感器数据、调色板与宽度修饰符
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
@Composable // 罗盘转盘组合组件
private fun CompassWheelSection(
    azimuth: Float, palette: SightlinePalette, modifier: Modifier = Modifier
) {
    // 【空间与布局说明】`LocalDensity` 用于把 XML 资源里的 `dimen` 转成 Compose `sp`；`rememberTextMeasurer` 提前测量文字宽高，方便在 `Canvas` 里按像素居中定位。
    val density = LocalDensity.current // 获取当前像素密度，用于将 sp/dp 转换到绘制单位
    val spCardinal = with(density) { dimensionResource(R.dimen.sp_13).toSp() } // 四正方位字字号
    val spDegree = with(density) { dimensionResource(R.dimen.sp_11).toSp() } // 角度数字字号
    val spMountain = with(density) { dimensionResource(R.dimen.sp_11).toSp() } // 二十四山字号
    val spBagua = with(density) { dimensionResource(R.dimen.sp_11).toSp() } // 八卦卦名字号

    val rotationAngle by animateFloatAsState( // 方位角变化时平滑过渡盘面旋转角（盘面反向旋转 -azimuth，使当前朝向位于顶部）
        targetValue = -azimuth, animationSpec = spring( // 使用低刚度高阻尼弹簧动画实现顺滑跟手
            dampingRatio = 0.98f, stiffness = Spring.StiffnessLow
        ), label = "wheel_angle" // 动画调试标签
    )
    val textMeasurer = rememberTextMeasurer() // 创建并缓存 Canvas 文字测量器
    val normalizedAzimuth = remember(azimuth) { normalizeAzimuthDeg(azimuth) } // 归一化当前方位角
    val activeSector =
        remember(normalizedAzimuth) { resolveBaguaSector(normalizedAzimuth) } // 当前所在八卦宫位
    val activeMountain = // 当前所在二十四山
        remember(normalizedAzimuth) { resolveTwentyFourMountain(normalizedAzimuth) }

    val outerSweepBrush = remember(palette) { // 缓存外金环扫掠渐变画刷
        Brush.sweepGradient(
            listOf(
                palette.goldDark,
                palette.goldLight,
                palette.goldMain,
                palette.goldLight,
                palette.goldDark
            )
        )
    }

    val cardinalLabels = remember(palette) { // 四正方向与对应文字颜色映射
        mapOf(
            0 to ("北" to palette.redPointer), // 正北用红色突出
            90 to ("东" to palette.goldLight), // 正东用亮金
            180 to ("南" to palette.goldLight), // 正南用亮金
            270 to ("西" to palette.goldLight) // 正西用亮金
        )
    }
    val degreeTicks = remember { listOf(30, 60, 120, 150, 210, 240, 300, 330) } // 排除四正后的 30° 间隔刻度数字

    val cardinalLayouts = remember(textMeasurer, spCardinal, cardinalLabels) { // 预测量四正方位字排版结果
        cardinalLabels.mapValues { [_, pair] ->
            val [charText, charColor] = pair
            textMeasurer.measure(
                text = charText, style = TextStyle(
                    color = charColor, fontSize = spCardinal, fontWeight = FontWeight.Bold
                )
            )
        }
    }
    val degreeLayouts = remember(textMeasurer, spDegree, palette) { // 预测量 30° 间隔角度数字排版结果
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
    val mountainLayouts =
        remember(textMeasurer, spMountain, palette, activeMountain) { // 预测量二十四山山名排版（当前山用多巴胺高亮）
            TwentyFourMountains.associate { mountain ->
                val isActive = mountain.centerAngle == activeMountain.centerAngle
                mountain.centerAngle to textMeasurer.measure(
                    text = mountain.name, style = TextStyle(
                        color = if (isActive) palette.dopamineActive else palette.goldMain.copy(
                            alpha = 0.88f
                        ),
                        fontSize = spMountain,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                    )
                )
            }
        }
    val baguaLayouts =
        remember(textMeasurer, spBagua, palette, activeSector) { // 预测量八卦卦名排版（当前卦用多巴胺高亮）
            BaguaSectors.associate { sector ->
                val isActive = sector.name == activeSector.name
                sector.name to textMeasurer.measure(
                    text = sector.name, style = TextStyle(
                        color = if (isActive) palette.dopamineActive else palette.goldMain.copy(
                            alpha = 0.92f
                        ),
                        fontSize = spBagua,
                        fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Bold
                    )
                )
            }
        }

    // 【空间与布局说明】用 `Box(modifier)` 把三层 `Canvas` 叠放在同一正方形空间内：底层静态外标、中层随 `rotationAngle` 旋转的盘面、顶层固定不动的中心指针与轴座。
    Box(modifier = modifier, contentAlignment = Alignment.Center) { // 三层叠放：静态外标、旋转盘面、固定中心指针
        // 第一层：静态外圈细环与罗盘上方外部精致锋芒指示标
        // 【空间与布局说明】`Canvas` 内部坐标与线宽均使用像素（`.toPx()`）；外标设在 `radius * 0.97f` 上方 `outerGap = 10.dp.toPx()` 处，预留出独立呼吸间隙。
        Canvas(modifier = Modifier.fillMaxSize()) { // 占满罗盘正方形区域绘制静态外标
            val radius = size.minDimension / 2f // 表盘外接半径
            val center = Offset(size.width / 2f, size.height / 2f) // 表盘中心点坐标
            drawCircle( // 绘制最外侧淡淡的辅助金环
                color = palette.goldMain.copy(alpha = 0.25f),
                radius = radius * 0.995f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            // 位于罗盘外圈上方并留出 10dp 间距的精致菱形锋芒指示标：
            // 菱形上下顶点与外部小圆圈圆心居中对齐，圆圈半径留出充足内边距
            val outerGap = 10.dp.toPx() // 指示标尖端与外环之间的间距
            val pointerLen = 9.5.dp.toPx() // 菱形上下顶点总跨度
            val halfSpan = 3.6.dp.toPx() // 菱形左右半宽
            val tipY = center.y - radius * 0.97f - outerGap // 菱形下顶点（朝向表盘）Y 坐标
            val topPeakY = tipY - pointerLen // 菱形上顶点 Y 坐标
            val diamondCenterY = (topPeakY + tipY) / 2f // 菱形几何中心 Y 坐标

            drawCircle( // 绘制指示标背景微光圆圈
                color = palette.goldLight.copy(alpha = 0.16f),
                radius = 8.2.dp.toPx(),
                center = Offset(center.x, diamondCenterY)
            )
            val markerDiamond = Path().apply { // 构造菱形路径
                moveTo(center.x, tipY) // 下顶点
                lineTo(center.x - halfSpan, diamondCenterY) // 左顶点
                lineTo(center.x, topPeakY) // 上顶点
                lineTo(center.x + halfSpan, diamondCenterY) // 右顶点
                close() // 闭合路径
            }
            drawPath( // 填充垂直金渐变菱形
                path = markerDiamond, brush = Brush.verticalGradient(
                    colors = listOf(palette.goldLight, palette.goldMain),
                    startY = topPeakY,
                    endY = tipY
                )
            )
            drawPath( // 绘制菱形细腻高光描边
                path = markerDiamond,
                color = palette.pivotHighlight.copy(alpha = 0.72f),
                style = Stroke(width = 0.75.dp.toPx())
            )
            drawCircle( // 在菱形中心点画一个小亮点
                color = palette.pivotHighlight,
                radius = 1.3.dp.toPx(),
                center = Offset(center.x, diamondCenterY)
            )
        }

        // 第二层：随方位角旋转的罗盘盘面主体
        // 【空间与布局说明】各同心环按 `radius` 比例分层（刻度环、方位/角度环、二十四山环、八卦环、内二环、内一环）；三角函数用 `(deg - 90)` 把 `0°` 映射到 12 点钟方向（Canvas `0°` 默认在 3 点钟方向）。
        Canvas(modifier = Modifier.fillMaxSize()) { // 占满罗盘区域绘制可旋转盘面
            rotate(degrees = rotationAngle) { // 按当前平滑后的旋转角旋转整个表盘内容
                val radius = size.minDimension / 2f // 最大半径
                val center = Offset(size.width / 2f, size.height / 2f) // 圆心
                val dialFaceBrush = Brush.radialGradient( // 表盘底面径向渐变画刷
                    colors = listOf(palette.dialFaceStart, palette.dialFaceEnd),
                    center = center,
                    radius = radius * 0.942f
                )

                // 外环渐变描边 + 外侧高光细边与内侧暗金刻槽
                drawCircle( // 扫掠渐变外金环
                    brush = outerSweepBrush,
                    radius = radius * 0.97f,
                    center = center,
                    style = Stroke(width = 3.2.dp.toPx())
                )
                drawCircle( // 外侧高光细线
                    color = palette.pivotHighlight.copy(alpha = 0.35f),
                    radius = radius * 0.983f,
                    center = center,
                    style = Stroke(width = 0.65.dp.toPx())
                )
                drawCircle( // 内侧暗金刻槽线
                    color = palette.goldDark.copy(alpha = 0.65f),
                    radius = radius * 0.954f,
                    center = center,
                    style = Stroke(width = 0.85.dp.toPx())
                )
                // 刻度环外侧细金线
                drawCircle( // 刻度环外边界线
                    color = palette.goldMain.copy(alpha = 0.55f),
                    radius = radius * 0.942f,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
                // 表盘底面径向渐变
                drawCircle( // 填充盘面径向渐变底色
                    brush = dialFaceBrush, radius = radius * 0.942f, center = center
                )

                // 环带半径定义：
                // 0.942R .. 0.908R：刻度环
                // 0.908R .. 0.785R：方位字与角度数字环（径向中心 0.8465R）
                // 0.785R .. 0.675R：二十四山环（径向中心 0.730R）
                // 0.675R .. 0.450R：八卦爻象与卦名环（径向中心 0.5625R）
                // 0.450R .. 0.330R：内二环；0.330R 以内：内一环
                val tickOuterR = radius * 0.938f // 刻度线外端半径
                val labelRingCenterR = radius * 0.8465f // 方位字与角度数字所在圆环中心半径
                val mountainOuterR = radius * 0.785f // 二十四山环外边界半径
                val mountainRingCenterR = radius * 0.730f // 二十四山文字所在圆环中心半径
                val guaRingCenterR = radius * 0.5625f // 八卦爻象与卦名所在圆环中心半径
                val innerTwoR = radius * 0.450f // 内二环半径
                val innerOneR = radius * 0.330f // 内一环半径

                drawCircle( // 刻度环与方位数字环分界线
                    color = palette.goldMain.copy(alpha = 0.48f),
                    radius = radius * 0.908f,
                    center = center,
                    style = Stroke(width = 0.9.dp.toPx())
                )
                // 补充刻度环内缘微光，增强刻度嵌合层次
                drawCircle( // 刻度环内侧微光辅助线
                    color = palette.goldLight.copy(alpha = 0.22f),
                    radius = radius * 0.905f,
                    center = center,
                    style = Stroke(width = 0.6.dp.toPx())
                )
                drawCircle( // 二十四山环外边界线
                    color = palette.goldMain.copy(alpha = 0.62f),
                    radius = mountainOuterR,
                    center = center,
                    style = Stroke(width = 1.1.dp.toPx())
                )
                drawCircle( // 二十四山环与八卦环分界线
                    color = palette.goldMain.copy(alpha = 0.76f),
                    radius = radius * 0.675f,
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawCircle( // 内二环分界线
                    color = palette.goldMain.copy(alpha = 0.70f),
                    radius = innerTwoR,
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                // 补充八卦环内缘柔和微光
                drawCircle( // 内二环内侧微光辅助线
                    color = palette.goldLight.copy(alpha = 0.18f),
                    radius = innerTwoR * 1.015f,
                    center = center,
                    style = Stroke(width = 0.6.dp.toPx())
                )
                drawCircle( // 内一环分界线
                    color = palette.goldMain.copy(alpha = 0.38f),
                    radius = innerOneR,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )

                // 每隔 1° 绘制刻度：30° 主刻度、10° 中刻度、5° 次刻度、1° 细微刻度
                for (deg in 0 until 360) { // 循环 0° 到 359° 共 360 根刻度
                    val rad = Math.toRadians((deg - 90).toDouble()) // 将 0° 正北映射到顶部（-90°）并转为弧度
                    val cosA = cos(rad).toFloat() // X 方向单位向量
                    val sinA = sin(rad).toFloat() // Y 方向单位向量
                    val innerR = when { // 按刻度层级决定内端半径（越重要的刻度越长）
                        deg % 30 == 0 -> radius * 0.910f // 30° 主刻度
                        deg % 10 == 0 -> radius * 0.919f // 10° 中刻度
                        deg % 5 == 0 -> radius * 0.925f // 5° 次刻度
                        else -> radius * 0.930f // 1° 细刻度
                    }
                    val widthPx = when { // 按刻度层级决定线宽
                        deg % 30 == 0 -> 1.7.dp.toPx()
                        deg % 10 == 0 -> 1.0.dp.toPx()
                        deg % 5 == 0 -> 0.8.dp.toPx()
                        else -> 0.55.dp.toPx()
                    }
                    drawLine( // 绘制单条刻度线
                        color = when {
                            deg == 0 -> palette.redPointer // 0° 正北刻度用红色标出
                            deg % 10 == 0 -> palette.goldLight.copy(alpha = 0.82f) // 10° 刻度
                            else -> palette.goldMain.copy(alpha = 0.52f) // 其余刻度
                        }, start = Offset(
                            center.x + cosA * innerR, center.y + sinA * innerR
                        ), // 刻度内端起点
                        end = Offset(
                            center.x + cosA * tickOuterR, center.y + sinA * tickOuterR
                        ), // 刻度外端终点
                        strokeWidth = widthPx, // 刻度线宽
                        cap = StrokeCap.Round // 圆头端点
                    )
                }

                // 四正方位字（北、东、南、西）
                cardinalLayouts.forEach { [deg, measured] -> // 遍历四个方向
                    rotate(degrees = deg.toFloat(), pivot = center) { // 以盘心为支点旋转到对应方位角度
                        drawText( // 在顶部对齐位置绘制方位字
                            textLayoutResult = measured, topLeft = Offset(
                                center.x - measured.size.width / 2f,
                                center.y - labelRingCenterR - measured.size.height / 2f
                            )
                        )
                    }
                }

                // 30° 间隔角度数字：旋转对齐圆周方向，使数字朝向圆心/外沿更贴合环带
                degreeLayouts.forEach { [deg, measured] -> // 遍历各角度数字
                    rotate(degrees = deg.toFloat(), pivot = center) { // 旋转到对应角度
                        drawText( // 绘制角度数字
                            textLayoutResult = measured, topLeft = Offset(
                                center.x - measured.size.width / 2f,
                                center.y - labelRingCenterR - measured.size.height / 2f
                            )
                        )
                    }
                }

                // 二十四山二十四格：每15°一山，绘制分隔线与山名
                TwentyFourMountains.forEach { mountain -> // 遍历 24 个山位
                    val isActiveMountain =
                        mountain.centerAngle == activeMountain.centerAngle // 判断是否为当前山位
                    val boundaryDeg = mountain.centerAngle - 7.5f // 山位左边界角度
                    val boundaryRad = Math.toRadians((boundaryDeg - 90).toDouble()) // 转为顶部起算弧度
                    drawLine( // 绘制山位径向分隔线
                        color = if (isActiveMountain) palette.goldLight.copy(alpha = 0.78f)
                        else palette.goldMain.copy(alpha = 0.42f), start = Offset(
                            center.x + cos(boundaryRad).toFloat() * radius * 0.675f,
                            center.y + sin(boundaryRad).toFloat() * radius * 0.675f
                        ), end = Offset(
                            center.x + cos(boundaryRad).toFloat() * mountainOuterR,
                            center.y + sin(boundaryRad).toFloat() * mountainOuterR
                        ), strokeWidth = if (isActiveMountain) 1.1.dp.toPx() else 0.75.dp.toPx()
                    )

                    val mountainMeasured =
                        mountainLayouts.getValue(mountain.centerAngle) // 取出对应山名测量结果
                    rotate(degrees = mountain.centerAngle, pivot = center) { // 旋转到山中心角度
                        drawText( // 绘制山名
                            textLayoutResult = mountainMeasured, topLeft = Offset(
                                center.x - mountainMeasured.size.width / 2f,
                                center.y - mountainRingCenterR - mountainMeasured.size.height / 2f
                            )
                        )
                    }
                }

                // 八卦八宫：径向分隔线 + 自下而上三爻 + 卦名
                BaguaSectors.forEach { sector -> // 遍历 8 个卦象扇区
                    val isHighlighted = sector.name == activeSector.name // 是否为当前激活卦象
                    val boundaryDeg = sector.centerAngle - 22.5f // 卦区左边界角度
                    val boundaryRad = Math.toRadians((boundaryDeg - 90).toDouble()) // 转为弧度
                    drawLine( // 绘制卦区径向分隔线
                        color = if (isHighlighted) palette.goldLight.copy(alpha = 0.85f)
                        else palette.goldMain.copy(alpha = 0.62f), start = Offset(
                            center.x + cos(boundaryRad).toFloat() * innerTwoR,
                            center.y + sin(boundaryRad).toFloat() * innerTwoR
                        ), end = Offset(
                            center.x + cos(boundaryRad).toFloat() * radius * 0.785f,
                            center.y + sin(boundaryRad).toFloat() * radius * 0.785f
                        ), strokeWidth = if (isHighlighted) 1.3.dp.toPx() else 1.dp.toPx()
                    )

                    rotate(degrees = sector.centerAngle, pivot = center) { // 旋转到卦中心角度
                        val yaoWidth = 17.dp.toPx() // 单爻总宽度
                        val yaoGap = 3.8.dp.toPx() // 相邻两爻行间距
                        val strokeH = 1.7.dp.toPx() // 爻线粗细
                        val yaoVisualHeight = 2 * yaoGap + strokeH // 三爻整体视觉高度
                        val groupGap = 2.4.dp.toPx() // 三爻与下方卦名之间的间距

                        val guaMeasured = baguaLayouts.getValue(sector.name) // 取出卦名文本测量结果
                        val textVisualHeight = guaMeasured.size.height.toFloat() * 0.80f // 估算文字视觉高度
                        val textTopOffset = // 文字顶边距补偿
                            (guaMeasured.size.height.toFloat() - textVisualHeight) * 0.50f

                        val totalVisualHeight =
                            yaoVisualHeight + groupGap + textVisualHeight // 爻 + 间距 + 卦名总高度
                        val targetCenterY = center.y - guaRingCenterR // 八卦环径向中心 Y 坐标
                        val visualTopY = targetCenterY - totalVisualHeight / 2f // 整体组顶部 Y 坐标

                        // 严格自下而上绘制三爻：idx = 0（初爻）在最下方，idx = 2（上爻）在最上方
                        val bottomYaoCenterY =
                            visualTopY + yaoVisualHeight - strokeH / 2f // 最下方初爻中心 Y 坐标
                        val yaoColor = // 爻线颜色（当前激活卦象用多巴胺高亮）
                            if (isHighlighted) palette.dopamineActive else palette.goldMain.copy(
                                alpha = 0.90f
                            )
                        sector.linesFromBottom.forEachIndexed { idx, isYang -> // 按初爻到上爻顺序绘制
                            val y = bottomYaoCenterY - idx * yaoGap // 随 idx 增大向上偏移
                            if (isYang == 1) { // 阳爻：画一整根实线
                                drawLine(
                                    color = yaoColor,
                                    start = Offset(center.x - yaoWidth / 2f, y),
                                    end = Offset(center.x + yaoWidth / 2f, y),
                                    strokeWidth = strokeH,
                                    cap = StrokeCap.Square
                                )
                            } else { // 阴爻：中间留出缺口，分为左右两段短线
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
                        val guaVisualTopY = visualTopY + yaoVisualHeight + groupGap // 卦名视觉顶边 Y
                        drawText( // 绘制卦名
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
        // 【空间与布局说明】指针半长取 `innerOneR` 与 `innerTwoR` 的中点（`(innerOneR + innerTwoR) / 2f`），让针尖落在内环带之间；投影向 Y 轴正方向偏移 `2.2.dp.toPx()` 营造悬空感。
        Canvas(modifier = Modifier.fillMaxSize()) { // 占满罗盘区域绘制不随盘面旋转的中心指针与轴座
            val radius = size.minDimension / 2f // 半径
            val center = Offset(size.width / 2f, size.height / 2f) // 中心点
            val innerOneR = radius * 0.330f // 内一环半径
            val innerTwoR = radius * 0.450f // 内二环半径
            val needleLen = (innerOneR + innerTwoR) / 2f // 指针半长（上下各伸出 needleLen）
            val halfW = 7.2.dp.toPx() // 指针中部半宽
            val shadowOffset = Offset(0f, 2.2.dp.toPx()) // 投影向下偏移量

            // 补充磁针轻微投影，增强立体悬空感
            val fullNeedleShadow = Path().apply { // 菱形指针投影路径
                moveTo(center.x + shadowOffset.x, center.y - needleLen + shadowOffset.y)
                lineTo(center.x + halfW + shadowOffset.x, center.y + shadowOffset.y)
                lineTo(center.x + shadowOffset.x, center.y + needleLen + shadowOffset.y)
                lineTo(center.x - halfW + shadowOffset.x, center.y + shadowOffset.y)
                close()
            }
            drawPath(fullNeedleShadow, color = Color.Black.copy(alpha = 0.28f)) // 绘制半透明黑影

            // 上半段红针：左右分面体现中脊层次
            val redLeft = Path().apply { // 红针左半三角形
                moveTo(center.x, center.y - needleLen)
                lineTo(center.x, center.y)
                lineTo(center.x - halfW, center.y)
                close()
            }
            val redRight = Path().apply { // 红针右半三角形
                moveTo(center.x, center.y - needleLen)
                lineTo(center.x + halfW, center.y)
                lineTo(center.x, center.y)
                close()
            }
            drawPath(redLeft, color = palette.redPointerHighlight) // 红针左亮面
            drawPath(redRight, color = palette.redPointer) // 红针右深面

            // 下半段白针：左右分面体现立体层次
            val whiteLeft = Path().apply { // 白针左半三角形
                moveTo(center.x, center.y + needleLen)
                lineTo(center.x, center.y)
                lineTo(center.x - halfW, center.y)
                close()
            }
            val whiteRight = Path().apply { // 白针右半三角形
                moveTo(center.x, center.y + needleLen)
                lineTo(center.x + halfW, center.y)
                lineTo(center.x, center.y)
                close()
            }
            drawPath(whiteLeft, color = palette.whiteNeedle) // 白针左亮面
            drawPath(whiteRight, color = palette.whiteNeedleShadow) // 白针右阴影面

            // 中心金属黄轴 + 外缘微光环
            drawCircle( // 轴座外围微光圈
                color = palette.goldLight.copy(alpha = 0.35f),
                radius = 12.8.dp.toPx(),
                center = center
            )
            drawCircle( // 轴座亮金填充圆
                color = palette.goldLight, radius = 11.dp.toPx(), center = center
            )
            drawCircle( // 轴座主金描边环
                color = palette.goldMain,
                radius = 11.dp.toPx(),
                center = center,
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawCircle( // 最中心高光轴钉
                color = palette.pivotHighlight, radius = 3.6.dp.toPx(), center = center
            )
        }
    }
}

/**
 * 当前卦象微型三爻图标：按自下而上（初爻到三爻）绘制三根阴/阳短爻。
 */
@Composable // 徽章内微型三爻图标组件
private fun MiniTrigramGlyph(
    linesFromBottom: IntArray, lineColor: Color, modifier: Modifier = Modifier
) {
    // 【空间与布局说明】用 `(h - strokeH) / 2f` 将三爻上下均匀排布在徽章图标高度 `h` 内，最下方的初爻中心放在 `h - strokeH / 2f`。
    Canvas(modifier = modifier) { // 在指定小尺寸画布上绘制三爻
        val w = size.width // 图标宽度
        val h = size.height // 图标高度
        val strokeH = 1.8.dp.toPx() // 爻线高度
        val gap = (h - strokeH) / 2f // 三爻均匀分布的行距
        val startCenterY = h - strokeH / 2f // 最下方初爻的中心 Y 坐标

        linesFromBottom.forEachIndexed { idx, isYang -> // 从下往上绘制三爻
            val y = startCenterY - idx * gap // 当前爻的中心 Y
            if (isYang == 1) { // 阳爻：完整横线
                drawLine(
                    color = lineColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = strokeH,
                    cap = StrokeCap.Square
                )
            } else { // 阴爻：左右两段短横线，中间留缺口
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
@Composable // 横幅左右两侧装饰组件
private fun BannerSideOrnament(
    palette: SightlinePalette, modifier: Modifier = Modifier
) {
    // 【空间与布局说明】固定 `8.dp` 宽、`28.dp` 高，竖线上下各留 `2.dp` 边距，菱形居中落在 `(cx, cy)`。
    Canvas(
        modifier = modifier.size(
            width = dimenDp(R.dimen.dp_8), height = dimenDp(R.dimen.dp_28)
        )
    ) { // 固定 8.dp 宽、28.dp 高的装饰画布
        val cx = size.width / 2f // 水平中线
        val cy = size.height / 2f // 垂直中线
        drawLine( // 绘制中间竖线
            color = palette.goldMain.copy(alpha = 0.45f),
            start = Offset(cx, 2.dp.toPx()),
            end = Offset(cx, size.height - 2.dp.toPx()),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round
        )
        val diamond = Path().apply { // 构造中心小菱形
            moveTo(cx, cy - 3.2.dp.toPx())
            lineTo(cx + 2.6.dp.toPx(), cy)
            lineTo(cx, cy + 3.2.dp.toPx())
            lineTo(cx - 2.6.dp.toPx(), cy)
            close()
        }
        drawPath(diamond, color = palette.goldLight.copy(alpha = 0.85f)) // 填充菱形
    }
}

/**
 * 朝向与卦象显示横幅组件，按内容高度自适应撑开避免小屏或大字号下末行裁切
 */
@Composable // 朝向与卦象信息横幅组件
private fun DirectionBannerSection(data: CompassData, palette: SightlinePalette) {
    val spDirName = dimenSp(R.dimen.sp_21) // 方位名称字号
    val spDirAngle = dimenSp(R.dimen.sp_25) // 角度数字字号
    val spSub = dimenSp(R.dimen.sp_11) // 次要文案字号
    val spBadge = dimenSp(R.dimen.sp_12) // 卦象徽章字号
    val padArrowEnd = dimenDp(R.dimen.dp_6) // 左侧装饰与横幅间距
    val padArrowStart = dimenDp(R.dimen.dp_6) // 横幅与右侧装饰间距
    val padBannerH = dimenDp(R.dimen.dp_18) // 横幅内部左右水平内边距

    val normalizedAzimuth = remember(data.azimuth) { normalizeAzimuthDeg(data.azimuth) } // 归一化方位角
    val summary =
        remember(normalizedAzimuth) { calculateDirectionSummary(normalizedAzimuth) } // 计算当前方向与卦象汇总
    val parts = summary.directionText.split(" ") // 将“方向名称 角度°”拆分为两部分
    // 磁场偏高、倾斜过大或传感器状态异常时，第四行优先提示校准以免受干扰误判坐向
    val hasMagWarning = data.magneticField?.let { it > 65f } == true // 磁场超过 65 μT 视为偏高干扰
    val hasTiltWarning = data.tiltAngle?.let { it > 10f } == true // 倾斜角超过 10° 视为倾斜较大
    val calibrationText = when { // 按优先级生成第四行校准提示或山卦五行对照
        !data.sensorHealthy -> "传感器状态异常 · 慎作定盘" // 传感器精度不可靠时提示
        hasMagWarning && hasTiltWarning -> "磁扰偏高且倾斜 · 慎作定盘" // 磁场与倾斜同时异常时提示
        hasMagWarning -> "磁场偏高 · 远离金属定盘" // 磁场偏高时提示远离金属
        hasTiltWarning -> "机身倾斜较大 · 放平定盘" // 机身倾斜较大时提示放平
        else -> summary.motto // 正常状态下展示山位与卦象五行对照
    }
    val fourthLineColor = // 根据是否处于校准提醒切换第四行文字颜色
        if (!data.sensorHealthy || hasMagWarning || hasTiltWarning) palette.redPointer else palette.inkSecondary

    // 【空间与布局说明】横幅整体占父宽 `0.92f` 留出两侧余白；中间卡片用 `.weight(1f)` 吃掉两侧装饰与间距外的全部横向空间，`wrapContentHeight()` 让高度随 4 行内容自动撑开。
    Row( // 横幅整体水平容器（左右装饰 + 中间卡片）
        modifier = Modifier
            .fillMaxWidth(0.92f) // 占父宽 92%，两侧留白
            .wrapContentHeight(), // 高度随内容自适应
        verticalAlignment = Alignment.CenterVertically, // 垂直居中
        horizontalArrangement = Arrangement.Center // 水平居中
    ) {
        BannerSideOrnament( // 左侧装饰
            palette = palette, modifier = Modifier.padding(end = padArrowEnd)
        )

        Box( // 中间朝向与卦象卡片容器
            modifier = Modifier
                .weight(1f) // 占据左右装饰之间的全部宽度
                .wrapContentHeight() // 高度按内容撑开
                .clip(RoundedCornerShape(dimenDp(R.dimen.dp_24))) // 24.dp 圆角裁剪
                .background(Brush.horizontalGradient(palette.bannerGradient)) // 水平渐变背景
                .border(
                    dimenDp(R.dimen.dp_1),
                    palette.goldMain.copy(alpha = 0.55f),
                    RoundedCornerShape(dimenDp(R.dimen.dp_24))
                ) // 金色圆角边框
                .padding(
                    vertical = dimenDp(R.dimen.dp_8), horizontal = padBannerH
                ), // 上下 8.dp、左右 padBannerH 内边距
            contentAlignment = Alignment.Center // 内部居中
        ) {
            Column( // 卡片内四行信息垂直排列
                modifier = Modifier.wrapContentHeight(), // 高度随子项自适应
                horizontalAlignment = Alignment.CenterHorizontally, // 水平居中
                verticalArrangement = Arrangement.spacedBy(dimenDp(R.dimen.dp_6)) // 各行间距 6.dp
            ) {
                Row( // 第一行：朝向名称 + 角度值
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text( // 朝向名称（如“北偏东”、“正北”）
                        text = parts.firstOrNull().orEmpty(),
                        color = palette.bannerPrimaryText,
                        fontSize = spDirName,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    val angleText = parts.getOrNull(1) // 角度部分（如“12°”）
                    if (!angleText.isNullOrEmpty()) { // 存在角度文本时紧跟显示
                        Spacer(modifier = Modifier.width(dimenDp(R.dimen.dp_6)))
                        Text(
                            text = angleText,
                            color = palette.dopamineActive,
                            fontSize = spDirAngle,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Text( // 第二行：坐向与当前山位偏转度
                    text = summary.sittingAndFacing,
                    color = palette.goldMain,
                    fontSize = spSub,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )

                // 【空间与布局说明】徽章用 `RoundedCornerShape(10.dp)` 裁剪后再加边框与 `9.dp x 2.dp` 内边距，内部 `MiniTrigramGlyph` 固定 `14.dp x 11.dp` 与卦名文字 `6.dp` 间距并排。
                Box( // 第三行：卦象、山位与五行胶囊徽章（多巴胺昼夜适配高亮）
                    modifier = Modifier
                        .clip(RoundedCornerShape(dimenDp(R.dimen.dp_10)))
                        .background(palette.dopamineBadgeBg)
                        .border(
                            0.8.dp,
                            palette.dopamineBadgeBorder,
                            RoundedCornerShape(dimenDp(R.dimen.dp_10))
                        )
                        .padding(
                            horizontal = dimenDp(R.dimen.dp_9), vertical = dimenDp(R.dimen.dp_2)
                        )
                ) {
                    Row( // 徽章内部：微型三爻 + 文字说明
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimenDp(R.dimen.dp_6))
                    ) {
                        MiniTrigramGlyph( // 绘制微型三爻
                            linesFromBottom = summary.linesFromBottom,
                            lineColor = palette.dopamineActive,
                            modifier = Modifier.size(
                                width = dimenDp(R.dimen.dp_14), height = dimenDp(R.dimen.dp_11)
                            )
                        )
                        Text( // 显示“XX卦 · XX山 · 五行属X”
                            text = "${summary.guaName} · ${summary.mountainName} · 五行属${summary.element}",
                            color = palette.dopamineActive,
                            fontSize = spBadge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Text( // 第四行：山卦五行对照或定盘校准状态
                    text = calibrationText,
                    color = fourthLineColor,
                    fontSize = spSub,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        BannerSideOrnament( // 右侧装饰
            palette = palette, modifier = Modifier.padding(start = padArrowStart)
        )
    }
}

/**
 * 2x3 环境数据网格
 */
@Composable // 2x3 环境指标卡片网格组件
private fun MetricsGridSection(
    data: CompassData, palette: SightlinePalette, modifier: Modifier = Modifier
) {
    val soundValueText = data.soundDb?.let { "%.1f".format(it) } ?: "--" // 格式化声音分贝数值，空时显示 "--"
    val soundLabel: String // 声音状态文案
    val soundRatio: Float? // 声音进度条比例（0.1..1.0，无数据或未授权时为 null）
    when { // 根据权限与分贝区间判定状态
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

    val magValueText = data.magneticField?.let { "%.1f".format(it) } ?: "--" // 格式化磁场强度（μT）
    val magLabel = when { // 判定磁场状态文案
        data.magneticField == null -> "--"
        data.magneticField < 25f -> "偏低"
        data.magneticField <= 65f -> "正常"
        else -> "偏高"
    }
    val magRatio = data.magneticField?.let { (it / 100f).coerceIn(0.1f, 1f) } // 计算磁场进度条比例

    val lightValueText = data.lightLux?.let { "${it.roundToInt()}" } ?: "--" // 格式化光照度（取整 lx）
    val lightLabel = when { // 判定光照状态文案
        data.lightLux == null -> "--"
        data.lightLux < 100f -> "较暗"
        data.lightLux < 500f -> "明亮"
        else -> "强光"
    }
    val lightRatio = data.lightLux?.let { (it / 600f).coerceIn(0.1f, 1f) } // 计算光照进度条比例

    val tiltValueText = data.tiltAngle?.let { "%.1f".format(it) } ?: "--" // 格式化倾斜角（°）
    val tiltLabel = when { // 判定设备水平/倾斜状态
        data.tiltAngle == null -> "--"
        data.tiltAngle <= 3f -> "水平良好"
        data.tiltAngle <= 10f -> "轻微倾斜"
        else -> "倾斜较大"
    }

    val altitudeValueText = data.altitudeMeters?.toString() ?: "--" // 格式化海拔高度（m）
    val altitudeLabel = if (data.altitudeMeters != null) "参考值" else "--" // 海拔状态标签

    val tempValueText = data.temperatureC?.let { "%.1f".format(it) } ?: "--" // 格式化温度（℃）
    val tempLabel = when { // 判定温度状态文案
        data.temperatureC == null -> "--"
        data.temperatureC < 38f -> "正常"
        else -> "偏热"
    }

    // 【空间与布局说明】用 `BoxWithConstraints` 读出网格可用宽度 `maxWidth`，减去 2 个 `spacing`（`8.dp * 2`）后除以 3 得到 `tileSize`，让 6 张卡片严格保持等宽等高的正方形并对齐 3 列。
    BoxWithConstraints(modifier = modifier) { // 根据网格总宽度均分出 3 列正方形卡片边长
        val spacing = dimenDp(R.dimen.dp_8) // 卡片之间水平与垂直间距
        val tileSize = (maxWidth - spacing * 2) / 3f // 单张正方形卡片边长

        Column( // 两行卡片垂直排列
            modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            Row( // 第一行：环境声音、磁场强度、环境光照
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                MetricTile( // 卡片 1：环境声音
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
                MetricTile( // 卡片 2：磁场强度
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
                MetricTile( // 卡片 3：环境光照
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

            Row( // 第二行：设备倾斜、海拔高度、设备温度
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                MetricTile( // 卡片 4：设备倾斜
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
                MetricTile( // 卡片 5：海拔高度
                    glyphType = MetricGlyphType.MOUNTAIN,
                    iconColor = palette.goldMain,
                    accentColor = palette.redPointer,
                    label = "海拔高度",
                    value = altitudeValueText,
                    unit = "m",
                    status = altitudeLabel,
                    statusColor = if (data.altitudeMeters != null) palette.goldMain else palette.inkSecondary,
                    hasBar = false,
                    palette = palette,
                    modifier = Modifier.size(tileSize)
                )
                MetricTile( // 卡片 6：设备温度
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
@Composable // 指标小图标绘制函数
private fun MetricGlyph(
    type: MetricGlyphType, tint: Color, accentColor: Color, modifier: Modifier = Modifier
) {
    // 【空间与布局说明】图标完全按自身画布 `w`（宽）和 `h`（高）的相对比例定位，所以传 `15.dp` 给外部 `modifier` 就能等比缩放到 `15.dp` 正方形区域。
    Canvas(modifier = modifier) { // 在图标尺寸画布上按类型绘制图形
        val w = size.width // 图标宽
        val h = size.height // 图标高
        val stroke = 1.8.dp.toPx() // 线条宽度

        when (type) { // 按枚举分支绘制六种图标
            MetricGlyphType.SOUND -> { // 喇叭 + 声波弧线
                drawRect( // 喇叭尾部矩形
                    color = tint,
                    topLeft = Offset(w * 0.15f, h * 0.38f),
                    size = Size(w * 0.2f, h * 0.24f)
                )
                val cone = Path().apply { // 喇叭锥形主体
                    moveTo(w * 0.35f, h * 0.38f)
                    lineTo(w * 0.56f, h * 0.20f)
                    lineTo(w * 0.56f, h * 0.80f)
                    lineTo(w * 0.35f, h * 0.62f)
                    close()
                }
                drawPath(cone, color = tint)
                drawArc( // 声波弧线
                    color = tint,
                    startAngle = -45f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(w * 0.45f, h * 0.25f),
                    size = Size(w * 0.35f, h * 0.50f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }

            MetricGlyphType.MAGNET -> { // U 形磁铁 + 两端红色磁极
                val armW = 3.2.dp.toPx() // 磁铁臂宽
                drawArc( // 磁铁主体弧线
                    color = tint,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.14f),
                    size = Size(w * 0.64f, h * 0.64f),
                    style = Stroke(width = armW, cap = StrokeCap.Butt)
                )
                drawArc( // 左侧磁极强调色
                    color = accentColor,
                    startAngle = 180f,
                    sweepAngle = 32f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.14f),
                    size = Size(w * 0.64f, h * 0.64f),
                    style = Stroke(width = armW, cap = StrokeCap.Butt)
                )
                drawArc( // 右侧磁极强调色
                    color = accentColor,
                    startAngle = -32f,
                    sweepAngle = 32f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.14f),
                    size = Size(w * 0.64f, h * 0.64f),
                    style = Stroke(width = armW, cap = StrokeCap.Butt)
                )
            }

            MetricGlyphType.SUN -> { // 太阳圆环 + 8 条光线
                val c = Offset(w * 0.5f, h * 0.5f) // 太阳中心
                drawCircle( // 太阳内圈
                    color = tint, radius = w * 0.22f, center = c, style = Stroke(width = stroke)
                )
                for (i in 0 until 8) { // 每隔 45° 画一条光线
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

            MetricGlyphType.TILT -> { // 水平仪外圈 + 中心气泡圆点
                val c = Offset(w * 0.5f, h * 0.5f) // 圆心
                drawCircle( // 外圈
                    color = tint, radius = w * 0.36f, center = c, style = Stroke(width = stroke)
                )
                drawCircle(color = tint, radius = w * 0.10f, center = c) // 中心实心点
            }

            MetricGlyphType.MOUNTAIN -> { // 双峰山峦轮廓
                val peak = Path().apply { // 构造山峰折线路径
                    moveTo(w * 0.10f, h * 0.80f)
                    lineTo(w * 0.42f, h * 0.26f)
                    lineTo(w * 0.62f, h * 0.58f)
                    lineTo(w * 0.72f, h * 0.42f)
                    lineTo(w * 0.92f, h * 0.80f)
                    close()
                }
                drawPath(peak, color = tint) // 填充山峰图形
            }

            MetricGlyphType.THERMO -> { // 温度计管身 + 底部液泡
                drawRoundRect( // 温度计玻璃管
                    color = tint,
                    topLeft = Offset(w * 0.38f, h * 0.15f),
                    size = Size(w * 0.24f, h * 0.52f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = Stroke(width = stroke)
                )
                drawCircle( // 底部温度液泡
                    color = tint, radius = w * 0.20f, center = Offset(w * 0.50f, h * 0.72f)
                )
            }
        }
    }
}

/**
 * 单个指标卡片组件
 */
@Composable // 单张环境指标卡片组件
private fun MetricTile(
    glyphType: MetricGlyphType, // 图标类型
    iconColor: Color, // 图标主色
    accentColor: Color, // 图标强调色
    label: String, // 指标名称
    value: String, // 指标数值文本
    unit: String, // 单位文本
    status: String, // 状态描述文本
    statusColor: Color, // 状态文字颜色
    hasBar: Boolean, // 是否显示底部 8 段分段条
    palette: SightlinePalette, // 当前调色板
    modifier: Modifier = Modifier, // 外部修饰符
    ratio: Float? = null, // 进度占比（0..1），为 null 时不点亮分段条
    barColor: Color = Color.Transparent // 分段条点亮颜色
) {
    val spLabel = dimenSp(R.dimen.sp_11) // 指标名大小
    val spValue = dimenSp(R.dimen.sp_20) // 主数值大小
    val spUnit = dimenSp(R.dimen.sp_11) // 单位大小
    val spStatus = dimenSp(R.dimen.sp_11) // 状态文案大小
    val padTileH = dimenDp(R.dimen.dp_9)  // 卡片左右内边距
    val padTileV = dimenDp(R.dimen.dp_8) // 卡片上下内边距

    val totalBars = 8 // 分段进度条总格数
    val litBars =
        ratio?.let { (it * totalBars).roundToInt().coerceIn(1, totalBars) } ?: 0 // 计算应点亮的格数

    // 【空间与布局说明】卡片用 `Arrangement.SpaceBetween` 在垂直方向均匀拉开顶部标题、中部数值、可选分段条与底部状态；字体均用 `sp` 随系统字号缩放。
    Column( // 卡片内部垂直排布：顶行图标+名称、中行数值+单位、可选分段条、底行状态
        modifier = modifier
            .clip(RoundedCornerShape(dimenDp(R.dimen.dp_14))) // 14.dp 圆角裁剪
            .background(palette.panelBg) // 卡片面板背景色
            .border(
                dimenDp(R.dimen.dp_1),
                palette.panelBorder,
                RoundedCornerShape(dimenDp(R.dimen.dp_14))
            ) // 卡片圆角边框
            .padding(horizontal = padTileH, vertical = padTileV), // 卡片内边距
        verticalArrangement = Arrangement.SpaceBetween // 垂直方向均匀撑开分布
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) { // 顶行：图标 + 指标名称
            MetricGlyph(
                type = glyphType,
                tint = iconColor,
                accentColor = accentColor,
                modifier = Modifier
                    .size(dimenDp(R.dimen.dp_15))
                    .align(Alignment.CenterVertically)
            )
            Spacer(modifier = Modifier.width(dimenDp(R.dimen.dp_4)))
            Text(
                text = label,
                color = palette.inkSecondary,
                fontSize = spLabel,
                maxLines = 1,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) { // 中行：主数值 + 单位
            Text(
                text = value,
                color = palette.inkPrimary,
                fontSize = spValue,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(dimenDp(R.dimen.dp_3)))
            Text(text = unit, color = palette.inkSecondary, fontSize = spUnit)
        }

        // 【空间与布局说明】8 段进度条每格设 `.weight(1f)` 等分卡片可用宽度，格间用 `spacedBy(3.dp)` 分隔，每格固定高 `4.dp`。
        if (hasBar) { // 若启用分段进度条则渲染 8 个水平小色块
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimenDp(R.dimen.dp_3))
            ) {
                repeat(totalBars) { index -> // 循环绘制 8 格
                    Box(
                        modifier = Modifier
                            .weight(1f) // 8 格等分卡片宽度
                            .height(dimenDp(R.dimen.dp_4)) // 每格高度 4.dp
                            .clip(RoundedCornerShape(dimenDp(R.dimen.dp_2))) // 轻微圆角
                            .background(if (index < litBars) barColor else palette.barTrack) // 已点亮用 barColor，其余用轨道色
                    )
                }
            }
        }

        Text( // 底行：右对齐状态说明
            text = status,
            color = statusColor,
            fontSize = spStatus,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview( // 预览 1：标准手机深色模式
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

@Preview( // 预览 2：标准手机浅色模式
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

@Preview( // 预览 3：小屏 + 大字体缩放（1.25x）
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