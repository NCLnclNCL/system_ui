package com.coloros.systemui.keyguard.onscreenfingerprint;

import android.content.Context;
import android.hardware.fingerprint.FingerprintManager;
import android.os.Build;
import android.os.Parcel;
import android.os.SystemProperties;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.R;
import com.color.compat.hardware.fingerprint.FingerprintManagerNative;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.constant.AodData;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.keyguard.combineunlock.KeyguardCombineUnlockMediator;
import com.coloros.systemui.keyguard.face.KeyguardFaceUnlockHelper;
import com.coloros.systemui.keyguard.helper.BiometricSwitchHelper;
import com.coloros.systemui.keyguard.helper.FingerprintStateHelper;
import com.coloros.systemui.keyguard.helper.ScreenResolutionHelper;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
public class OnScreenFingerprintControl extends OnScreenFingerprintDisplayControl {
    public static final int BINDER_TRANSACT_INVALIDATED_CODE = Integer.MIN_VALUE;
    private static final int CODE_CONTROL_SF_FP_HIGHLIGHT = 20005;
    private static final int COLOR_MODE_NONE = -1;
    private static final int COLOR_MODE_NORMAL = 0;
    private static final int COLOR_MODE_SOFT = 1;
    private static final int DATA_CODE_DISABLE_SF_FP_HIGHLIGHT = 1;
    private static final int DATA_CODE_ENABLE_SF_FP_HIGHLIGHT = 0;
    private static final int DREAMING_DELAY_MTK_PLATFORM = 1000;
    private static final int DREAMING_DELAY_TP_PSENSOR = 500;
    private static final String ENTER_FP_PAGE_URI = "enter_finger_print_lock_page";
    private static final int FP_ICON_FAIL_OR_ERROR = 5;
    private static final int FP_ICON_HIDE = 0;
    private static final int FP_ICON_SHOW = 1;
    private static final int FP_ICON_SHOW_WHILE_ENROLL = 4;
    private static final int FP_ICON_TOUCH_DOWN = 2;
    private static final int FP_ICON_TOUCH_UP = 3;
    private static final int GESTURE_HOT_AREA_HEIGHT = 230;
    private static final String HBM_SYSFS_PATH = "/sys/kernel/oppo_display/dimlayer_hbm";
    private static final int KEYGUARD_TO_SURFACEFLINGER_COMMAND = 20010;
    private static final String KEY_OPPO_COLOR_MODE = "oppo_color_mode";
    private static final float ONE_THIRD_RATE_PRESSEDICON = 0.33333334f;
    public static final int ON_SCREEN_FINGERPRINT_ANIM_ICON_HEIGHT = 1080;
    public static final int ON_SCREEN_FINGERPRINT_ANIM_ICON_SIZE_2K = 1440;
    public static final int ON_SCREEN_FINGERPRINT_ANIM_ICON_WIDTH = 1080;
    public static final int ON_SCREEN_FINGERPRINT_ICON_MARGIN_BOTTOM_DEFAULT = 278;
    public static final int ON_SCREEN_FINGERPRINT_ICON_SIZE = 174;
    public static final int ON_SCREEN_FINGERPRINT_PRESSED_ICON_SIZE_GOODIX = 196;
    public static final int ON_SCREEN_FINGERPRINT_PRESSED_ICON_SIZE_SILEAD = 174;
    private static final String TAG = "OnScreenFingerprintControl";
    private static final int TALK_TO_SF_CODE_21003 = 21003;
    public static final int TYPE_SYSTEM_ONSCREEN_FINGERPRINT = 2315;
    private static int sColorMode = -1;
    private static OnScreenDimLayer sDimLayer = null;
    private static volatile boolean sHighlightEnable = false;
    private static Runnable sHighlightVisibilityRunnable = null;
    public static int sIconMarginBottom = 278;
    private static OnScreenFingerprintControl sInstanace = null;
    public static int sPressIconSize = 174;
    private static volatile ImageView sPressedIcon;
    private KeyguardCombineUnlockMediator mCombineUnlockMediator;
    private boolean mDoNotShowPressedAnimation;
    private Runnable mDreamingRunnable;
    private FingerprintManagerNative.OpticalFingerprintListenerCallbackNative mFingerprintListenerCallback;
    private OnScreenFingerprintIcon mFpIcon;
    private FingerprintManager mFpm;
    private boolean mHasAdjustForFpIcon;
    private boolean mHasHideIconByQs;
    private String mOSFingerprintAnimType;
    private int mOSFingerprintTouchSound;
    private float mScaleRate;
    private boolean mShow;
    private Runnable mTouchRunnable;
    private boolean mTouchable;
    private volatile Runnable mVisibilityRunnable;

    public static OnScreenFingerprintControl getInstanace(Context context) {
        if (sInstanace == null) {
            sInstanace = new OnScreenFingerprintControl(context);
        }
        return sInstanace;
    }

    private OnScreenFingerprintControl(Context context) {
        super(context);
        this.mDreamingRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl.1
            @Override // java.lang.Runnable
            public void run() {
                OnScreenFingerprintControl.this.mOnFingerprintOpticalAnimCtrl.onDreamingStart();
            }
        };
        this.mFingerprintListenerCallback = new FingerprintManagerNative.OpticalFingerprintListenerCallbackNative() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl.2
            @Override // com.color.compat.hardware.fingerprint.FingerprintManagerNative.OpticalFingerprintListenerCallbackNative
            public void onOpticalFingerprintUpdate(int i) throws Throwable {
                KgdLogUtil.normal(OnScreenFingerprintControl.TAG, "onOpticalFingerprintUpdate i=" + i);
                if (i == 0) {
                    OnScreenFingerprintControl.this.mDoNotShowPressedAnimation = false;
                    OnScreenFingerprintDisplayControl.sServiceRequest = false;
                    OnScreenFingerprintControl.composeFpIconLayerImpl(false);
                    OnScreenFingerprintControl.this.hideFingerprintIcon();
                } else if (i == 1) {
                    OnScreenFingerprintControl.this.mDoNotShowPressedAnimation = false;
                    if (OnScreenFingerprintControl.this.mHasHideIconByQs && !OnScreenFingerprintControl.this.mUpdateMonitor.isKeyguardShowing()) {
                        KgdLogUtil.normal(OnScreenFingerprintControl.TAG, "waiting for closing of status bar");
                    } else {
                        OnScreenFingerprintDisplayControl.sServiceRequest = true;
                        OnScreenFingerprintControl.composeFpIconLayerImpl(true);
                        OnScreenFingerprintControl.this.showFingerprintIcon();
                        OnScreenFingerprintControl.this.enableAODShowMech();
                    }
                } else if (i == 2) {
                    if (FeatureOption.isPlatformMtk() && OnScreenFingerprintControl.this.mScreenTurnedOff) {
                        OnScreenFingerprintControl.this.setDozeOverride(3);
                    }
                    if (OnScreenFingerprintControl.this.mCombineUnlockMediator != null) {
                        OnScreenFingerprintControl.this.mCombineUnlockMediator.startListeningForFaceByFP();
                    }
                    OnScreenFingerprintControl.this.touchEvent(true);
                } else if (i == 3) {
                    if (OnScreenFingerprintControl.this.mCombineUnlockMediator != null) {
                        OnScreenFingerprintControl.this.mCombineUnlockMediator.stopFaceCheck(true);
                    }
                    OnScreenFingerprintControl.this.touchEvent(false);
                } else if (i == 4) {
                    OnScreenFingerprintControl.this.mDoNotShowPressedAnimation = true;
                    OnScreenFingerprintDisplayControl.sServiceRequest = true;
                    if (OnScreenFingerprintControl.this.mHasHideIconByQs && !OnScreenFingerprintControl.this.mUpdateMonitor.isKeyguardShowing()) {
                        KgdLogUtil.normal(OnScreenFingerprintControl.TAG, "waiting for closing of status bar");
                    } else {
                        OnScreenFingerprintControl.composeFpIconLayerImpl(true);
                        OnScreenFingerprintControl.this.showFingerprintIcon();
                    }
                } else if (i == 5) {
                    if (OnScreenFingerprintControl.this.mCombineUnlockMediator != null) {
                        OnScreenFingerprintControl.this.mCombineUnlockMediator.stopFaceCheck(false);
                    }
                    OnScreenFingerprintControl.this.touchEvent(false);
                }
                if (i == 0 && KeyguardFaceUnlockHelper.getInstance(OnScreenFingerprintControl.this.mContext).isFaceAuthStayOnKeyguard() && OnScreenFingerprintControl.this.mUpdateMonitor.isFaceAuthSucceed() && !OnScreenFingerprintControl.this.mUpdateMonitor.isKeyguardOccluded()) {
                    KgdLogUtil.normal(OnScreenFingerprintControl.TAG, "don't cancel highlight when faceUnlock stayOn.");
                } else {
                    OnScreenFingerprintControl.highlightControl(OnScreenFingerprintControl.this.mContext, OnScreenFingerprintDisplayControl.sServiceRequest);
                }
            }
        };
        this.mScaleRate = 1.0f;
        KgdLogUtil.normal(TAG, "OnScreenFingerprintControl init start");
        this.mFpm = (FingerprintManager) context.getSystemService("fingerprint");
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            try {
                String str = SystemProperties.get("persist.vendor.fingerprint.fp_id");
                if (!TextUtils.isEmpty(str) && str.contains("G_")) {
                    this.mFingprintHardwareModuleID = 1;
                }
                KgdLogUtil.normal(TAG, "fp_id =" + str);
            } catch (Exception e) {
                KgdLogUtil.normal(TAG, "get fp_id exception : " + e.getMessage());
            }
            try {
                String str2 = SystemProperties.get(AodConstants.AOD_FINGERPRINT_ICON_SIZE);
                KgdLogUtil.normal(TAG, "iconsize =" + str2);
                sPressIconSize = Integer.parseInt(str2);
            } catch (Exception e2) {
                KgdLogUtil.normal(TAG, "get iconsize exception : " + e2.getStackTrace());
                if (this.mFingprintHardwareModuleID == 1) {
                    sPressIconSize = ON_SCREEN_FINGERPRINT_PRESSED_ICON_SIZE_GOODIX;
                } else {
                    sPressIconSize = 174;
                }
            }
            try {
                String str3 = SystemProperties.get(AodConstants.AOD_FINGERPRINT_ICON_LOCATION);
                KgdLogUtil.normal(TAG, "iconlocation =" + str3);
                sIconMarginBottom = Integer.parseInt(str3);
            } catch (Exception e3) {
                KgdLogUtil.normal(TAG, "get iconlocation exception : " + e3.getMessage());
            }
            colorModeInit(context);
            registerOpticalFpListener();
            this.mOnFingerprintOpticalAnimCtrl.setOnScreenFingerprintControl(this);
            this.mCombineUnlockMediator = KeyguardCombineUnlockMediator.getInstance(this.mContext);
            sWorkerHandler.post(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFingerprintControl$94mqiHJzaK5cNt4ddQS935xz49Q
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.restoreValueForNavigationBar();
                }
            });
            KgdLogUtil.normal(TAG, "OnScreenFingerprintControl init end");
        }
    }

    public void registerOpticalFpListener() {
        try {
            FingerprintManagerNative.regsiterOpticalFingerprintListener((FingerprintManager) this.mContext.getSystemService("fingerprint"), this.mFingerprintListenerCallback);
        } catch (Exception e) {
            KgdLogUtil.normal(TAG, "regsiterOpticalFingerprintListener exception: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean initWindow() {
        if (this.mFpIcon != null) {
            return false;
        }
        KgdLogUtil.normal(TAG, "init window");
        OnScreenBrightnessUtils.getInstance(this.mContext).registerOberver(-2);
        if (!KeyguardFeatureOption.isDisableAppDimLayer()) {
            WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
            layoutParams.format = -2;
            layoutParams.type = 2315;
            layoutParams.setTitle("OnScreenFingerprintDimLayer");
            sDimLayer = new OnScreenDimLayer(this.mContext);
            layoutParams.flags = layoutParams.flags | 8 | 16 | 256 | 1024 | 16777216;
            layoutParams.privateFlags |= 16;
            layoutParams.layoutInDisplayCutoutMode = 1;
            sDimLayer.setVisibility(isHighlightEnable() ? 0 : 8);
            this.mWindowMgr.addView(sDimLayer, layoutParams);
        }
        WindowManager.LayoutParams layoutParams2 = new WindowManager.LayoutParams();
        layoutParams2.width = 1080;
        layoutParams2.height = 1080;
        int i = sIconMarginBottom;
        int i2 = sPressIconSize;
        layoutParams2.y = (-((540 - (i - (i2 / 2))) - 87)) + ((i2 / 2) - 87);
        layoutParams2.gravity = 81;
        layoutParams2.format = -2;
        layoutParams2.windowAnimations = -1;
        layoutParams2.type = 2315;
        layoutParams2.privateFlags |= 16;
        layoutParams2.flags = layoutParams2.flags | 8 | 16 | 512 | 256 | 32 | 1024 | 262144;
        layoutParams2.flags &= -16777217;
        layoutParams2.setTitle("OnScreenFingerprintIcon");
        layoutParams2.screenOrientation = 1;
        this.mFpIcon = new OnScreenFingerprintIcon(this.mContext);
        this.mFpIcon.setVisibility(8);
        if (sPressIconSize < 174) {
            LogUtil.wraning(LogUtil.TAG_KEYGUARD, TAG, "fingerprint icon is bigger than pressed icon!");
            this.mFpIcon.setScaleX(174.0f / sPressIconSize);
            this.mFpIcon.setScaleY(174.0f / sPressIconSize);
        }
        this.mWindowMgr.addView(this.mFpIcon, layoutParams2);
        WindowManager.LayoutParams layoutParams3 = new WindowManager.LayoutParams();
        int i3 = sPressIconSize;
        layoutParams3.width = i3;
        layoutParams3.height = i3;
        layoutParams3.y = sIconMarginBottom - (i3 / 2);
        layoutParams3.gravity = 81;
        layoutParams3.format = -2;
        layoutParams3.windowAnimations = -1;
        layoutParams3.type = 2315;
        layoutParams3.privateFlags |= 16;
        layoutParams3.flags = layoutParams3.flags | 8 | 16 | 256 | 1024;
        layoutParams3.setTitle("OnScreenFingerprintPressedIcon");
        sPressedIcon = new ImageView(this.mContext);
        try {
            String str = SystemProperties.get("persist.vendor.fingerprint.optical.iconnumber");
            KgdLogUtil.normal(TAG, "iconnumber=" + str);
            if ("1".equals(str)) {
                sPressedIcon.setImageResource(R.drawable.kgd_onscreen_fingerprint_icon_pressed_linear_green);
            } else if ("2".equals(str)) {
                sPressedIcon.setImageResource(R.drawable.kgd_onscreen_fingerprint_icon_pressed_linear_green_mtk);
            } else if ("3".equals(str)) {
                sPressedIcon.setImageResource(R.drawable.kgd_onscreen_fingerprint_icon_pressed_3);
            } else if ("4".equals(str)) {
                sPressedIcon.setImageResource(R.drawable.kgd_onscreen_fingerprint_icon_pressed_linear_white);
            } else if ("5".equals(str)) {
                sPressedIcon.setImageResource(R.drawable.kgd_onscreen_fingerprint_icon_pressed_linear_white_silead);
            } else if ("6".equals(str)) {
                sPressedIcon.setImageResource(R.drawable.kgd_onscreen_fingerprint_icon_pressed_6);
            } else if ("7".equals(str)) {
                sPressedIcon.setImageResource(R.drawable.kgd_onscreen_fingerprint_icon_pressed_rice_white);
            } else if ("8".equals(str)) {
                sPressedIcon.setImageResource(R.drawable.kgd_onscreen_fingerprint_icon_pressed_mona);
            } else {
                sPressedIcon.setImageResource(R.drawable.kgd_onscreen_fingerprint_icon_pressed);
            }
        } catch (Exception unused) {
            sPressedIcon.setImageResource(R.drawable.kgd_onscreen_fingerprint_icon_pressed);
        }
        sPressedIcon.setVisibility(0);
        this.mWindowMgr.addView(sPressedIcon, layoutParams3);
        this.mScaleRate = KeyguardUtils.getKeyguardUtils(this.mContext).getRealScreenWidth() / 1440.0f;
        updateFpIconSize();
        onOSFingerprintAnimSwitchChange(this.mOSFingerprintAnimType);
        return true;
    }

    public int getSpaceForFpIcon() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        this.mWindowMgr.getDefaultDisplay().getRealMetrics(displayMetrics);
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint() && BiometricSwitchHelper.getInstance(this.mContext).isFingerprintUnlockEnable()) {
            return displayMetrics.heightPixels - (sIconMarginBottom + ((int) (sPressIconSize * ONE_THIRD_RATE_PRESSEDICON)));
        }
        return 0;
    }

    public void updateDimLayerAlpha(final float f) {
        sHandler.postAtFrontOfQueue(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl.3
            @Override // java.lang.Runnable
            public void run() {
                WindowManager.LayoutParams layoutParams = (WindowManager.LayoutParams) OnScreenFingerprintControl.sDimLayer.getLayoutParams();
                layoutParams.alpha = f;
                OnScreenFingerprintControl.this.mWindowMgr.updateViewLayout(OnScreenFingerprintControl.sDimLayer, layoutParams);
            }
        });
    }

    public void hideFingerprintIconBySFTemporarily() {
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            talkToSurfaceFlinger(KEYGUARD_TO_SURFACEFLINGER_COMMAND, Integer.MIN_VALUE);
        }
    }

    public static void highlightControl(Context context, boolean z) throws Throwable {
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            KeyguardUpdateMonitor keyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
            if (BiometricSwitchHelper.getInstance(context).isFingerprintUnlockEnable() && keyguardUpdateMonitor.isKeyguardShowing() && !keyguardUpdateMonitor.isBiometricAuthenticationSucceeded() && !keyguardUpdateMonitor.getUserHasTrust(KeyguardUpdateMonitor.getCurrentUser())) {
                z = true;
            }
            if (isHighlightEnable() == z) {
                return;
            }
            setHighlightEnable(z);
            KgdLogUtil.normal(TAG, "highlightControl, enable=" + z);
            if (sHighlightVisibilityRunnable != null) {
                sHandler.removeCallbacks(sHighlightVisibilityRunnable);
            }
            sHighlightVisibilityRunnable = new AnonymousClass4(z);
            execInMainThread(sHighlightVisibilityRunnable);
            if (KeyguardFeatureOption.isDisableAppDimLayer()) {
                hbmControl(z);
            } else {
                talkToSurfaceFlinger(CODE_CONTROL_SF_FP_HIGHLIGHT, z ? 0 : 1);
            }
            colorModeControl(context, z);
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl$4, reason: invalid class name */
    static class AnonymousClass4 implements Runnable {
        final /* synthetic */ boolean val$enableTemp;

        AnonymousClass4(boolean z) {
            this.val$enableTemp = z;
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                int i = 0;
                if (OnScreenFingerprintControl.sPressedIcon != null) {
                    OnScreenFingerprintControl.sPressedIcon.setVisibility(this.val$enableTemp ? 0 : 8);
                }
                if (KeyguardFeatureOption.isDisableAppDimLayer() || OnScreenFingerprintControl.sDimLayer == null) {
                    return;
                }
                OnScreenDimLayer onScreenDimLayer = OnScreenFingerprintControl.sDimLayer;
                if (!this.val$enableTemp) {
                    i = 8;
                }
                onScreenDimLayer.setVisibility(i);
            } catch (Exception e) {
                Log.e(OnScreenFingerprintControl.TAG, e.getMessage());
                if (OnScreenFingerprintControl.sPressedIcon != null) {
                    ImageView imageView = OnScreenFingerprintControl.sPressedIcon;
                    final boolean z = this.val$enableTemp;
                    imageView.post(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFingerprintControl$4$wEsXMhGGVzos06ONbWgCbB4mCqA
                        @Override // java.lang.Runnable
                        public final void run() {
                            OnScreenFingerprintControl.sPressedIcon.setVisibility(z ? 0 : 8);
                        }
                    });
                }
                if (KeyguardFeatureOption.isDisableAppDimLayer() || OnScreenFingerprintControl.sDimLayer == null) {
                    return;
                }
                OnScreenDimLayer onScreenDimLayer2 = OnScreenFingerprintControl.sDimLayer;
                final boolean z2 = this.val$enableTemp;
                onScreenDimLayer2.post(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFingerprintControl$4$gBQOWatuddMx8jSkHzrhjEr1Fpo
                    @Override // java.lang.Runnable
                    public final void run() {
                        OnScreenFingerprintControl.sDimLayer.setVisibility(z2 ? 0 : 8);
                    }
                });
            }
        }
    }

    private void colorModeInit(Context context) {
        if (KeyguardFeatureOption.isSupportColorMode()) {
            sColorMode = context.getSharedPreferences(UserNotifier.PREFERENCE_ONSCREEN_FINGERPRINT, 0).getInt(KEY_OPPO_COLOR_MODE, -1);
            if (sColorMode != -1) {
                Settings.Secure.putInt(context.getContentResolver(), KEY_OPPO_COLOR_MODE, sColorMode);
            }
        }
    }

    private static void colorModeControl(Context context, boolean z) {
        try {
            if (KeyguardFeatureOption.isSupportColorMode()) {
                if (z) {
                    try {
                        sColorMode = Settings.Secure.getInt(context.getContentResolver(), KEY_OPPO_COLOR_MODE);
                    } catch (Exception unused) {
                        sColorMode = -1;
                    }
                    context.getSharedPreferences(UserNotifier.PREFERENCE_ONSCREEN_FINGERPRINT, 0).edit().putInt(KEY_OPPO_COLOR_MODE, sColorMode).apply();
                    if (sColorMode == 1) {
                        Settings.Secure.putInt(context.getContentResolver(), KEY_OPPO_COLOR_MODE, 0);
                        return;
                    }
                    return;
                }
                if (sColorMode == 1) {
                    Settings.Secure.putInt(context.getContentResolver(), KEY_OPPO_COLOR_MODE, 1);
                }
                context.getSharedPreferences(UserNotifier.PREFERENCE_ONSCREEN_FINGERPRINT, 0).edit().putInt(KEY_OPPO_COLOR_MODE, -1).apply();
            }
        } catch (Exception unused2) {
        }
    }

    private static void talkToSurfaceFlinger(int i, int i2) {
        try {
            Parcel parcelObtain = Parcel.obtain();
            parcelObtain.writeInterfaceToken("android.ui.ISurfaceComposer");
            if (i != Integer.MIN_VALUE) {
                parcelObtain.writeInt(i2);
            }
            KeyguardUtils.talkToSurfaceFlinger(i, parcelObtain);
        } catch (Exception unused) {
        }
    }

    private static void hbmControl(boolean z) throws Throwable {
        if (KeyguardFeatureOption.isDisableAppDimLayer()) {
            FileWriter fileWriter = null;
            int i = z ? 1 : 0;
            try {
                try {
                    File file = new File(HBM_SYSFS_PATH);
                    if (file.exists()) {
                        FileWriter fileWriter2 = new FileWriter(file);
                        try {
                            fileWriter2.write(String.valueOf(i));
                            fileWriter2.flush();
                            fileWriter = fileWriter2;
                        } catch (Exception e) {
                            e = e;
                            fileWriter = fileWriter2;
                            KgdLogUtil.normal(TAG, "hbmControl exception : " + e.toString());
                            if (fileWriter == null) {
                                return;
                            }
                        } catch (Throwable th) {
                            th = th;
                            fileWriter = fileWriter2;
                            if (fileWriter != null) {
                                try {
                                    fileWriter.close();
                                } catch (IOException unused) {
                                }
                            }
                            throw th;
                        }
                    }
                    if (fileWriter == null) {
                        return;
                    }
                } catch (Throwable th2) {
                    th = th2;
                }
            } catch (Exception e2) {
                e = e2;
            }
            try {
                fileWriter.close();
            } catch (IOException unused2) {
            }
        }
    }

    @Override // com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintDisplayControl, com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintAODShowMech.OnScreenFingerprintAODShowMechListener
    public void setVisibilityInAOD(int i) {
        super.setVisibilityInAOD(i);
        OnScreenFingerprintIcon onScreenFingerprintIcon = this.mFpIcon;
        if (onScreenFingerprintIcon != null) {
            onScreenFingerprintIcon.setVisibilityInAOD(this.mShowInAOD);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showFingerprintIcon() {
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint() && sServiceRequest) {
            if (this.mVisibilityRunnable != null) {
                sHandler.removeCallbacks(this.mVisibilityRunnable);
            }
            this.mVisibilityRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl.5
                @Override // java.lang.Runnable
                public void run() {
                    OnScreenFingerprintControl.this.initWindow();
                    OnScreenFingerprintControl.this.mVisibilityRunnable = null;
                    OnScreenFingerprintControl.this.mOnFingerprintOpticalAnimCtrl.showFingerprintIconAnimation();
                }
            };
            this.mShow = true;
            execInMainThreadOrFirst(this.mVisibilityRunnable);
            sWorkerHandler.post(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFingerprintControl$ziJ8MQhKxwHGf6IBNiqDuLfsaDA
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$showFingerprintIcon$0$OnScreenFingerprintControl();
                }
            });
        }
    }

    public /* synthetic */ void lambda$showFingerprintIcon$0$OnScreenFingerprintControl() {
        setValueForNavigationBar(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideFingerprintIcon() {
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            if (this.mVisibilityRunnable != null) {
                sHandler.removeCallbacks(this.mVisibilityRunnable);
            }
            if (this.mFpIcon == null) {
                return;
            }
            requestDraw(500);
            this.mVisibilityRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl.6
                @Override // java.lang.Runnable
                public void run() {
                    OnScreenFingerprintControl.this.mVisibilityRunnable = null;
                    KgdLogUtil.normal(OnScreenFingerprintControl.TAG, "hideFingerprintIcon");
                    OnScreenFingerprintControl.this.mOnFingerprintOpticalAnimCtrl.stopPressedAnimation();
                    OnScreenFingerprintControl.this.mOnFingerprintOpticalAnimCtrl.stopOpticalAnimation();
                    OnScreenFingerprintControl.this.mFpIcon.setImageDrawable(null);
                    OnScreenFingerprintControl.this.mFpIcon.setVisibility(8);
                }
            };
            execInMainThread(this.mVisibilityRunnable);
            this.mShow = false;
            this.mTouchDown = false;
            sWorkerHandler.post(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFingerprintControl$0DUDdR3gRcWmgMBHizBG8ih5Ofc
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$hideFingerprintIcon$1$OnScreenFingerprintControl();
                }
            });
        }
    }

    public /* synthetic */ void lambda$hideFingerprintIcon$1$OnScreenFingerprintControl() {
        setValueForNavigationBar(false);
    }

    public synchronized void touchEvent(final boolean z) {
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            if (this.mShow) {
                if (this.mFpIcon == null) {
                    return;
                }
                boolean z2 = this.mTouchDown;
                this.mTouchDown = z;
                if (z2 != z) {
                    KeyguardFakeAppLayer.getInstance(this.mContext).setFakeAppLayerVisibility(z, !z ? 200 : 0);
                }
                if (this.mTouchRunnable != null) {
                    sHandler.removeCallbacks(this.mTouchRunnable);
                }
                this.mTouchRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl.7
                    @Override // java.lang.Runnable
                    public void run() {
                        OnScreenFingerprintControl.this.initWindow();
                        if (z) {
                            KgdLogUtil.normal(OnScreenFingerprintControl.TAG, "touchDown");
                            if (OnScreenFingerprintControl.this.mDoNotShowPressedAnimation) {
                                return;
                            }
                            OnScreenFingerprintControl.this.mOnFingerprintOpticalAnimCtrl.startPressedAnimation();
                            if (OnScreenFingerprintControl.this.mSoundEnable) {
                                OnScreenFingerprintControl onScreenFingerprintControl = OnScreenFingerprintControl.this;
                                onScreenFingerprintControl.playSound(onScreenFingerprintControl.mOSFingerprintTouchSound);
                                return;
                            }
                            return;
                        }
                        KgdLogUtil.normal(OnScreenFingerprintControl.TAG, "touchUp");
                        OnScreenFingerprintControl.this.mOnFingerprintOpticalAnimCtrl.stopPressedAnimation();
                    }
                };
                execInMainThreadOrFirst(this.mTouchRunnable);
            }
        }
    }

    public void enableAODShowMech() {
        if (this.mScreenTurnedOff) {
            if (KeyguardFeatureOption.isSupportOnScreenFingerprint() && BiometricSwitchHelper.getInstance(this.mContext).isFingerprintUnlockEnable() && this.mShowInScreenOff) {
                if (!FingerprintStateHelper.getInstance(this.mContext).isLockLater() || this.mUpdateMonitor.isFingerprintAuthDetecting()) {
                    this.mAODShowMech.start();
                    return;
                }
                return;
            }
            if (AodData.getInstance(this.mContext).isAodEnableImmediateOpen()) {
                this.mAODShowMech.start();
            }
        }
    }

    private int getDreamingDelay() {
        if (AodFeatureOptions.isSupportRamLessAod()) {
            return 0;
        }
        if (FeatureOption.isPlatformMtk()) {
            return 1000;
        }
        return KeyguardFeatureOption.isTpProximitySensor() ? 500 : 0;
    }

    public void setInteractive(boolean z) {
        OnScreenFingerprintOpticalAnimCtrl.getInstance(this.mContext).setInteractive(z);
    }

    public void onDreamingStart() {
        enableAODShowMech();
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint() && this.mShowInScreenOff) {
            int dreamingDelay = getDreamingDelay();
            if (dreamingDelay > 0) {
                sWorkerHandler.postDelayed(this.mDreamingRunnable, dreamingDelay);
            } else {
                this.mDreamingRunnable.run();
            }
        }
    }

    public void onDreamingStop() {
        this.mAODShowMech.stop();
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            sWorkerHandler.removeCallbacks(this.mDreamingRunnable);
            if (this.mShowInScreenOff) {
                this.mOnFingerprintOpticalAnimCtrl.onDreamingStop();
            }
        }
    }

    @Override // com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintDisplayControl
    public boolean hasDreamingStart() {
        if (getDreamingDelay() > 0) {
            return this.mOnFingerprintOpticalAnimCtrl.hasDreamingStart();
        }
        return true;
    }

    public void onStartGoingToSleep() {
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            this.mHasHideIconByQs = false;
            this.mOnFingerprintOpticalAnimCtrl.onStartGoingToSleep();
        }
    }

    public void onScreenTurnedOff() {
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            KgdLogUtil.normal(TAG, "onScreenTurnedOff");
            this.mScreenTurnedOff = true;
            this.mShowInAOD = this.mShowInScreenOff;
            this.mCanRequestDraw = this.mShowInScreenOff;
            if (!this.mShowInScreenOff) {
                this.mUpdateMonitor.cancelFingerprint("onScreenTurnedOff");
            }
            if (this.mOnFingerprintOpticalAnimCtrl.hasDreamingStart()) {
                enableAODShowMech();
            }
            this.mOnFingerprintOpticalAnimCtrl.onScreenTurnedOff();
        }
    }

    public void onScreenTurningOn() {
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            this.mAODShowMech.stop();
            this.mOnFingerprintOpticalAnimCtrl.onScreenTurningOn();
        }
    }

    public void onScreenTurnedOn() {
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            this.mAODShowMech.stop();
            this.mScreenTurnedOff = false;
            this.mCanRequestDraw = true;
            this.mOnFingerprintOpticalAnimCtrl.onScreenTurnedOn();
        }
    }

    @Override // com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintBaseControl
    protected void onOSFingerprintAnimSwitchChange(String str) {
        int i;
        this.mOSFingerprintAnimType = str;
        try {
            if (!TextUtils.isEmpty(str) && str.startsWith(OnScreenFingerprintBaseControl.VALUE_ANIM_PREFIX)) {
                i = Integer.parseInt(str.replace(OnScreenFingerprintBaseControl.VALUE_ANIM_PREFIX, ""));
            } else {
                KgdLogUtil.normal(TAG, "FP style isn't following the rules, " + str);
                i = 1;
            }
        } catch (Exception e) {
            KgdLogUtil.normal(TAG, "FP style isn't following the rules, " + e);
        }
        if (this.mOnFingerprintOpticalAnimCtrl != null) {
            this.mOnFingerprintOpticalAnimCtrl.loadAnimDrawables(i);
            this.mOSFingerprintTouchSound = this.mSoundPool.load(this.mContext, this.mOnFingerprintOpticalAnimCtrl.getAnimConfigIdentifier(null, "raw"), 1);
        }
    }

    public void showFingerprintIconTemporarily(String str) {
        if (!KeyguardUtils.isSwitchUserDialogShow(this.mContext) && this.mHasHideIconByQs && this.mFpm != null && KeyguardFeatureOption.isSupportOnScreenFingerprint() && Build.VERSION.SDK_INT >= 29) {
            this.mHasHideIconByQs = false;
            KgdLogUtil.normal(TAG, "showFingerprintIconTemporarily for reason: " + str);
            FingerprintManagerNative.showFingerprintIcon(this.mFpm);
        }
    }

    public void hideFingerprintIconTemporarily(String str) {
        if (this.mFpIcon != null && this.mFpm != null && KeyguardFeatureOption.isSupportOnScreenFingerprint() && Build.VERSION.SDK_INT >= 29) {
            KgdLogUtil.normal(TAG, "hideFingerprintIconTemporarily for reason: " + str);
            FingerprintManagerNative.hideFingerprintIcon(this.mFpm);
        }
        this.mHasHideIconByQs = true;
    }

    public static void composeFpIconLayerImpl(boolean z) {
        try {
            KgdLogUtil.normal(TAG, "composeFpIconLayerImpl " + z);
            Parcel parcelObtain = Parcel.obtain();
            parcelObtain.writeInterfaceToken("android.ui.ISurfaceComposer");
            parcelObtain.writeString("OnScreenFingerprintIcon");
            parcelObtain.writeBoolean(!z);
            KeyguardUtils.talkToSurfaceFlinger(TALK_TO_SF_CODE_21003, parcelObtain);
        } catch (Exception unused) {
        }
    }

    public static boolean shouldNavigationBarAdjustForFingerprintIcon() {
        int i;
        return KeyguardFeatureOption.isSupportOnScreenFingerprint() && (i = sIconMarginBottom) < GESTURE_HOT_AREA_HEIGHT && i > 0;
    }

    private void setValueForNavigationBar(boolean z) {
        if (shouldNavigationBarAdjustForFingerprintIcon()) {
            if (NavBarSettingsValueProxy.getNavState(this.mContext) == 0 || NavBarSettingsValueProxy.getNavState(this.mContext) == 1) {
                if (z) {
                    if (KeyguardUpdateMonitor.getInstance(this.mContext).isKeyguardShowing()) {
                        return;
                    }
                    MultiUserContentHelper.setSystemIntValue(this.mContext, "enter_finger_print_lock_page", 1);
                    this.mHasAdjustForFpIcon = true;
                    return;
                }
                if (this.mHasAdjustForFpIcon) {
                    MultiUserContentHelper.setSystemIntValue(this.mContext, "enter_finger_print_lock_page", 0);
                }
                this.mHasAdjustForFpIcon = false;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restoreValueForNavigationBar() {
        if (shouldNavigationBarAdjustForFingerprintIcon()) {
            MultiUserContentHelper.setSystemIntValue(this.mContext, "enter_finger_print_lock_page", 0);
        }
    }

    public void setPressedIconTouchable(boolean z) {
        if (this.mTouchable == z) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "setTouchable touchable=" + z);
        this.mTouchable = z;
        if (sPressedIcon == null) {
            return;
        }
        ViewGroup.LayoutParams layoutParams = sPressedIcon.getLayoutParams();
        if (layoutParams instanceof WindowManager.LayoutParams) {
            WindowManager.LayoutParams layoutParams2 = (WindowManager.LayoutParams) layoutParams;
            if (z) {
                layoutParams2.flags &= -17;
                layoutParams2.screenOrientation = 1;
            } else {
                layoutParams2.flags |= 16;
                if (!this.mTouchDown) {
                    layoutParams2.screenOrientation = -1;
                }
            }
            this.mWindowMgr.updateViewLayout(sPressedIcon, layoutParams2);
        }
    }

    public static synchronized boolean isHighlightEnable() {
        return sHighlightEnable;
    }

    public static synchronized void setHighlightEnable(boolean z) {
        sHighlightEnable = z;
    }

    public void setHasHideIconByQs(boolean z) {
        this.mHasHideIconByQs = z;
    }

    private void execInMainThreadOrFirst(Runnable runnable) {
        if (this.mFpIcon == null) {
            sHandler.postAtFrontOfQueue(runnable);
        } else {
            execInMainThread(runnable);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateFpIconSize() {
        if (KeyguardFeatureOption.isSupportResolutionSwitch()) {
            OnScreenFingerprintIcon onScreenFingerprintIcon = this.mFpIcon;
            if (onScreenFingerprintIcon != null) {
                ViewGroup.LayoutParams layoutParams = onScreenFingerprintIcon.getLayoutParams();
                if (!(layoutParams instanceof WindowManager.LayoutParams)) {
                    return;
                }
                WindowManager.LayoutParams layoutParams2 = (WindowManager.LayoutParams) layoutParams;
                int iConvert = convert(sIconMarginBottom);
                int i = sPressIconSize;
                layoutParams2.y = (-((540 - (iConvert - (i / 2))) - 87)) + ((i / 2) - 87);
                if (this.mScaleRate == 1.0f) {
                    this.mFpIcon.setScaleX(1.3333334f);
                    this.mFpIcon.setScaleY(1.3333334f);
                } else {
                    this.mFpIcon.setScaleX(1.0f);
                    this.mFpIcon.setScaleY(1.0f);
                }
                this.mWindowMgr.updateViewLayout(this.mFpIcon, layoutParams2);
            }
            if (sPressedIcon != null) {
                ViewGroup.LayoutParams layoutParams3 = sPressedIcon.getLayoutParams();
                if (layoutParams3 instanceof WindowManager.LayoutParams) {
                    WindowManager.LayoutParams layoutParams4 = (WindowManager.LayoutParams) layoutParams3;
                    layoutParams4.y = convert(sIconMarginBottom) - (sPressIconSize / 2);
                    sPressedIcon.setScaleX(this.mScaleRate);
                    sPressedIcon.setScaleY(this.mScaleRate);
                    this.mWindowMgr.updateViewLayout(sPressedIcon, layoutParams4);
                }
            }
        }
    }

    private int convert(int i) {
        return (int) (i * this.mScaleRate);
    }

    @Override // com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintBaseControl
    public void handleResolutionChanged() {
        super.handleResolutionChanged();
        float realScreenWidth = (KeyguardUtils.getKeyguardUtils(this.mContext).getRealScreenWidth() * 1.0f) / 1440.0f;
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "handleResolutionChanged, tempRate = " + realScreenWidth + ", mScaleRate = " + this.mScaleRate);
        if (realScreenWidth == this.mScaleRate) {
            return;
        }
        this.mScaleRate = realScreenWidth;
        execInMainThread(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFingerprintControl$EJe0PlV6HyLyp5Az6vzz_XkOYi0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.updateFpIconSize();
            }
        });
    }

    public int getIconLocation() {
        return (int) (sIconMarginBottom * ScreenResolutionHelper.getInstance(this.mContext).getDisplayChangeProportion());
    }

    public int getPressIconSize() {
        return (int) (sPressIconSize * ScreenResolutionHelper.getInstance(this.mContext).getDisplayChangeProportion());
    }
}
