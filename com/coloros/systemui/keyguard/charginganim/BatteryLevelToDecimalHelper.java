package com.coloros.systemui.keyguard.charginganim;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.os.BatteryManager;
import android.os.Handler;
import android.text.TextUtils;
import android.view.animation.LinearInterpolator;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.charginganim.pikachuanim.WiredChargingPikachuAnimLayout;
import com.coloros.systemui.keyguard.charginganim.siphonanim.ChargingLevelAndLogoView;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes2.dex */
public class BatteryLevelToDecimalHelper {
    private static final float BATTERY_CHANGE_THRESHOLD = 0.002f;
    private static final float[][] BATTERY_RATE_CURRENT = {new float[]{0.0f, 0.3f, 4000.0f}, new float[]{0.3f, 0.8f, 3000.0f}, new float[]{0.8f, 0.9f, 2000.0f}, new float[]{0.9f, 1.0f, 1000.0f}};
    private static final String BATT_FCC = "/sys/class/power_supply/battery/batt_fcc";
    private static final String BATT_RM = "/sys/class/power_supply/battery/batt_rm";
    private static final String CURRENT_NOW = "/sys/class/power_supply/battery/current_now";
    private static final int DUAL_BATTERY_CELLS = 2;
    private static final int DUAL_ESTIMATE_DURATION = 12000;
    private static final float EQUAL_THRESHOLD = 1.0E-6f;
    private static final int ESTIMATE_DURATION = 2000;
    private static final float FULL_BATTERY_RATE = 1.00006f;
    private static final float HALF_ADJUST = 0.5f;
    private static final int HUNDRED = 100;
    private static final int MAH = 3600000;
    private static final float MAX_ADJUST_INCREMENT = 0.0095f;
    private static final float MIN_ADJUST_DURATION = 0.00499999f;
    private static final float MIN_INCREMENT = 0.001f;
    private static final int PLUG_TIME_OFFSET = 180000;
    private static final String TAG = "BatteryLevelToDecimalUtil";
    private static final int TEN_THOUSAND = 10000;
    private static final float VOOC_BATTERY_CHANGE_THRESHOLD = 0.001f;
    private static BatteryLevelToDecimalHelper sInstance;
    private BatteryManager mBatteryManager;
    private float mCalculatedBatteryRate;
    private ChargingAnimationImpl mChargingAnimationImpl;
    private Context mContext;
    private int mEstimateDuration;
    private float mEstimatedBatteryRate;
    private float mFccBattery;
    private boolean mHideDecimalLevel;
    private float mLastCalculatedBatteryRate;
    private long mLastUnPluggedTime;
    private ChargingLevelAndLogoView mLevelAndLogoView;
    private int mLevelFromBroadcast;
    private Method mMethodSetBatteryLevel;
    private float mNowCurrent;
    private WiredChargingPikachuAnimLayout mPikachuAnimLayout;
    private float mRemainBattery;
    private float mSixMsIncrementBatteryRate;
    private float mSmoothedBatteryRate;
    private ValueAnimator mSmoothedBatteryRateAnimator;
    private int mLastIntegerPart = -1;
    private int mLastDecimalPart = -1;
    private Handler mHanlder = new Handler() { // from class: com.coloros.systemui.keyguard.charginganim.BatteryLevelToDecimalHelper.1
    };
    private Runnable mCalculateBatteryRateRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.charginganim.BatteryLevelToDecimalHelper.2
        @Override // java.lang.Runnable
        public void run() throws Throwable {
            BatteryLevelToDecimalHelper.this.calculateBatteryRate();
            BatteryLevelToDecimalHelper.this.mHanlder.postDelayed(this, BatteryLevelToDecimalHelper.this.mEstimateDuration);
        }
    };

    private BatteryLevelToDecimalHelper(Context context) {
        this.mChargingAnimationImpl = ChargingAnimationImpl.getInstance(context);
    }

    public static BatteryLevelToDecimalHelper getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new BatteryLevelToDecimalHelper(context);
            sInstance.mContext = context;
        }
        BatteryLevelToDecimalHelper batteryLevelToDecimalHelper = sInstance;
        if (batteryLevelToDecimalHelper.mBatteryManager == null && context != null) {
            batteryLevelToDecimalHelper.mBatteryManager = (BatteryManager) context.getSystemService("batterymanager");
        }
        try {
            if (sInstance.mBatteryManager != null && sInstance.mMethodSetBatteryLevel == null) {
                sInstance.mMethodSetBatteryLevel = sInstance.mBatteryManager.getClass().getMethod("setBatteryLevel_for_charging", Integer.TYPE, Boolean.TYPE);
            }
        } catch (Exception e) {
            KgdLogUtil.trace(TAG, "Get method of setBatteryLevel failed", e);
        }
        return sInstance;
    }

    public void setLevelAndLogoView(ChargingLevelAndLogoView chargingLevelAndLogoView) {
        this.mLevelAndLogoView = chargingLevelAndLogoView;
    }

    public void setPikachuAnimLayout(WiredChargingPikachuAnimLayout wiredChargingPikachuAnimLayout) {
        this.mPikachuAnimLayout = wiredChargingPikachuAnimLayout;
    }

    public void startCalculateBatteryRate() {
        preCalculateBatteryRate();
        if (this.mHanlder.hasCallbacks(this.mCalculateBatteryRateRunnable)) {
            return;
        }
        this.mHanlder.post(this.mCalculateBatteryRateRunnable);
    }

    private void preCalculateBatteryRate() throws Throwable {
        KgdLogUtil.normal(TAG, "preCalculateBatteryRate start, mLevelFromBroadcast=" + this.mLevelFromBroadcast + ", mLastIntegerPart=" + this.mLastIntegerPart + ", mLastCalculatedBatteryRate=" + this.mLastCalculatedBatteryRate + ", mEstimatedBatteryRate=" + this.mEstimatedBatteryRate);
        readBatteryInfo();
        if (isFloatEqual(this.mEstimatedBatteryRate, 0.0f)) {
            this.mEstimatedBatteryRate = this.mLevelFromBroadcast / 100.0f;
        } else {
            if (System.currentTimeMillis() - this.mLastUnPluggedTime <= 180000) {
                KgdLogUtil.normal(TAG, "preCalculateBatteryRate, current plug from last unplug time less 3 minutes");
                float f = this.mCalculatedBatteryRate - this.mLastCalculatedBatteryRate;
                if (Math.abs(f) > getBatteryChangeThreshold()) {
                    this.mEstimatedBatteryRate += f;
                    KgdLogUtil.normal(TAG, "preCalculateBatteryRate, real battery rate offset exceeds 0.2% and adjust mEstimatedBatteryRate=" + this.mEstimatedBatteryRate);
                }
            }
            int i = ((int) (this.mEstimatedBatteryRate * 10000.0f)) / 100;
            int i2 = this.mLevelFromBroadcast;
            if (i != i2) {
                this.mEstimatedBatteryRate = i2 / 100.0f;
                KgdLogUtil.normal(TAG, "preCalculateBatteryRate, estimate value not equal to broadcast value, and adjust mEstimatedBatteryRate=" + this.mEstimatedBatteryRate);
            }
            this.mLastIntegerPart = -1;
            this.mLastDecimalPart = -1;
        }
        KgdLogUtil.normal(TAG, "preCalculateBatteryRate end, mEstimatedBatteryRate=" + this.mEstimatedBatteryRate);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void calculateBatteryRate() throws Throwable {
        ValueAnimator valueAnimator = this.mSmoothedBatteryRateAnimator;
        if (valueAnimator != null && valueAnimator.isRunning()) {
            this.mSmoothedBatteryRateAnimator.cancel();
        }
        readBatteryInfo();
        adjustSixMsIncrementBatteryRate();
        float f = this.mSixMsIncrementBatteryRate;
        float f2 = this.mCalculatedBatteryRate;
        float f3 = this.mEstimatedBatteryRate;
        if (f2 > f3) {
            f = (f2 + f) - f3;
        }
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, f);
        valueAnimatorOfFloat.setInterpolator(new LinearInterpolator());
        valueAnimatorOfFloat.setDuration(this.mEstimateDuration);
        valueAnimatorOfFloat.overrideDurationScale(1.0f);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.charginganim.BatteryLevelToDecimalHelper.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                BatteryLevelToDecimalHelper.this.mSmoothedBatteryRate = ((Float) valueAnimator2.getAnimatedValue()).floatValue();
                BatteryLevelToDecimalHelper.this.splitBatteryRate(BatteryLevelToDecimalHelper.this.mEstimatedBatteryRate + BatteryLevelToDecimalHelper.this.mSmoothedBatteryRate);
            }
        });
        valueAnimatorOfFloat.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.keyguard.charginganim.BatteryLevelToDecimalHelper.4
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                BatteryLevelToDecimalHelper.this.mEstimatedBatteryRate += BatteryLevelToDecimalHelper.this.mSmoothedBatteryRate;
            }
        });
        this.mSmoothedBatteryRateAnimator = valueAnimatorOfFloat;
        valueAnimatorOfFloat.start();
    }

    public void stopCalculateBatteryRate() throws Throwable {
        KgdLogUtil.normal(TAG, "stopCalculateBatteryRate");
        if (this.mHanlder.hasCallbacks(this.mCalculateBatteryRateRunnable)) {
            this.mHanlder.removeCallbacks(this.mCalculateBatteryRateRunnable);
        }
        ValueAnimator valueAnimator = this.mSmoothedBatteryRateAnimator;
        if (valueAnimator != null) {
            valueAnimator.cancel();
            this.mSmoothedBatteryRateAnimator = null;
        }
        afterCalculateBatteryRate();
    }

    private void afterCalculateBatteryRate() throws Throwable {
        int i;
        notifyBatteryLevelChange(this.mLastIntegerPart, this.mLastDecimalPart, false, true);
        readBatteryInfo();
        this.mLastCalculatedBatteryRate = this.mCalculatedBatteryRate;
        int i2 = this.mLastIntegerPart;
        if (i2 >= 0 && (i = this.mLastDecimalPart) >= 0) {
            this.mEstimatedBatteryRate = ((i2 * 100) + i) / 10000.0f;
        }
        this.mLastUnPluggedTime = System.currentTimeMillis();
        KgdLogUtil.normal(TAG, "afterCalculateBatteryRate, mLastCalculatedBatteryRate=" + this.mLastCalculatedBatteryRate + ", mEstimatedBatteryRate=" + this.mEstimatedBatteryRate);
    }

    private void readBatteryInfo() throws Throwable {
        try {
            KeyguardUtils keyguardUtils = KeyguardUtils.getKeyguardUtils(this.mContext);
            String driverNode = keyguardUtils.readDriverNode(BATT_FCC);
            String driverNode2 = keyguardUtils.readDriverNode(BATT_RM);
            String driverNode3 = keyguardUtils.readDriverNode(CURRENT_NOW);
            if (!TextUtils.isEmpty(driverNode) && !TextUtils.isEmpty(driverNode2) && !TextUtils.isEmpty(driverNode3)) {
                this.mFccBattery = Float.parseFloat(driverNode);
                this.mRemainBattery = Float.parseFloat(driverNode2);
                this.mNowCurrent = Float.parseFloat(driverNode3);
                this.mNowCurrent = Math.abs(this.mNowCurrent);
                if (this.mFccBattery != 0.0f) {
                    this.mCalculatedBatteryRate = this.mRemainBattery / this.mFccBattery;
                    if (KeyguardFeatureOption.isSherry()) {
                        this.mSixMsIncrementBatteryRate = (this.mNowCurrent * 2000.0f) / (this.mFccBattery * 3600000.0f);
                    } else {
                        this.mSixMsIncrementBatteryRate = ((this.mNowCurrent * 2.0f) * 2000.0f) / (this.mFccBattery * 3600000.0f);
                    }
                }
                KgdLogUtil.normal(TAG, "readBatteryInfo, mFccBattery=" + this.mFccBattery + ", mNowCurrent=" + this.mNowCurrent + ", mRemainBattery=" + this.mRemainBattery + ", mCalculatedBatteryRate=" + this.mCalculatedBatteryRate + ", mSixMsIncrementBatteryRate=" + (this.mSixMsIncrementBatteryRate * 100.0f) + "%");
            }
        } catch (NumberFormatException e) {
            KgdLogUtil.trace(TAG, "number format exception", e);
        }
    }

    private void adjustSixMsIncrementBatteryRate() {
        KgdLogUtil.normal(TAG, "adjustSixMsIncrementBatteryRate, mEstimatedBatteryRate=" + this.mEstimatedBatteryRate + ", mCalculatedBatteryRate=" + this.mCalculatedBatteryRate + ", estimateOffset=" + (this.mEstimatedBatteryRate - this.mCalculatedBatteryRate) + ", mSixMsIncrementBatteryRate=" + this.mSixMsIncrementBatteryRate);
        if (this.mEstimatedBatteryRate - this.mCalculatedBatteryRate > MAX_ADJUST_INCREMENT) {
            this.mSixMsIncrementBatteryRate *= 0.5f;
        }
        this.mEstimateDuration = 2000;
    }

    private float getAdjustIncrementBatteryRateNorm(float f) {
        float f2 = this.mFccBattery;
        if (f2 != 0.0f) {
            return ((f * 2.0f) * 2000.0f) / (f2 * 3600000.0f);
        }
        return 0.0f;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void splitBatteryRate(float f) {
        if (f > FULL_BATTERY_RATE) {
            f = 1.00006f;
        }
        int i = (int) (10000.0f * f);
        int i2 = i / 100;
        int i3 = i % 100;
        if (i2 != this.mLastIntegerPart || i3 != this.mLastDecimalPart) {
            KgdLogUtil.normal(TAG, "splitBatteryRate, batteryRate=" + f + ", integerPart=" + i2 + ", decimalPart=" + i3);
            showBatteryRate(i2, i3);
            if (this.mLastIntegerPart == -1 && this.mLastDecimalPart == -1) {
                notifyBatteryLevelChange(i2, i3, true, true);
            } else {
                notifyBatteryLevelChange(i2, i3, true, false);
            }
            this.mLastIntegerPart = i2;
            this.mLastDecimalPart = i3;
        }
    }

    private boolean isFloatEqual(float f, float f2) {
        return Math.abs(f - f2) <= EQUAL_THRESHOLD;
    }

    public void setLevelFromBroadcast(int i) {
        if (i < 0) {
            i = this.mBatteryManager.getIntProperty(4);
        }
        this.mLevelFromBroadcast = i;
    }

    private void showBatteryRate(int i, int i2) {
        int i3 = i2 / 10;
        int i4 = i2 % 10;
        WiredChargingPikachuAnimLayout wiredChargingPikachuAnimLayout = this.mPikachuAnimLayout;
        if (wiredChargingPikachuAnimLayout != null) {
            wiredChargingPikachuAnimLayout.updateLevelValueView(i, i3);
        }
        ChargingLevelAndLogoView chargingLevelAndLogoView = this.mLevelAndLogoView;
        if (chargingLevelAndLogoView != null) {
            chargingLevelAndLogoView.updateBatteryLevelView(i, i3, i4);
        }
    }

    private void notifyBatteryLevelChange(int i, int i2, boolean z, boolean z2) {
        if (i != -1) {
            if (i2 == 0 || z2) {
                setBatteryLevel(i, z);
            }
        }
    }

    private boolean setBatteryLevel(int i, boolean z) {
        Method method = this.mMethodSetBatteryLevel;
        if (method != null) {
            try {
                return ((Boolean) method.invoke(this.mBatteryManager, Integer.valueOf(i), Boolean.valueOf(z))).booleanValue();
            } catch (Exception e) {
                KgdLogUtil.trace(TAG, "setBatteryLevel", e);
                return false;
            }
        }
        KgdLogUtil.normal(TAG, "Can not get method setBatteryLevel");
        return false;
    }

    public void setHideDecimalLevel(boolean z) {
        if (this.mHideDecimalLevel != z) {
            this.mHideDecimalLevel = z;
        }
    }

    public boolean getHideDecimalLevel() {
        return this.mHideDecimalLevel;
    }

    private float getBatteryChangeThreshold() {
        return (this.mChargingAnimationImpl.isWiredSuperVooc2ChargerTechnology() || this.mChargingAnimationImpl.isWiredSuperVoocChargerTechnology()) ? 0.002f : 0.001f;
    }
}
