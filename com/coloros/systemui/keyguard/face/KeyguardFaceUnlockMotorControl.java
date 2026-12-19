package com.coloros.systemui.keyguard.face;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.MotorManager;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardFaceUnlockMotorControl extends KeyguardFaceUnlockViewControl {
    private static final String ACTION_MOTOR_DOWNING = "oppo.intent.action.MOTOR_DOWNING";
    private static final String MOTOR_CONTROL_TAG = "systemui_faceunlock";
    private static final int MOTOR_RECHECK_DELAY = 10000;
    private static final String TAG = "KeyguardFaceUnlockMotorControl";
    private boolean mMotorDown;
    private MotorManager mMotorManager;
    private BroadcastReceiver mMotorStateReceiver;
    private Runnable mRecheckTask;

    protected KeyguardFaceUnlockMotorControl(Context context) {
        super(context);
        this.mRecheckTask = new Runnable() { // from class: com.coloros.systemui.keyguard.face.KeyguardFaceUnlockMotorControl.1
            @Override // java.lang.Runnable
            public void run() {
                if (!KeyguardUpdateMonitor.getInstance(KeyguardFaceUnlockMotorControl.this.mContext).isKeyguardVisible() || KeyguardUpdateMonitor.getInstance(KeyguardFaceUnlockMotorControl.this.mContext).isKeyguardOccluded()) {
                    LogUtil.normal(LogUtil.TAG_KEYGUARD, KeyguardFaceUnlockMotorControl.TAG, "re-check, needs to down motor");
                    KeyguardFaceUnlockMotorControl.this.downMotor();
                }
            }
        };
        this.mMotorStateReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.keyguard.face.KeyguardFaceUnlockMotorControl.2
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                String action = intent.getAction();
                String strValueOf = String.valueOf(intent.getExtra("down_type", "push"));
                KgdLogUtil.normal(KeyguardFaceUnlockMotorControl.TAG, "received broadcast,action = " + action + "  downType = " + strValueOf);
                if (KeyguardFaceUnlockMotorControl.ACTION_MOTOR_DOWNING.equals(action) && KeyguardUpdateMonitor.getInstance(KeyguardFaceUnlockMotorControl.this.mContext).isFaceDetectionRunning() && "push".equals(strValueOf)) {
                    KeyguardUpdateMonitor.getInstance(KeyguardFaceUnlockMotorControl.this.mContext).stopListeningForFaceUnlock(false);
                }
            }
        };
        if (KeyguardFeatureOption.isSupportFaceUnlock() && KeyguardFeatureOption.isSupportMotorHardWare()) {
            this.mMotorManager = (MotorManager) this.mContext.getSystemService("motor");
            int motorStateBySystemApp = this.mMotorManager.getMotorStateBySystemApp();
            this.mMotorDown = motorStateBySystemApp == 0 || motorStateBySystemApp == -1 || motorStateBySystemApp == -5;
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(ACTION_MOTOR_DOWNING);
            this.mContext.registerReceiver(this.mMotorStateReceiver, intentFilter);
        }
    }

    public void downMotor() {
        if (KeyguardFeatureOption.isSupportFaceUnlock() && this.mMotorManager != null && KeyguardFeatureOption.isSupportMotorHardWare() && !this.mMotorDown) {
            this.mMotorDown = true;
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "downMotor");
            this.mMotorManager.downMotorBySystemApp(MOTOR_CONTROL_TAG);
            sWorkerHandler.removeCallbacks(this.mRecheckTask);
        }
    }

    public void upMotor() {
        if (KeyguardFeatureOption.isSupportFaceUnlock() && this.mMotorManager != null && KeyguardFeatureOption.isSupportMotorHardWare() && this.mMotorDown) {
            this.mMotorDown = false;
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "upMotor");
            this.mMotorManager.upMotorBySystemApp(MOTOR_CONTROL_TAG);
            sWorkerHandler.removeCallbacks(this.mRecheckTask);
            sWorkerHandler.postDelayed(this.mRecheckTask, 10000L);
        }
    }
}
