package com.coloros.systemui.keyguard.charginganim.siphonanim.realme;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.animation.LinearInterpolator;
import com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes2.dex */
public class BatteryLevelToDecimalHelperRealme {
    private static final float BATTERY_CHANGE_THRESHOLD = 0.002f;
    private static final float[][] BATTERY_RATE_CURRENT = {new float[]{0.0f, 0.3f, 4000.0f}, new float[]{0.3f, 0.8f, 3000.0f}, new float[]{0.8f, 0.9f, 2000.0f}, new float[]{0.9f, 1.0f, 1000.0f}};
    private static final String BATT_FCC = "/sys/class/power_supply/battery/batt_fcc";
    private static final String BATT_RM = "/sys/class/power_supply/battery/batt_rm";
    private static final String CURRENT_NOW = "/sys/class/power_supply/battery/current_now";
    private static final int DUAL_BATTERY_CELLS = 2;
    private static final int DUAL_ESTIMATE_DURATION = 12000;
    private static final float EQUAL_THRESHOLD = 1.0E-6f;
    private static final int ESTIMATE_DURATION = 6000;
    private static final float FULL_BATTERY_RATE = 1.00006f;
    private static final float HALF_ADJUST = 0.5f;
    private static final int HUNDRED = 100;
    private static final int MAH = 3600000;
    private static final float MAX_ADJUST_INCREMENT = 0.0095f;
    private static final float MIN_ADJUST_DURATION = 0.00499999f;
    private static final float MIN_INCREMENT = 0.001f;
    private static final int PLUG_TIME_OFFSET = 180000;
    private static final int RANDOM_START = 40;
    private static final int RANDOM_STEUP = 20;
    private static final int STATE_START = 1;
    private static final int STATE_STOP = 0;
    private static final String TAG = "BatteryLevelToDecimalUtilRealme";
    private static final int TEN_THOUSAND = 10000;
    private static BatteryLevelToDecimalHelperRealme sInstance;
    private BatteryManager mBatteryManager;
    private float mCalculatedBatteryRate;
    private Context mContext;
    private int mEstimateDuration;
    private float mEstimatedBatteryRate;
    private float mFccBattery;
    private boolean mHideDecimalLevel;
    private float mLastCalculatedBatteryRate;
    private long mLastUnPluggedTime;
    private ChargingLevelAndLogoViewRealme mLevelAndLogoView;
    private int mLevelFromBroadcast;
    private Method mMethodSetBatteryLevel;
    private float mNowCurrent;
    private float mRemainBattery;
    private float mSixMsIncrementBatteryRate;
    private float mSmoothedBatteryRate;
    private ValueAnimator mSmoothedBatteryRateAnimator;
    private int mLastIntegerPart = -1;
    private int mLastDecimalPart = -1;
    private int mState = 0;
    private Handler mHanlder = new Handler() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.realme.BatteryLevelToDecimalHelperRealme.1
    };
    private Runnable mCalculateBatteryRateRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.realme.BatteryLevelToDecimalHelperRealme.2
        @Override // java.lang.Runnable
        public void run() throws Throwable {
            BatteryLevelToDecimalHelperRealme.this.calculateBatteryRate();
            if (BatteryLevelToDecimalHelperRealme.this.shouldAbortCalculate()) {
                return;
            }
            BatteryLevelToDecimalHelperRealme.this.mHanlder.postDelayed(this, BatteryLevelToDecimalHelperRealme.this.mEstimateDuration);
        }
    };

    private BatteryLevelToDecimalHelperRealme() {
    }

    public static BatteryLevelToDecimalHelperRealme getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new BatteryLevelToDecimalHelperRealme();
            sInstance.mContext = context;
        }
        BatteryLevelToDecimalHelperRealme batteryLevelToDecimalHelperRealme = sInstance;
        if (batteryLevelToDecimalHelperRealme.mBatteryManager == null && context != null) {
            batteryLevelToDecimalHelperRealme.mBatteryManager = (BatteryManager) context.getSystemService("batterymanager");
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

    public void setLevelAndLogoView(ChargingLevelAndLogoViewRealme chargingLevelAndLogoViewRealme) {
        this.mLevelAndLogoView = chargingLevelAndLogoViewRealme;
    }

    public void startCalculateBatteryRate() throws Throwable {
        this.mState = 1;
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
            if (SystemClock.elapsedRealtime() - this.mLastUnPluggedTime <= 180000 && Math.abs(this.mCalculatedBatteryRate - this.mLastCalculatedBatteryRate) > 0.002f) {
                this.mEstimatedBatteryRate += this.mCalculatedBatteryRate - this.mLastCalculatedBatteryRate;
                KgdLogUtil.normal(TAG, "preCalculateBatteryRate, current plug from last unplug time less 3 minutes and real battery rate offset exceeds 0.2% and adjust mEstimatedBatteryRate=" + this.mEstimatedBatteryRate);
            } else {
                int i = ((int) (this.mEstimatedBatteryRate * 10000.0f)) / 100;
                int i2 = this.mLevelFromBroadcast;
                if (i != i2) {
                    this.mEstimatedBatteryRate = (i2 / 100.0f) + ((float) (((Math.random() * 20.0d) + 40.0d) / 10000.0d));
                    KgdLogUtil.normal(TAG, "preCalculateBatteryRate, estimate value not equal to broadcast value, and adjust mEstimatedBatteryRate=" + this.mEstimatedBatteryRate);
                }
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
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, this.mSixMsIncrementBatteryRate);
        valueAnimatorOfFloat.setInterpolator(new LinearInterpolator());
        valueAnimatorOfFloat.setDuration(this.mEstimateDuration);
        valueAnimatorOfFloat.overrideDurationScale(1.0f);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.realme.BatteryLevelToDecimalHelperRealme.3
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                BatteryLevelToDecimalHelperRealme.this.mSmoothedBatteryRate = ((Float) valueAnimator2.getAnimatedValue()).floatValue();
                BatteryLevelToDecimalHelperRealme.this.splitBatteryRate(BatteryLevelToDecimalHelperRealme.this.mEstimatedBatteryRate + BatteryLevelToDecimalHelperRealme.this.mSmoothedBatteryRate);
            }
        });
        valueAnimatorOfFloat.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.realme.BatteryLevelToDecimalHelperRealme.4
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
                BatteryLevelToDecimalHelperRealme.this.mEstimatedBatteryRate += BatteryLevelToDecimalHelperRealme.this.mSmoothedBatteryRate;
            }
        });
        this.mSmoothedBatteryRateAnimator = valueAnimatorOfFloat;
        valueAnimatorOfFloat.start();
    }

    public void stopCalculateBatteryRate(boolean z) throws Throwable {
        KgdLogUtil.normal(TAG, "stopCalculateBatteryRate unPlugged:" + z);
        this.mState = 0;
        if (this.mHanlder.hasCallbacks(this.mCalculateBatteryRateRunnable)) {
            this.mHanlder.removeCallbacks(this.mCalculateBatteryRateRunnable);
        }
        ValueAnimator valueAnimator = this.mSmoothedBatteryRateAnimator;
        if (valueAnimator != null) {
            valueAnimator.cancel();
            this.mSmoothedBatteryRateAnimator = null;
        }
        afterCalculateBatteryRate(z);
    }

    private void afterCalculateBatteryRate(boolean z) throws Throwable {
        int i;
        notifyBatteryLevelChange(this.mLastIntegerPart, this.mLastDecimalPart, false, true);
        readBatteryInfo();
        this.mLastCalculatedBatteryRate = this.mCalculatedBatteryRate;
        int i2 = this.mLastIntegerPart;
        if (i2 >= 0 && (i = this.mLastDecimalPart) >= 0) {
            this.mEstimatedBatteryRate = ((i2 * 100) + i) / 10000.0f;
        }
        if (z) {
            this.mLastUnPluggedTime = SystemClock.elapsedRealtime();
        }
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
                    this.mSixMsIncrementBatteryRate = ((this.mNowCurrent * 2.0f) * 6000.0f) / (this.mFccBattery * 3600000.0f);
                }
                KgdLogUtil.normal(TAG, "readBatteryInfo, mFccBattery=" + this.mFccBattery + ", mNowCurrent=" + this.mNowCurrent + ", mRemainBattery=" + this.mRemainBattery + ", mCalculatedBatteryRate=" + this.mCalculatedBatteryRate + ", mSixMsIncrementBatteryRate=" + this.mSixMsIncrementBatteryRate);
            }
        } catch (NumberFormatException e) {
            KgdLogUtil.trace(TAG, "number format exception", e);
        }
    }

    private void adjustSixMsIncrementBatteryRate() {
        float f;
        KgdLogUtil.normal(TAG, "adjustSixMsIncrementBatteryRate start, mEstimatedBatteryRate=" + this.mEstimatedBatteryRate + ", mCalculatedBatteryRate=" + this.mCalculatedBatteryRate + ", estimateOffset=" + (this.mEstimatedBatteryRate - this.mCalculatedBatteryRate) + ", mSixMsIncrementBatteryRate=" + this.mSixMsIncrementBatteryRate);
        boolean z = true;
        if (this.mSixMsIncrementBatteryRate < MIN_INCREMENT) {
            float f2 = this.mCalculatedBatteryRate;
            float[][] fArr = BATTERY_RATE_CURRENT;
            if (f2 >= fArr[0][0] && f2 < fArr[0][1]) {
                f = fArr[0][2];
            } else {
                float f3 = this.mCalculatedBatteryRate;
                float[][] fArr2 = BATTERY_RATE_CURRENT;
                if (f3 >= fArr2[1][0] && f3 < fArr2[1][1]) {
                    f = fArr2[1][2];
                } else {
                    float f4 = this.mCalculatedBatteryRate;
                    float[][] fArr3 = BATTERY_RATE_CURRENT;
                    if (f4 >= fArr3[2][0] && f4 < fArr3[2][1]) {
                        f = fArr3[2][2];
                    } else {
                        f = BATTERY_RATE_CURRENT[3][2];
                    }
                }
            }
            this.mSixMsIncrementBatteryRate = getAdjustIncrementBatteryRateNorm(f);
            KgdLogUtil.normal(TAG, "adjustSixMsIncrementBatteryRate, mSixMsIncrementBatteryRate=" + this.mSixMsIncrementBatteryRate);
        } else {
            z = false;
        }
        float f5 = this.mEstimatedBatteryRate - this.mCalculatedBatteryRate;
        if (f5 > MIN_ADJUST_DURATION && z) {
            this.mEstimateDuration = DUAL_ESTIMATE_DURATION;
        } else {
            this.mEstimateDuration = 6000;
        }
        if (f5 > MAX_ADJUST_INCREMENT) {
            this.mSixMsIncrementBatteryRate *= 0.5f;
        }
        KgdLogUtil.normal(TAG, "adjustSixMsIncrementBatteryRate end, mEstimateDuration=" + this.mEstimateDuration + ", mSixMsIncrementBatteryRate=" + this.mSixMsIncrementBatteryRate);
    }

    private float getAdjustIncrementBatteryRateNorm(float f) {
        float f2 = this.mFccBattery;
        if (f2 != 0.0f) {
            return ((f * 2.0f) * 6000.0f) / (f2 * 3600000.0f);
        }
        return 0.0f;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void splitBatteryRate(float f) {
        if (f < FULL_BATTERY_RATE) {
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
        ChargingLevelAndLogoViewRealme chargingLevelAndLogoViewRealme = this.mLevelAndLogoView;
        if (chargingLevelAndLogoViewRealme != null) {
            chargingLevelAndLogoViewRealme.updateBatteryLevelView(i, i3, i4);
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

    /* JADX INFO: Access modifiers changed from: private */
    public boolean shouldAbortCalculate() {
        if (!ChargingAnimationImpl.getInstance(this.mContext).isCharging()) {
            KgdLogUtil.normal(TAG, "shouldAbortCalculate is not charging");
            return true;
        }
        if (this.mState != 1) {
            KgdLogUtil.normal(TAG, "shouldAbortCalculate is not start");
            return true;
        }
        ChargingLevelAndLogoViewRealme chargingLevelAndLogoViewRealme = this.mLevelAndLogoView;
        if (chargingLevelAndLogoViewRealme != null && chargingLevelAndLogoViewRealme.isAttachedToWindow()) {
            return false;
        }
        KgdLogUtil.normal(TAG, "shouldAbortCalculate level view is not attached");
        return true;
    }
}
