package com.coloros.systemui.aod.aodclock.off.battery;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.systemui.R;
import com.color.support.util.ColorTintUtil;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodData;
import com.coloros.systemui.aod.aodclock.helper.AodClockHelper;
import com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureData;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.aod.common.AodManager;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class BatteryLayout extends LinearLayout {
    private static final String TAG = "BatteryLayout";
    private static final String WIRELESS_REVERSE_CHG_TYPE = "wireless_reverse_chg_type";
    private final BroadcastReceiver mBatteryChangedReceiver;
    private ImageView mBatteryChargeView;
    private TextView mBatteryLevelView;
    private BatteryStatus mBatteryStatus;
    private BatteryView mBatteryView;
    private int mClockTextColor;
    private Context mContext;
    private boolean mHasRegisterReceiver;
    private boolean mIsNeedShowBattery;
    private Locale mLocale;
    private boolean mShouldShowChargingIcon;

    public BatteryLayout(Context context) {
        this(context, null);
    }

    public BatteryLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public BatteryLayout(Context context, AttributeSet attributeSet, int i) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i);
        this.mBatteryChangedReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.aod.aodclock.off.battery.BatteryLayout.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                int intExtra = intent.getIntExtra("plugged", 1);
                BatteryLayout.this.updateBatteryStatus(intExtra, intent.getIntExtra("status", -1), intent.getIntExtra("level", -1), intExtra == 4, intent.getIntExtra(BatteryLayout.WIRELESS_REVERSE_CHG_TYPE, 0) == 1);
            }
        };
        this.mContext = context;
        setOrientation(0);
        this.mIsNeedShowBattery = isNeedShowBattery();
        if (RealmeFeatureOption.isRealme()) {
            this.mIsNeedShowBattery = AodSignatureData.getInstance(getContext()).isShowBattery();
        }
        if (this.mIsNeedShowBattery) {
            init();
        } else {
            setVisibility(8);
        }
    }

    private boolean isNeedShowBattery() {
        return !AodData.getInstance(this.mContext).isAodClose() && AodData.getInstance(this.mContext).getAodEnableClockOnly() == 0;
    }

    public void onBatteryLayoutDestroy() {
        if (this.mHasRegisterReceiver) {
            this.mContext.unregisterReceiver(this.mBatteryChangedReceiver);
        }
    }

    private void init() {
        this.mLocale = Locale.getDefault();
        this.mClockTextColor = AodClockHelper.getInstance().getTextColorForLockScreen(this.mContext);
        this.mBatteryStatus = new BatteryStatus(this.mContext);
        this.mBatteryView = new BatteryView(getContext());
        this.mBatteryLevelView = new TextView(getContext());
        this.mBatteryStatus.updateInfo();
        registerBatteryBroadcast();
        addBatteryView();
        if (this.mShouldShowChargingIcon) {
            addBatteryChargeView();
        }
        addBatteryLevelView();
        setVisibility(0);
        updateBatteryLevel(this.mBatteryStatus);
    }

    private void addBatteryView() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 16;
        this.mBatteryView.setLayoutParams(layoutParams);
        addView(this.mBatteryView);
    }

    private void addBatteryChargeView() {
        if (this.mBatteryChargeView == null) {
            this.mBatteryChargeView = new ImageView(getContext());
        }
        if (this.mBatteryChargeView.getParent() != null) {
            return;
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.setMarginStart(getContext().getResources().getDimensionPixelSize(R.dimen.aod_battery_icon_left_margin));
        layoutParams.gravity = 16;
        this.mBatteryChargeView.setLayoutParams(layoutParams);
        this.mBatteryChargeView.setImageDrawable(getChargeIcon());
        addView(this.mBatteryChargeView, getChildCount() == 0 ? 0 : 1);
    }

    private void addBatteryLevelView() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        if (this.mShouldShowChargingIcon) {
            layoutParams.setMarginStart(getContext().getResources().getDimensionPixelSize(R.dimen.aod_battery_view_left_margin));
        } else {
            layoutParams.setMarginStart(getContext().getResources().getDimensionPixelSize(R.dimen.aod_battery_icon_left_margin));
        }
        layoutParams.gravity = 16;
        this.mBatteryLevelView.setLayoutParams(layoutParams);
        this.mBatteryLevelView.setGravity(16);
        this.mBatteryLevelView.setIncludeFontPadding(false);
        this.mBatteryLevelView.setTypeface(CommonUtils.getCommonColorFont(this.mContext));
        addView(this.mBatteryLevelView);
    }

    private void registerBatteryBroadcast() {
        this.mHasRegisterReceiver = true;
        this.mContext.registerReceiver(this.mBatteryChangedReceiver, new IntentFilter("android.intent.action.BATTERY_CHANGED"), "oppo.permission.OPPO_COMPONENT_SAFE", null);
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "registerAodBroadcast: with oppo safe permissions");
    }

    public void updateBatteryLevel(BatteryStatus batteryStatus) {
        BatteryView batteryView;
        if (batteryStatus == null || (batteryView = this.mBatteryView) == null || this.mBatteryLevelView == null) {
            return;
        }
        batteryView.setBatteryLevel(batteryStatus.getLevel());
        this.mShouldShowChargingIcon = batteryStatus.shouldShowChargingIcon();
        if (!this.mShouldShowChargingIcon && this.mBatteryChargeView != null) {
            removeView(this.mBatteryLevelView);
            addBatteryLevelView();
        }
        updateBatteryChargeView(batteryStatus);
        DecimalFormatSymbols decimalFormatSymbols = new DecimalFormatSymbols(this.mLocale);
        if (AodData.getInstance(this.mContext).isShowSamllFontLanaguage()) {
            this.mBatteryLevelView.setHeight(getContext().getResources().getDimensionPixelSize(R.dimen.aod_battery_text_for_rm_mm));
        }
        this.mBatteryLevelView.setTextSize(1, 12.0f);
        this.mBatteryLevelView.setTypeface(CommonUtils.getCommonColorFont(this.mContext));
        this.mBatteryLevelView.setTextColor(this.mClockTextColor);
        this.mBatteryLevelView.setText(String.format(this.mLocale, "%d%c", Integer.valueOf(batteryStatus.getLevel()), Character.valueOf(decimalFormatSymbols.getPercent())));
        LogUtil.normal(LogUtil.TAG_AOD, TAG, batteryStatus.toString());
    }

    private void updateBatteryChargeView(BatteryStatus batteryStatus) {
        this.mShouldShowChargingIcon = batteryStatus.shouldShowChargingIcon();
        if (this.mShouldShowChargingIcon) {
            addBatteryChargeView();
        } else {
            removeView(this.mBatteryChargeView);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBatteryStatus(int i, int i2, int i3, boolean z, boolean z2) {
        BatteryStatus batteryStatus = new BatteryStatus(this.mContext);
        batteryStatus.setIsCharging(i != 0);
        batteryStatus.setIsFull(i2 == 5);
        batteryStatus.setLevel(i3);
        batteryStatus.setPluggedWireless(z);
        batteryStatus.setReverseChargeType(z2);
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateBatteryStatus: batteryStatus is " + batteryStatus.toString());
        if (batteryStatus.equals(this.mBatteryStatus)) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "battery status not change , so return");
            return;
        }
        if (batteryStatus.isLowBattery()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateBatteryStatus: hide clock because battery has no enough power to show.");
            AodClockHelper.getInstance().hideClock();
        } else if (AodData.getInstance(this.mContext).isAodIsInShow()) {
            AodManager.getInstance(this.mContext).acquireWakeLock(10000L);
            AodClockHelper.getInstance().updateAodDozeStateAndStart(3);
            this.mBatteryStatus = batteryStatus;
            updateBatteryLevel(this.mBatteryStatus);
            AodClockHelper.getInstance().setAodSuspendState();
        }
    }

    private Drawable getChargeIcon() {
        if (this.mBatteryStatus.isPluggedWireless()) {
            return ColorTintUtil.tintDrawable(getResources().getDrawable(R.drawable.aod_plugged_wireless_icon), this.mClockTextColor);
        }
        if (this.mBatteryStatus.isCharging()) {
            return ColorTintUtil.tintDrawable(getResources().getDrawable(R.drawable.aod_clock_charging_icon), this.mClockTextColor);
        }
        if (this.mBatteryStatus.isReverseChargeType()) {
            return ColorTintUtil.tintDrawable(getResources().getDrawable(R.drawable.aod_reverse_charge_icon), this.mClockTextColor);
        }
        return ColorTintUtil.tintDrawable(getResources().getDrawable(R.drawable.aod_clock_charging_icon), this.mClockTextColor);
    }
}
