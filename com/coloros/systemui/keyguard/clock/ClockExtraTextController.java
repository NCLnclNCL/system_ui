package com.coloros.systemui.keyguard.clock;

import android.content.Context;
import android.os.Handler;
import android.text.TextUtils;
import androidx.annotation.VisibleForTesting;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.keyguard.WakefulnessLifecycle;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.text.NumberFormat;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: loaded from: classes2.dex */
public class ClockExtraTextController {
    private static final String TAG = "ClockExtraTextController";
    private static final int TIME_SEND_SIGNATURE_MSG_DELAY = 5000;
    private boolean mBatteryConnectNotGood;
    private boolean mBatteryFullCharged;
    private boolean mBatteryIsLow;
    private int mBatteryLevel;
    private boolean mCharging;
    private ClockExtraTextCallback mCockExtraTextCallback;
    private Context mContext;
    private boolean mHasVisibleNotification;

    @VisibleForTesting
    protected KeyguardUpdateMonitor mKeyguardUpdateMonitor;
    private String mSignatureText;
    private Runnable mUpdateSignatureRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.clock.ClockExtraTextController.1
        @Override // java.lang.Runnable
        public void run() {
            if (ClockExtraTextController.this.mCockExtraTextCallback != null) {
                ClockExtraTextController.this.mCockExtraTextCallback.updateExtraTextInfo(ClockExtraTextController.this.mSignatureText);
            }
        }
    };
    private final WakefulnessLifecycle.Observer mWakefulnessObserver = new WakefulnessLifecycle.Observer() { // from class: com.coloros.systemui.keyguard.clock.ClockExtraTextController.2
        @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
        public void onFinishedWakingUp() {
            ClockExtraTextController.this.mCockExtraTextCallback.finishedWakingUp();
        }

        @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
        public void onStartedGoingToSleep() {
            ClockExtraTextController.this.mCockExtraTextCallback.startedGoingToSleep();
        }
    };

    @VisibleForTesting
    protected final KeyguardUpdateMonitorCallback mCallback = new KeyguardUpdateMonitorCallback() { // from class: com.coloros.systemui.keyguard.clock.ClockExtraTextController.3
        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onRefreshBatteryInfo(KeyguardUpdateMonitor.BatteryStatus batteryStatus) {
            if (batteryStatus instanceof KeyguardUpdateMonitor.ColorBatteryStatus) {
                ClockExtraTextController.this.mBatteryConnectNotGood = ((KeyguardUpdateMonitor.ColorBatteryStatus) batteryStatus).isConnectNotGood();
            } else {
                ClockExtraTextController.this.mBatteryConnectNotGood = true;
                KgdLogUtil.normal(ClockExtraTextController.TAG, "set notifyCode and connection by default value");
            }
            ClockExtraTextController.this.mCharging = (batteryStatus.status == 2 || batteryStatus.status == 5 || ClockExtraTextController.this.mBatteryConnectNotGood) && batteryStatus.isPluggedIn();
            ClockExtraTextController.this.mBatteryLevel = batteryStatus.level;
            ClockExtraTextController.this.mBatteryFullCharged = batteryStatus.isCharged();
            ClockExtraTextController.this.mBatteryIsLow = batteryStatus.isBatteryLow();
            ClockExtraTextController.this.updateExtraText();
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onVisibleNotificationChange(boolean z) {
            ClockExtraTextController.this.mHasVisibleNotification = z;
        }
    };
    private WakefulnessLifecycle mWakefulnessLifecycle = (WakefulnessLifecycle) Dependency.get(WakefulnessLifecycle.class);

    public interface ClockExtraTextCallback {
        default void finishedWakingUp() {
        }

        default void startedGoingToSleep() {
        }

        default void updateExtraTextInfo(String str) {
        }
    }

    public ClockExtraTextController(Context context) {
        this.mContext = context;
        this.mHasVisibleNotification = KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().hasVisibleNotification();
    }

    @VisibleForTesting
    protected void updateExtraText() {
        Handler handler = (Handler) Dependency.get(Dependency.MAIN_HANDLER);
        final ClockExtraTextCallback clockExtraTextCallback = this.mCockExtraTextCallback;
        if (clockExtraTextCallback != null) {
            if (this.mCharging) {
                handler.post(new Runnable() { // from class: com.coloros.systemui.keyguard.clock.-$$Lambda$ClockExtraTextController$I5Jk8k92Mly-Jj37Wy4BJc6MZ58
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$updateExtraText$0$ClockExtraTextController(clockExtraTextCallback);
                    }
                });
                if (TextUtils.isEmpty(this.mSignatureText) || this.mBatteryFullCharged || this.mBatteryConnectNotGood) {
                    return;
                }
                handler.removeCallbacks(this.mUpdateSignatureRunnable);
                handler.postDelayed(this.mUpdateSignatureRunnable, 5000L);
                return;
            }
            if (this.mBatteryIsLow) {
                handler.post(new Runnable() { // from class: com.coloros.systemui.keyguard.clock.-$$Lambda$ClockExtraTextController$b4lWUzcr9Va3yQPllxskpCzRbfY
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$updateExtraText$1$ClockExtraTextController(clockExtraTextCallback);
                    }
                });
            } else if (!TextUtils.isEmpty(this.mSignatureText)) {
                handler.post(this.mUpdateSignatureRunnable);
            } else {
                handler.post(new Runnable() { // from class: com.coloros.systemui.keyguard.clock.-$$Lambda$ClockExtraTextController$Lpr8dx9xwUiaQl9MXTsPNUXmj2U
                    @Override // java.lang.Runnable
                    public final void run() {
                        clockExtraTextCallback.updateExtraTextInfo("");
                    }
                });
            }
        }
    }

    public /* synthetic */ void lambda$updateExtraText$0$ClockExtraTextController(ClockExtraTextCallback clockExtraTextCallback) {
        clockExtraTextCallback.updateExtraTextInfo(getChargeTextMsg());
    }

    public /* synthetic */ void lambda$updateExtraText$1$ClockExtraTextController(ClockExtraTextCallback clockExtraTextCallback) {
        clockExtraTextCallback.updateExtraTextInfo(getChargeTextMsg());
    }

    @Nullable
    private String getChargeTextMsg() {
        try {
            return getChargeInfo();
        } catch (Exception e) {
            KgdLogUtil.trace(TAG, "getChargeTextMsg charge info failed", e);
            return null;
        }
    }

    private String getChargeInfo() {
        if (this.mCharging) {
            if (this.mBatteryConnectNotGood) {
                return getContext().getString(R.string.keyguard_battery_no_connect);
            }
            if (this.mBatteryFullCharged) {
                return getContext().getString(R.string.keyguard_charged);
            }
            if (this.mHasVisibleNotification) {
                return getContext().getResources().getString(R.string.keyguard_charging_progress, NumberFormat.getPercentInstance().format(this.mBatteryLevel / 100.0f));
            }
            return getContext().getString(R.string.keyguard_flash_plugged_in);
        }
        if (this.mBatteryIsLow) {
            return getContext().getString(R.string.keyguard_low_battery);
        }
        return null;
    }

    public void setListening(ClockExtraTextCallback clockExtraTextCallback) {
        if (clockExtraTextCallback != null) {
            this.mCockExtraTextCallback = clockExtraTextCallback;
            this.mKeyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
            this.mKeyguardUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mCallback);
            this.mWakefulnessLifecycle.addObserver(this.mWakefulnessObserver);
            return;
        }
        this.mCockExtraTextCallback = null;
        KeyguardUpdateMonitor keyguardUpdateMonitor = this.mKeyguardUpdateMonitor;
        if (keyguardUpdateMonitor != null) {
            keyguardUpdateMonitor.lambda$removeCallback$3$KeyguardUpdateMonitor(this.mCallback);
            this.mWakefulnessLifecycle.removeObserver(this.mWakefulnessObserver);
        }
    }

    public void setSignatureText(String str) {
        this.mSignatureText = str;
    }

    private Context getContext() {
        return this.mContext.getApplicationContext();
    }
}
