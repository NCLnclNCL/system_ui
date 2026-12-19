package com.coloros.systemui.keyguard.pluginer;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Trace;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.ViewMediatorCallback;
import com.android.keyguard.base.ColorKeyguardCtrl;
import com.android.keyguard.base.HostCallback;
import com.android.keyguard.base.IKeyguardCtrl;
import com.android.keyguard.base.KeyguardUpdateMonitorCallback;
import com.android.systemui.Dependency;
import com.android.systemui.keyguard.ScreenLifecycle;
import com.android.systemui.keyguard.WakefulnessLifecycle;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.SysuiStatusBarStateController;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.color.compat.content.res.ConfigurationNative;
import com.coloros.systemui.common.observer.SuperPowerSaveSettingsObserver;
import com.coloros.systemui.common.receiver.TestModeReceiver;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator;
import com.coloros.systemui.keyguard.watcher.ColorKeyguardWatcher;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardEngineContainer extends FrameLayout {
    private static final String KEYGUARD_WALLPAPER_STATISTICS_SETTINGS = "keyguard_wallpaper_statistics_settings";
    private static final String TAG = "KeyguardEngineContainer";
    private ActivityStarter mActivityStarter;
    private boolean mBouncerShow;
    private IKeyguardCtrl mColorKeyguard;
    private View mColorKeyguardView;
    private float mCurrentProcessY;
    private HostCallback mHostCallback;
    private boolean mIsQsExpanded;
    private KeyguardMonitor mKeyguardMonitor;
    private KeyguardPluginManager mKeyguardPluginManager;
    private int mLastFlipFont;
    private String mLastLocale;
    private boolean mLoadColorKeyguardSuccess;
    private KeyguardUpdateMonitorCallback mMonitorCallback;
    private ScreenLifecycle.Observer mScreenObserver;
    private final StatusBarStateController.StateListener mStateListener;
    private int mStatusBarState;
    private KeyguardUpdateMonitor mUpdateMonitor;
    private boolean mUserSwitching;
    private int mViewFlag;
    private ViewMediatorCallback mViewMediatorCallback;
    private WakefulnessLifecycle.Observer mWakefulnessObserver;

    public KeyguardEngineContainer(@NonNull Context context) {
        this(context, null);
    }

    public KeyguardEngineContainer(@NonNull Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, -1);
    }

    public KeyguardEngineContainer(@NonNull Context context, @Nullable AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, -1);
    }

    public KeyguardEngineContainer(@NonNull Context context, @Nullable AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mLastLocale = "";
        this.mScreenObserver = new ScreenLifecycle.Observer() { // from class: com.coloros.systemui.keyguard.pluginer.KeyguardEngineContainer.1
            @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
            public void onScreenTurningOff() {
                KeyguardEngineContainer.this.needReloadColorKeyguard();
            }

            @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
            public void onScreenTurnedOff() {
                if (KeyguardEngineContainer.this.mColorKeyguard != null) {
                    KeyguardEngineContainer.this.mColorKeyguard.onScreenTurnedOff();
                }
            }

            @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
            public void onScreenTurningOn() {
                if (KeyguardEngineContainer.this.mColorKeyguard != null) {
                    KeyguardEngineContainer.this.mColorKeyguard.onScreenTurnedOn();
                }
            }

            @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
            public void onScreenTurnedOn() {
                KeyguardEngineContainer.this.showOrHideColorKeyguard();
            }
        };
        this.mWakefulnessObserver = new WakefulnessLifecycle.Observer() { // from class: com.coloros.systemui.keyguard.pluginer.KeyguardEngineContainer.2
            @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
            public void onStartedGoingToSleep() {
                if (KeyguardEngineContainer.this.mColorKeyguard != null) {
                    KeyguardEngineContainer.this.mColorKeyguard.onStartedGoingToSleep();
                }
            }

            @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
            public void onFinishedWakingUp() {
                if (KeyguardEngineContainer.this.mColorKeyguard != null) {
                    KeyguardEngineContainer.this.mColorKeyguard.onFinishedWakingUp();
                }
            }
        };
        this.mMonitorCallback = new KeyguardUpdateMonitorCallback() { // from class: com.coloros.systemui.keyguard.pluginer.KeyguardEngineContainer.3
            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onKeyguardBouncerChanged(boolean z) {
                super.onKeyguardBouncerChanged(z);
                KeyguardEngineContainer.this.mBouncerShow = z;
                KeyguardEngineContainer.this.showOrHideColorKeyguard();
                KeyguardEngineContainer keyguardEngineContainer = KeyguardEngineContainer.this;
                keyguardEngineContainer.onVisibilityChange(!keyguardEngineContainer.mBouncerShow);
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onKeyguardVisibilityChanged(boolean z) {
                super.onKeyguardVisibilityChanged(z);
                boolean z2 = z && KeyguardEngineContainer.this.mKeyguardMonitor.isShowing();
                KeyguardEngineContainer.this.setVisibility(z2 ? 0 : 8);
                KeyguardEngineContainer.this.onVisibilityChange(z2);
                KeyguardEngineContainer.this.showOrHideColorKeyguard();
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onUserSwitching(int i3) {
                super.onUserSwitching(i3);
                KeyguardEngineContainer.this.mUserSwitching = true;
                KeyguardEngineContainer.this.needReloadColorKeyguard();
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onUserSwitchComplete(int i3) {
                super.onUserSwitchComplete(i3);
                KeyguardEngineContainer.this.mUserSwitching = false;
                KeyguardEngineContainer.this.showOrHideColorKeyguard();
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onResolutionChanged() {
                KeyguardEngineContainer.this.reloadColorKeyguard();
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onSuperPowerSaveChanged(boolean z) {
                KeyguardEngineContainer.this.reloadColorKeyguard();
            }
        };
        this.mStateListener = new StatusBarStateController.StateListener() { // from class: com.coloros.systemui.keyguard.pluginer.KeyguardEngineContainer.4
            @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
            public void onStateChanged(int i3) {
                KeyguardEngineContainer.this.mStatusBarState = i3;
                KeyguardEngineContainer.this.showOrHideColorKeyguard();
            }
        };
        this.mHostCallback = new HostCallback() { // from class: com.coloros.systemui.keyguard.pluginer.KeyguardEngineContainer.5
            private Intent mIntent;

            @Override // com.android.keyguard.base.HostCallback
            public void userActivity() {
            }

            @Override // com.android.keyguard.base.HostCallback
            public void keyguardDone(boolean z, int i3) {
                Intent intentCreateColorKeyguardIntent;
                KgdLogUtil.normal(KeyguardEngineContainer.TAG, "keyguardDone actionAfterKeyguardDone = " + i3);
                if (i3 == 100) {
                    intentCreateColorKeyguardIntent = this.mIntent;
                } else {
                    intentCreateColorKeyguardIntent = KeyguardUtils.createColorKeyguardIntent(i3);
                }
                StringBuilder sb = new StringBuilder();
                sb.append("keyguardDone intent = ");
                sb.append(intentCreateColorKeyguardIntent != null);
                KgdLogUtil.normal(KeyguardEngineContainer.TAG, sb.toString());
                if (intentCreateColorKeyguardIntent != null) {
                    KeyguardEngineContainer.this.mActivityStarter.startActivity(intentCreateColorKeyguardIntent, true);
                } else if (KeyguardEngineContainer.this.mViewMediatorCallback != null) {
                    KeyguardEngineContainer.this.mViewMediatorCallback.dismissKeyguard();
                }
            }

            @Override // com.android.keyguard.base.HostCallback
            public void deliverIntent(Intent intent, PendingIntent pendingIntent) {
                KgdLogUtil.normal(KeyguardEngineContainer.TAG, "intent = " + intent);
                this.mIntent = intent;
            }
        };
        init(context);
    }

    private void init(Context context) {
        Configuration configuration = context.getResources().getConfiguration();
        if (configuration != null && configuration.getLocales() != null) {
            this.mLastLocale = configuration.getLocales().toLanguageTags();
        }
        if (configuration != null) {
            this.mLastFlipFont = ConfigurationNative.getFlipFont(configuration);
        }
        this.mKeyguardPluginManager = new KeyguardPluginManager(context);
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
        this.mKeyguardMonitor = (KeyguardMonitor) Dependency.get(KeyguardMonitor.class);
        this.mActivityStarter = (ActivityStarter) Dependency.get(ActivityStarter.class);
    }

    public void setViewFlag(int i) {
        this.mViewFlag = i;
        KgdLogUtil.normal(TAG, "setViewFlag flag = " + i);
        if ((this.mViewFlag & 4) != 0) {
            setLayerType(1, null);
        }
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        View view = this.mColorKeyguardView;
        if (view != null) {
            view.setTop(0);
            View view2 = this.mColorKeyguardView;
            view2.setBottom(view2.getMeasuredHeight());
        }
    }

    private void writeKeyguardStatisticsSettings() {
        boolean z = (this.mViewFlag & 1) == 0;
        boolean z2 = KeyguardUtils.isDefaultKeyguardInSettings(this.mContext) && PictorialMediator.getInstance(this.mContext).isMainSwitchOn();
        Settings.System.putString(this.mContext.getContentResolver(), KEYGUARD_WALLPAPER_STATISTICS_SETTINGS, z2 + ";" + z);
    }

    private void inflate() {
        Trace.traceBegin(8L, "KeyguardEngineContainer#inflate");
        boolean zIsDefaultKeyguardInSettings = KeyguardUtils.isDefaultKeyguardInSettings(this.mContext);
        boolean zIsSuperPowerSaveState = SuperPowerSaveSettingsObserver.getInstance().isSuperPowerSaveState();
        if (!zIsDefaultKeyguardInSettings && !zIsSuperPowerSaveState) {
            this.mLoadColorKeyguardSuccess = loadColorKeyguard();
        }
        setVisibility(this.mLoadColorKeyguardSuccess ? 0 : 8);
        ColorKeyguardWatcher.getInstance().dispatchColorKeyguardLoad(this.mLoadColorKeyguardSuccess);
        ColorKeyguardWatcher colorKeyguardWatcher = ColorKeyguardWatcher.getInstance();
        IKeyguardCtrl iKeyguardCtrl = this.mColorKeyguard;
        colorKeyguardWatcher.dispatchSetBackground(iKeyguardCtrl != null ? iKeyguardCtrl.getExtraWallpaper() : null);
        Trace.traceEnd(8L);
    }

    private boolean loadColorKeyguard() {
        KeyguardPluginManager keyguardPluginManager = this.mKeyguardPluginManager;
        if (keyguardPluginManager == null) {
            return false;
        }
        this.mColorKeyguard = keyguardPluginManager.loadKeyguard(this);
        KgdLogUtil.normal(TAG, "loadColorKeyguard : mColorKeyguard = " + this.mColorKeyguard);
        if (this.mColorKeyguard == null) {
            return false;
        }
        writeKeyguardStatisticsSettings();
        return initColorKeyguard();
    }

    private boolean initColorKeyguard() {
        boolean zIsSecure = this.mKeyguardMonitor.isSecure();
        if (!zIsSecure) {
            this.mColorKeyguard.checkNeedsInput();
        }
        this.mColorKeyguard.setHostCallback(this.mHostCallback);
        ((ColorKeyguardCtrl) this.mColorKeyguard).checkNeedsChangeWallpaper(zIsSecure);
        if (!this.mUpdateMonitor.isDeviceInteractive()) {
            this.mColorKeyguard.onScreenTurnedOff();
        }
        this.mColorKeyguardView = this.mColorKeyguard.getExactLockView();
        showOrHideColorKeyguard();
        return this.mColorKeyguardView != null;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ((ScreenLifecycle) Dependency.get(ScreenLifecycle.class)).addObserver(this.mScreenObserver);
        ((WakefulnessLifecycle) Dependency.get(WakefulnessLifecycle.class)).addObserver(this.mWakefulnessObserver);
        ((SysuiStatusBarStateController) Dependency.get(StatusBarStateController.class)).addCallback(this.mStateListener, 2);
        this.mUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mMonitorCallback);
        inflate();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ((ScreenLifecycle) Dependency.get(ScreenLifecycle.class)).removeObserver(this.mScreenObserver);
        ((WakefulnessLifecycle) Dependency.get(WakefulnessLifecycle.class)).removeObserver(this.mWakefulnessObserver);
        ((StatusBarStateController) Dependency.get(StatusBarStateController.class)).removeCallback(this.mStateListener);
        this.mUpdateMonitor.lambda$removeCallback$3$KeyguardUpdateMonitor(this.mMonitorCallback);
    }

    @Override // android.view.View
    public void onConfigurationChanged(Configuration configuration) {
        if (configuration.getLocales() != null) {
            String languageTags = configuration.getLocales().toLanguageTags();
            KgdLogUtil.normal(TAG, "onConfigurationChanged, locale = " + languageTags + ", mLastLocale= " + this.mLastLocale);
            if (languageTags != null) {
                if (!languageTags.equals(this.mLastLocale)) {
                    reloadColorKeyguard();
                }
                this.mLastLocale = languageTags;
            }
        }
        int flipFont = ConfigurationNative.getFlipFont(configuration);
        KgdLogUtil.normal(TAG, "onConfigurationChanged. font = " + flipFont + ", mLastFlipFont = " + this.mLastFlipFont);
        if (flipFont != this.mLastFlipFont) {
            reloadColorKeyguard();
            this.mLastFlipFont = flipFont;
        }
        needReloadColorKeyguard();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void needReloadColorKeyguard() {
        boolean z = this.mKeyguardPluginManager.maybeReloadNormalKeyguard(this.mColorKeyguard != null) && KeyguardUpdateMonitor.getInstance(this.mContext).isDeviceProvisioned();
        boolean zIsDefaultKeyguardInSettings = KeyguardUtils.isDefaultKeyguardInSettings(this.mContext);
        boolean z2 = this.mColorKeyguard == null;
        if (z || zIsDefaultKeyguardInSettings != z2) {
            KgdLogUtil.normal(TAG, "maybeReloadKeyguardMainPager , maybeReload = " + z + ", defaultKeyguardInSettings = " + zIsDefaultKeyguardInSettings + ", defaultKeyguardInCurrent = " + z2);
            reloadColorKeyguard();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reloadColorKeyguard() {
        removeColorKeyguard();
        inflate();
    }

    private void removeColorKeyguard() {
        IKeyguardCtrl iKeyguardCtrl = this.mColorKeyguard;
        if (iKeyguardCtrl != null) {
            iKeyguardCtrl.cleanUp();
            this.mColorKeyguard.setHostCallback(null);
            removeAllViews();
            this.mKeyguardPluginManager.clearKeyguardPlugIn();
            this.mColorKeyguard = null;
            this.mColorKeyguardView = null;
            this.mLoadColorKeyguardSuccess = false;
        }
    }

    @Override // android.view.View
    public void setVisibility(int i) {
        if (!this.mLoadColorKeyguardSuccess || !this.mUpdateMonitor.isKeyguardVisible()) {
            super.setVisibility(8);
        } else {
            super.setVisibility(i);
        }
    }

    public void hide() {
        KgdLogUtil.normal(TAG, NavigationBarInflaterView.NAV_HIDE);
        IKeyguardCtrl iKeyguardCtrl = this.mColorKeyguard;
        if (iKeyguardCtrl != null) {
            iKeyguardCtrl.hide();
        }
    }

    public void show() {
        KgdLogUtil.normal(TAG, TestModeReceiver.EXTRA_TEST_MODE_SHOW);
        IKeyguardCtrl iKeyguardCtrl = this.mColorKeyguard;
        if (iKeyguardCtrl != null) {
            iKeyguardCtrl.show();
        }
    }

    public void setProcessY(float f) {
        if (isColorKeyguardEnable() && getVisibility() == 0) {
            if (f > 1.0f) {
                f = 1.0f;
            } else if (f < 0.0f) {
                f = 0.0f;
            }
            if (KeyguardUtils.isFloatEqual(f, this.mCurrentProcessY)) {
                return;
            }
            this.mCurrentProcessY = f;
            showOrHideColorKeyguard();
        }
    }

    public void setQsExpanded(boolean z) {
        this.mIsQsExpanded = z;
        showOrHideColorKeyguard();
    }

    private boolean isColorKeyguardEnable() {
        return (this.mColorKeyguard == null || this.mColorKeyguardView == null) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onVisibilityChange(boolean z) {
        if (isColorKeyguardEnable()) {
            KgdLogUtil.normal(TAG, "onVisibilityChange show = " + z + ", " + this.mUpdateMonitor.isKeyguardVisible());
            if (z && this.mUpdateMonitor.isKeyguardVisible()) {
                this.mColorKeyguard.reset();
            } else {
                this.mColorKeyguard.onRemoveWhenDouble();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showOrHideColorKeyguard() {
        if (isColorKeyguardEnable()) {
            if (isNeedShow()) {
                show();
            } else {
                hide();
            }
        }
    }

    private boolean isNeedShow() {
        return this.mUpdateMonitor.isKeyguardVisible() && this.mStatusBarState == 1 && !this.mBouncerShow && !this.mUserSwitching && !this.mKeyguardMonitor.isKeyguardGoingAway() && KeyguardUtils.isFloatEqual(this.mCurrentProcessY, 1.0f) && this.mUpdateMonitor.isScreenOn() && !this.mIsQsExpanded;
    }

    public void setViewMediatorCallback(ViewMediatorCallback viewMediatorCallback) {
        this.mViewMediatorCallback = viewMediatorCallback;
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        if (getVisibility() != 0) {
            return super.onInterceptTouchEvent(motionEvent);
        }
        return false;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        return this.mColorKeyguardView != null && getVisibility() == 0;
    }

    public boolean allowInterceptTouch() {
        View view;
        return getVisibility() == 0 && this.mStatusBarState == 1 && this.mUpdateMonitor.isKeyguardVisible() && this.mUpdateMonitor.isScreenOn() && !this.mKeyguardMonitor.isKeyguardGoingAway() && !this.mUserSwitching && !this.mBouncerShow && (view = this.mColorKeyguardView) != null && view.getVisibility() == 0;
    }
}
