package widget.location.kit;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.zsp.core.R;

import java.util.List;
import java.util.Locale;

import util.mmkv.MmkvKit;
import widget.location.listener.LocationKitListener;
import widget.location.value.LocationConstant;
import widget.toast.ToastKt;

/**
 * Created on 2019/4/24.
 *
 * @author 郑少鹏
 * @desc 定位配套原件
 */
public class LocationKit {
    /**
     * 定位管理器
     */
    private LocationManager locationManager;
    /**
     * 定位监听
     */
    private LocationListener locationListener;
    /**
     * 上次已分发的位置
     * <p>
     * 用于多 Provider 回调时避免重复分发相同坐标
     */
    private Location lastDispatchedLocation;

    public static LocationKit getInstance() {
        return InstanceHolder.INSTANCE;
    }

    /**
     * 执行
     *
     * @param appCompatActivity   活动
     * @param locationKitListener 定位配套原件监听
     */
    public void execute(AppCompatActivity appCompatActivity, LocationKitListener locationKitListener) {
        startLocation(appCompatActivity, locationKitListener);
    }

    /**
     * 开始定位
     *
     * @param appCompatActivity   活动
     * @param locationKitListener 定位配套原件监听
     */
    private void startLocation(@NonNull AppCompatActivity appCompatActivity, LocationKitListener locationKitListener) {
        // 先移除可能存在的旧监听
        // 避免重复注册
        removeUpdates();
        lastDispatchedLocation = null;
        Context appContext = appCompatActivity.getApplicationContext();
        locationManager = (LocationManager) appContext.getSystemService(Context.LOCATION_SERVICE);
        if (null == locationManager) {
            return;
        }
        // 是否允许 GPS 定位
        boolean areGPSEnabled = isProviderEnabledSafe(LocationManager.GPS_PROVIDER);
        // 是否允许网络定位
        boolean areNetworkEnabled = isProviderEnabledSafe(LocationManager.NETWORK_PROVIDER);
        // 是否允许被动定位
        boolean arePassiveEnabled = isProviderEnabledSafe(LocationManager.PASSIVE_PROVIDER);
        if (!areGPSEnabled && !areNetworkEnabled && !arePassiveEnabled) {
            ToastKt.showToast(R.string.needTurnOnLocationServices);
            return;
        }
        // 权限在前面已申请
        // 此处因不设置报错
        if (ActivityCompat.checkSelfPermission(appCompatActivity, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(appCompatActivity, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                dispatchLocation(location, locationKitListener);
            }

            @Override
            @SuppressWarnings("deprecation")
            public void onStatusChanged(String provider, int status, Bundle extras) {
                // 兼容旧版系统回调
                // 避免部分机型实现差异引发异常
            }

            @Override
            public void onProviderEnabled(@NonNull String provider) {
                // 定位提供方启用
            }

            @Override
            public void onProviderDisabled(@NonNull String provider) {
                // 定位提供方禁用
            }
        };
        // 先尝试从已启用的 Provider 获取最近一次已知位置作为快速兜底
        // 提高无 GMS 或弱信号场景下命中率
        Location bestLastKnown = getBestLastKnownLocation(appCompatActivity, areGPSEnabled, areNetworkEnabled, arePassiveEnabled);
        if (null != bestLastKnown) {
            dispatchLocation(bestLastKnown, locationKitListener);
        }
        // 同时注册可用 Provider
        // GPS 弱信号或无 GMS 环境可由网络 / 被动定位补充返回
        requestUpdatesSafe(appCompatActivity, areGPSEnabled, LocationManager.GPS_PROVIDER);
        requestUpdatesSafe(appCompatActivity, areNetworkEnabled, LocationManager.NETWORK_PROVIDER);
        requestUpdatesSafe(appCompatActivity, arePassiveEnabled, LocationManager.PASSIVE_PROVIDER);
    }

    /**
     * 安全判断定位提供方是否可用
     *
     * @param provider 定位提供方
     * @return 是否可用
     */
    private boolean isProviderEnabledSafe(String provider) {
        if (null == locationManager) {
            return false;
        }
        try {
            List<String> providers = locationManager.getAllProviders();
            if (!providers.contains(provider)) {
                return false;
            }
            return locationManager.isProviderEnabled(provider);
        } catch (Exception ignored) {
            return false;
        }
    }

    /**
     * 安全注册位置更新
     *
     * @param context  上下文
     * @param enabled  是否启用
     * @param provider 定位提供方
     */
    private void requestUpdatesSafe(Context context, boolean enabled, String provider) {
        if (!enabled || (null == locationManager) || (null == locationListener)) {
            return;
        }
        try {
            if ((ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) && (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED)) {
                return;
            }
            locationManager.requestLocationUpdates(provider, 1000, 10, locationListener);
        } catch (SecurityException | IllegalArgumentException ignored) {
            // 部分无 GMS 或定制 ROM 在特定 Provider 下可能抛出异常
            // 忽略单个 Provider 失败以保证其余可用 Provider 继续工作
        }
    }

    /**
     * 获取各可用定位提供方中较优的最近已知位置
     *
     * @param context        上下文
     * @param gpsEnabled     GPS 是否可用
     * @param networkEnabled 网络定位是否可用
     * @param passiveEnabled 被动定位是否可用
     * @return 较优位置 [或为 null]
     */
    @Nullable
    private Location getBestLastKnownLocation(Context context, boolean gpsEnabled, boolean networkEnabled, boolean passiveEnabled) {
        if (null == locationManager) {
            return null;
        }
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return null;
        }
        Location bestLocation = null;
        if (gpsEnabled) {
            bestLocation = getLastKnownLocationSafe(LocationManager.GPS_PROVIDER);
        }
        if (networkEnabled) {
            Location networkLocation = getLastKnownLocationSafe(LocationManager.NETWORK_PROVIDER);
            if (null != networkLocation) {
                bestLocation = (null == bestLocation) ? networkLocation : pickBetterLocation(bestLocation, networkLocation);
            }
        }
        if (passiveEnabled) {
            Location passiveLocation = getLastKnownLocationSafe(LocationManager.PASSIVE_PROVIDER);
            if (null != passiveLocation) {
                bestLocation = (null == bestLocation) ? passiveLocation : pickBetterLocation(bestLocation, passiveLocation);
            }
        }
        return bestLocation;
    }

    /**
     * 安全获取指定 Provider 的最近已知位置
     *
     * @param provider 定位提供方
     * @return 位置 [或为 null]
     */
    @Nullable
    private Location getLastKnownLocationSafe(String provider) {
        try {
            return locationManager.getLastKnownLocation(provider);
        } catch (SecurityException | IllegalArgumentException ignored) {
            return null;
        }
    }

    /**
     * 在两个位置中挑选时间更新或精度更佳的位置
     *
     * @param current   当前最优位置
     * @param candidate 候选位置
     * @return 较优位置
     */
    private Location pickBetterLocation(Location current, Location candidate) {
        if (null == candidate) {
            return current;
        }
        if (null == current) {
            return candidate;
        }
        long timeDelta = (candidate.getTime() - current.getTime());
        // 时间明显更新 (超过 30 秒) 优先采用新位置
        if (timeDelta > 30_000L) {
            return candidate;
        }
        if (timeDelta < -30_000L) {
            return current;
        }
        // 时间相近时
        // 精度值越小越精确 (accuracy == 0f 视为未提供有效精度)
        boolean candidateHasAccuracy = (candidate.hasAccuracy() && (candidate.getAccuracy() > 0f));
        boolean currentHasAccuracy = (current.hasAccuracy() && (current.getAccuracy() > 0f));
        if (candidateHasAccuracy && currentHasAccuracy) {
            return (candidate.getAccuracy() <= current.getAccuracy()) ? candidate : current;
        }
        return (timeDelta >= 0L) ? candidate : current;
    }

    /**
     * 格式化、缓存并回调位置信息
     *
     * @param location            位置对象
     * @param locationKitListener 定位配套原件监听
     */
    private void dispatchLocation(Location location, LocationKitListener locationKitListener) {
        if (null == location) {
            return;
        }
        // 避免短时间内多 Provider 重复推送完全相同的坐标与时间
        if (null != lastDispatchedLocation && Double.compare(lastDispatchedLocation.getLongitude(), location.getLongitude()) == 0 && Double.compare(lastDispatchedLocation.getLatitude(), location.getLatitude()) == 0 && Float.compare(lastDispatchedLocation.getAccuracy(), location.getAccuracy()) == 0 && lastDispatchedLocation.getTime() == location.getTime()) {
            return;
        }
        lastDispatchedLocation = new Location(location);
        // 经度
        double longitude = location.getLongitude();
        // 纬度
        double latitude = location.getLatitude();
        // 精度
        float accuracy = location.getAccuracy();
        String locationInfo = String.format(Locale.CHINA, "经度 %1$.2f，纬度 %2$.2f，精度 %3$.2f 米", longitude, latitude, accuracy);
        MmkvKit.defaultMmkv().encode(LocationConstant.LOCATION_INFO, locationInfo);
        if (null != locationKitListener) {
            locationKitListener.onLocationChanged(locationInfo);
        }
    }

    /**
     * 移除更新
     */
    public void removeUpdates() {
        if ((null != locationManager) && (null != locationListener)) {
            try {
                locationManager.removeUpdates(locationListener);
            } catch (Exception ignored) {
                // 防止部分 ROM 内部状态异常导致崩溃
            }
        }
        locationListener = null;
        lastDispatchedLocation = null;
    }

    private static final class InstanceHolder {
        static final LocationKit INSTANCE = new LocationKit();
    }
}