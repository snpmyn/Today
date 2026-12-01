package com.zsp.today.module.dangerous;

import android.view.View;

import androidx.annotation.NonNull;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.zsp.today.R;
import com.zsp.today.basic.restore.kit.RestoreDangerousDataBaseTableKit;
import com.zsp.today.basic.value.RxBusConstant;
import com.zsp.today.module.dangerous.kit.DangerousActivityKit;

import pool.base.BasePoolActivity;
import util.rxbus.annotation.Subscribe;
import util.rxbus.annotation.Tag;
import util.rxbus.thread.EventThread;
import widget.textwatcher.CustomTextWatcher;

/**
 * @decs: 险情页
 * @author: 郑少鹏
 * @date: 2025/8/19 14:09
 * @version: v 1.0
 */
public class DangerousActivity extends BasePoolActivity implements View.OnClickListener {
    private MaterialToolbar dangerousActivityMt;
    private TextInputLayout dangerousActivityTilInputDangerousNotice;
    private TextInputEditText dangerousActivityTietDangerousNotice;
    private TextInputLayout dangerousActivityTilInputEmergencyContactPhoneNumber;
    private TextInputEditText dangerousActivityTietEmergencyContactPhoneNumber;
    private MaterialButton dangerousActivityMbSaveConfig;
    private MaterialButton dangerousActivityMbSend;
    /**
     * 险情页配套原件
     */
    private DangerousActivityKit dangerousActivityKit;

    /**
     * 布局资源 ID
     * <p>
     * Java 动态绑定
     * Java 运行时多态
     * Java 动态分派机制
     * <p>
     * 如果子类重写 layoutResId()
     * 那么 onCreate() 中调用时会优先执行子类的方法
     *
     * @return 布局资源 ID
     */
    @Override
    protected int layoutResId() {
        return R.layout.activity_dangerous;
    }

    /**
     * 初始控件
     */
    @Override
    protected void stepUi() {
        dangerousActivityMt = findViewById(R.id.dangerousActivityMt);
        dangerousActivityTilInputDangerousNotice = findViewById(R.id.dangerousActivityTilInputDangerousNotice);
        dangerousActivityTietDangerousNotice = findViewById(R.id.dangerousActivityTietDangerousNotice);
        dangerousActivityTilInputEmergencyContactPhoneNumber = findViewById(R.id.dangerousActivityTilInputEmergencyContactPhoneNumber);
        dangerousActivityTietEmergencyContactPhoneNumber = findViewById(R.id.dangerousActivityTietEmergencyContactPhoneNumber);
        dangerousActivityMbSaveConfig = findViewById(R.id.dangerousActivityMbSaveConfig);
        dangerousActivityMbSend = findViewById(R.id.dangerousActivityMbSend);
    }

    /**
     * 初始配置
     */
    @Override
    protected void initConfiguration() {
        dangerousActivityKit = new DangerousActivityKit(this);
    }

    /**
     * 设置监听
     */
    @Override
    protected void setListener() {
        // MaterialToolbar
        dangerousActivityMt.setOnMenuItemClickListener(item -> {
            dangerousActivityKit.showUseGuide(false);
            return true;
        });
        // TextInputEditText
        dangerousActivityTietDangerousNotice.addTextChangedListener(new CustomTextWatcher(dangerousActivityTilInputDangerousNotice));
        dangerousActivityTietEmergencyContactPhoneNumber.addTextChangedListener(new CustomTextWatcher(dangerousActivityTilInputEmergencyContactPhoneNumber));
        // MaterialButton
        dangerousActivityMbSaveConfig.setOnClickListener(this);
        dangerousActivityMbSend.setOnClickListener(this);
    }

    /**
     * 开始逻辑
     */
    @Override
    protected void startLogic() {
        RestoreDangerousDataBaseTableKit.getInstance().restoreDangerousDataBaseTable(this, () -> {
            // 检查发送短信权限
            dangerousActivityKit.checkSendSmsPermission(true);
            // 预显示
            dangerousActivityKit.preShow(dangerousActivityTietDangerousNotice, dangerousActivityTietEmergencyContactPhoneNumber);
        });
    }

    /**
     * Called when a view has been clicked.
     *
     * @param v The view that was clicked.
     */
    @Override
    public void onClick(@NonNull View v) {
        int viewId = v.getId();
        if (viewId == R.id.dangerousActivityMbSaveConfig) {
            // 保存配置
            dangerousActivityKit.saveConfigOrSend(this, false, dangerousActivityTilInputDangerousNotice, dangerousActivityTietDangerousNotice, dangerousActivityTilInputEmergencyContactPhoneNumber, dangerousActivityTietEmergencyContactPhoneNumber);
        } else if (viewId == R.id.dangerousActivityMbSend) {
            // 发送
            dangerousActivityKit.saveConfigOrSend(this, true, dangerousActivityTilInputDangerousNotice, dangerousActivityTietDangerousNotice, dangerousActivityTilInputEmergencyContactPhoneNumber, dangerousActivityTietEmergencyContactPhoneNumber);
        }
    }

    /**
     * 传 EditText 的 ID
     * 没传入 EditText 不处理
     *
     * @return ID 数组
     */
    @Override
    protected int[] hideSoftByEditViewIds() {
        return new int[]{R.id.dangerousActivityTietDangerousNotice, R.id.dangerousActivityTietEmergencyContactPhoneNumber};
    }

    @Subscribe(thread = EventThread.MAIN_THREAD, tags = {@Tag(RxBusConstant.DANGEROUS_ACTIVITY_$_UPDATE_LOCATION)})
    public void accountDetailActivityRefreshAccount(@NonNull Integer integer) {
        switch (integer) {
            // 更新定位成功
            case RxBusConstant.DANGEROUS_ACTIVITY_$_UPDATE_LOCATION_SUCCESSFUL_CODE:
                dangerousActivityKit.updateLocation(true);
                break;
            // 更新定位失败
            case RxBusConstant.DANGEROUS_ACTIVITY_$_UPDATE_LOCATION_FAIL_CODE:
                dangerousActivityKit.updateLocation(false);
                break;
            default:
                break;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 销毁执行
        dangerousActivityKit.executeOnDestroy(this);
    }
}