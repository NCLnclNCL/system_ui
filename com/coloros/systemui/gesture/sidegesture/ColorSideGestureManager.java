package com.coloros.systemui.gesture.sidegesture;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.hardware.input.InputManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.RemoteException;
import android.os.SystemClock;
import android.view.Display;
import android.view.InputChannel;
import android.view.InputEvent;
import android.view.InputEventReceiver;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.WindowManager;
import com.android.systemui.Dependency;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.recents.OverviewProxyService;
import com.android.systemui.settings.CurrentUserTracker;
import com.android.systemui.statusbar.phone.StatusBar;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.edgepanel.EdgePanelUI;
import com.coloros.systemui.gesture.VibrationHelper;
import com.coloros.systemui.navbar.NavigationBarStatisticUtil;
import com.coloros.systemui.navbar.observer.NavStateObserver;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSideGestureManager implements SideGestureCallback, ConfigurationController.ConfigurationListener, OverviewProxyService.OverviewProxyListener {
    private static final String TAG = "ColorSideGestureManager";
    private ColorSideGestureConfiguration mColorSideGestureConfiguration;
    private ColorSideGestureDetector mColorSideGestureDetector;
    private ColorSideGesturePreProcess mColorSideGesturePreProcess;
    private ColorSideGestureViewManager mColorSideGestureViewManager;
    private Context mContext;
    private Display mDisplay;
    private long mDownTime;
    private Handler mEventHandler;
    private StatusBar mStatusBar;
    private Handler mUIHandler;
    private WindowManager mWindowManager;
    private boolean mIsSideGestureMode = false;
    private IObserverListener mNavStateListener = new IObserverListener() { // from class: com.coloros.systemui.gesture.sidegesture.-$$Lambda$ColorSideGestureManager$uclFI6L-6J_ORxunQTzbleKSSsQ
        @Override // com.coloros.systemui.common.observer.IObserverListener
        public final void onChange(boolean z) {
            this.f$0.lambda$new$0$ColorSideGestureManager(z);
        }
    };
    private Runnable mBackEventRunnable = new Runnable() { // from class: com.coloros.systemui.gesture.sidegesture.ColorSideGestureManager.1
        @Override // java.lang.Runnable
        public void run() {
            ColorSideGestureManager.this.mDownTime = SystemClock.uptimeMillis();
            ColorSideGestureManager colorSideGestureManager = ColorSideGestureManager.this;
            colorSideGestureManager.sendEvent(4, 0, 0, colorSideGestureManager.mDownTime);
            ColorSideGestureManager colorSideGestureManager2 = ColorSideGestureManager.this;
            colorSideGestureManager2.sendEvent(4, 1, 0, colorSideGestureManager2.mDownTime);
            NavigationBarStatisticUtil.collectSideGestureTriggerBack(ColorSideGestureManager.this.mContext);
        }
    };

    public /* synthetic */ void lambda$new$0$ColorSideGestureManager(boolean z) {
        onNavigationBarStateChanged();
    }

    public ColorSideGestureManager(Context context, StatusBar statusBar) {
        this.mContext = context;
        this.mStatusBar = statusBar;
        this.mWindowManager = (WindowManager) this.mContext.getSystemService("window");
        this.mDisplay = this.mWindowManager.getDefaultDisplay();
        this.mColorSideGestureConfiguration = new ColorSideGestureConfiguration(this.mDisplay);
        this.mColorSideGesturePreProcess = new ColorSideGesturePreProcess(context, statusBar);
        this.mColorSideGestureViewManager = new ColorSideGestureViewManager(context, statusBar, this.mWindowManager, this.mDisplay, this);
        this.mColorSideGestureDetector = new ColorSideGestureDetector(context, this.mDisplay, this);
        HandlerThread handlerThread = new HandlerThread("GestureBg", -2);
        handlerThread.start();
        this.mEventHandler = new Handler(handlerThread.getLooper());
        HandlerThread handlerThread2 = new HandlerThread("GestureUI", -8);
        handlerThread2.start();
        this.mUIHandler = new Handler(handlerThread2.getLooper());
        ((OverviewProxyService) Dependency.get(OverviewProxyService.class)).addCallback((OverviewProxyService.OverviewProxyListener) this);
        onNavigationBarStateChanged();
        NavStateObserver.getInstance().addListener(this.mNavStateListener);
        new CurrentUserTracker(this.mContext) { // from class: com.coloros.systemui.gesture.sidegesture.ColorSideGestureManager.2
            @Override // com.android.systemui.settings.CurrentUserTracker
            public void onUserSwitched(int i) {
                ColorSideGestureConfiguration unused = ColorSideGestureManager.this.mColorSideGestureConfiguration;
                ColorSideGestureConfiguration.updateScreenSize();
            }
        }.startTracking();
    }

    public void onNavigationBarStateChanged() {
        this.mIsSideGestureMode = NavStateObserver.getInstance().getNavState() == 3;
        if (this.mIsSideGestureMode) {
            ColorSideGestureConfiguration colorSideGestureConfiguration = this.mColorSideGestureConfiguration;
            ColorSideGestureConfiguration.updateScreenSize();
            onSideGestureEnable();
        } else {
            onSideGestureDisable();
        }
        if (this.mColorSideGesturePreProcess != null) {
            if (ColorOSNavigationBarManager.getInstance().getNavState() == 3) {
                this.mColorSideGesturePreProcess.registerGestureExclusionListener();
            } else {
                this.mColorSideGesturePreProcess.unRegisterGestureExclusionListener();
            }
        }
    }

    public /* synthetic */ void lambda$onSideGestureEnable$1$ColorSideGestureManager() {
        this.mColorSideGestureViewManager.createView();
    }

    public void onSideGestureEnable() {
        this.mUIHandler.post(new Runnable() { // from class: com.coloros.systemui.gesture.sidegesture.-$$Lambda$ColorSideGestureManager$KYKjKzkSsWGSJhhn_82CJgfwWJ0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onSideGestureEnable$1$ColorSideGestureManager();
            }
        });
    }

    public /* synthetic */ void lambda$onSideGestureDisable$2$ColorSideGestureManager() {
        this.mColorSideGestureViewManager.destroyView();
    }

    public void onSideGestureDisable() {
        this.mUIHandler.post(new Runnable() { // from class: com.coloros.systemui.gesture.sidegesture.-$$Lambda$ColorSideGestureManager$GKqPZztUEjj_nw0QjlZpXjz3q-0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onSideGestureDisable$2$ColorSideGestureManager();
            }
        });
    }

    public /* synthetic */ void lambda$onGetAppIcon$3$ColorSideGestureManager(Bitmap bitmap) {
        this.mColorSideGestureViewManager.onGetAppIcon(bitmap);
    }

    @Override // com.android.systemui.recents.OverviewProxyService.OverviewProxyListener
    public void onGetAppIcon(final Bitmap bitmap) {
        this.mUIHandler.post(new Runnable() { // from class: com.coloros.systemui.gesture.sidegesture.-$$Lambda$ColorSideGestureManager$Zlc7_63DP_v_cT6_6sTYH90aBOc
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onGetAppIcon$3$ColorSideGestureManager(bitmap);
            }
        });
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onConfigChanged(Configuration configuration) {
        if (this.mIsSideGestureMode) {
            ColorSideGestureConfiguration.updateScreenSize();
            this.mColorSideGestureDetector.onConfigChanged();
            this.mUIHandler.post(new Runnable() { // from class: com.coloros.systemui.gesture.sidegesture.-$$Lambda$ColorSideGestureManager$9Bg0bFgEXZMX8PWDlG3pr-7noHE
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onConfigChanged$4$ColorSideGestureManager();
                }
            });
        }
    }

    public /* synthetic */ void lambda$onConfigChanged$4$ColorSideGestureManager() {
        this.mColorSideGestureViewManager.onConfigChanged();
    }

    public void onSwipeFailed() {
        if (this.mIsSideGestureMode) {
            this.mColorSideGestureDetector.onGestureFailed();
            this.mUIHandler.post(new Runnable() { // from class: com.coloros.systemui.gesture.sidegesture.-$$Lambda$ColorSideGestureManager$iPOMIJRrlLgFXUgRgH2kB1ruMqQ
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onSwipeFailed$5$ColorSideGestureManager();
                }
            });
        }
    }

    public /* synthetic */ void lambda$onSwipeFailed$5$ColorSideGestureManager() {
        this.mColorSideGestureViewManager.onSwipeFailed();
    }

    public void addPointerEvent(MotionEvent motionEvent) {
        this.mColorSideGestureDetector.handleTouchEvent(motionEvent);
    }

    public boolean checkSideGesture(int i, int i2, int i3) {
        return this.mColorSideGesturePreProcess.checkSideGesture(i, i2, i3, this.mIsSideGestureMode, this.mColorSideGestureViewManager.isExitAnimFinished(ColorSideGestureConfiguration.getSide(i, i3)));
    }

    public void onSwipeSuccess(int i) {
        this.mColorSideGestureDetector.onSwipeSuccess();
    }

    @Override // com.coloros.systemui.gesture.sidegesture.SideGestureCallback
    public void onTransitionView(final GesturePointContainer gesturePointContainer) {
        this.mUIHandler.post(new Runnable() { // from class: com.coloros.systemui.gesture.sidegesture.-$$Lambda$ColorSideGestureManager$RLdW2w4jOxt6R1orP5y25zO2nrk
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onTransitionView$6$ColorSideGestureManager(gesturePointContainer);
            }
        });
    }

    public /* synthetic */ void lambda$onTransitionView$6$ColorSideGestureManager(GesturePointContainer gesturePointContainer) {
        this.mColorSideGestureViewManager.onUpdateGestureView(gesturePointContainer);
    }

    @Override // com.coloros.systemui.gesture.sidegesture.SideGestureCallback
    public void onGestureFinished(final GesturePointContainer gesturePointContainer) {
        postEvent(gesturePointContainer);
        this.mUIHandler.post(new Runnable() { // from class: com.coloros.systemui.gesture.sidegesture.-$$Lambda$ColorSideGestureManager$GsRYA9j4pjKSaQOkREwvGnDFFdQ
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onGestureFinished$7$ColorSideGestureManager(gesturePointContainer);
            }
        });
    }

    public /* synthetic */ void lambda$onGestureFinished$7$ColorSideGestureManager(GesturePointContainer gesturePointContainer) {
        this.mColorSideGestureViewManager.onGestureFinished(gesturePointContainer);
    }

    @Override // com.coloros.systemui.gesture.sidegesture.SideGestureCallback
    public void onDownEvent(final int i) {
        final boolean zShouldDisableSwitch = this.mColorSideGesturePreProcess.shouldDisableSwitch(i);
        this.mUIHandler.post(new Runnable() { // from class: com.coloros.systemui.gesture.sidegesture.-$$Lambda$ColorSideGestureManager$CSJBkFkip7vgQIfgIeYUTwAjViY
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onDownEvent$8$ColorSideGestureManager(i, zShouldDisableSwitch);
            }
        });
    }

    public /* synthetic */ void lambda$onDownEvent$8$ColorSideGestureManager(int i, boolean z) {
        this.mColorSideGestureViewManager.onDownEvent(i, z);
    }

    public /* synthetic */ void lambda$onUpEvent$9$ColorSideGestureManager(int i) {
        this.mColorSideGestureViewManager.onUpEvent(i);
    }

    @Override // com.coloros.systemui.gesture.sidegesture.SideGestureCallback
    public void onUpEvent(final int i) {
        this.mUIHandler.post(new Runnable() { // from class: com.coloros.systemui.gesture.sidegesture.-$$Lambda$ColorSideGestureManager$7SZ1UPlBUI5AxNdlZfjbm3NcaEM
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onUpEvent$9$ColorSideGestureManager(i);
            }
        });
    }

    @Override // com.coloros.systemui.gesture.sidegesture.SideGestureCallback
    public void onPerformHapticFeedback() {
        this.mEventHandler.post(new Runnable() { // from class: com.coloros.systemui.gesture.sidegesture.-$$Lambda$ColorSideGestureManager$oduV8YIgz9-NOgSLDX-cwp4hFvk
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onPerformHapticFeedback$10$ColorSideGestureManager();
            }
        });
    }

    public /* synthetic */ void lambda$onPerformHapticFeedback$10$ColorSideGestureManager() {
        if (FeatureOption.isLinearVibratorSupport()) {
            VibrationHelper.getInstance(this.mContext).vibrateCustomized(this.mContext, 0, false);
        } else {
            VibrationHelper.getInstance(this.mContext).performKeyboardTouchFeedback();
        }
    }

    private void postEvent(GesturePointContainer gesturePointContainer) {
        String str = gesturePointContainer.getSide() == 0 ? "left" : "right";
        if (gesturePointContainer.getState() == 2) {
            this.mEventHandler.post(this.mBackEventRunnable);
            NavigationBarStatisticUtil.collectSideGestureState(this.mContext, NavigationBarStatisticUtil.EVENT_SIDE_GESTURE_BACK, str);
            return;
        }
        if (gesturePointContainer.getState() != 3 || this.mColorSideGesturePreProcess.shouldDisableSwitch(gesturePointContainer.getSide()) || this.mColorSideGestureViewManager.isDisableIcon()) {
            return;
        }
        try {
            if (((OverviewProxyService) Dependency.get(OverviewProxyService.class)).getProxy() != null) {
                ((OverviewProxyService) Dependency.get(OverviewProxyService.class)).getProxy().switchPreApp(gesturePointContainer.getSide());
            }
            EdgePanelUI edgePanelUI = (EdgePanelUI) SysUiServiceProvider.getComponent(this.mContext, EdgePanelUI.class);
            if (edgePanelUI != null) {
                edgePanelUI.onMinimize(false);
            }
            NavigationBarStatisticUtil.collectSideGestureState(this.mContext, NavigationBarStatisticUtil.EVENT_SIDE_GESTURE_SWITCH, str);
            LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "ColorSideGestureManager switchNextApp");
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_NAVBAR, TAG, "Remote exception!", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendEvent(int i, int i2, int i3, long j) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "sendEvent action:" + i2 + ",code:" + i + ",flags:" + i3 + ",when:" + j);
        InputManager.getInstance().injectInputEvent(new KeyEvent(this.mDownTime, j, i2, i, (i3 & 128) != 0 ? 1 : 0, 0, -1, 0, i3 | 8 | 64, 257), 0);
    }

    class DeprecatedInputEventReceiver extends InputEventReceiver {
        DeprecatedInputEventReceiver(InputChannel inputChannel, Looper looper) {
            super(inputChannel, looper);
        }

        public void onInputEvent(InputEvent inputEvent) {
            finishInputEvent(inputEvent, true);
        }
    }
}
