package com.coloros.systemui.blackscreen.controller;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.qs.util.QsSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class BrightnessController implements IBrightness {
    private static final int BRIGHTNESS_DARK = 5;
    private static final long DELAY_LOWER_BRIGHTNESS = 3000;
    private static final String TAG = "BrightnessController";
    private Context mContext;
    private int mTargetBrightness;
    private final TelephonyManager mTm;
    private int mUserBrightness;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final PhoneStateListener mListener = new PhoneStateListener() { // from class: com.coloros.systemui.blackscreen.controller.BrightnessController.1
        @Override // android.telephony.PhoneStateListener
        public void onCallStateChanged(int i, String str) {
            super.onCallStateChanged(i, str);
            LogUtil.normal(LogUtil.TAG_STATUSBAR, BrightnessController.TAG, "onCallStateChanged() state = " + i);
            if (BrightnessController.this.mCallState == i) {
                return;
            }
            BrightnessController.this.mCallState = i;
            if (i == 0) {
                BrightnessController.this.onDark();
            } else {
                if (i != 1) {
                    return;
                }
                BrightnessController.this.onLight();
            }
        }
    };
    private int mCallState = 0;
    private Runnable mLowerBrightness = new Runnable() { // from class: com.coloros.systemui.blackscreen.controller.-$$Lambda$BrightnessController$MCfqwSl8jJfuX6Fq87k4bg-x_i8
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$0$BrightnessController();
        }
    };

    public /* synthetic */ void lambda$new$0$BrightnessController() {
        QsSettingsValueProxy.setBrightness(this.mContext, this.mTargetBrightness);
    }

    public BrightnessController(Context context) {
        this.mContext = context;
        this.mTm = (TelephonyManager) context.getSystemService("phone");
    }

    @Override // com.coloros.systemui.blackscreen.controller.IBrightness
    public void onInit() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onInit()");
        this.mUserBrightness = QsSettingsValueProxy.getBrightness(this.mContext, 0);
        this.mTargetBrightness = Math.min(this.mUserBrightness, 5);
        this.mHandler.postDelayed(this.mLowerBrightness, DELAY_LOWER_BRIGHTNESS);
        this.mTm.listen(this.mListener, 32);
    }

    @Override // com.coloros.systemui.blackscreen.controller.IBrightness
    public void onDestroy() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onDestroy()");
        if (this.mHandler.hasCallbacks(this.mLowerBrightness)) {
            this.mHandler.removeCallbacks(this.mLowerBrightness);
        }
        QsSettingsValueProxy.setBrightness(this.mContext, this.mUserBrightness);
        this.mTm.listen(this.mListener, 0);
    }

    @Override // com.coloros.systemui.blackscreen.controller.IBrightness
    public void onLight() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onLight()");
        if (this.mHandler.hasCallbacks(this.mLowerBrightness)) {
            this.mHandler.removeCallbacks(this.mLowerBrightness);
        }
        QsSettingsValueProxy.setBrightness(this.mContext, this.mUserBrightness);
    }

    @Override // com.coloros.systemui.blackscreen.controller.IBrightness
    public void onDark() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onDark()");
        QsSettingsValueProxy.setBrightness(this.mContext, this.mTargetBrightness);
    }

    @Override // com.coloros.systemui.blackscreen.controller.IBrightness
    public void onLightBriefly() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onLightBriefly()");
        if (this.mHandler.hasCallbacks(this.mLowerBrightness)) {
            this.mHandler.removeCallbacks(this.mLowerBrightness);
        }
        QsSettingsValueProxy.setBrightness(this.mContext, this.mUserBrightness);
        this.mHandler.postDelayed(this.mLowerBrightness, DELAY_LOWER_BRIGHTNESS);
    }
}
