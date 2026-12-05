package com.zsp.today.module.sightline

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.SystemClock
import android.view.Surface
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.zsp.today.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.log10
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * @decs: 参象页
 * @author: 郑少鹏
 * @date: 2026/12/3 22:40
 * @version: v 1.0
 */
class SightlineActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 开启边缘到边缘（Edge-to-Edge）显示，使内容可延伸到状态栏与导航栏区域
        enableEdgeToEdge()
        syncSystemBarAppearance()
        // 绑定 XML 布局文件，布局中包含用于承载 Compose 界面的 ComposeView（R.id.compose_view）
        setContentView(R.layout.activity_sightline)

        // 查找 XML 布局中的 ComposeView 实例
        val composeView = findViewById<ComposeView>(R.id.sightlineActivityCv)
        // 在 ComposeView 中设置并挂载 Compose UI 内容
        composeView.setContent {
            // 默认关闭真北磁偏角补偿以贴近多数手机指南针的磁北读数，可随时点击开关切换
            var trueNorthEnabled by remember { mutableStateOf(false) }
            // 订阅并获取实时变化的罗盘与环境传感器数据快照
            val compassData = rememberLiveCompassData(trueNorthEnabled = trueNorthEnabled)
            SightlineContent(
                compassData = compassData,
                trueNorthEnabled = trueNorthEnabled,
                onToggleTrueNorth = { trueNorthEnabled = !trueNorthEnabled })
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        syncSystemBarAppearance(newConfig)
    }

    private fun syncSystemBarAppearance(config: Configuration = resources.configuration) {
        val isDark =
            (config.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = !isDark
        controller.isAppearanceLightNavigationBars = !isDark
    }
}

@Composable
private fun SightlineContent(
    compassData: CompassData,
    trueNorthEnabled: Boolean,
    onToggleTrueNorth: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // 渲染风水罗盘主界面，传入实时数据与点击设置 / 返回按钮时的回调（当前关闭 Activity）
        FengShuiScreen(
            data = compassData
        )
        TrueNorthToggleChip(
            enabled = trueNorthEnabled,
            onToggle = onToggleTrueNorth,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .systemBarsPadding()
                .padding(top = 16.dp, end = 16.dp)
        )
    }
}

@Composable
private fun TrueNorthToggleChip(
    enabled: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier
) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val bgColor = when {
        isDark && enabled -> Color(0xFFD6B26E).copy(alpha = 0.24f)
        isDark && !enabled -> Color(0x990D232A)
        !isDark && enabled -> Color(0xFF6F4E14)
        else -> Color(0xFFFFFCF5).copy(alpha = 0.92f)
    }
    val borderColor = when {
        isDark && enabled -> Color(0xFFF0D396)
        isDark && !enabled -> Color(0x55D6B26E)
        !isDark && enabled -> Color(0xFF4A3309)
        else -> Color(0x99845E1C)
    }
    val textColor = when {
        isDark && enabled -> Color(0xFFF0D396)
        isDark && !enabled -> Color(0xFFD7E3E7)
        !isDark && enabled -> Color(0xFFFFF8E7)
        else -> Color(0xFF152226)
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = if (enabled) "真北补偿：开" else "真北补偿：关",
            color = textColor,
            fontSize = 11.sp,
            fontWeight = if (enabled) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * 兼容 Android 11（API 30）以下版本获取窗口旋转角度的辅助函数，将过期 API 封装在独立声明中避免行内注解警告。
 */
@Suppress("DEPRECATION")
private fun Context.legacyDisplayRotation(): Int {
    return (getSystemService(Context.WINDOW_SERVICE) as? WindowManager)?.defaultDisplay?.rotation
        ?: Surface.ROTATION_0
}

/**
 * 在 Compose 组合树中采集并维护实时罗盘姿态与环境传感器数据的状态函数。
 * 返回的 [CompassData] 发生变更时，所有读取该状态的 Composable 会自动重组刷新。
 */
@SuppressLint("MissingPermission")
@Composable
private fun rememberLiveCompassData(trueNorthEnabled: Boolean = false): CompassData {
    // 获取当前 Compose 组合环境对应的 Android Context
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestTrueNorthEnabled by rememberUpdatedState(trueNorthEnabled)
    // 保存麦克风录音权限状态，初始根据当前 Context 检查 RECORD_AUDIO 是否已授权
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    // 保存罗盘与环境传感器数据状态，运行期未拿到有效读数前为 null；通过 copy(...) 更新会触发重组
    var data by remember {
        mutableStateOf(
            CompassData(
                tiltAngle = null,
                magneticField = null,
                lightLux = null,
                altitudeMeters = null,
                temperatureC = null,
                soundDb = null,
                hasAudioPermission = hasAudioPermission
            )
        )
    }
    // 标记是否已收到有效的环境温度传感器读数，收到后不再被电池温度覆盖
    var hasAmbientTemp by remember { mutableStateOf(false) }
    val latestHasAmbientTemp by rememberUpdatedState(hasAmbientTemp)
    // 保存精确定位权限状态，用于获取真实海拔高度与经纬度磁偏角
    var hasFineLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    // 保存粗略定位权限状态，作为定位海拔与磁偏角的兜底权限
    var hasCoarseLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // 缓存最近一次有效定位坐标，用于精准计算真实地理位置磁偏角（避免误用赤道 0,0 坐标）
    var latestLocation by remember { mutableStateOf<Location?>(null) }
    // 标记是否已获取到有效定位海拔，避免气压推算海拔在定位海拔可用时反复覆盖
    val hasLocationAltitudeState by rememberUpdatedState(latestLocation?.hasAltitude() == true)
    // 通过 rememberUpdatedState 持有最新磁偏角，避免定位刷新导致传感器监听反复反注册/重注册而产生微晃
    val latestDeclinationDeg by rememberUpdatedState(
        newValue = latestLocation?.let { loc ->
            GeomagneticField(
                loc.latitude.toFloat(),
                loc.longitude.toFloat(),
                if (loc.hasAltitude()) loc.altitude.toFloat() else (data.altitudeMeters
                    ?: 0).toFloat(),
                System.currentTimeMillis()
            ).declination
        })

    // 注册运行时权限请求启动器，当用户处理授权弹窗后更新 hasAudioPermission 与音贝可用态
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        data = data.copy(
            hasAudioPermission = granted, soundDb = if (granted) data.soundDb else null
        )
    }

    // 注册多权限请求启动器，申请定位权限以获取真实海拔高度与磁偏角
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasFineLocationPermission =
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true || ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        hasCoarseLocationPermission =
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true || ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
    }

    // 回到前台时同步权限状态，处理用户在系统设置中变更权限的情况
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val audioGranted = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (audioGranted != hasAudioPermission || data.hasAudioPermission != audioGranted) {
                    hasAudioPermission = audioGranted
                    data = data.copy(
                        hasAudioPermission = audioGranted,
                        soundDb = if (audioGranted) data.soundDb else null
                    )
                }

                val fineGranted = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (fineGranted != hasFineLocationPermission) {
                    hasFineLocationPermission = fineGranted
                }

                val coarseGranted = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (coarseGranted != hasCoarseLocationPermission) {
                    hasCoarseLocationPermission = coarseGranted
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // 首次进入组合（key 为 Unit）时，若尚未获得录音权限则自动发起权限申请
    LaunchedEffect(Unit) {
        if (!hasAudioPermission) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
        if (!hasFineLocationPermission && !hasCoarseLocationPermission) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // 监听电池温度广播，作为设备温度的实时来源（多数机型无独立环境温度传感器或读数恒定）
    DisposableEffect(context) {
        val batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (latestHasAmbientTemp) return
                val rawTemp = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
                    ?: Int.MIN_VALUE
                if (rawTemp != Int.MIN_VALUE && rawTemp > -1000) {
                    val tempC = round((rawTemp / 10f) * 10f) / 10f
                    if (tempC != data.temperatureC) {
                        data = data.copy(temperatureC = tempC)
                    }
                }
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val initialIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(batteryReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(batteryReceiver, filter)
        }
        initialIntent?.let { batteryReceiver.onReceive(context, it) }

        onDispose {
            runCatching { context.unregisterReceiver(batteryReceiver) }
        }
    }

    // 监听位置与海拔变化，优先使用 GPS / 网络 / 融合定位得到的真实海拔与坐标
    DisposableEffect(context, hasFineLocationPermission, hasCoarseLocationPermission) {
        val hasLocationPerm = hasFineLocationPermission || hasCoarseLocationPermission
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        var locationListener: LocationListener? = null
        val cancellationSignal = CancellationSignal()

        if (hasLocationPerm && locationManager != null) {
            fun applyLocation(loc: Location?) {
                if (loc != null) {
                    latestLocation = loc
                    if (loc.hasAltitude()) {
                        val altInt = loc.altitude.roundToInt().coerceAtLeast(0)
                        if (altInt != data.altitudeMeters) {
                            data = data.copy(altitudeMeters = altInt)
                        }
                    }
                }
            }

            val providers = buildList {
                if (hasFineLocationPermission && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    add(LocationManager.GPS_PROVIDER)
                }
                if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    add(LocationManager.NETWORK_PROVIDER)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && locationManager.isProviderEnabled(
                        LocationManager.FUSED_PROVIDER
                    )
                ) {
                    add(LocationManager.FUSED_PROVIDER)
                }
            }

            providers.forEach { provider ->
                applyLocation(runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    runCatching {
                        locationManager.getCurrentLocation(
                            provider, cancellationSignal, ContextCompat.getMainExecutor(context)
                        ) { loc -> applyLocation(loc) }
                    }
                }
            }

            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    applyLocation(location)
                }

                @Deprecated("Deprecated in Android API", ReplaceWith("Unit"))
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) = Unit
            }
            locationListener = listener

            providers.forEach { provider ->
                runCatching {
                    locationManager.requestLocationUpdates(
                        provider, 3000L, 1f, listener
                    )
                }
            }
        }

        onDispose {
            runCatching { cancellationSignal.cancel() }
            if (locationManager != null && locationListener != null) {
                runCatching { locationManager.removeUpdates(locationListener) }
            }
        }
    }

    // 管理 Android 硬件传感器的注册与注销生命周期：仅随 context 变化重建，避免位置更新时重置滤波器导致晃动
    DisposableEffect(context) {
        // 获取系统传感器服务
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        // 旋转矢量传感器（用于计算方位角与设备倾斜角）
        val rotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        // 磁场传感器（用于计算周围磁场强度，单位 μT）
        val magneticSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        // 光线传感器（用于获取环境光照度，单位 lx）
        val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        // 气压传感器（用于根据大气压推算参考海拔高度，单位 m）
        val pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE)
        // 环境温度传感器（用于获取环境/设备温度，单位 ℃）
        val tempSensor = sensorManager.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE)

        // 原始 3x3 旋转矩阵缓冲区，供 SensorManager.getRotationMatrixFromVector 写入
        val rawRotMatrix = FloatArray(9)
        // 经屏幕方向重映射后的 3x3 旋转矩阵缓冲区，供 SensorManager.getOrientation 读取
        val remappedRotMatrix = FloatArray(9)
        // 姿态欧拉角缓冲区：[0]=方位角(azimuth)，[1]=俯仰角(pitch)，[2]=横滚角(roll)，单位均为弧度
        val orientation = FloatArray(3)
        // 标记是否已收到有效三轴磁场传感器读数
        var hasMagSample = false
        // 标记方位角平滑滤波器是否已完成首次初始化
        var hasFilteredAzimuth = false
        // 平滑后的方位角（0..360°），用于减轻传感器抖动
        var smoothedAzimuth = 0f
        // 静止锁定锚点角度，用于过滤静止状态下底噪引起的持续微晃
        var anchorAzimuth = 0f
        // 记录上一次更新方位角/倾斜角的时间戳（毫秒），用于节流 UI 更新频率
        var lastUpdateMs = 0L
        // 标记当前设备是否至少注册成功了一个目标传感器
        var anyAvailable = false

        // 获取当前窗口/屏幕旋转角度常量（Surface.ROTATION_0 / 90 / 180 / 270）
        fun currentDisplayRotation(): Int {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.display.rotation
            } else {
                context.legacyDisplayRotation()
            }
        }

        // 将任意角度归一化到 [0f, 360f) 区间
        fun normalizeDeg(deg: Float): Float = normalizeAzimuthDeg(deg)

        // 计算两点间的最短有向角差（-180f..180f）
        fun shortestAngleDiff(fromDeg: Float, toDeg: Float): Float {
            return ((toDeg - fromDeg + 540f) % 360f) - 180f
        }

        // 沿着最短圆弧路径对角度做指数平滑滤波，避免跨越 0°/360° 边界时发生跳变
        fun smoothAngle(prev: Float, target: Float, alpha: Float): Float {
            val diff = shortestAngleDiff(prev, target)
            return normalizeDeg(prev + diff * alpha)
        }

        // 创建传感器事件监听器
        val listener = object : SensorEventListener {
            // 当传感器数据发生变化时回调
            override fun onSensorChanged(event: SensorEvent) {
                // 当前系统时间（毫秒）
                val now = System.currentTimeMillis()
                // 根据传感器类型分发处理原始数据
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        // 将旋转矢量转换为原始 3x3 旋转矩阵
                        SensorManager.getRotationMatrixFromVector(rawRotMatrix, event.values)
                        // 根据当前屏幕旋转方向重映射旋转矩阵坐标轴，保证方位角与屏幕朝向一致
                        val (axisX, axisY) = when (currentDisplayRotation()) {
                            Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                            Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                            Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                            else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                        }
                        SensorManager.remapCoordinateSystem(
                            rawRotMatrix, axisX, axisY, remappedRotMatrix
                        )
                        // 从重映射后的旋转矩阵计算设备的方位角、俯仰角和横滚角（弧度）
                        SensorManager.getOrientation(remappedRotMatrix, orientation)
                        // 将弧度方位角转换为归一化后的 0..360° 角度值（正北为 0°/360°）
                        var deg = normalizeDeg(Math.toDegrees(orientation[0].toDouble()).toFloat())
                        // 仅在开启真北补偿且已接收到磁场传感器读数与真实定位磁偏角时，叠加磁偏角修正
                        val decl = latestDeclinationDeg
                        if (latestTrueNorthEnabled && decl != null && hasMagSample) {
                            deg = normalizeDeg(deg + decl)
                        }
                        // 对方位角执行自适应平滑与静止死区抑制：静止微噪不推进锚点，转动时按幅度平滑跟手
                        if (!hasFilteredAzimuth) {
                            smoothedAzimuth = deg
                            anchorAzimuth = deg
                            hasFilteredAzimuth = true
                        } else {
                            val anchorDelta = abs(shortestAngleDiff(anchorAzimuth, deg))
                            val stepDelta = abs(shortestAngleDiff(smoothedAzimuth, deg))
                            if (anchorDelta < 0.40f && stepDelta < 0.35f) {
                                // 静止或极微弱底噪区间：保持锚点锁定，仅做极弱收敛防止长时间漂移
                                smoothedAzimuth = smoothAngle(smoothedAzimuth, anchorAzimuth, 0.04f)
                            } else {
                                if (anchorDelta >= 0.40f) {
                                    anchorAzimuth = deg
                                }
                                val alpha = when {
                                    stepDelta > 25f -> 0.45f
                                    stepDelta > 4f -> 0.24f
                                    else -> 0.12f
                                }
                                smoothedAzimuth = smoothAngle(smoothedAzimuth, deg, alpha)
                            }
                        }
                        // 俯仰角转换为角度
                        val pitch = Math.toDegrees(orientation[1].toDouble()).toFloat()
                        // 横滚角转换为角度
                        val roll = Math.toDegrees(orientation[2].toDouble()).toFloat()
                        // 综合俯仰角与横滚角计算设备倾斜角，并限制在 0°..90° 范围内
                        val tilt = hypot(pitch, roll).coerceIn(0f, 90f)
                        val roundedTilt = round(tilt * 10f) / 10f
                        // 节流控制：距离上次更新至少间隔约 16ms（约 60fps），兼顾丝滑度与重组开销
                        if (now - lastUpdateMs >= 16L) {
                            val azChanged =
                                abs(shortestAngleDiff(data.azimuth, smoothedAzimuth)) >= 0.25f
                            val tiltChanged =
                                data.tiltAngle == null || roundedTilt != data.tiltAngle
                            if (azChanged || tiltChanged) {
                                lastUpdateMs = now
                                data = data.copy(
                                    azimuth = smoothedAzimuth, tiltAngle = roundedTilt
                                )
                            }
                        }
                    }

                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        // 标记已收到有效三轴磁场数据
                        hasMagSample = true
                        // 计算三轴磁场分量（x, y, z）的模长（合磁场强度，单位 μT）并保留一位小数
                        val mag = sqrt(
                            event.values[0] * event.values[0] + event.values[1] * event.values[1] + event.values[2] * event.values[2]
                        )
                        val roundedMag = round(mag * 10f) / 10f
                        if (roundedMag != data.magneticField) {
                            data = data.copy(magneticField = roundedMag)
                        }
                    }

                    Sensor.TYPE_LIGHT -> {
                        // 读取环境光照度（lx）并保留一位小数
                        val roundedLux = round(event.values[0] * 10f) / 10f
                        if (roundedLux != data.lightLux) {
                            data = data.copy(lightLux = roundedLux)
                        }
                    }

                    Sensor.TYPE_PRESSURE -> {
                        // 若尚未拿到定位海拔，则根据标准大气压与当前气压值推算参考海拔高度（m）
                        if (!hasLocationAltitudeState && event.values[0] > 0f) {
                            val alt = SensorManager.getAltitude(
                                SensorManager.PRESSURE_STANDARD_ATMOSPHERE, event.values[0]
                            )
                            val altInt = alt.roundToInt().coerceAtLeast(0)
                            if (altInt != data.altitudeMeters) {
                                data = data.copy(altitudeMeters = altInt)
                            }
                        }
                    }

                    Sensor.TYPE_AMBIENT_TEMPERATURE -> {
                        // 读取环境温度（℃）并保留一位小数，有效时覆盖电池温度
                        if (event.values[0] > -100f && event.values[0] < 120f) {
                            hasAmbientTemp = true
                            val roundedTemp = round(event.values[0] * 10f) / 10f
                            if (roundedTemp != data.temperatureC) {
                                data = data.copy(temperatureC = roundedTemp)
                            }
                        }
                    }
                }
            }

            // 当传感器精度状态发生变化时回调
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // 只要精度不是 SENSOR_STATUS_UNRELIABLE，即视为传感器状态正常
                val healthy = accuracy != SensorManager.SENSOR_STATUS_UNRELIABLE
                if (healthy != data.sensorHealthy) {
                    data = data.copy(sensorHealthy = healthy)
                }
            }
        }

        // 过滤掉当前设备不支持的 null 传感器，逐一注册监听（采样延迟使用 SENSOR_DELAY_GAME 提升指向跟手度）
        listOfNotNull(
            rotationVector, magneticSensor, lightSensor, pressureSensor, tempSensor
        ).forEach { sensor ->
            anyAvailable = true
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
        // 若上述传感器均不可用，则将 sensorHealthy 置为 false
        if (!anyAvailable && data.sensorHealthy) {
            data = data.copy(sensorHealthy = false)
        }

        // 副作用清理回调：组件销毁或 context 变更时注销所有传感器监听，防止内存泄漏与后台耗电
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    // 监听 hasAudioPermission 变化：一旦获得录音权限，启动协程采集麦克风音频并计算环境分贝（dB）
    LaunchedEffect(hasAudioPermission) {
        // 未授权时不启动采集，并确保声音数值为空以便展示“未授权”
        if (!hasAudioPermission) {
            if (data.soundDb != null) {
                data = data.copy(soundDb = null)
            }
            return@LaunchedEffect
        }
        // 切换到 IO 调度器执行阻塞式的音频读取与均方根（RMS）计算
        withContext(Dispatchers.IO) {
            // 采样率 16000Hz
            val sampleRate = 16000
            // 计算满足硬件要求的最小音频缓冲区字节数（单声道、16位 PCM）
            val minBuf = AudioRecord.getMinBufferSize(
                sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
            )
            // 若返回的缓冲区大小无效（<= 0），保持 soundDb 为 null（UI 展示 --）并退出
            if (minBuf <= 0) {
                withContext(Dispatchers.Main) {
                    data = data.copy(soundDb = null)
                }
                return@withContext
            }

            // 初始化 AudioRecord 实例；若因权限等原因抛出 SecurityException 则保持 soundDb 为 null 并退出
            val recorder = try {
                AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuf * 2
                )
            } catch (_: SecurityException) {
                withContext(Dispatchers.Main) {
                    data = data.copy(soundDb = null)
                }
                return@withContext
            }

            // 检查 AudioRecord 是否初始化成功，未成功则释放资源并保持 soundDb 为 null（UI 展示 --）
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                recorder.release()
                withContext(Dispatchers.Main) {
                    data = data.copy(soundDb = null)
                }
                return@withContext
            }

            // 声明 PCM 采样数据缓冲区
            val buf = ShortArray(minBuf)
            var lastDbUpdateMs = 0L
            var lastReportedDb = Float.NaN
            try {
                // 开始麦克风录音采集
                recorder.startRecording()
                // 在协程处于活跃状态（LaunchedEffect 未被取消）时持续循环读取音频帧
                while (isActive) {
                    // 从录音器读取采样数据，返回实际读取的样本数
                    val read = recorder.read(buf, 0, buf.size)
                    if (read > 0) {
                        // 计算采样平方和
                        var sumSq = 0.0
                        for (i in 0 until read) {
                            sumSq += buf[i].toDouble() * buf[i].toDouble()
                        }
                        // 计算均方根（RMS），最小兜底为 1.0 避免 log10(0)
                        val rms = sqrt(sumSq / read).coerceAtLeast(1.0)
                        // 基于 16 位有符号整型最大值 32768 计算相对分贝并做偏移映射，随后裁剪到 20..110 dB 区间
                        val db = (20.0 * log10(rms / 32768.0) + 90.0).coerceIn(20.0, 110.0)
                        // 保留一位小数
                        val roundedDb = (round(db * 10.0) / 10.0).toFloat()
                        val elapsedMs = SystemClock.elapsedRealtime()
                        val changedEnough =
                            lastReportedDb.isNaN() || abs(roundedDb - lastReportedDb) >= 0.4f
                        // 对分贝变化做节流与阈值过滤，降低高频音频帧带来的主线程重组开销
                        if (changedEnough && elapsedMs - lastDbUpdateMs >= 150L) {
                            lastDbUpdateMs = elapsedMs
                            lastReportedDb = roundedDb
                            // 切回主线程更新 Compose 状态，驱动 UI 刷新声音分贝显示
                            withContext(Dispatchers.Main) {
                                data = data.copy(soundDb = roundedDb)
                            }
                        }
                    }
                }
            } finally {
                // 无论正常结束还是协程取消 / 异常退出，都安全停止并释放 AudioRecord 硬件资源
                runCatching { recorder.stop() }
                recorder.release()
            }
        }
    }

    // 返回最新的罗盘与环境传感器数据快照
    return data
}

@Preview(
    name = "DarkOff",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 390,
    heightDp = 844,
    showSystemUi = false
)
@Composable
private fun SightlineActivityDarkOffPreview() {
    SightlineContent(
        compassData = CompassData(azimuth = 12f), trueNorthEnabled = false, onToggleTrueNorth = {})
}

@Preview(
    name = "LightOn",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    widthDp = 390,
    heightDp = 844,
    showSystemUi = false
)
@Composable
private fun SightlineActivityLightOnPreview() {
    SightlineContent(
        compassData = CompassData(azimuth = 12f), trueNorthEnabled = true, onToggleTrueNorth = {})
}