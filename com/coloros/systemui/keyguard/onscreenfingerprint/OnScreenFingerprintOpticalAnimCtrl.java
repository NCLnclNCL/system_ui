package com.coloros.systemui.keyguard.onscreenfingerprint;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.ViewGroup;
import android.view.WindowManager;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.settingslib.wifi.AccessPoint;
import com.android.systemui.R;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.helper.KeyguardTipsController;
import com.coloros.systemui.keyguard.statistic.KeyguardStatistic;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.view.ColorAnimationDrawable;
import com.coloros.systemui.keyguard.wallpaper.WallpaperColorManager;
import com.coloros.systemui.keyguard.wallpaper.WallpaperColorManagerCallback;

/* JADX INFO: loaded from: classes2.dex */
public class OnScreenFingerprintOpticalAnimCtrl {
    private static final int ANIM_TYPE_FADE_IN = 2;
    private static final int ANIM_TYPE_FADE_OUT = 4;
    private static final int ANIM_TYPE_PRESSED = 8;
    private static final float DEFAULT_SCALE_RATE = 1.0f;
    private static final float PADDING_SCALE_RATE = 1.6f;
    private static final String PRESSED_PREFIX = "kgd_osfingerprint_element";
    private static final String SOUND_PREFIX = "kgd_osfp_touch_sound_";
    private static final String TAG = "OnScreenFingerprintOpticalAnimCtrl";
    private static volatile OnScreenFingerprintOpticalAnimCtrl sInstance;
    private boolean mBouncerShowing;
    private Context mContext;
    private ColorAnimationDrawable mFadeInAnimDrawable;
    private ColorAnimationDrawable mFadeOutAnimDrawable;
    private OnScreenFingerprintIcon mFpIcon;
    private Drawable mImMobileDrawable;
    private boolean mOnDreamingStart;
    private OnScreenFingerprintControl mOnScreenFingerprintControl;
    private ColorAnimationDrawable mPressedAnimDrawable;
    private int mPressedAnimDrawableAlpha;
    private boolean mScreenTurnedOff;
    int mThemeStyle;
    private KeyguardUpdateMonitor mUpdateMonitor;
    private boolean mNeedDoFadeInAnimation = true;
    private Runnable mDcsRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFingerprintOpticalAnimCtrl$B6lJ3z8Bo6fiLYZLsYErnDD_mrI
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$0$OnScreenFingerprintOpticalAnimCtrl();
        }
    };
    private int mFpIconColor = -1;
    private WallpaperColorManagerCallback mCallback = new WallpaperColorManagerCallback() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintOpticalAnimCtrl.1
        @Override // com.coloros.systemui.keyguard.wallpaper.WallpaperColorManagerCallback
        public void onColorChanged(boolean z, int i) {
            KgdLogUtil.normal(OnScreenFingerprintOpticalAnimCtrl.TAG, "onColorChanged color = " + Integer.toHexString(i));
            OnScreenFingerprintOpticalAnimCtrl.this.mFpIconColor = i;
            OnScreenFingerprintOpticalAnimCtrl.this.updateFpIconColor();
        }

        @Override // com.coloros.systemui.keyguard.wallpaper.WallpaperColorManagerCallback
        public Rect getRect() {
            int realScreenWidth = KeyguardUtils.getKeyguardUtils(OnScreenFingerprintOpticalAnimCtrl.this.mContext).getRealScreenWidth() / 2;
            int realScreenHeight = (KeyguardUtils.getKeyguardUtils(OnScreenFingerprintOpticalAnimCtrl.this.mContext).getRealScreenHeight() - OnScreenFingerprintControl.sIconMarginBottom) + 87;
            Rect rect = new Rect(realScreenWidth - 87, realScreenHeight - 174, realScreenWidth + 87, realScreenHeight);
            KgdLogUtil.normal(OnScreenFingerprintOpticalAnimCtrl.TAG, "rect = " + rect);
            return rect;
        }
    };
    private final ColorAnimationDrawable.OnAnimationDrawableListener mFadeInAnimationDrawableListener = new ColorAnimationDrawable.OnAnimationDrawableListener() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintOpticalAnimCtrl.2
        @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
        public void oAnimationDrawableStart() {
        }

        @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
        public void onAnimationDrawableStop() {
        }

        @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
        public void onAnimationDrawableEnd() {
            OnScreenFingerprintOpticalAnimCtrl.this.restoreIconDrawable(true);
        }
    };
    private final ColorAnimationDrawable.OnAnimationDrawableListener mFadeOutAnimationDrawableListener = new ColorAnimationDrawable.OnAnimationDrawableListener() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintOpticalAnimCtrl.3
        @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
        public void oAnimationDrawableStart() {
        }

        @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
        public void onAnimationDrawableStop() {
        }

        @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.OnAnimationDrawableListener
        public void onAnimationDrawableEnd() {
            if (OnScreenFingerprintOpticalAnimCtrl.this.mOnScreenFingerprintControl != null) {
                OnScreenFingerprintOpticalAnimCtrl.this.mOnScreenFingerprintControl.endDraw();
            }
        }
    };
    private final KeyguardUpdateMonitorCallback mThemeChangeCallback = new KeyguardUpdateMonitorCallback() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintOpticalAnimCtrl.4
        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onColorOSThemeChanged() {
            if (OnScreenFingerprintOpticalAnimCtrl.this.mThemeStyle != 0) {
                OnScreenFingerprintOpticalAnimCtrl onScreenFingerprintOpticalAnimCtrl = OnScreenFingerprintOpticalAnimCtrl.this;
                onScreenFingerprintOpticalAnimCtrl.loadAnimDrawables(onScreenFingerprintOpticalAnimCtrl.mThemeStyle);
            } else {
                KgdLogUtil.normal(OnScreenFingerprintOpticalAnimCtrl.TAG, "Fingerprint switch hasn't turn on.");
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onKeyguardBouncerChanged(boolean z) {
            OnScreenFingerprintOpticalAnimCtrl.this.mBouncerShowing = z;
            OnScreenFingerprintOpticalAnimCtrl.this.updateFpIconColor();
        }
    };

    public /* synthetic */ void lambda$new$0$OnScreenFingerprintOpticalAnimCtrl() {
        OnScreenFingerprintIcon onScreenFingerprintIcon = this.mFpIcon;
        if (onScreenFingerprintIcon != null) {
            onScreenFingerprintIcon.updateUserDataCollectionForFp();
        }
    }

    private OnScreenFingerprintOpticalAnimCtrl(Context context) {
        this.mContext = context;
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        this.mUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mThemeChangeCallback);
        WallpaperColorManager.getInstance().registerCallback(this.mCallback);
    }

    public static OnScreenFingerprintOpticalAnimCtrl getInstance(Context context) {
        if (sInstance == null) {
            synchronized (OnScreenFingerprintOpticalAnimCtrl.class) {
                if (sInstance == null) {
                    sInstance = new OnScreenFingerprintOpticalAnimCtrl(context);
                }
            }
        }
        return sInstance;
    }

    public int getFadeOutAnimTime() {
        ColorAnimationDrawable colorAnimationDrawable = this.mFadeOutAnimDrawable;
        if (colorAnimationDrawable != null) {
            return colorAnimationDrawable.getNumberOfFrames() * this.mFadeOutAnimDrawable.getDuration(0);
        }
        return 0;
    }

    public void setOnScreenFingerprintControl(OnScreenFingerprintControl onScreenFingerprintControl) {
        this.mOnScreenFingerprintControl = onScreenFingerprintControl;
    }

    public void setOnScreenFingerprintIcon(OnScreenFingerprintIcon onScreenFingerprintIcon) {
        this.mFpIcon = onScreenFingerprintIcon;
    }

    public int getAnimConfigIdentifier(String str, String str2) {
        Resources resources = this.mContext.getResources();
        String packageName = this.mContext.getPackageName();
        if (!TextUtils.isEmpty(str)) {
            return resources.getIdentifier(PRESSED_PREFIX + this.mThemeStyle + str, str2, packageName);
        }
        return resources.getIdentifier(SOUND_PREFIX + this.mThemeStyle, str2, packageName);
    }

    private ColorAnimationDrawable.Options getOptions(int i) {
        String string;
        int integer;
        Resources resources = this.mContext.getResources();
        int integer2 = 2;
        boolean z = true;
        if (i != 2) {
            if (i != 4) {
                if (i != 8) {
                    string = null;
                    integer = -1;
                } else if (KeyguardFeatureOption.isFingerprintGlobalThemeEnable()) {
                    string = resources.getString(R.string.kgd_osfingerprint_anim_name);
                    integer = resources.getInteger(R.integer.kgd_osfingerprint_anim_frames);
                    integer2 = resources.getInteger(R.integer.kgd_osfingerprint_anim_rate);
                    z = resources.getBoolean(R.bool.kgd_osfingerprint_anim_oneshot);
                } else {
                    String string2 = resources.getString(getAnimConfigIdentifier("_anim_name", "string"));
                    int integer3 = resources.getInteger(getAnimConfigIdentifier("_anim_frames", "integer"));
                    integer2 = resources.getInteger(getAnimConfigIdentifier("_anim_rate", "integer"));
                    z = resources.getBoolean(getAnimConfigIdentifier("_oneshot", "bool"));
                    string = string2;
                    integer = integer3;
                }
            } else if (KeyguardFeatureOption.isFingerprintGlobalThemeEnable()) {
                string = resources.getString(R.string.kgd_fingerprint_fadeout_anim_name);
                integer = resources.getInteger(R.integer.kgd_fingerprint_fadeout_anim_frames);
                integer2 = resources.getInteger(R.integer.kgd_fingerprint_fadeout_anim_rate);
            } else {
                string = resources.getString(R.string.kgd_osfingerprint_fadeout_anim_name);
                integer = resources.getInteger(R.integer.kgd_osfingerprint_fadeout_anim_frames);
                integer2 = resources.getInteger(R.integer.kgd_osfingerprint_fadeout_anim_rate);
            }
        } else if (KeyguardFeatureOption.isFingerprintGlobalThemeEnable()) {
            string = resources.getString(R.string.kgd_fingerprint_fadein_anim_name);
            integer = resources.getInteger(R.integer.kgd_fingerprint_fadein_anim_frames);
            integer2 = resources.getInteger(R.integer.kgd_fingerprint_fadein_anim_rate);
        } else {
            string = resources.getString(R.string.kgd_osfingerprint_fadein_anim_name);
            integer = resources.getInteger(R.integer.kgd_osfingerprint_fadein_anim_frames);
            integer2 = resources.getInteger(R.integer.kgd_osfingerprint_fadein_anim_rate);
        }
        return new ColorAnimationDrawable.Options(string, integer, integer2, z);
    }

    public void loadAnimDrawables(int i) {
        this.mThemeStyle = i;
        this.mFadeInAnimDrawable = new ColorAnimationDrawable(this.mContext, getOptions(2));
        this.mFadeInAnimDrawable.setOnAnimationDrawableListener(this.mFadeInAnimationDrawableListener);
        this.mFadeOutAnimDrawable = new ColorAnimationDrawable(this.mContext, getOptions(4));
        this.mFadeOutAnimDrawable.setOnAnimationDrawableListener(this.mFadeOutAnimationDrawableListener);
        this.mPressedAnimDrawable = new ColorAnimationDrawable(this.mContext, getOptions(8));
        this.mPressedAnimDrawable.scale(getScalePressedAnim());
        this.mPressedAnimDrawable.setAlpha(this.mPressedAnimDrawableAlpha);
        Resources resources = this.mContext.getResources();
        if (KeyguardFeatureOption.isFingerprintGlobalThemeEnable()) {
            this.mImMobileDrawable = resources.getDrawable(R.drawable.kgd_onscreen_fingerprint_global_icon, null);
        } else {
            this.mImMobileDrawable = resources.getDrawable(R.drawable.kgd_osfingerprint_fadein_23, null);
        }
    }

    private float getScalePressedAnim() {
        OnScreenFingerprintIcon onScreenFingerprintIcon;
        int[] drawableWH = this.mPressedAnimDrawable.getDrawableWH();
        if (drawableWH == null || this.mOnScreenFingerprintControl == null || (onScreenFingerprintIcon = this.mFpIcon) == null || drawableWH[1] == 0) {
            return 1.0f;
        }
        ViewGroup.LayoutParams layoutParams = onScreenFingerprintIcon.getLayoutParams();
        if (!(layoutParams instanceof WindowManager.LayoutParams)) {
            return 1.0f;
        }
        float f = (((WindowManager.LayoutParams) layoutParams).y + 540.0f) / (drawableWH[1] / 2.0f);
        if (f < 1.0f) {
            f *= 1.6f;
        }
        if (f > 1.0f) {
            f = 1.0f;
        }
        KgdLogUtil.normal(TAG, "tryToScalePressedAnim, mPressedIconScaleRate = " + f);
        return f;
    }

    private void execInMainThread(Runnable runnable) {
        if (this.mOnScreenFingerprintControl != null) {
            OnScreenFingerprintControl.execInMainThread(runnable);
        }
    }

    private void startFadeInAnimation() {
        execInMainThread(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFingerprintOpticalAnimCtrl$-tQJRJsKa17pWjQ8z0oixqXIKHc
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$startFadeInAnimation$1$OnScreenFingerprintOpticalAnimCtrl();
            }
        });
    }

    public /* synthetic */ void lambda$startFadeInAnimation$1$OnScreenFingerprintOpticalAnimCtrl() {
        ColorAnimationDrawable colorAnimationDrawable;
        if (this.mFpIcon == null || (colorAnimationDrawable = this.mFadeInAnimDrawable) == null || colorAnimationDrawable.isRunning()) {
            return;
        }
        if (!AodFeatureOptions.isSupportRamLessAod() && this.mNeedDoFadeInAnimation && !this.mOnScreenFingerprintControl.isTouchDownNow()) {
            if (this.mFpIcon.getDrawable() == this.mImMobileDrawable && !this.mScreenTurnedOff) {
                KgdLogUtil.normal(TAG, "unnecessary to start fade in animation");
                return;
            }
            KgdLogUtil.normal(TAG, "startFadeInAnimation");
            this.mFpIcon.setImageDrawable(this.mFadeInAnimDrawable);
            this.mFadeInAnimDrawable.start();
            if (this.mScreenTurnedOff && this.mOnDreamingStart) {
                this.mNeedDoFadeInAnimation = false;
            }
        } else {
            KgdLogUtil.normal(TAG, "show last frame in FadeInAnimation ");
            this.mFpIcon.setImageDrawable(this.mImMobileDrawable);
        }
        if (this.mScreenTurnedOff && this.mOnDreamingStart) {
            KeyguardStatistic.sendEventData(this.mContext, KeyguardStatistic.EVENT_FP_TOTAL_SCREEN_OFF_SHOW_COUNTS, null);
        }
    }

    public void startPressedAnimation() {
        KeyguardTipsController.getInstance(this.mContext).displayKeyguardTips(-1);
        stopOpticalAnimation();
        this.mOnScreenFingerprintControl.requestDraw();
        execInMainThread(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFingerprintOpticalAnimCtrl$RUK7MGWbC09s8WrUQJKKgm-JZxQ
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$startPressedAnimation$2$OnScreenFingerprintOpticalAnimCtrl();
            }
        });
    }

    public /* synthetic */ void lambda$startPressedAnimation$2$OnScreenFingerprintOpticalAnimCtrl() {
        ColorAnimationDrawable colorAnimationDrawable;
        if (this.mFpIcon == null || (colorAnimationDrawable = this.mPressedAnimDrawable) == null || colorAnimationDrawable.isRunning()) {
            return;
        }
        KgdLogUtil.normal(TAG, "startPressedAnimation");
        this.mFpIcon.setImageDrawable(this.mPressedAnimDrawable);
        this.mPressedAnimDrawable.start();
    }

    public void startFadeOutAnimation() {
        if (AodFeatureOptions.isSupportRamLessAod()) {
            return;
        }
        this.mOnScreenFingerprintControl.requestDraw();
        execInMainThread(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFingerprintOpticalAnimCtrl$MLSIZnvRhaIcbDypoa75vrsUtps
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$startFadeOutAnimation$3$OnScreenFingerprintOpticalAnimCtrl();
            }
        });
    }

    public /* synthetic */ void lambda$startFadeOutAnimation$3$OnScreenFingerprintOpticalAnimCtrl() {
        ColorAnimationDrawable colorAnimationDrawable;
        if (this.mFpIcon == null || (colorAnimationDrawable = this.mFadeOutAnimDrawable) == null || colorAnimationDrawable.isRunning()) {
            return;
        }
        KgdLogUtil.normal(TAG, "startFadeOutAnimation");
        this.mFpIcon.setImageDrawable(this.mFadeOutAnimDrawable);
        this.mFadeOutAnimDrawable.start();
    }

    public void stopOpticalAnimation() {
        stopFadeInAnimation();
        stopFadeOutAnimation();
    }

    private void stopFadeInAnimation() {
        ColorAnimationDrawable colorAnimationDrawable = this.mFadeInAnimDrawable;
        if (colorAnimationDrawable == null || !colorAnimationDrawable.isRunning()) {
            return;
        }
        execInMainThread(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFingerprintOpticalAnimCtrl$awUzt_dxY9Ry17J-GdWTPWQRAyI
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$stopFadeInAnimation$4$OnScreenFingerprintOpticalAnimCtrl();
            }
        });
    }

    public /* synthetic */ void lambda$stopFadeInAnimation$4$OnScreenFingerprintOpticalAnimCtrl() {
        KgdLogUtil.normal(TAG, "stopFadeInAnimation");
        this.mFadeInAnimDrawable.stop();
    }

    public void stopFadeOutAnimation() {
        ColorAnimationDrawable colorAnimationDrawable = this.mFadeOutAnimDrawable;
        if (colorAnimationDrawable == null || !colorAnimationDrawable.isRunning()) {
            return;
        }
        execInMainThread(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFingerprintOpticalAnimCtrl$b4WOjUR0BCz4VcGWNZPSuLf4bRE
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$stopFadeOutAnimation$5$OnScreenFingerprintOpticalAnimCtrl();
            }
        });
    }

    public /* synthetic */ void lambda$stopFadeOutAnimation$5$OnScreenFingerprintOpticalAnimCtrl() {
        KgdLogUtil.normal(TAG, "stopFadeOutAnimation");
        this.mFadeOutAnimDrawable.stop();
    }

    public void stopPressedAnimation() {
        ColorAnimationDrawable colorAnimationDrawable = this.mPressedAnimDrawable;
        if (colorAnimationDrawable == null || !colorAnimationDrawable.isRunning()) {
            return;
        }
        execInMainThread(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFingerprintOpticalAnimCtrl$kfQce9Gp28PSUXWLWLocJGyN7w4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$stopPressedAnimation$6$OnScreenFingerprintOpticalAnimCtrl();
            }
        });
    }

    public /* synthetic */ void lambda$stopPressedAnimation$6$OnScreenFingerprintOpticalAnimCtrl() {
        KgdLogUtil.normal(TAG, "stopPressedAnimation");
        this.mPressedAnimDrawable.stop();
        this.mFpIcon.setImageDrawable(this.mImMobileDrawable);
    }

    public void onDreamingStart() {
        KgdLogUtil.normal(TAG, "onDreamingStart()");
        this.mOnDreamingStart = true;
        this.mNeedDoFadeInAnimation = true;
        if (this.mUpdateMonitor.isFingerprintAuthDetecting()) {
            showFingerprintIconAnimation();
            KeyguardThreadUtil.runOnWorkThread(this.mDcsRunnable);
        } else {
            this.mUpdateMonitor.updateFingerprintListeningState();
        }
    }

    public void onDreamingStop() {
        KgdLogUtil.normal(TAG, "onDreamingStop()");
        this.mOnDreamingStart = false;
        this.mNeedDoFadeInAnimation = true;
    }

    public void setDreamingStart() {
        this.mOnDreamingStart = true;
    }

    public boolean hasDreamingStart() {
        return this.mOnDreamingStart;
    }

    public void onStartGoingToSleep() {
        execInMainThread(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFingerprintOpticalAnimCtrl$ohGiJ8Uv12lxEXlfsBTNyaol600
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onStartGoingToSleep$7$OnScreenFingerprintOpticalAnimCtrl();
            }
        });
    }

    public /* synthetic */ void lambda$onStartGoingToSleep$7$OnScreenFingerprintOpticalAnimCtrl() {
        OnScreenFingerprintIcon onScreenFingerprintIcon = this.mFpIcon;
        if (onScreenFingerprintIcon == null || this.mOnDreamingStart) {
            return;
        }
        onScreenFingerprintIcon.setImageDrawable(null);
    }

    public void onScreenTurnedOff() {
        KgdLogUtil.normal(TAG, "onScreenTurnedOff()");
        this.mScreenTurnedOff = true;
        if (this.mOnDreamingStart) {
            return;
        }
        stopOpticalAnimation();
    }

    public void onScreenTurningOn() {
        KgdLogUtil.normal(TAG, "onScreenTurningOn()");
    }

    public void onScreenTurnedOn() {
        KgdLogUtil.normal(TAG, "onScreenTurnedOn()");
        this.mScreenTurnedOff = false;
        if (!this.mOnScreenFingerprintControl.isTouchDownNow() && !this.mUpdateMonitor.isKeyguardOccluded()) {
            showFingerprintIconAnimation();
        }
        KeyguardThreadUtil.runOnWorkThread(this.mDcsRunnable);
    }

    public void setInteractive(boolean z) {
        this.mScreenTurnedOff = !z;
    }

    public void showFingerprintIconAnimation() {
        this.mOnScreenFingerprintControl.requestDraw(AodFeatureOptions.isMtkPlatform() && AodFeatureOptions.isSupportRamLessAod() ? 500 : AccessPoint.HIGHER_FREQ_24GHZ);
        execInMainThread(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFingerprintOpticalAnimCtrl$J8b5QOdK8xELdK5r2eOy2LKLtZA
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$showFingerprintIconAnimation$8$OnScreenFingerprintOpticalAnimCtrl();
            }
        });
    }

    public /* synthetic */ void lambda$showFingerprintIconAnimation$8$OnScreenFingerprintOpticalAnimCtrl() {
        if (this.mFpIcon == null) {
            return;
        }
        boolean z = false;
        if (OnScreenFingerprintControl.sServiceRequest) {
            this.mFpIcon.setVisibility(0);
            updateFpIconColor();
            startFadeInAnimation();
        }
        StringBuilder sb = new StringBuilder();
        sb.append("showFingerprintIconAnimation, service request=");
        sb.append(OnScreenFingerprintControl.sServiceRequest);
        sb.append(" , needFadeIn=");
        if (!AodFeatureOptions.isSupportRamLessAod() && this.mNeedDoFadeInAnimation) {
            z = true;
        }
        sb.append(z);
        sb.append(" , alpha=");
        sb.append(this.mFpIcon.getAlpha());
        KgdLogUtil.normal(TAG, sb.toString());
    }

    public void restoreIconDrawable(final boolean z) {
        if (this.mOnScreenFingerprintControl.isTouchDownNow()) {
            return;
        }
        this.mOnScreenFingerprintControl.requestDraw(500);
        execInMainThread(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFingerprintOpticalAnimCtrl$5ygiceXLOXjMam3dTABuZCMtLgo
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$restoreIconDrawable$9$OnScreenFingerprintOpticalAnimCtrl(z);
            }
        });
    }

    public /* synthetic */ void lambda$restoreIconDrawable$9$OnScreenFingerprintOpticalAnimCtrl(boolean z) {
        if (this.mFpIcon != null) {
            updateFpIconColor();
            if (z) {
                stopOpticalAnimation();
                this.mFpIcon.setImageDrawable(this.mImMobileDrawable);
                return;
            }
            ColorAnimationDrawable colorAnimationDrawable = this.mFadeInAnimDrawable;
            if (colorAnimationDrawable == null || !colorAnimationDrawable.isRunning()) {
                this.mFpIcon.setImageDrawable(this.mImMobileDrawable);
            }
        }
    }

    public void updateFpIconColor() {
        int wallpaperTextColor;
        if (KeyguardFeatureOption.isClockGlobalThemeEnable() || !KeyguardUpdateMonitor.getInstance(this.mContext).isFingerprintAuthDetecting() || !KeyguardUpdateMonitor.getInstance(this.mContext).isScreenOn()) {
            wallpaperTextColor = -1;
        } else if (this.mBouncerShowing) {
            wallpaperTextColor = KeyguardUtils.getWallpaperTextColor(this.mContext);
        } else {
            wallpaperTextColor = this.mFpIconColor;
        }
        PorterDuffColorFilter porterDuffColorFilter = new PorterDuffColorFilter(wallpaperTextColor, PorterDuff.Mode.SRC_ATOP);
        Drawable drawable = this.mImMobileDrawable;
        if (drawable != null) {
            drawable.setColorFilter(porterDuffColorFilter);
        }
        ColorAnimationDrawable colorAnimationDrawable = this.mFadeInAnimDrawable;
        if (colorAnimationDrawable != null) {
            colorAnimationDrawable.setColorFilter(porterDuffColorFilter);
        }
        ColorAnimationDrawable colorAnimationDrawable2 = this.mFadeOutAnimDrawable;
        if (colorAnimationDrawable2 != null) {
            colorAnimationDrawable2.setColorFilter(porterDuffColorFilter);
        }
    }

    public void setPressedAnimAlpha(int i) {
        this.mPressedAnimDrawableAlpha = i;
        ColorAnimationDrawable colorAnimationDrawable = this.mPressedAnimDrawable;
        if (colorAnimationDrawable != null) {
            colorAnimationDrawable.setAlpha(i);
        }
    }

    public boolean getScreenTurnedOff() {
        return this.mScreenTurnedOff;
    }
}
