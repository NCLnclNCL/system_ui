package com.coloros.systemui.keyguard.onscreenfingerprint;

import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.PowerManager;
import android.os.SystemProperties;
import android.provider.Settings;
import android.util.Spline;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.shared.system.MetricsLoggerCompat;
import com.android.systemui.statusbar.notification.stack.StackStateAnimator;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureData;
import com.coloros.systemui.aod.focusmode.FocusConstants;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.keyguard.combineunlock.KeyguardCombineUnlockMediator;
import com.coloros.wallpapersetter.ImageProcess;

/* JADX INFO: loaded from: classes2.dex */
public class OnScreenBrightnessUtils {
    public static final float ALPHA_BASE = 0.2f;
    public static final float ALPHA_COEFFICIENT = 1.6f;
    private static final int ALPHA_IN_AOD = 108;
    private static final int DIM_LAYER_MAX_ALPHA = 255;
    public static final float ICONALPHA_COEFFICIENT = 1.94f;
    private static final int ICONALPHA_IN_AOD = 209;
    private static final int MAX_ALPHA_VALUE = 255;
    private static final int MAX_DEFAULT_BRIGHTNESS = 1023;
    private static final int MIN_ALPHA_VALUE = 82;
    private static final String TAG = "OnScreenBrightnessUtils";
    private static OnScreenBrightnessUtils sInstance;
    private static Spline sMonotoneCubicSpline;
    private OnScreenFingerprintOpticalAnimCtrl mAnimCtrl;
    private Context mContext;
    private OnScreenFingerprintIcon mFingerprintIcon;
    private int mLastBrightness;
    private OnScreenDimLayer mOnScreenDimLayer;
    private PowerManager mPowerManager;
    private boolean mRegistered;
    private KeyguardUpdateMonitor mUpdateMonitor;
    private static final int[][] mBrightnessAlphaDimLayerLut = {new int[]{0, 255}, new int[]{1, 238}, new int[]{2, 232}, new int[]{3, 230}, new int[]{4, 229}, new int[]{6, 228}, new int[]{10, MetricsLoggerCompat.OVERVIEW_ACTIVITY}, new int[]{20, 213}, new int[]{30, 206}, new int[]{45, 198}, new int[]{70, 183}, new int[]{100, 173}, new int[]{StackStateAnimator.ANIMATION_DURATION_CLOSE_REMOTE_INPUT, AodSignatureData.FONT_SIZE_BIG}, new int[]{227, 138}, new int[]{300, 128}, new int[]{400, 110}, new int[]{500, 91}, new int[]{ImageProcess.BRIGHT_WALLPAPER_BRIGHTNESS, 80}, new int[]{FocusConstants.CLOCK_DEFAULT_POSITION_5, 56}, new int[]{1023, 24}};
    private static final float[] mBrightnessAlphaDimLayerLutIndexX = {0.0f, 150.0f, 190.0f, 230.0f, 270.0f, 310.0f, 350.0f, 400.0f, 450.0f, 500.0f, 600.0f, 700.0f, 900.0f, 1100.0f, 1300.0f, 1400.0f, 1500.0f, 1700.0f, 1900.0f, 2047.0f};
    private static final float[] mBrightnessAlphaDimLayerLutIndexY = {255.0f, 238.0f, 235.0f, 230.0f, 225.0f, 218.0f, 215.0f, 211.0f, 208.0f, 205.0f, 195.0f, 184.0f, 163.0f, 144.0f, 123.0f, 112.0f, 101.0f, 78.0f, 56.0f, 35.0f};
    private static final String REAL_SCREEN_BRIGHTNESS = "real_screen_brightness";
    private static final Uri BRIGHTNESS_REAL = MultiUserContentHelper.getSystemUri(REAL_SCREEN_BRIGHTNESS);
    private static final float MAX_BRIGHTNESS = SystemProperties.getInt("sys.oppo.multibrightness", 1023);
    private float mDimLayerAlpha = 0.8f;
    private ContentObserver mBrightnessObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenBrightnessUtils.1
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            onChange(z, null);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z, Uri uri) {
            super.onChange(z);
            if (z) {
                return;
            }
            OnScreenBrightnessUtils.this.updateDimAlpha();
        }
    };

    private OnScreenBrightnessUtils(Context context) {
        this.mContext = context;
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
        this.mAnimCtrl = OnScreenFingerprintOpticalAnimCtrl.getInstance(context);
        this.mPowerManager = (PowerManager) this.mContext.getSystemService("power");
    }

    public static OnScreenBrightnessUtils getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new OnScreenBrightnessUtils(context);
        }
        return sInstance;
    }

    void updateDimAlpha() {
        int screenBrightness = getScreenBrightness();
        if (screenBrightness != this.mLastBrightness) {
            this.mLastBrightness = screenBrightness;
            updateScreenDimLayerAlpha(screenBrightness);
            updateFingerprintIconAlpha(screenBrightness);
        }
    }

    public void registerOberver(int i) {
        try {
            if (this.mRegistered) {
                return;
            }
            ContentResolver contentResolver = this.mContext.getContentResolver();
            contentResolver.unregisterContentObserver(this.mBrightnessObserver);
            contentResolver.registerContentObserver(BRIGHTNESS_REAL, false, this.mBrightnessObserver, i);
            this.mRegistered = true;
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "register mBrightnessObserver error!");
        }
    }

    public void unregisterOberver() {
        try {
            if (this.mRegistered) {
                this.mContext.getContentResolver().unregisterContentObserver(this.mBrightnessObserver);
                this.mRegistered = false;
            }
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "unregister mBrightnessObserver error!");
        }
    }

    public int getScreenBrightness() {
        return Settings.System.getIntForUser(this.mContext.getContentResolver(), REAL_SCREEN_BRIGHTNESS, 0, -2);
    }

    public void setOnScreenDimLayer(OnScreenDimLayer onScreenDimLayer) {
        this.mOnScreenDimLayer = onScreenDimLayer;
    }

    public void setOnScreenFingerprintIcon(OnScreenFingerprintIcon onScreenFingerprintIcon) {
        this.mFingerprintIcon = onScreenFingerprintIcon;
    }

    public void updateScreenDimLayerAlpha(int i) {
        if (this.mOnScreenDimLayer != null) {
            float fBrightnessToAlphaForDimLayer = brightnessToAlphaForDimLayer(i);
            if (FeatureOption.isPlatformMtk() && !KeyguardFeatureOption.isDisableAppDimLayer()) {
                OnScreenFingerprintControl.getInstanace(this.mContext).updateDimLayerAlpha(fBrightnessToAlphaForDimLayer);
            } else {
                this.mOnScreenDimLayer.updateDimLayerAlpha(fBrightnessToAlphaForDimLayer);
            }
        }
    }

    private float brightnessToAlphaForDimLayer(int i) {
        int iInterpolate;
        if (i == 0 || i == 1) {
            return this.mDimLayerAlpha;
        }
        if (KeyguardFeatureOption.isSupportIndexBrightness()) {
            if (sMonotoneCubicSpline == null) {
                sMonotoneCubicSpline = Spline.createMonotoneCubicSpline(mBrightnessAlphaDimLayerLutIndexX, mBrightnessAlphaDimLayerLutIndexY);
            }
            this.mDimLayerAlpha = sMonotoneCubicSpline.interpolate(i) / 255.0f;
        } else {
            int length = mBrightnessAlphaDimLayerLut.length;
            int i2 = 0;
            while (i2 < length && mBrightnessAlphaDimLayerLut[i2][0] < i) {
                i2++;
            }
            if (i2 == 0) {
                iInterpolate = mBrightnessAlphaDimLayerLut[0][1];
            } else if (i2 == length) {
                iInterpolate = mBrightnessAlphaDimLayerLut[length - 1][1];
            } else {
                int[][] iArr = mBrightnessAlphaDimLayerLut;
                int i3 = i2 - 1;
                iInterpolate = interpolate(i, iArr[i3][0], iArr[i2][0], iArr[i3][1], iArr[i2][1]);
            }
            this.mDimLayerAlpha = iInterpolate / 255.0f;
        }
        return this.mDimLayerAlpha;
    }

    private int interpolate(int i, int i2, int i3, int i4, int i5) {
        int i6 = i5 - i4;
        int i7 = i - i2;
        int i8 = ((i6 * 2) * i7) / (i3 - i2);
        int i9 = i8 / 2;
        return i4 + i9 + (i8 % 2) + ((i2 == i3 || i5 == i4) ? 0 : (((i7 * 2) * (i - i3)) / i6) / (i2 - i3));
    }

    private int repackAlpha(float f) {
        return Math.max(82, Math.min((int) (f * 255.0f), 255));
    }

    public void updateFingerprintIconAlpha(int i) {
        float f = i;
        int iRepackAlpha = repackAlpha(((f / MAX_BRIGHTNESS) * 1.6f) + 0.2f);
        int iRepackAlpha2 = repackAlpha(((f / MAX_BRIGHTNESS) * 1.6f) + 0.388f);
        PowerManager powerManager = this.mPowerManager;
        if (powerManager != null && !powerManager.isScreenOn()) {
            iRepackAlpha = 108;
            iRepackAlpha2 = ICONALPHA_IN_AOD;
        }
        OnScreenFingerprintIcon onScreenFingerprintIcon = this.mFingerprintIcon;
        if (onScreenFingerprintIcon != null) {
            onScreenFingerprintIcon.setIconAlpha(iRepackAlpha2);
        }
        OnScreenFingerprintOpticalAnimCtrl onScreenFingerprintOpticalAnimCtrl = this.mAnimCtrl;
        if (onScreenFingerprintOpticalAnimCtrl != null) {
            onScreenFingerprintOpticalAnimCtrl.setPressedAnimAlpha(iRepackAlpha);
        }
        KeyguardCombineUnlockMediator.getInstance(this.mContext).setAlpha(iRepackAlpha);
        LogUtil.internal(LogUtil.TAG_KEYGUARD, TAG, "Update alpha: brightness=" + i + " alpha=" + iRepackAlpha + " iconAlpha=" + iRepackAlpha2);
    }
}
