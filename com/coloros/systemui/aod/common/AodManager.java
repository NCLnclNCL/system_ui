package com.coloros.systemui.aod.common;

import android.content.Context;
import android.os.Handler;
import android.os.PowerManager;
import android.telecom.TelecomManager;
import android.util.Log;
import android.view.WindowManager;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodData;
import com.coloros.systemui.aod.focusmode.FocusAodData;
import java.util.Random;

/* JADX INFO: loaded from: classes2.dex */
public class AodManager {
    private static final String TAG = "AodManager";
    private static AodManager sAodManager;
    private Runnable mAcquireWakeLockRunnable = new Runnable() { // from class: com.coloros.systemui.aod.common.AodManager.1
        @Override // java.lang.Runnable
        public void run() {
            AodManager.this.mWakeLock.acquire(AodManager.this.mWakeTime);
        }
    };
    private Context mContext;
    private boolean mCurrentNearState;
    private Handler mHandler;
    private boolean mOnNearState;
    private TelecomManager mTelecomManager;
    private PowerManager.WakeLock mWakeLock;
    private long mWakeTime;
    private WindowManager mWindowManager;

    public static AodManager getInstance(Context context) {
        if (sAodManager == null) {
            sAodManager = new AodManager(context);
        }
        return sAodManager;
    }

    private AodManager(Context context) {
        this.mContext = context;
        init();
    }

    private void init() {
        this.mHandler = new Handler();
        this.mTelecomManager = (TelecomManager) this.mContext.getSystemService("telecom");
        this.mWindowManager = (WindowManager) this.mContext.getSystemService("window");
        PowerManager powerManager = (PowerManager) this.mContext.getSystemService("power");
        if (powerManager != null) {
            this.mWakeLock = powerManager.newWakeLock(1, "AodService:wakeLock");
        }
        this.mWakeLock.setReferenceCounted(false);
    }

    public int getScreenState() {
        WindowManager windowManager = this.mWindowManager;
        if (windowManager != null) {
            return windowManager.getDefaultDisplay().getState();
        }
        return 0;
    }

    public boolean checkNotInCall() {
        TelecomManager telecomManager;
        return (this.mContext.checkSelfPermission("android.permission.READ_PHONE_STATE") == 0 && (telecomManager = this.mTelecomManager) != null && telecomManager.isInCall()) ? false : true;
    }

    public void setOnNearState(boolean z) {
        this.mOnNearState = z;
    }

    public boolean isCurrentNearState() {
        return this.mCurrentNearState;
    }

    public void setCurrentNearState(boolean z) {
        this.mCurrentNearState = z;
    }

    public void acquireWakeLock(long j) {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "acquireWakeLock: " + j);
        this.mWakeTime = j;
        this.mHandler.removeCallbacks(this.mAcquireWakeLockRunnable);
        this.mHandler.post(this.mAcquireWakeLockRunnable);
    }

    public void releaseWakeLock() {
        if (this.mWakeLock.isHeld() && !this.mOnNearState) {
            this.mWakeLock.release();
        }
        Log.d(TAG, "wakeLock isHeld: " + this.mWakeLock.isHeld() + ",mOnNearState:" + this.mOnNearState);
    }

    public int getNextPosition() {
        return new Random(System.currentTimeMillis()).nextInt(6);
    }

    public int getNextNormalPosition(int i) {
        int aodTopRegionZero;
        if (i == 0) {
            aodTopRegionZero = AodData.getInstance(this.mContext).getAodTopRegionZero();
        } else if (i == 1) {
            aodTopRegionZero = AodData.getInstance(this.mContext).getAodTopRegionOne();
        } else if (i == 2) {
            aodTopRegionZero = AodData.getInstance(this.mContext).getAodTopRegionTwo();
        } else if (i == 3) {
            aodTopRegionZero = AodData.getInstance(this.mContext).getAodTopRegionThree();
        } else if (i == 4) {
            aodTopRegionZero = AodData.getInstance(this.mContext).getAodTopRegionFour();
        } else if (i == 5) {
            aodTopRegionZero = AodData.getInstance(this.mContext).getAodTopRegionFive();
        } else {
            aodTopRegionZero = AodData.getInstance(this.mContext).getAodTopRegionOne();
        }
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "getNextNormalPosition: topPosition is " + aodTopRegionZero);
        return aodTopRegionZero;
    }

    public int getNextFocusPosition(int i) {
        int aodTopRegionZero;
        if (i == 0) {
            aodTopRegionZero = FocusAodData.getInstance(this.mContext).getAodTopRegionZero();
        } else if (i == 1) {
            aodTopRegionZero = FocusAodData.getInstance(this.mContext).getAodTopRegionOne();
        } else if (i == 2) {
            aodTopRegionZero = FocusAodData.getInstance(this.mContext).getAodTopRegionTwo();
        } else if (i == 3) {
            aodTopRegionZero = FocusAodData.getInstance(this.mContext).getAodTopRegionThree();
        } else if (i == 4) {
            aodTopRegionZero = FocusAodData.getInstance(this.mContext).getAodTopRegionFour();
        } else if (i == 5) {
            aodTopRegionZero = FocusAodData.getInstance(this.mContext).getAodTopRegionFive();
        } else {
            aodTopRegionZero = FocusAodData.getInstance(this.mContext).getAodTopRegionOne();
        }
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "getNextFocusPosition: topPosition is " + aodTopRegionZero);
        return aodTopRegionZero;
    }
}
