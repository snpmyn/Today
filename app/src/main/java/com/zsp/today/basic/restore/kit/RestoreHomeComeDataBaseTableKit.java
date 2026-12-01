package com.zsp.today.basic.restore.kit;

import android.animation.ValueAnimator;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.zsp.today.R;
import com.zsp.today.basic.restore.callback.RestoreCallback;
import com.zsp.today.basic.restore.value.RestoreConstant;
import com.zsp.today.basic.value.PublicConstant;
import com.zsp.today.module.homecome.database.HomeComeDataBaseTable;

import java.util.ArrayList;
import java.util.List;

import litepal.kit.LitePalKit;
import util.file.FileUtils;
import util.json.JsonTransform;
import util.list.ListUtils;
import util.mmkv.MmkvKit;
import util.timer.TimerKit;
import widget.dialog.bocdialog.kit.BocDialogKit;
import widget.dialog.bocdialog.lottie.bean.BocLottieDialogEnum;

/**
 * Created on 2025/10/13.
 *
 * @author 郑少鹏
 * @desc 恢复归心数据库表配套原件
 */
public class RestoreHomeComeDataBaseTableKit {
    public static RestoreHomeComeDataBaseTableKit getInstance() {
        return RestoreHomeComeDataBaseTableKit.InstanceHolder.INSTANCE;
    }

    /**
     * 恢复归心数据库表
     *
     * @param appCompatActivity 活动
     * @param restoreCallback   恢复回调
     */
    public void restoreHomeComeDataBaseTable(AppCompatActivity appCompatActivity, RestoreCallback restoreCallback) {
        if (MmkvKit.defaultMmkv().decodeBool(RestoreConstant.RESTORE_$_HOME_COME_DATA_BASE_TABLE)) {
            if (null != restoreCallback) {
                restoreCallback.end();
            }
            return;
        }
        RestoreKit.getInstance().bocLottieCommonDialog = BocDialogKit.getInstance(appCompatActivity).bocLottieCommonDialogTwo(BocLottieDialogEnum.LOADING_ONE, appCompatActivity.getString(R.string.restoreHomeComeData), ValueAnimator.INFINITE, null, null);
        if (FileUtils.areFileExistByPath(RestoreKit.getInstance().homeComeDataBaseTableFileAbsolutePath)) {
            // 归心数据库表文件存在
            // 获取并转化归心数据库表文件数据
            List<HomeComeDataBaseTable> homeComeDataBaseTables = new Gson().fromJson(JsonTransform.transformJsonFromFile(RestoreKit.getInstance().homeComeDataBaseTableFileAbsolutePath), new TypeToken<List<HomeComeDataBaseTable>>() {
            }.getType());
            if (ListUtils.listIsEmpty(homeComeDataBaseTables)) {
                // 无归心数据库表文件数据
                // 下一步
                next(appCompatActivity, restoreCallback, BocLottieDialogEnum.EMPTY_ONE, appCompatActivity.getString(R.string.noHomeComeDataAvailable));
            } else {
                // 有归心数据库表文件数据
                // 转化存储恢复
                List<HomeComeDataBaseTable> homeComeDataBaseTableList = new ArrayList<>(homeComeDataBaseTables.size());
                for (HomeComeDataBaseTable homeComeDataBaseTable : homeComeDataBaseTables) {
                    homeComeDataBaseTableList.add(new HomeComeDataBaseTable(homeComeDataBaseTable.getPhoneNumber(), homeComeDataBaseTable.getDate(), homeComeDataBaseTable.getCall(), homeComeDataBaseTable.getCalendarType(), homeComeDataBaseTable.getDeathYear(), homeComeDataBaseTable.getDeathMonth(), homeComeDataBaseTable.getDeathDay()));
                }
                if (LitePalKit.getInstance().multiSave(homeComeDataBaseTableList)) {
                    // 下一步
                    next(appCompatActivity, restoreCallback, BocLottieDialogEnum.SUCCESS_ONE, appCompatActivity.getString(R.string.homeComeDataHasBeenRestored));
                }
            }
        } else {
            // 归心数据库表文件不存在
            // 下一步
            next(appCompatActivity, restoreCallback, BocLottieDialogEnum.EMPTY_ONE, appCompatActivity.getString(R.string.noHomeComeDataAvailable));
        }
    }

    /**
     * 下一步
     *
     * @param appCompatActivity   活动
     * @param restoreCallback     恢复回调
     * @param bocLottieDialogEnum BOC Lottie 对话框枚举
     * @param hint                提示
     */
    private void next(AppCompatActivity appCompatActivity, RestoreCallback restoreCallback, BocLottieDialogEnum bocLottieDialogEnum, String hint) {
        MmkvKit.defaultMmkv().encode(RestoreConstant.RESTORE_$_HOME_COME_DATA_BASE_TABLE, true);
        TimerKit.getInstance().execute(appCompatActivity, PublicConstant.DELAY_DURATION, () -> {
            // 更新
            RestoreKit.getInstance().bocLottieCommonDialog.update(bocLottieDialogEnum, hint, 0, () -> {
                // 结束
                end(appCompatActivity, restoreCallback);
            });
        });
    }

    /**
     * 结束
     *
     * @param appCompatActivity 活动
     * @param restoreCallback   恢复回调
     */
    private void end(AppCompatActivity appCompatActivity, RestoreCallback restoreCallback) {
        // 置空
        if (null != RestoreKit.getInstance().bocLottieCommonDialog) {
            RestoreKit.getInstance().bocLottieCommonDialog = null;
        }
        // 结束
        BocDialogKit.getInstance(appCompatActivity).end();
        if (null != restoreCallback) {
            // 结束
            restoreCallback.end();
        }
    }

    private static final class InstanceHolder {
        static final RestoreHomeComeDataBaseTableKit INSTANCE = new RestoreHomeComeDataBaseTableKit();
    }
}