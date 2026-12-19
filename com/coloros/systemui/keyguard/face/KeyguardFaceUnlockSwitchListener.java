package com.coloros.systemui.keyguard.face;

import android.content.Context;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.HandlerThread;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.keyguard.settingsvalue.FaceUnlockSettingsValueProxy;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardFaceUnlockSwitchListener extends KeyguardUpdateMonitorCallback {
    private static final String TAG = "KeyguardFaceUnlockSwitchListener";
    protected static final Handler sWorkerHandler;
    protected static final HandlerThread sWorkerThread = new HandlerThread("Keyguard FaceUnlock WorkerThread");
    protected Context mContext;
    protected boolean mFaceUnlockCustomizeDisable;
    protected boolean mFaceUnlockEnable;
    protected boolean mFaceUnlockFillLightEnable;
    protected boolean mFaceUnlockSlideToDetect;
    protected boolean mFaceUnlockStayOn;
    private ContentObserver mFaceUnlockSwitchObserver = new ContentObserver(sWorkerHandler) { // from class: com.coloros.systemui.keyguard.face.KeyguardFaceUnlockSwitchListener.1
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            KeyguardFaceUnlockSwitchListener.this.handleFaceUnlockSwitchChange(true);
        }
    };
    private ContentObserver mFaceUnlockStayOnSwitchObserver = new ContentObserver(sWorkerHandler) { // from class: com.coloros.systemui.keyguard.face.KeyguardFaceUnlockSwitchListener.2
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            KeyguardFaceUnlockSwitchListener.this.handleFaceUnlockStayOnSwitchChange();
        }
    };
    private ContentObserver mFaceUnlockFillLightSwitchObserver = new ContentObserver(sWorkerHandler) { // from class: com.coloros.systemui.keyguard.face.KeyguardFaceUnlockSwitchListener.3
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            KeyguardFaceUnlockSwitchListener.this.handleFaceUnlockFillLightSwitchChange();
        }
    };
    private ContentObserver mFaceUnlockCustomizeDisableSwitchObserver = new ContentObserver(sWorkerHandler) { // from class: com.coloros.systemui.keyguard.face.KeyguardFaceUnlockSwitchListener.4
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            KeyguardFaceUnlockSwitchListener.this.handleFaceUnlockCustomizeDisableSwitchChange(true);
        }
    };

    static {
        sWorkerThread.start();
        sWorkerHandler = new Handler(sWorkerThread.getLooper());
    }

    protected KeyguardFaceUnlockSwitchListener(Context context) {
        this.mContext = context;
        if (KeyguardFeatureOption.isSupportFaceUnlock()) {
            MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(FaceUnlockSettingsValueProxy.KEY_FACEUNLOCK_SWITCH), false, this.mFaceUnlockSwitchObserver, -2);
            MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(FaceUnlockSettingsValueProxy.KEY_FACEUNLOCK_STAYON_SWITCH), false, this.mFaceUnlockStayOnSwitchObserver, -2);
            MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(FaceUnlockSettingsValueProxy.KEY_FACEUNLOCK_SCREEN_FILL_LIGHT_SWITCH), false, this.mFaceUnlockFillLightSwitchObserver, -2);
            handleFaceUnlockSwitchChange(false);
            handleFaceUnlockStayOnSwitchChange();
            handleFaceUnlockFillLightSwitchChange();
            MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri(FaceUnlockSettingsValueProxy.KEY_FACEUNLOCK_CUSTOMIZE_SWITCH), false, this.mFaceUnlockCustomizeDisableSwitchObserver, -2);
            handleFaceUnlockCustomizeDisableSwitchChange(false);
        }
    }

    protected void handleFaceUnlockStayOnSwitchChange() {
        if (KeyguardFeatureOption.isSupportMotorHardWare()) {
            handleFaceUnlockSlideToDetectSwitchChange();
            return;
        }
        int faceUnlockStayOnSwitchEnable = FaceUnlockSettingsValueProxy.getFaceUnlockStayOnSwitchEnable(this.mContext);
        boolean zIsSupportFaceUnlock = KeyguardFeatureOption.isSupportFaceUnlock();
        this.mFaceUnlockStayOn = zIsSupportFaceUnlock && faceUnlockStayOnSwitchEnable == 1;
        KgdLogUtil.normal(TAG, "handleFaceUnlockStayOnSwitchChange : val=" + faceUnlockStayOnSwitchEnable + " , enable=" + this.mFaceUnlockStayOn + " , supportFaceUnlock=" + zIsSupportFaceUnlock);
    }

    protected void handleFaceUnlockSwitchChange(boolean z) {
        int faceUnlockSwitchEnable = FaceUnlockSettingsValueProxy.getFaceUnlockSwitchEnable(this.mContext);
        boolean zIsSupportFaceUnlock = KeyguardFeatureOption.isSupportFaceUnlock();
        this.mFaceUnlockEnable = zIsSupportFaceUnlock && faceUnlockSwitchEnable == 1 && !this.mFaceUnlockCustomizeDisable;
        KgdLogUtil.normal(TAG, "handleFaceUnlockSwitchChange : val=" + faceUnlockSwitchEnable + " , enable=" + this.mFaceUnlockEnable + " , supportFaceUnlock=" + zIsSupportFaceUnlock + " , customizeDisable=" + this.mFaceUnlockCustomizeDisable);
    }

    protected void handleFaceUnlockFillLightSwitchChange() {
        int faceUnlockFillLightSwitchEnable = FaceUnlockSettingsValueProxy.getFaceUnlockFillLightSwitchEnable(this.mContext);
        this.mFaceUnlockFillLightEnable = KeyguardFeatureOption.isSupportFaceUnlock() && faceUnlockFillLightSwitchEnable == 1;
        KgdLogUtil.normal(TAG, "handleFaceUnlockFillLightSwitchChange : val=" + faceUnlockFillLightSwitchEnable + " , enable=" + this.mFaceUnlockFillLightEnable);
    }

    protected void handleFaceUnlockCustomizeDisableSwitchChange(boolean z) {
        int faceunlockCustomizeSwitchEnable = FaceUnlockSettingsValueProxy.getFaceunlockCustomizeSwitchEnable(this.mContext);
        this.mFaceUnlockCustomizeDisable = faceunlockCustomizeSwitchEnable == 1;
        handleFaceUnlockSwitchChange(z);
        KgdLogUtil.normal(TAG, "handleFaceUnlockCustomizeDisableSwitchChange : val=" + faceunlockCustomizeSwitchEnable + " , disable=" + this.mFaceUnlockCustomizeDisable);
    }

    protected void handleFaceUnlockSlideToDetectSwitchChange() {
        this.mFaceUnlockSlideToDetect = KeyguardFeatureOption.isSupportFaceUnlock() && FaceUnlockSettingsValueProxy.getFaceUnlockStayOnSwitchEnable(this.mContext) == 1;
        KgdLogUtil.normal(TAG, "handleFaceUnlockSlideToDetectSwitchChange : SlideToDetect=" + this.mFaceUnlockSlideToDetect);
    }

    public boolean isFaceUnlockByScreenOn() {
        return !this.mFaceUnlockSlideToDetect;
    }

    public boolean isFaceUnlockEnable() {
        return this.mFaceUnlockEnable;
    }

    public boolean isFaceUnlockFillLightEnable() {
        return this.mFaceUnlockFillLightEnable;
    }

    public boolean isFaceUnlockStayOn() {
        return this.mFaceUnlockStayOn;
    }
}
