package com.zsp.today.module.sightline // 声明当前文件所属的包名

import android.Manifest // 导入系统权限常量类
import android.annotation.SuppressLint // 导入 lint 警告抑制注解
import android.content.BroadcastReceiver // 导入系统广播接收器基类
import android.content.Context // 导入 Android 上下文类，用于访问系统服务、资源和权限
import android.content.Intent // 导入意图类，用于承载广播或组件通信数据
import android.content.IntentFilter // 导入意图过滤器，用于指定接收哪类广播
import android.content.pm.PackageManager // 导入包管理器，用于判断权限是否已授予
import android.content.res.Configuration // 导入配置类，用于识别深浅色模式及屏幕配置变化
import android.hardware.GeomagneticField // 导入地磁模型类，可根据经纬度和海拔计算磁偏角
import android.hardware.Sensor // 导入传感器类型常量类
import android.hardware.SensorEvent // 导入单次传感器回调事件对象
import android.hardware.SensorEventListener // 导入传感器数据与精度变化监听接口
import android.hardware.SensorManager // 导入传感器管理器，用于获取与注册传感器
import android.location.Location // 导入位置对象类，包含经纬度、海拔等信息
import android.location.LocationListener // 导入位置更新回调接口
import android.location.LocationManager // 导入位置管理器，用于获取 GPS / 网络 / 融合定位
import android.media.AudioFormat // 导入音频格式常量（声道、采样位深等）
import android.media.AudioRecord // 导入底层音频采集类，用于实时读取麦克风 PCM 数据
import android.media.MediaRecorder // 导入音源常量（如麦克风 MIC）
import android.os.BatteryManager // 导入电池管理器，用于读取电池温度等电量信息
import android.os.Build // 导入 Android 系统版本常量类（SDK_INT）
import android.os.Bundle // 导入键值对数据包类
import android.os.CancellationSignal // 导入取消信号类，用于取消单次定位请求
import android.os.SystemClock // 导入系统时钟工具类，用于获取单调递增耗时时间
import android.view.Surface // 导入显示表面常量类（屏幕旋转方向 Surface.ROTATION_*）
import android.view.WindowManager // 导入窗口管理器，用于获取旧版屏幕旋转角度
import androidx.activity.compose.rememberLauncherForActivityResult // 导入 Compose 中发起权限/Activity 结果请求的 Hook
import androidx.activity.enableEdgeToEdge // 导入启用 Edge-to-Edge 全屏延伸的扩展函数
import androidx.activity.result.contract.ActivityResultContracts // 导入常见系统请求契约（单权限、多权限等）
import androidx.appcompat.app.AppCompatActivity // 导入 AppCompat 基类 Activity
import androidx.compose.foundation.background // 导入背景绘制修饰符
import androidx.compose.foundation.border // 导入边框绘制修饰符
import androidx.compose.foundation.clickable // 导入点击交互修饰符
import androidx.compose.foundation.isSystemInDarkTheme // 导入读取系统深浅色模式的 Hook
import androidx.compose.foundation.layout.Arrangement // 导入排列方式定义类（间距、对齐）
import androidx.compose.foundation.layout.Box // 导入层叠/定位容器 Composable
import androidx.compose.foundation.layout.Row // 导入水平排列容器 Composable
import androidx.compose.foundation.layout.fillMaxSize // 导入占满父容器最大宽高修饰符
import androidx.compose.foundation.layout.padding // 导入内/外边距修饰符
import androidx.compose.foundation.layout.systemBarsPadding // 导入避让系统状态栏与导航栏内边距修饰符
import androidx.compose.foundation.shape.RoundedCornerShape // 导入圆角矩形形状定义
import androidx.compose.material3.Text // 导入 Material 3 文本组件
import androidx.compose.runtime.Composable // 导入 Composable 函数注解
import androidx.compose.runtime.DisposableEffect // 导入带清理逻辑的副作用 Hook
import androidx.compose.runtime.LaunchedEffect // 导入随 key 启动协程的副作用 Hook
import androidx.compose.runtime.getValue // 导入 Compose 状态委托取值扩展（by）
import androidx.compose.runtime.mutableStateOf // 导入可观察状态创建函数
import androidx.compose.runtime.remember // 导入组合期记忆缓存函数
import androidx.compose.runtime.rememberUpdatedState // 导入保持最新值引用的副作用 Hook
import androidx.compose.runtime.setValue // 导入 Compose 状态委托赋值扩展（by）
import androidx.compose.ui.Alignment // 导入对齐方式常量
import androidx.compose.ui.Modifier // 导入 Compose 修饰符链基础接口
import androidx.compose.ui.draw.clip // 导入按形状裁剪修饰符
import androidx.compose.ui.graphics.Color // 导入 Compose 颜色类
import androidx.compose.ui.platform.ComposeView // 导入用于在传统 XML 布局中承载 Compose 的视图类
import androidx.compose.ui.platform.LocalContext // 导入获取当前 Compose 上下文的 CompositionLocal
import androidx.compose.ui.text.font.FontWeight // 导入字重枚举（Medium、SemiBold、Bold 等）
import androidx.compose.ui.tooling.preview.Preview // 导入 Android Studio 预览注解
import androidx.compose.ui.unit.dp // 导入 dp 单位扩展
import androidx.compose.ui.unit.sp // 导入 sp 单位扩展
import androidx.core.content.ContextCompat // 导入兼容层上下文工具，用于检查权限等
import androidx.core.view.WindowCompat // 导入窗口兼容工具，用于控制状态栏/导航栏外观
import androidx.lifecycle.Lifecycle // 导入生命周期状态枚举（如 ON_RESUME）
import androidx.lifecycle.LifecycleEventObserver // 导入生命周期事件观察者接口
import androidx.lifecycle.compose.LocalLifecycleOwner // 导入获取当前生命周期所有者的 CompositionLocal
import com.zsp.today.R // 导入当前模块资源 R 类
import com.zsp.today.module.sightline.model.CompassData
import com.zsp.today.module.sightline.model.normalizeAzimuthDeg
import com.zsp.today.module.sightline.screen.FengShuiScreen
import kotlinx.coroutines.Dispatchers // 导入协程调度器（Main、IO 等）
import kotlinx.coroutines.isActive // 导入协程是否仍处于活跃状态的扩展属性
import kotlinx.coroutines.withContext // 导入切换协程调度器执行挂起块的挂起函数
import kotlin.math.abs // 导入绝对值函数
import kotlin.math.hypot // 导入直角三角形斜边函数 sqrt(x^2 + y^2)
import kotlin.math.log10 // 导入以 10 为底的对数函数
import kotlin.math.round // 导入四舍五入取整函数
import kotlin.math.roundToInt // 导入浮点数四舍五入为 Int 的扩展函数
import kotlin.math.sqrt // 导入平方根函数

/**
 * @decs: 参象页
 * @author: 郑少鹏
 * @date: 2026/12/3 22:40
 * @version: v 1.0
 */
class SightlineActivity : AppCompatActivity() { // 参象页 Activity 入口
    override fun onCreate(savedInstanceState: Bundle?) { // Activity 创建生命周期回调
        super.onCreate(savedInstanceState) // 调用父类完成基础初始化
        // 开启边缘到边缘（Edge-to-Edge）显示，使内容可延伸到状态栏与导航栏区域
        enableEdgeToEdge() // 允许内容延伸至系统栏区域
        syncSystemBarAppearance() // 根据当前深浅色模式同步状态栏和导航栏图标颜色
        // 绑定 XML 布局文件，布局中包含用于承载 Compose 界面的 ComposeView（R.id.compose_view）
        setContentView(R.layout.activity_sightline) // 加载 Activity 对应的 XML 布局

        // 查找 XML 布局中的 ComposeView 实例
        val composeView =
            findViewById<ComposeView>(R.id.sightlineActivityCv) // 通过 ID 获取 ComposeView
        // 在 ComposeView 中设置并挂载 Compose UI 内容
        composeView.setContent { // 挂载 Compose 根节点
            // 默认关闭真北磁偏角补偿以贴近多数手机指南针的磁北读数，可随时点击开关切换
            var trueNorthEnabled by remember { mutableStateOf(false) } // 记住“真北补偿”开关状态，默认关闭
            // 订阅并获取实时变化的罗盘与环境传感器数据快照
            val compassData =
                rememberLiveCompassData(trueNorthEnabled = trueNorthEnabled) // 采集并订阅实时传感器数据
            SightlineContent( // 渲染参象页主体与右上角开关
                compassData = compassData, // 传入实时传感器快照
                trueNorthEnabled = trueNorthEnabled, // 传入当前真北补偿开关状态
                onToggleTrueNorth = { trueNorthEnabled = !trueNorthEnabled }) // 点击开关时反转布尔状态
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) { // 系统配置（如深浅色模式、旋转）变更时回调
        super.onConfigurationChanged(newConfig) // 调用父类处理配置变更
        syncSystemBarAppearance(newConfig) // 按新配置刷新系统栏图标明暗
    }

    private fun syncSystemBarAppearance(config: Configuration = resources.configuration) { // 同步系统状态栏与导航栏外观
        val isDark = // 判断当前是否处于深色模式
            (config.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES // 提取 uiMode 夜间掩码并比对
        val controller =
            WindowCompat.getInsetsController(window, window.decorView) // 获取窗口 Insets 控制器
        controller.isAppearanceLightStatusBars = !isDark // 浅色背景下使用深色状态栏图标，深色背景下反之
        controller.isAppearanceLightNavigationBars = !isDark // 同步导航栏图标深浅色外观
    }
}

@Composable // 参象页内容组合函数（抽离出来方便独立预览与复用）
private fun SightlineContent(
    compassData: CompassData, // 实时罗盘与环境数据
    trueNorthEnabled: Boolean, // 是否开启真北补偿
    onToggleTrueNorth: () -> Unit, // 切换真北补偿的回调
    modifier: Modifier = Modifier // 外部修饰符
) {
    // 【空间与布局说明】用 Box 做全屏层叠容器：`fillMaxSize()` 占满屏幕，底层放完整页面 `FengShuiScreen`，顶层通过 `align(Alignment.TopEnd)` 悬浮叠加右上角开关，互不挤占彼此的测量空间。
    Box(modifier = modifier.fillMaxSize()) { // 铺满全屏的层叠容器，用于叠加主界面与右上角开关
        // 渲染风水罗盘主界面，传入实时数据与点击设置 / 返回按钮时的回调（当前关闭 Activity）
        FengShuiScreen( // 渲染罗盘、朝向横幅与 2x3 环境卡片
            data = compassData // 传递最新传感器数据
        )
        // 【空间与布局说明】`systemBarsPadding()` 为状态栏留出安全区，`padding(top = 16.dp, end = 16.dp)` 额外拉开与屏幕顶边和右边距（`dp` 为密度无关像素，跨屏物理尺寸一致）。
        TrueNorthToggleChip( // 渲染右上角“真北补偿”开关胶囊
            enabled = trueNorthEnabled, // 绑定开关开启状态
            onToggle = onToggleTrueNorth, // 绑定点击切换回调
            modifier = Modifier // 设置开关定位与边距
                .align(Alignment.TopEnd) // 对齐到父容器右上角
                .systemBarsPadding() // 避让顶部状态栏等系统栏区域
                .padding(top = 16.dp, end = 16.dp) // 距离顶部与右侧各留 16.dp 边距
        )
    }
}

@Composable // “真北补偿”开关组件，复用参象页调色板根据深浅色模式切换配色与层次
private fun TrueNorthToggleChip(
    enabled: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier // 开关状态、点击回调与修饰符
) {
    val isDark = isSystemInDarkTheme() // 获取当前系统是否为深色主题
    val goldMain = if (isDark) Color(0xFFD6B26E) else Color(0xFF9A7228) // 复用调色板主金色
    val goldLight = if (isDark) Color(0xFFF0D396) else Color(0xFF6F4E14) // 复用调色板亮金色
    val panelBg = if (isDark) Color(0xCC0D232A) else Color(0xE8FFFDF9) // 复用调色板面板背景色
    val inkPrimary = if (isDark) Color(0xFFF3F6F7) else Color(0xFF152226) // 复用调色板主色文字

    val bgColor = when { // 根据深浅色及开关状态选择背景色
        isDark && enabled -> goldMain.copy(alpha = 0.24f) // 深色开启：半透明暖金底
        isDark && !enabled -> panelBg // 深色关闭：半透明深青底
        !isDark && enabled -> goldLight // 浅色开启：深古铜实底，增强对比度
        else -> Color(0xFFFFFCF5).copy(alpha = 0.92f) // 浅色关闭：高不透明度暖象牙白底
    }
    val borderColor = when { // 根据深浅色及开关状态选择边框色
        isDark && enabled -> goldLight // 深色开启：亮金描边
        isDark && !enabled -> goldMain.copy(alpha = 0.33f) // 深色关闭：柔和金描边
        !isDark && enabled -> Color(0xFF4A3309) // 浅色开启：深棕金描边
        else -> Color(0x99845E1C) // 浅色关闭：中深金描边
    }
    val textColor = when { // 根据深浅色及开关状态选择文字颜色
        isDark && enabled -> goldLight // 深色开启：亮金字
        isDark && !enabled -> Color(0xFFD7E3E7) // 深色关闭：浅青灰字
        !isDark && enabled -> Color(0xFFFFF8E7) // 浅色开启：暖白金字
        else -> inkPrimary // 浅色关闭：深墨字
    }

    // 【空间与布局说明】`Modifier` 自上而下生效：先 `clip` 裁出 `16.dp` 圆角，再填 `background`、画 `border`，最后用 `padding(horizontal = 10.dp, vertical = 5.dp)` 控制胶囊内部文字留白；`spacedBy(4.dp)` 控制内部元素间距。
    Row( // 水平胶囊容器
        modifier = modifier // 应用外部传入的位置与边距修饰符
            .clip(RoundedCornerShape(16.dp)) // 先按 16.dp 圆角裁剪
            .background(bgColor) // 填充计算后的背景色
            .border(1.dp, borderColor, RoundedCornerShape(16.dp)) // 绘制 1.dp 圆角边框
            .clickable(onClick = onToggle) // 绑定点击事件
            .padding(horizontal = 10.dp, vertical = 5.dp), // 设置胶囊内部左右/上下内边距
        verticalAlignment = Alignment.CenterVertically, // 子项垂直居中
        horizontalArrangement = Arrangement.spacedBy(4.dp) // 子项水平间距 4.dp
    ) {
        // 【空间与布局说明】`11.sp` 使用可缩放像素（随系统字体大小缩放），配合 `maxLines = 1` 与 `softWrap = false` 保证胶囊标签始终单行不折行。
        Text( // 开关文字标签
            text = if (enabled) "真北补偿：开" else "真北补偿：关", // 根据状态显示对应文案
            color = textColor, // 应用文字颜色
            fontSize = 11.sp, // 字号 11.sp
            fontWeight = if (enabled) FontWeight.SemiBold else FontWeight.Medium, // 开启时加粗强化层次
            maxLines = 1, // 限制单行显示
            softWrap = false // 禁止自动换行
        )
    }
}

/**
 * 兼容 Android 11（API 30）以下版本获取窗口旋转角度的辅助函数，将过期 API 封装在独立声明中避免行内注解警告。
 */
@Suppress("DEPRECATION") // 抑制旧版 WindowManager.defaultDisplay 过期警告
private fun Context.legacyDisplayRotation(): Int { // Context 扩展函数：获取旧版屏幕旋转常量
    return (getSystemService(Context.WINDOW_SERVICE) as? WindowManager)?.defaultDisplay?.rotation // 读取默认显示器的旋转角度
        ?: Surface.ROTATION_0 // 获取失败时兜底返回无旋转（0°）
}

/**
 * 在 Compose 组合树中采集并维护实时罗盘姿态与环境传感器数据的状态函数。
 * 返回的 [CompassData] 发生变更时，所有读取该状态的 Composable 会自动重组刷新。
 */
@SuppressLint("MissingPermission") // 位置与录音权限已在运行时动态检查/申请，此处抑制静态权限检查提示
@Composable // 采集并维护实时罗盘与环境传感器状态的 Composable 函数
private fun rememberLiveCompassData(trueNorthEnabled: Boolean = false): CompassData {
    // 获取当前 Compose 组合环境对应的 Android Context
    val context = LocalContext.current // 获取当前上下文
    val lifecycleOwner = LocalLifecycleOwner.current // 获取当前生命周期所有者
    val latestTrueNorthEnabled by rememberUpdatedState(trueNorthEnabled) // 持有最新的真北开关状态，供长期运行的传感器回调读取
    // 保存麦克风录音权限状态，初始根据当前 Context 检查 RECORD_AUDIO 是否已授权
    var hasAudioPermission by remember { // 记住录音权限是否已授权
        mutableStateOf( // 创建可变状态
            ContextCompat.checkSelfPermission( // 检查录音权限
                context, Manifest.permission.RECORD_AUDIO // 目标权限：RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED // 与已授权常量比较
        )
    }
    // 标记当前页面是否处于前台活跃状态，用于控制麦克风在后台时停止采集
    var isResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    // 保存罗盘与环境传感器数据状态，运行期未拿到有效读数前为 null；通过 copy(...) 更新会触发重组
    var data by remember { // 记住聚合后的罗盘与环境数据对象
        mutableStateOf( // 创建可变状态
            CompassData( // 初始化传感器数据快照（初始读数大多为 null，等待硬件上报）
                tiltAngle = null, // 初始倾斜角为空
                magneticField = null, // 初始磁场强度为空
                lightLux = null, // 初始光照度为空
                altitudeMeters = null, // 初始海拔为空
                temperatureC = null, // 初始温度为空
                soundDb = null, // 初始声音分贝为空
                hasAudioPermission = hasAudioPermission // 同步当前录音权限状态
            )
        )
    }
    // 标记是否已收到有效的环境温度传感器读数，收到后不再被电池温度覆盖
    var hasAmbientTemp by remember { mutableStateOf(false) } // 标记是否已有独立环境温度传感器数据
    val latestHasAmbientTemp by rememberUpdatedState(hasAmbientTemp) // 持有最新环境温度标记供广播接收器读取
    // 保存精确定位权限状态，用于获取真实海拔高度与经纬度磁偏角
    var hasFineLocationPermission by remember { // 记住精确定位权限状态
        mutableStateOf( // 创建可变状态
            ContextCompat.checkSelfPermission( // 检查精确定位权限
                context, Manifest.permission.ACCESS_FINE_LOCATION // 目标权限：ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED // 判断是否已授权
        )
    }
    // 保存粗略定位权限状态，作为定位海拔与磁偏角的兜底权限
    var hasCoarseLocationPermission by remember { // 记住粗略定位权限状态
        mutableStateOf( // 创建可变状态
            ContextCompat.checkSelfPermission( // 检查粗略定位权限
                context, Manifest.permission.ACCESS_COARSE_LOCATION // 目标权限：ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED // 判断是否已授权
        )
    }

    // 缓存最近一次有效定位坐标，用于精准计算真实地理位置磁偏角（避免误用赤道 0,0 坐标）
    var latestLocation by remember { mutableStateOf<Location?>(null) } // 缓存最新有效 Location 对象
    // 标记是否已获取到有效定位海拔，避免气压推算海拔在定位海拔可用时反复覆盖
    val hasLocationAltitudeState by rememberUpdatedState(latestLocation?.hasAltitude() == true) // 标记定位是否包含有效海拔
    // 通过 rememberUpdatedState 持有最新磁偏角，避免定位刷新导致传感器监听反复反注册/重注册而产生微晃
    val latestDeclinationDeg by rememberUpdatedState( // 根据最新位置与当前时间计算磁偏角（度）
        newValue = latestLocation?.let { loc -> // 若已有定位坐标则计算磁偏角，否则为 null
            GeomagneticField( // 构建地磁模型实例
                loc.latitude.toFloat(), // 纬度（度）
                loc.longitude.toFloat(), // 经度（度）
                if (loc.hasAltitude()) loc.altitude.toFloat() else (data.altitudeMeters // 海拔（米），优先用定位海拔，其次用已有海拔或 0
                    ?: 0).toFloat(), System.currentTimeMillis() // 当前时间戳（毫秒），用于地磁长期变化模型
            ).declination // 取出磁偏角（正值表示东偏，负值表示西偏）
        })

    // 注册运行时权限请求启动器，当用户处理授权弹窗后更新 hasAudioPermission 与音贝可用态
    val permissionLauncher = rememberLauncherForActivityResult( // 注册单权限请求启动器
        ActivityResultContracts.RequestPermission() // 使用单权限请求契约
    ) { granted -> // 权限弹窗返回回调
        hasAudioPermission = granted // 更新录音权限状态
        data = data.copy( // 同步更新 data 中的权限标记与声音分贝
            hasAudioPermission = granted,
            soundDb = if (granted) data.soundDb else null // 未授权时清空声音读数
        )
    }

    // 注册多权限请求启动器，申请定位权限以获取真实海拔高度与磁偏角
    val locationPermissionLauncher = rememberLauncherForActivityResult( // 注册多权限请求启动器
        ActivityResultContracts.RequestMultiplePermissions() // 使用多权限请求契约
    ) { permissions -> // 权限结果映射回调
        hasFineLocationPermission = // 更新精确定位权限状态
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true || ContextCompat.checkSelfPermission( // 优先看本次回调，再兜底查系统权限
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        hasCoarseLocationPermission = // 更新粗略定位权限状态
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true || ContextCompat.checkSelfPermission( // 优先看本次回调，再兜底查系统权限
                context, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
    }

    // 回到前台时同步权限状态，处理用户在系统设置中变更权限的情况
    DisposableEffect(lifecycleOwner, context) { // 随 lifecycleOwner 和 context 绑定生命周期观察
        val observer = LifecycleEventObserver { _, event -> // 创建生命周期事件观察者
            isResumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
            if (event == Lifecycle.Event.ON_RESUME) { // 仅在页面进入前台恢复交互时同步权限
                val audioGranted = ContextCompat.checkSelfPermission( // 重新检查录音权限
                    context, Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (audioGranted != hasAudioPermission || data.hasAudioPermission != audioGranted) { // 若状态有变化则同步
                    hasAudioPermission = audioGranted // 更新录音权限状态
                    data = data.copy( // 更新数据快照
                        hasAudioPermission = audioGranted,
                        soundDb = if (audioGranted) data.soundDb else null // 未授权时置空分贝值
                    )
                }

                val fineGranted = ContextCompat.checkSelfPermission( // 重新检查精确定位权限
                    context, Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (fineGranted != hasFineLocationPermission) { // 有变化则更新
                    hasFineLocationPermission = fineGranted
                }

                val coarseGranted = ContextCompat.checkSelfPermission( // 重新检查粗略定位权限
                    context, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (coarseGranted != hasCoarseLocationPermission) { // 有变化则更新
                    hasCoarseLocationPermission = coarseGranted
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer) // 注册生命周期观察者
        onDispose { // 离开组合或销毁时清理
            lifecycleOwner.lifecycle.removeObserver(observer) // 移除生命周期观察者，防止泄漏
        }
    }

    // 首次进入组合（key 为 Unit）时，若尚未获得录音权限则自动发起权限申请
    LaunchedEffect(Unit) { // 首次进入组合时执行一次启动副作用
        if (!hasAudioPermission) { // 若未获得录音权限
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) // 弹出录音权限申请框
        }
        if (!hasFineLocationPermission && !hasCoarseLocationPermission) { // 若两种定位权限均未获得
            locationPermissionLauncher.launch( // 同时申请精确定位与粗略定位权限
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // 监听电池温度广播，作为设备温度的实时来源（多数机型无独立环境温度传感器或读数恒定）
    DisposableEffect(context) { // 随 context 生命周期注册与注销电池广播
        val batteryReceiver = object : BroadcastReceiver() { // 创建广播接收器匿名内部类
            override fun onReceive(ctx: Context?, intent: Intent?) { // 收到广播时回调
                if (latestHasAmbientTemp) return // 若已有独立环境温度传感器数据，则不再用电池温度覆盖
                val rawTemp = intent?.getIntExtra(
                    BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE
                ) // 读取原始电池温度（单位通常为 0.1℃）
                    ?: Int.MIN_VALUE
                if (rawTemp != Int.MIN_VALUE && rawTemp > -1000) { // 过滤无效或异常负值
                    val tempC = round((rawTemp / 10f) * 10f) / 10f // 换算为 ℃ 并四舍五入保留一位小数
                    if (tempC != data.temperatureC) { // 数值变化时才更新状态，减少无效重组
                        data = data.copy(temperatureC = tempC)
                    }
                }
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED) // 创建电量变化广播过滤器
        val initialIntent =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13+ 需显式指定导出标志
                context.registerReceiver(
                    batteryReceiver, filter, Context.RECEIVER_NOT_EXPORTED
                ) // 注册为不对外导出的接收器
            } else { // Android 12 及以下版本调用旧版注册重载
                context.registerReceiver(batteryReceiver, filter)
            }
        initialIntent?.let { batteryReceiver.onReceive(context, it) } // 立即用粘性广播初始值刷新一次温度

        onDispose { // 组件销毁时注销广播
            runCatching { context.unregisterReceiver(batteryReceiver) } // 安全注销接收器，避免未注册抛异常
        }
    }

    // 监听位置与海拔变化，优先使用 GPS / 网络 / 融合定位得到的真实海拔与坐标
    DisposableEffect(
        context, hasFineLocationPermission, hasCoarseLocationPermission
    ) { // 权限或 context 变化时重设定位监听
        val hasLocationPerm =
            hasFineLocationPermission || hasCoarseLocationPermission // 是否具备任意一种定位权限
        val locationManager =
            context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager // 获取系统定位服务
        var locationListener: LocationListener? = null // 保存定位监听器引用以便销毁时移除
        val cancellationSignal = CancellationSignal() // 创建单次定位取消信号

        if (hasLocationPerm && locationManager != null) { // 有定位权限且定位服务可用时启动定位
            fun applyLocation(loc: Location?) { // 统一处理获取到的位置对象
                if (loc != null) { // 位置非空时缓存坐标
                    latestLocation = loc
                    if (loc.hasAltitude()) { // 若定位结果携带有效海拔
                        val altInt = loc.altitude.roundToInt().coerceAtLeast(0) // 四舍五入为米并限制不小于 0
                        if (altInt != data.altitudeMeters) { // 海拔变化时更新状态
                            data = data.copy(altitudeMeters = altInt)
                        }
                    }
                }
            }

            val providers = buildList { // 按可用性收集位置提供器（GPS、网络、Android 12+ 融合定位）
                if (hasFineLocationPermission && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) { // 精确定位且 GPS 已开启
                    add(LocationManager.GPS_PROVIDER)
                }
                if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) { // 网络定位已开启
                    add(LocationManager.NETWORK_PROVIDER)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && locationManager.isProviderEnabled( // Android 12+ 且融合定位已开启
                        LocationManager.FUSED_PROVIDER
                    )
                ) {
                    add(LocationManager.FUSED_PROVIDER)
                }
            }

            providers.forEach { provider -> // 遍历可用定位提供器
                applyLocation(runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()) // 先读取历史缓存位置快速出值
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) { // Android 11+ 支持主动请求单次当前位置
                    runCatching {
                        locationManager.getCurrentLocation( // 请求当前位置
                            provider,
                            cancellationSignal,
                            ContextCompat.getMainExecutor(context) // 传入取消信号与主线程执行器
                        ) { loc -> applyLocation(loc) } // 拿到位置后应用到状态
                    }
                }
            }

            val listener = object : LocationListener { // 创建持续位置更新监听器
                override fun onLocationChanged(location: Location) { // 位置发生变化时回调
                    applyLocation(location) // 更新坐标与海拔
                }

                @Deprecated("Deprecated in Android API", ReplaceWith("Unit")) // 兼容旧版回调签名
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

                override fun onProviderEnabled(provider: String) = Unit // 提供器启用回调
                override fun onProviderDisabled(provider: String) = Unit // 提供器禁用回调
            }
            locationListener = listener // 记录监听器引用

            providers.forEach { provider -> // 为各可用提供器注册周期性位置更新
                runCatching {
                    locationManager.requestLocationUpdates( // 请求位置更新
                        provider, 3000L, 1f, listener // 最小时间间隔 3000ms，最小位移变化 1 米
                    )
                }
            }
        }

        onDispose { // 副作用清理回调
            runCatching { cancellationSignal.cancel() } // 取消未完成的单次定位请求
            if (locationManager != null && locationListener != null) { // 若已注册持续监听
                runCatching { locationManager.removeUpdates(locationListener) } // 移除位置更新监听，释放定位资源
            }
        }
    }

    // 管理 Android 硬件传感器的注册与注销生命周期：仅随 context 变化重建，避免位置更新时重置滤波器导致晃动
    DisposableEffect(context) { // 传感器监听生命周期绑定到 context
        // 获取系统传感器服务
        val sensorManager =
            context.getSystemService(Context.SENSOR_SERVICE) as SensorManager // 获取 SensorManager 实例
        // 旋转矢量传感器（用于计算方位角与设备倾斜角）
        val rotationVector =
            sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) // 获取旋转矢量传感器
        // 磁场传感器（用于计算周围磁场强度，单位 μT）
        val magneticSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) // 获取三轴磁场传感器
        // 光线传感器（用于获取环境光照度，单位 lx）
        val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT) // 获取环境光传感器
        // 气压传感器（用于根据大气压推算参考海拔高度，单位 m）
        val pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE) // 获取气压传感器
        // 环境温度传感器（用于获取环境/设备温度，单位 ℃）
        val tempSensor =
            sensorManager.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE) // 获取环境温度传感器

        // 原始 3x3 旋转矩阵缓冲区，供 SensorManager.getRotationMatrixFromVector 写入
        val rawRotMatrix = FloatArray(9) // 9 个元素的 Float 数组表示 3x3 矩阵
        // 经屏幕方向重映射后的 3x3 旋转矩阵缓冲区，供 SensorManager.getOrientation 读取
        val remappedRotMatrix = FloatArray(9) // 重映射后的 3x3 旋转矩阵数组
        // 姿态欧拉角缓冲区：[0]=方位角(azimuth)，[1]=俯仰角(pitch)，[2]=横滚角(roll)，单位均为弧度
        val orientation = FloatArray(3) // 欧拉角输出缓冲区
        // 标记是否已收到有效三轴磁场传感器读数
        var hasMagSample = false // 初始未收到磁场样本
        // 按关键罗盘传感器分别记录精度健康状态，避免次要传感器精度抖动误判全局状态
        var rotationHealthy = true // 旋转矢量传感器精度健康标志
        var magneticHealthy = true // 磁场传感器精度健康标志
        // 标记方位角平滑滤波器是否已完成首次初始化
        var hasFilteredAzimuth = false // 初始未初始化平滑滤波器
        // 平滑后的方位角（0..360°），用于减轻传感器抖动
        var smoothedAzimuth = 0f // 滤波后的方位角
        // 静止锁定锚点角度，用于过滤静止状态下底噪引起的持续微晃
        var anchorAzimuth = 0f // 静止锚点角度
        // 记录上一次更新方位角/倾斜角的时间戳（毫秒），用于节流 UI 更新频率
        var lastUpdateMs = 0L // 上次 UI 更新时间戳
        // 标记当前设备是否至少注册成功了一个目标传感器
        var anyAvailable = false // 可用传感器标志

        // 获取当前窗口/屏幕旋转角度常量（Surface.ROTATION_0 / 90 / 180 / 270）
        fun currentDisplayRotation(): Int { // 兼容获取当前屏幕旋转状态
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) { // Android 11+ 直接从 context.display 读取
                context.display.rotation
            } else { // 旧版本调用兼容辅助函数
                context.legacyDisplayRotation()
            }
        }

        // 将任意角度归一化到 [0f, 360f) 区间
        fun normalizeDeg(deg: Float): Float = normalizeAzimuthDeg(deg) // 复用 Model 中的角度归一化函数

        // 计算两点间的最短有向角差（-180f..180f）
        fun shortestAngleDiff(fromDeg: Float, toDeg: Float): Float { // 处理跨 0°/360° 边界的有向角度差
            return ((toDeg - fromDeg + 540f) % 360f) - 180f
        }

        // 沿着最短圆弧路径对角度做指数平滑滤波，避免跨越 0°/360° 边界时发生跳变
        fun smoothAngle(prev: Float, target: Float, alpha: Float): Float { // 按步长系数 alpha 向目标角度推进
            val diff = shortestAngleDiff(prev, target) // 计算最短角差
            return normalizeDeg(prev + diff * alpha) // 叠加缩放后的差值并归一化到 0..360°
        }

        // 创建传感器事件监听器
        val listener = object : SensorEventListener { // 监听传感器读数变化
            // 当传感器数据发生变化时回调
            override fun onSensorChanged(event: SensorEvent) { // 传感器上报新数据时触发
                // 当前系统时间（毫秒）
                val now = System.currentTimeMillis() // 记录当前毫秒时间
                // 根据传感器类型分发处理原始数据
                when (event.sensor.type) { // 按传感器类型分支处理
                    Sensor.TYPE_ROTATION_VECTOR -> { // 处理旋转矢量传感器数据
                        // 将旋转矢量转换为原始 3x3 旋转矩阵
                        SensorManager.getRotationMatrixFromVector(
                            rawRotMatrix, event.values
                        ) // 写入 rawRotMatrix
                        // 根据当前屏幕旋转方向重映射旋转矩阵坐标轴，保证方位角与屏幕朝向一致
                        val (axisX, axisY) = when (currentDisplayRotation()) { // 根据旋转角度选择重映射轴
                            Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X // 横屏 90° 映射
                            Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y // 倒屏 180° 映射
                            Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X // 横屏 270° 映射
                            else -> SensorManager.AXIS_X to SensorManager.AXIS_Y // 默认竖屏映射
                        }
                        SensorManager.remapCoordinateSystem( // 执行坐标轴重映射
                            rawRotMatrix, axisX, axisY, remappedRotMatrix // 输出到 remappedRotMatrix
                        )
                        // 从重映射后的旋转矩阵计算设备的方位角、俯仰角和横滚角（弧度）
                        SensorManager.getOrientation(
                            remappedRotMatrix, orientation
                        ) // 算出 orientation[0..2]
                        // 将弧度方位角转换为归一化后的 0..360° 角度值（正北为 0°/360°）
                        var deg = normalizeDeg(
                            Math.toDegrees(orientation[0].toDouble()).toFloat()
                        ) // 弧度转角度并归一化
                        // 仅在开启真北补偿且已接收到磁场传感器读数与真实定位磁偏角时，叠加磁偏角修正
                        val decl = latestDeclinationDeg // 读取当前磁偏角
                        if (latestTrueNorthEnabled && decl != null && hasMagSample) { // 开关开启且具备磁偏角与磁场样本时叠加
                            deg = normalizeDeg(deg + decl) // 叠加磁偏角并归一化
                        }
                        // 对方位角执行自适应平滑与静止死区抑制：静止微噪不推进锚点，转动时按幅度平滑跟手
                        if (!hasFilteredAzimuth) { // 首次收到方位角时直接初始化
                            smoothedAzimuth = deg // 初始化平滑角度
                            anchorAzimuth = deg // 初始化静止锚点
                            hasFilteredAzimuth = true // 标记滤波器已就绪
                        } else { // 后续读数执行死区判断与平滑跟进
                            val anchorDelta =
                                abs(shortestAngleDiff(anchorAzimuth, deg)) // 当前角度与静止锚点的绝对差值
                            val stepDelta =
                                abs(shortestAngleDiff(smoothedAzimuth, deg)) // 当前角度与平滑角度的绝对差值
                            if (anchorDelta < 0.40f && stepDelta < 0.35f) { // 处于静止微噪区间
                                // 静止或极微弱底噪区间：保持锚点锁定，仅做极弱收敛防止长时间漂移
                                smoothedAzimuth =
                                    smoothAngle(smoothedAzimuth, anchorAzimuth, 0.04f) // 极弱向锚点收敛
                            } else { // 发生明显转动或偏离锚点
                                if (anchorDelta >= 0.40f) { // 超过阈值则更新静止锚点
                                    anchorAzimuth = deg
                                }
                                val alpha = when { // 根据单步角差选择平滑系数（越大越跟手，越小越稳）
                                    stepDelta > 25f -> 0.45f // 大幅快速转动
                                    stepDelta > 4f -> 0.24f // 中等幅度转动
                                    else -> 0.12f // 小幅微调转动
                                }
                                smoothedAzimuth =
                                    smoothAngle(smoothedAzimuth, deg, alpha) // 平滑更新方位角
                            }
                        }
                        // 俯仰角转换为角度
                        val pitch = Math.toDegrees(orientation[1].toDouble())
                            .toFloat() // orientation[1] 为俯仰角（弧度转度）
                        // 横滚角转换为角度
                        val roll = Math.toDegrees(orientation[2].toDouble())
                            .toFloat() // orientation[2] 为横滚角（弧度转度）
                        // 综合俯仰角与横滚角计算设备倾斜角，并限制在 0°..90° 范围内
                        val tilt = hypot(pitch, roll).coerceIn(0f, 90f) // 计算合成倾斜角并夹紧在 0..90°
                        val roundedTilt = round(tilt * 10f) / 10f // 四舍五入保留一位小数
                        // 节流控制：距离上次更新至少间隔约 16ms（约 60fps），兼顾丝滑度与重组开销
                        if (now - lastUpdateMs >= 16L) { // 控制刷新频率上限约 60Hz
                            val azChanged = // 方位角变化超过 0.25° 才视为有效变化
                                abs(shortestAngleDiff(data.azimuth, smoothedAzimuth)) >= 0.25f
                            val tiltChanged = // 首次获取倾斜角或倾斜角发生变化
                                data.tiltAngle == null || roundedTilt != data.tiltAngle
                            if (azChanged || tiltChanged) { // 任一角度有有效变化时更新状态
                                lastUpdateMs = now // 记录本次更新时间戳
                                data = data.copy( // 生成新的 CompassData 触发 UI 重组
                                    azimuth = smoothedAzimuth, tiltAngle = roundedTilt
                                )
                            }
                        }
                    }

                    Sensor.TYPE_MAGNETIC_FIELD -> { // 处理三轴磁场传感器数据
                        // 标记已收到有效三轴磁场数据
                        hasMagSample = true // 置为 true 表示磁场样本可用
                        // 计算三轴磁场分量（x, y, z）的模长（合磁场强度，单位 μT）并保留一位小数
                        val mag = sqrt( // 三轴平方和开方得到总磁场强度
                            event.values[0] * event.values[0] + event.values[1] * event.values[1] + event.values[2] * event.values[2]
                        )
                        val roundedMag = round(mag * 10f) / 10f // 保留一位小数
                        if (roundedMag != data.magneticField) { // 数值变化时更新状态
                            data = data.copy(magneticField = roundedMag)
                        }
                    }

                    Sensor.TYPE_LIGHT -> { // 处理环境光传感器数据
                        // 读取环境光照度（lx）并保留一位小数
                        val roundedLux =
                            round(event.values[0] * 10f) / 10f // event.values[0] 为光照度 lx
                        if (roundedLux != data.lightLux) { // 数值变化时更新状态
                            data = data.copy(lightLux = roundedLux)
                        }
                    }

                    Sensor.TYPE_PRESSURE -> { // 处理气压传感器数据
                        // 若尚未拿到定位海拔，则根据标准大气压与当前气压值推算参考海拔高度（m）
                        if (!hasLocationAltitudeState && event.values[0] > 0f) { // 无定位海拔且气压有效时推算
                            val alt = SensorManager.getAltitude( // 根据标准大气压与当前气压计算海拔（米）
                                SensorManager.PRESSURE_STANDARD_ATMOSPHERE, event.values[0]
                            )
                            val altInt = alt.roundToInt().coerceAtLeast(0) // 取整并保证不小于 0 米
                            if (altInt != data.altitudeMeters) { // 数值变化时更新状态
                                data = data.copy(altitudeMeters = altInt)
                            }
                        }
                    }

                    Sensor.TYPE_AMBIENT_TEMPERATURE -> { // 处理环境温度传感器数据
                        // 读取环境温度（℃）并保留一位小数，有效时覆盖电池温度
                        if (event.values[0] > -100f && event.values[0] < 120f) { // 过滤明显无效温度值
                            hasAmbientTemp = true // 标记已有环境温度传感器读数
                            val roundedTemp = round(event.values[0] * 10f) / 10f // 保留一位小数
                            if (roundedTemp != data.temperatureC) { // 数值变化时更新状态
                                data = data.copy(temperatureC = roundedTemp)
                            }
                        }
                    }
                }
            }

            // 当传感器精度状态发生变化时回调
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { // 传感器精度变化回调
                // 仅在关键罗盘传感器（旋转矢量、磁场）精度变化时更新健康状态，避免次要传感器抖动误报
                when (sensor?.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        rotationHealthy = accuracy != SensorManager.SENSOR_STATUS_UNRELIABLE
                    }

                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        magneticHealthy = accuracy != SensorManager.SENSOR_STATUS_UNRELIABLE
                    }

                    else -> return
                }
                val healthy = rotationHealthy && magneticHealthy // 关键罗盘传感器均可靠时视为正常
                if (healthy != data.sensorHealthy) { // 状态变化时更新 data
                    data = data.copy(sensorHealthy = healthy)
                }
            }
        }

        // 过滤掉当前设备不支持的 null 传感器，逐一注册监听（采样延迟使用 SENSOR_DELAY_GAME 提升指向跟手度）
        listOfNotNull( // 收集设备实际存在的传感器
            rotationVector, magneticSensor, lightSensor, pressureSensor, tempSensor
        ).forEach { sensor -> // 逐个注册监听器
            anyAvailable = true // 至少有一个传感器可用
            sensorManager.registerListener(
                listener, sensor, SensorManager.SENSOR_DELAY_GAME
            ) // 以游戏档采样率注册
        }
        // 若上述传感器均不可用，则将 sensorHealthy 置为 false
        if (!anyAvailable && data.sensorHealthy) { // 无可用传感器时标记不健康
            data = data.copy(sensorHealthy = false)
        }

        // 副作用清理回调：组件销毁或 context 变更时注销所有传感器监听，防止内存泄漏与后台耗电
        onDispose { // 组件销毁或 context 变更时清理
            sensorManager.unregisterListener(listener) // 注销传感器监听器
        }
    }

    // 监听 hasAudioPermission 与前台状态变化：仅在已授权且处于前台时采集麦克风分贝，退到后台及时停止释放
    LaunchedEffect(hasAudioPermission, isResumed) { // 录音权限或前台状态变化时启动或停止音频采集协程
        // 未授权或退居后台时不启动采集，避免后台持续占用麦克风与耗电
        if (!hasAudioPermission || !isResumed) { // 若未授权或不在前台
            if (!hasAudioPermission && data.soundDb != null) { // 未授权时清空分贝值
                data = data.copy(soundDb = null)
            }
            return@LaunchedEffect // 结束当前协程
        }
        // 切换到 IO 调度器执行阻塞式的音频读取与均方根（RMS）计算
        withContext(Dispatchers.IO) { // 切到后台 IO 线程读取音频帧
            // 采样率 16000Hz
            val sampleRate = 16000 // 每秒采样 16000 次
            // 计算满足硬件要求的最小音频缓冲区字节数（单声道、16位 PCM）
            val minBuf = AudioRecord.getMinBufferSize( // 查询最小缓冲区大小（字节）
                sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
            )
            // 若返回的缓冲区大小无效（<= 0），保持 soundDb 为 null（UI 展示 --）并退出
            if (minBuf <= 0) { // 硬件不支持该配置时安全退出
                withContext(Dispatchers.Main) { // 切回主线程更新状态
                    data = data.copy(soundDb = null)
                }
                return@withContext
            }

            // 初始化 AudioRecord 实例；若因权限等原因抛出 SecurityException 则保持 soundDb 为 null 并退出
            val recorder = try { // 尝试创建 AudioRecord 实例
                AudioRecord( // 构造音频录制器
                    MediaRecorder.AudioSource.MIC, // 音源为麦克风
                    sampleRate, // 采样率 16000Hz
                    AudioFormat.CHANNEL_IN_MONO, // 单声道输入
                    AudioFormat.ENCODING_PCM_16BIT, // 16 位 PCM 编码
                    minBuf * 2 // 缓冲区设为最小值的 2 倍以减少丢帧
                )
            } catch (_: SecurityException) { // 无权限或被系统拒绝时捕获异常
                withContext(Dispatchers.Main) { // 切回主线程清空分贝
                    data = data.copy(soundDb = null)
                }
                return@withContext
            }

            // 检查 AudioRecord 是否初始化成功，未成功则释放资源并保持 soundDb 为 null（UI 展示 --）
            if (recorder.state != AudioRecord.STATE_INITIALIZED) { // 检查初始化状态
                recorder.release() // 释放未就绪的录制器资源
                withContext(Dispatchers.Main) { // 切回主线程清空分贝
                    data = data.copy(soundDb = null)
                }
                return@withContext
            }

            // 声明 PCM 采样数据缓冲区
            val buf = ShortArray(minBuf) // 16 位 PCM 对应 Short 数组缓冲区
            var lastDbUpdateMs = 0L // 上次上报分贝的时间戳
            var lastReportedDb = Float.NaN // 上次上报的分贝值
            try { // 确保退出循环或发生异常时释放硬件资源
                // 开始麦克风录音采集
                recorder.startRecording() // 启动录音
                // 在协程处于活跃状态（LaunchedEffect 未被取消）时持续循环读取音频帧
                while (isActive) { // 协程取消后自动退出循环
                    // 从录音器读取采样数据，返回实际读取的样本数
                    val read = recorder.read(buf, 0, buf.size) // 阻塞读取 PCM 样本到 buf
                    if (read > 0) { // 成功读到样本时计算响度
                        // 计算采样平方和
                        var sumSq = 0.0 // 平方和累加器
                        for (i in 0 until read) { // 遍历有效样本
                            sumSq += buf[i].toDouble() * buf[i].toDouble() // 累加平方值
                        }
                        // 计算均方根（RMS），最小兜底为 1.0 避免 log10(0)
                        val rms = sqrt(sumSq / read).coerceAtLeast(1.0) // 计算 RMS 均方根振幅
                        // 基于 16 位有符号整型最大值 32768 计算相对分贝并做偏移映射，随后裁剪到 20..110 dB 区间
                        val db = (20.0 * log10(rms / 32768.0) + 90.0).coerceIn(
                            20.0, 110.0
                        ) // 换算并限幅到 20..110 dB
                        // 保留一位小数
                        val roundedDb = (round(db * 10.0) / 10.0).toFloat() // 四舍五入保留一位小数
                        val elapsedMs = SystemClock.elapsedRealtime() // 获取当前单调时间
                        val changedEnough = // 判断分贝变化是否达到 0.4 dB 阈值或首次上报
                            lastReportedDb.isNaN() || abs(roundedDb - lastReportedDb) >= 0.4f
                        // 对分贝变化做节流与阈值过滤，降低高频音频帧带来的主线程重组开销
                        if (changedEnough && elapsedMs - lastDbUpdateMs >= 150L) { // 至少间隔 150ms 更新一次 UI
                            lastDbUpdateMs = elapsedMs // 记录本次上报时间
                            lastReportedDb = roundedDb // 记录本次上报分贝
                            // 切回主线程更新 Compose 状态，驱动 UI 刷新声音分贝显示
                            withContext(Dispatchers.Main) { // Compose 状态更新需在主线程执行
                                data = data.copy(soundDb = roundedDb)
                            }
                        }
                    }
                }
            } finally { // 无论正常结束、协程取消还是异常抛出都会执行
                // 无论正常结束还是协程取消 / 异常退出，都安全停止并释放 AudioRecord 硬件资源
                runCatching { recorder.stop() } // 停止录音
                recorder.release() // 释放底层音频硬件占用
            }
        }
    }

    // 返回最新的罗盘与环境传感器数据快照
    return data // 返回 CompassData 状态对象
}

@Preview( // 预览配置 1：深色模式 + 真北补偿关闭
    name = "DarkOff", // 预览名称
    showBackground = true, // 显示背景
    uiMode = Configuration.UI_MODE_NIGHT_YES, // 指定为深色模式
    widthDp = 390, // 预览宽度 390dp
    heightDp = 844, // 预览高度 844dp
    showSystemUi = false // 不绘制系统状态栏/导航栏外壳
)
@Composable // 深色关闭状态预览函数
private fun SightlineActivityDarkOffPreview() {
    SightlineContent( // 渲染预览内容
        compassData = CompassData(azimuth = 12f), trueNorthEnabled = false, onToggleTrueNorth = {})
}

@Preview( // 预览配置 2：浅色模式 + 真北补偿开启
    name = "LightOn", // 预览名称
    showBackground = true, // 显示背景
    uiMode = Configuration.UI_MODE_NIGHT_NO, // 指定为浅色模式
    widthDp = 390, // 预览宽度 390dp
    heightDp = 844, // 预览高度 844dp
    showSystemUi = false // 不绘制系统状态栏/导航栏外壳
)
@Composable // 浅色开启状态预览函数
private fun SightlineActivityLightOnPreview() {
    SightlineContent( // 渲染预览内容
        compassData = CompassData(azimuth = 12f), trueNorthEnabled = true, onToggleTrueNorth = {})
}