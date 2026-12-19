package com.coloros.systemui.aod;

import android.annotation.SuppressLint;
import android.content.Context;
import android.media.session.MediaSessionManager;
import android.os.Handler;
import android.os.Message;
import android.os.Trace;
import android.service.dreams.DreamService;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.keyguard.KeyguardViewMediator;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.constant.AodData;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.aod.aodclock.off.AodClockLayout;
import com.coloros.systemui.aod.aodclock.off.widget.ColorCurvedDisplayView;
import com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureData;
import com.coloros.systemui.aod.aodclock.settings.signature.view.AodSignatureLayout;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.aod.common.AodManager;
import com.coloros.systemui.aod.common.DreamHelper;
import com.coloros.systemui.aod.common.IDreamPolicy;
import com.coloros.systemui.aod.focusmode.FocusAodLayout;
import com.coloros.systemui.aod.focusmode.FocusUtils;
import com.coloros.systemui.common.manager.ColorOSAodManager;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import java.util.Arrays;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class AodService extends DreamService implements IDreamPolicy, ColorOSAodManager.IAodNearStateChange {
    private static final String TAG = "AodService";
    public static boolean sAodStarted;
    private static AodService sService;
    private AodClockLayout mAodClockLayout;
    private FocusAodLayout mAodFocusLayout;
    private AodSignatureLayout mAodSignatureLayout;
    private Context mContext;
    private Handler mHandler;
    private boolean mInFingerPrintOffState;

    @SuppressLint({"HandlerLeak"})
    private Handler mNearStateChangeHandler = new Handler() { // from class: com.coloros.systemui.aod.AodService.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            super.handleMessage(message);
            int i = message.what;
            if (i == 0) {
                if (AodService.this.mAodClockLayout != null) {
                    AodService.this.mAodClockLayout.hideClock();
                }
                if (AodService.this.mAodFocusLayout != null) {
                    AodService.this.mAodFocusLayout.hideClock();
                }
                if (AodService.this.mAodSignatureLayout != null) {
                    AodService.this.mAodSignatureLayout.hideClock();
                    return;
                }
                return;
            }
            if (i != 1) {
                return;
            }
            if (AodService.this.mAodClockLayout != null) {
                AodService.this.mAodClockLayout.showClock();
            }
            if (AodService.this.mAodFocusLayout != null) {
                AodService.this.mAodFocusLayout.showClock();
            }
            if (AodService.this.mAodSignatureLayout != null) {
                AodService.this.mAodSignatureLayout.showClock();
            }
        }
    };
    private FrameLayout mRootLayout;
    private FrameLayout mSaverView;

    public static AodService getService() {
        return sService;
    }

    @Override // android.service.dreams.DreamService, android.app.Service
    public void onCreate() {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "onCreate");
        if (KeyguardUtils.getKeyguardUtils(this).isClosedSuperFirewall()) {
            boolean z = AodFeatureOptions.isSupportCurvedDisplay() && MultiUserContentHelper.getGlobalIntValue(this, AodConstants.CURVED_DISPLAY_NOTIFICATION_SWITCH, 0) == 1;
            boolean z2 = MultiUserContentHelper.getSecureIntValue(this, AodConstants.AOD_ENABLE_IMMEDIATE, 0) == 0;
            if (z && z2) {
                LogUtil.normal(LogUtil.TAG_AOD, TAG, "AodService: finish self because the curved screen for firewall");
                finish();
                return;
            }
        }
        sAodStarted = true;
        super.onCreate();
        sService = this;
        this.mContext = this;
        this.mHandler = new Handler();
        ColorOSAodManager.getInstance().setAodIsShow(true);
    }

    @Override // android.service.dreams.DreamService, android.app.Service
    public void onDestroy() {
        super.onDestroy();
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "onDestroy: ");
        ColorOSAodManager.getInstance().setAodIsShow(false);
        AodClockLayout aodClockLayout = this.mAodClockLayout;
        if (aodClockLayout != null) {
            aodClockLayout.onAodClockLayoutDestroy();
        }
        FocusAodLayout focusAodLayout = this.mAodFocusLayout;
        if (focusAodLayout != null) {
            focusAodLayout.onFocusClockLayoutDestroy();
        }
        AodSignatureLayout aodSignatureLayout = this.mAodSignatureLayout;
        if (aodSignatureLayout != null) {
            aodSignatureLayout.onAodClockLayoutDestroy();
        }
    }

    @Override // android.service.dreams.DreamService, android.view.Window.Callback
    public void onAttachedToWindow() {
        FrameLayout frameLayout;
        super.onAttachedToWindow();
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "onAttachedToWindow: ");
        setLowProfile(true);
        setFullscreen(true);
        setScreenBright(false);
        setInteractive(true);
        setContentView(R.layout.aod_off_layout);
        this.mRootLayout = (FrameLayout) findViewById(R.id.root);
        if (AodFeatureOptions.isAodTransparent() && (frameLayout = this.mRootLayout) != null) {
            frameLayout.setBackground(null);
        }
        this.mSaverView = (FrameLayout) findViewById(R.id.content_layout);
        FrameLayout frameLayout2 = this.mSaverView;
        if (frameLayout2 != null) {
            frameLayout2.setAlpha(0.0f);
        }
        if (AodFeatureOptions.isSupportAod() && AodData.getInstance(this).isAodEnable()) {
            if (FocusUtils.isShowFocusClock(this)) {
                if (FocusUtils.isInFocus(this)) {
                    this.mAodFocusLayout = new FocusAodLayout(this);
                    this.mSaverView.addView(this.mAodFocusLayout, new FrameLayout.LayoutParams(-2, -2));
                    DreamHelper.getInstance().initDreamHelper(this);
                    ColorOSAodManager.getInstance().addAodNearStateChange(this);
                    LogUtil.normal(LogUtil.TAG_AOD, TAG, "isShowFocusClock");
                } else {
                    FocusUtils.resetFocusClock(this);
                    LogUtil.normal(LogUtil.TAG_AOD, TAG, "resetFocusClock");
                }
            } else if (RealmeFeatureOption.isRealme() && AodSignatureData.getInstance(this.mContext).isShowSignature()) {
                this.mAodSignatureLayout = new AodSignatureLayout(this);
                this.mSaverView.addView(this.mAodSignatureLayout, new FrameLayout.LayoutParams(-2, -2));
                DreamHelper.getInstance().initDreamHelper(this);
                ColorOSAodManager.getInstance().addAodNearStateChange(this);
            } else {
                AodData.getInstance(this.mContext).setShowSamllFontLanaguage(Arrays.asList(getResources().getStringArray(R.array.aod_default_view_size)).contains(Locale.getDefault().toLanguageTag()));
                this.mAodClockLayout = new AodClockLayout(this);
                this.mSaverView.addView(this.mAodClockLayout, new FrameLayout.LayoutParams(-2, -2));
                DreamHelper.getInstance().initDreamHelper(this);
                ColorOSAodManager.getInstance().addAodNearStateChange(this);
            }
        }
        getWindow().getDecorView().setSystemUiVisibility(5894);
    }

    @Override // android.service.dreams.DreamService, com.coloros.systemui.aod.common.IDreamPolicy
    public void onDreamingStarted() {
        KeyguardViewMediator keyguardViewMediator;
        super.onDreamingStarted();
        Trace.traceBegin(8L, "onDreamingStarted ");
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "onDreamingStarted");
        if (AodFeatureOptions.isSupportAod() && AodData.getInstance(this).isAodEnable()) {
            if (AodFeatureOptions.isFindModel()) {
                setAodDozeScreenState(1);
                this.mHandler.postDelayed(new Runnable() { // from class: com.coloros.systemui.aod.-$$Lambda$AodService$mNrgMWYUKNmB4_bqLSw9S0PAlZI
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onDreamingStarted$0$AodService();
                    }
                }, 6000L);
            } else if (AodFeatureOptions.isTpProximitySensorDevice()) {
                this.mHandler.postDelayed(new Runnable() { // from class: com.coloros.systemui.aod.-$$Lambda$AodService$NK9XM4GLf_W4bD3KRfHj53QAT18
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onDreamingStarted$1$AodService();
                    }
                }, 500L);
            } else if (AodManager.getInstance(this.mContext).checkNotInCall()) {
                startShow();
            }
        } else {
            setAodDozeScreenState(1);
        }
        if (AodFeatureOptions.isFindModel()) {
            AodManager.getInstance(this).acquireWakeLock(6000L);
        } else {
            AodManager.getInstance(this).acquireWakeLock(3000L);
        }
        if (KeyguardUtils.getKeyguardUtils(this.mContext).isClosedSuperFirewall() && (keyguardViewMediator = (KeyguardViewMediator) SysUiServiceProvider.getComponent(this.mContext, KeyguardViewMediator.class)) != null) {
            keyguardViewMediator.setAodShowing(true);
        }
        startDozing();
        Trace.traceEnd(8L);
    }

    public /* synthetic */ void lambda$onDreamingStarted$0$AodService() {
        if (AodManager.getInstance(this.mContext).checkNotInCall()) {
            startShow();
        }
    }

    public /* synthetic */ void lambda$onDreamingStarted$1$AodService() {
        if (AodManager.getInstance(this.mContext).checkNotInCall()) {
            startShow();
        }
    }

    private void startShow() {
        FocusAodLayout focusAodLayout = this.mAodFocusLayout;
        if (focusAodLayout != null) {
            focusAodLayout.startShowFocus();
        }
        if (this.mAodClockLayout != null && !AodData.getInstance(this.mContext).isAodClose()) {
            this.mAodClockLayout.startShowAod();
        }
        if (this.mAodSignatureLayout == null || AodData.getInstance(this.mContext).isAodClose()) {
            return;
        }
        this.mAodSignatureLayout.startShowAod();
    }

    @Override // android.service.dreams.DreamService
    public void onDreamingStopped() {
        KeyguardViewMediator keyguardViewMediator;
        super.onDreamingStopped();
        Trace.traceBegin(8L, "onDreamingStopped ");
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "onDreamingStopped");
        AodClockLayout aodClockLayout = this.mAodClockLayout;
        if (aodClockLayout != null) {
            aodClockLayout.onAodDreamingStopped();
        }
        FocusAodLayout focusAodLayout = this.mAodFocusLayout;
        if (focusAodLayout != null) {
            focusAodLayout.onFocusDreamingStopped();
        }
        AodSignatureLayout aodSignatureLayout = this.mAodSignatureLayout;
        if (aodSignatureLayout != null) {
            aodSignatureLayout.onAodDreamingStopped();
        }
        if (KeyguardUtils.getKeyguardUtils(this.mContext).isClosedSuperFirewall() && (keyguardViewMediator = (KeyguardViewMediator) SysUiServiceProvider.getComponent(this.mContext, KeyguardViewMediator.class)) != null) {
            keyguardViewMediator.setAodShowing(false);
        }
        stopDozing();
        Trace.traceEnd(8L);
    }

    @Override // android.service.dreams.DreamService
    public WindowManager getWindowManager() {
        Window window = getWindow();
        if (window != null) {
            window.getAttributes().screenOrientation = 1;
        }
        return super.getWindowManager();
    }

    @Override // com.coloros.systemui.aod.common.IDreamPolicy
    public void updateNextPosition(int i) {
        View decorView;
        Window window = getWindow();
        if (window == null || (decorView = window.getDecorView()) == null) {
            return;
        }
        int i2 = ((ViewGroup.MarginLayoutParams) ((View) ((ViewGroup) decorView.getRootView()).findViewById(android.R.id.content).getParent()).getLayoutParams()).topMargin;
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateNextPosition topInset: " + i2 + " position:" + i);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 1;
        layoutParams.topMargin = i - i2;
        this.mSaverView.setLayoutParams(layoutParams);
        if (this.mSaverView.getAlpha() == 0.0f) {
            this.mSaverView.setAlpha(1.0f);
        }
    }

    @Override // com.coloros.systemui.aod.common.IDreamPolicy
    public void setAodDozeScreenState(int i) {
        setDozeScreenState(i);
    }

    @Override // com.coloros.systemui.aod.common.IDreamPolicy
    public void onStartDozing() {
        startDozing();
    }

    @Override // com.coloros.systemui.aod.common.IDreamPolicy
    public void removeCurvedDisplayView(ColorCurvedDisplayView colorCurvedDisplayView) {
        AodData.getInstance(this.mContext).setShowingCurvedDisplay(false);
        FrameLayout frameLayout = this.mRootLayout;
        if (frameLayout == null || colorCurvedDisplayView == null) {
            return;
        }
        try {
            frameLayout.removeView(colorCurvedDisplayView);
        } catch (Exception e) {
            LogUtil.wraning(LogUtil.TAG_AOD, TAG, "Exception:" + e.getMessage());
        }
        AodClockLayout aodClockLayout = this.mAodClockLayout;
        if (aodClockLayout != null) {
            aodClockLayout.setAodSuspendState();
        }
        FocusAodLayout focusAodLayout = this.mAodFocusLayout;
        if (focusAodLayout != null) {
            focusAodLayout.setAodSuspendState();
        }
        AodSignatureLayout aodSignatureLayout = this.mAodSignatureLayout;
        if (aodSignatureLayout != null) {
            aodSignatureLayout.setAodSuspendState();
        }
    }

    @Override // com.coloros.systemui.aod.common.IDreamPolicy
    public void addCurvedDisplayView(ColorCurvedDisplayView colorCurvedDisplayView) {
        if (colorCurvedDisplayView == null) {
            return;
        }
        setDozeScreenState(3);
        startDozing();
        try {
            this.mRootLayout.addView(colorCurvedDisplayView, -1, new FrameLayout.LayoutParams(-1, -1));
        } catch (IllegalStateException e) {
            LogUtil.trace(LogUtil.TAG_AOD, LogUtil.TAG, "Exception:", e);
        }
    }

    @Override // android.service.dreams.DreamService, android.view.Window.Callback
    public boolean dispatchKeyEvent(KeyEvent keyEvent) {
        MediaSessionManager mediaSessionManager;
        if (super.dispatchKeyEvent(keyEvent)) {
            return true;
        }
        int keyCode = keyEvent.getKeyCode();
        if ((keyCode != 24 && keyCode != 25) || (mediaSessionManager = (MediaSessionManager) getSystemService("media_session")) == null) {
            return false;
        }
        mediaSessionManager.dispatchVolumeKeyEvent(keyEvent, Integer.MIN_VALUE, false);
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "dispatchKeyEvent: dispatchVolumeKeyEvent");
        return true;
    }

    @Override // com.coloros.systemui.common.manager.ColorOSAodManager.IAodNearStateChange
    public void onNearStateChange(int i) {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "onNearStateChange: state = " + i);
        if (!ColorOSAodManager.getInstance().isAodIsShow()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "onNearStateChange: return for aod is not displayed");
            return;
        }
        if (!AodData.getInstance(this).isAodEnableImmediateOpen()) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "onNearStateChange: checkInDuration false");
            return;
        }
        if (!AodData.getInstance(this).isAodEnableTimeOpen() || CommonUtils.checkInDuration(this)) {
            if (i == 0) {
                LogUtil.normal(LogUtil.TAG_AOD, TAG, "onNearStateChange : receive systemUi command -- set aod off");
                this.mNearStateChangeHandler.sendEmptyMessage(0);
            } else if (i == 1) {
                LogUtil.normal(LogUtil.TAG_AOD, TAG, "onNearStateChange : receive systemUi command -- set aod on");
                this.mNearStateChangeHandler.sendEmptyMessage(1);
            }
        }
    }
}
