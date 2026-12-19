package com.android.systemui.statusbar.phone;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.ActivityTaskManager;
import android.app.IActivityTaskManager;
import android.app.StatusBarManager;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.os.UserHandle;
import android.provider.Settings;
import android.telecom.TelecomManager;
import android.text.TextUtils;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityManager;
import androidx.annotation.VisibleForTesting;
import com.android.internal.logging.MetricsLogger;
import com.android.internal.util.LatencyTracker;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.assist.AssistManager;
import com.android.systemui.fragments.FragmentHostManager;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.recents.OverviewProxyService;
import com.android.systemui.recents.Recents;
import com.android.systemui.shared.system.ActivityManagerWrapper;
import com.android.systemui.shared.system.QuickStepContract;
import com.android.systemui.stackdivider.Divider;
import com.android.systemui.statusbar.CommandQueue;
import com.android.systemui.statusbar.policy.AccessibilityManagerWrapper;
import com.android.systemui.statusbar.policy.DeviceProvisionedController;
import com.android.systemui.statusbar.policy.KeyButtonView;
import com.android.systemui.util.LifecycleFragment;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperInfo;
import com.coloros.systemui.navbar.IColorNavigationBarController;
import com.coloros.systemui.navbar.NavigationBarStatisticUtil;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class NavigationBarFragment extends LifecycleFragment implements CommandQueue.Callbacks, NavigationModeController.ModeChangedListener {
    private static final long AUTODIM_TIMEOUT_MS = 2250;
    private static final boolean DEBUG = false;
    private static final String EXTRA_DISABLE2_STATE = "disabled2_state";
    private static final String EXTRA_DISABLE_STATE = "disabled_state";
    private static final String EXTRA_SYSTEM_UI_VISIBILITY = "system_ui_visibility";
    private static final int INVALID_SETTINGS_VALUE = -1;
    private static final String KEY_ENTER_FP_PAGE_URI = "enter_finger_print_lock_page";
    private static final int LOCK_TO_APP_GESTURE_TOLERENCE = 200;
    public static final String TAG = "NavigationBar";
    private AccessibilityManager mAccessibilityManager;
    private final AccessibilityManagerWrapper mAccessibilityManagerWrapper;
    protected final AssistManager mAssistManager;
    private boolean mAssistantAvailable;
    private AutoHideController mAutoHideController;
    private IColorNavigationBarController mColorNavigationBarController;
    private CommandQueue mCommandQueue;
    private ContentResolver mContentResolver;
    private final DeviceProvisionedController mDeviceProvisionedController;
    private int mDisabledFlags1;
    private int mDisabledFlags2;

    @VisibleForTesting
    public int mDisplayId;
    private Divider mDivider;
    private int mEnterFpPage;
    public boolean mHomeBlockedThisTouch;
    private boolean mIsOnDefaultDisplay;
    private long mLastLockToAppLongPress;
    private int mLayoutDirection;
    private LightBarController mLightBarController;
    private Locale mLocale;
    private MagnificationContentObserver mMagnificationObserver;
    private final MetricsLogger mMetricsLogger;
    private int mNavBarMode;
    private int mNavigationBarMode;
    private OverviewProxyService mOverviewProxyService;
    private Recents mRecents;
    private int mSavedFlags;
    private StatusBar mStatusBar;
    private final StatusBarStateController mStatusBarStateController;
    private WindowManager mWindowManager;
    protected NavigationBarView mNavigationBarView = null;
    private int mNavigationBarWindowState = 0;
    private int mNavigationIconHints = 0;
    private int mSystemUiVisibility = 0;
    private Handler mHandler = (Handler) Dependency.get(Dependency.MAIN_HANDLER);
    private final OverviewProxyService.OverviewProxyListener mOverviewProxyListener = new OverviewProxyService.OverviewProxyListener() { // from class: com.android.systemui.statusbar.phone.NavigationBarFragment.1
        @Override // com.android.systemui.recents.OverviewProxyService.OverviewProxyListener
        public void onConnectionChanged(boolean z) {
            NavigationBarFragment.this.mNavigationBarView.updateStates();
            NavigationBarFragment.this.updateScreenPinningGestures();
            if (z) {
                NavigationBarFragment navigationBarFragment = NavigationBarFragment.this;
                navigationBarFragment.sendAssistantAvailability(navigationBarFragment.mAssistantAvailable);
            }
        }

        @Override // com.android.systemui.recents.OverviewProxyService.OverviewProxyListener
        public void onQuickStepStarted() {
            NavigationBarFragment.this.mNavigationBarView.getRotationButtonController().setRotateSuggestionButtonState(false);
            NavigationBarFragment.this.mStatusBar.collapsePanel(true);
        }

        @Override // com.android.systemui.recents.OverviewProxyService.OverviewProxyListener
        public void startAssistant(Bundle bundle) {
            NavigationBarFragment.this.mAssistManager.startAssist(bundle);
        }

        @Override // com.android.systemui.recents.OverviewProxyService.OverviewProxyListener
        public void onNavBarButtonAlphaChanged(float f, boolean z) {
            ButtonDispatcher homeHandle;
            if (QuickStepContract.isSwipeUpMode(NavigationBarFragment.this.mNavBarMode)) {
                homeHandle = NavigationBarFragment.this.mNavigationBarView.getBackButton();
            } else {
                homeHandle = QuickStepContract.isGesturalMode(NavigationBarFragment.this.mNavBarMode) ? NavigationBarFragment.this.mNavigationBarView.getHomeHandle() : null;
            }
            if (homeHandle != null) {
                homeHandle.setVisibility(f > 0.0f ? 0 : 4);
                homeHandle.setAlpha(f, z);
            }
        }
    };
    private final ContextualButton.ContextButtonListener mRotationButtonListener = new ContextualButton.ContextButtonListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarFragment$xnm4oWC06-iZWq-zBbKv8ubGVFU
        @Override // com.android.systemui.statusbar.phone.ContextualButton.ContextButtonListener
        public final void onVisibilityChanged(ContextualButton contextualButton, boolean z) {
            this.f$0.lambda$new$0$NavigationBarFragment(contextualButton, z);
        }
    };
    private final Runnable mAutoDim = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarFragment$Wf_FUQzkbSdMD9hXKJaXOD_rVSY
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$1$NavigationBarFragment();
        }
    };
    private final ContentObserver mAssistContentObserver = new ContentObserver(new Handler(Looper.getMainLooper())) { // from class: com.android.systemui.statusbar.phone.NavigationBarFragment.2
        @Override // android.database.ContentObserver
        public void onChange(boolean z, Uri uri) {
            boolean z2 = NavigationBarFragment.this.mAssistManager.getAssistInfoForUser(-2) != null;
            if (NavigationBarFragment.this.mAssistantAvailable != z2) {
                NavigationBarFragment.this.sendAssistantAvailability(z2);
                NavigationBarFragment.this.mAssistantAvailable = z2;
            }
        }
    };
    private final ContentObserver mEnterFpContentObserver = new ContentObserver(new Handler(Looper.getMainLooper())) { // from class: com.android.systemui.statusbar.phone.NavigationBarFragment.3
        @Override // android.database.ContentObserver
        public void onChange(boolean z, Uri uri) {
            int systemIntValue;
            int i;
            Context context = NavigationBarFragment.this.getContext();
            if (context == null || NavigationBarFragment.this.mEnterFpPage == (systemIntValue = MultiUserContentHelper.getSystemIntValue(context, "enter_finger_print_lock_page", -1))) {
                return;
            }
            NavigationBarFragment.this.mEnterFpPage = systemIntValue;
            int disableFlag = NavigationBarFragment.this.mNavigationBarView.getDisableFlag();
            if (systemIntValue != 1) {
                if ((NavigationBarFragment.this.mSavedFlags & 2097152) != 2097152) {
                    disableFlag &= -2097153;
                }
                i = disableFlag;
                if ((NavigationBarFragment.this.mSavedFlags & 16777216) != 16777216) {
                    i &= -16777217;
                }
            } else {
                NavigationBarFragment navigationBarFragment = NavigationBarFragment.this;
                navigationBarFragment.mSavedFlags = navigationBarFragment.mNavigationBarView.getDisableFlag();
                i = 18874368 | disableFlag;
            }
            NavigationBarFragment.this.mNavigationBarView.setDisabledFlags(i);
        }
    };
    private final AccessibilityManager.AccessibilityServicesStateChangeListener mAccessibilityListener = new AccessibilityManager.AccessibilityServicesStateChangeListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarFragment$dxES00kAyC8r2RmY9FwTYgUhoj8
        @Override // android.view.accessibility.AccessibilityManager.AccessibilityServicesStateChangeListener
        public final void onAccessibilityServicesStateChanged(AccessibilityManager accessibilityManager) {
            this.f$0.updateAccessibilityServicesState(accessibilityManager);
        }
    };
    private final Consumer<Integer> mRotationWatcher = new Consumer() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarFragment$JVziusX7tSv19aMDDuLOI-SWKI8
        @Override // java.util.function.Consumer
        public final void accept(Object obj) {
            this.f$0.lambda$new$4$NavigationBarFragment((Integer) obj);
        }
    };
    private final BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() { // from class: com.android.systemui.statusbar.phone.NavigationBarFragment.4
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if ("android.intent.action.SCREEN_OFF".equals(action) || "android.intent.action.SCREEN_ON".equals(action)) {
                NavigationBarFragment.this.notifyNavigationBarScreenOn();
                if ("android.intent.action.SCREEN_ON".equals(action)) {
                    if (NavBarTintController.isEnabled(NavigationBarFragment.this.getContext(), NavigationBarFragment.this.mNavBarMode)) {
                        NavigationBarFragment.this.mNavigationBarView.getTintController().start();
                    }
                } else {
                    NavigationBarFragment.this.mNavigationBarView.getTintController().stop();
                }
            }
            if ("android.intent.action.USER_SWITCHED".equals(action)) {
                NavigationBarFragment navigationBarFragment = NavigationBarFragment.this;
                navigationBarFragment.updateAccessibilityServicesState(navigationBarFragment.mAccessibilityManager);
            }
        }
    };

    private int barMode(int i) {
        if ((134217728 & i) != 0) {
            return 1;
        }
        if ((Integer.MIN_VALUE & i) != 0) {
            return 2;
        }
        if ((i & 134217729) == 134217729) {
            return 6;
        }
        if ((32768 & i) != 0) {
            return 4;
        }
        return (i & 1) != 0 ? 3 : 0;
    }

    private boolean onLongPressRecents() {
        return true;
    }

    public /* synthetic */ void lambda$new$0$NavigationBarFragment(ContextualButton contextualButton, boolean z) {
        if (z) {
            this.mAutoHideController.touchAutoHide();
        }
    }

    public /* synthetic */ void lambda$new$1$NavigationBarFragment() {
        getBarTransitions().setAutoDim(true);
    }

    @Inject
    public NavigationBarFragment(AccessibilityManagerWrapper accessibilityManagerWrapper, DeviceProvisionedController deviceProvisionedController, MetricsLogger metricsLogger, AssistManager assistManager, OverviewProxyService overviewProxyService, NavigationModeController navigationModeController, StatusBarStateController statusBarStateController) {
        this.mNavBarMode = 0;
        this.mAccessibilityManagerWrapper = accessibilityManagerWrapper;
        this.mDeviceProvisionedController = deviceProvisionedController;
        this.mStatusBarStateController = statusBarStateController;
        this.mMetricsLogger = metricsLogger;
        this.mAssistManager = assistManager;
        this.mAssistantAvailable = this.mAssistManager.getAssistInfoForUser(-2) != null;
        this.mOverviewProxyService = overviewProxyService;
        this.mNavBarMode = navigationModeController.addListener(this);
    }

    @Override // com.android.systemui.util.LifecycleFragment, android.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.mCommandQueue = (CommandQueue) SysUiServiceProvider.getComponent(getContext(), CommandQueue.class);
        this.mCommandQueue.observe(getLifecycle(), this);
        this.mStatusBar = (StatusBar) SysUiServiceProvider.getComponent(getContext(), StatusBar.class);
        this.mRecents = (Recents) SysUiServiceProvider.getComponent(getContext(), Recents.class);
        this.mDivider = (Divider) SysUiServiceProvider.getComponent(getContext(), Divider.class);
        this.mWindowManager = (WindowManager) getContext().getSystemService(WindowManager.class);
        this.mAccessibilityManager = (AccessibilityManager) getContext().getSystemService(AccessibilityManager.class);
        this.mContentResolver = getContext().getContentResolver();
        this.mMagnificationObserver = new MagnificationContentObserver(getContext().getMainThreadHandler());
        this.mContentResolver.registerContentObserver(Settings.Secure.getUriFor("accessibility_display_magnification_navbar_enabled"), false, this.mMagnificationObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.Secure.getUriFor("assistant"), false, this.mAssistContentObserver, -1);
        this.mContentResolver.registerContentObserver(MultiUserContentHelper.getSystemUri("enter_finger_print_lock_page"), false, this.mEnterFpContentObserver, -1);
        if (bundle != null) {
            this.mDisabledFlags1 = bundle.getInt(EXTRA_DISABLE_STATE, 0);
            this.mDisabledFlags2 = bundle.getInt(EXTRA_DISABLE2_STATE, 0);
            this.mSystemUiVisibility = bundle.getInt(EXTRA_SYSTEM_UI_VISIBILITY, 0);
        }
        this.mAccessibilityManagerWrapper.addCallback(this.mAccessibilityListener);
        this.mCommandQueue.recomputeDisableFlags(this.mDisplayId, false);
    }

    @Override // com.android.systemui.util.LifecycleFragment, android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        this.mAccessibilityManagerWrapper.removeCallback(this.mAccessibilityListener);
        this.mContentResolver.unregisterContentObserver(this.mMagnificationObserver);
        this.mContentResolver.unregisterContentObserver(this.mAssistContentObserver);
        this.mContentResolver.unregisterContentObserver(this.mEnterFpContentObserver);
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        return layoutInflater.inflate(R.layout.navigation_bar, viewGroup, false);
    }

    @Override // android.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "onViewCreated");
        this.mNavigationBarView = (NavigationBarView) view;
        Display display = view.getDisplay();
        if (display != null) {
            this.mDisplayId = display.getDisplayId();
            this.mIsOnDefaultDisplay = this.mDisplayId == 0;
        }
        this.mNavigationBarView.setComponents(this.mStatusBar.getPanel(), this.mAssistManager);
        this.mNavigationBarView.setDisabledFlags(this.mDisabledFlags1);
        this.mNavigationBarView.setOnVerticalChangedListener(new NavigationBarView.OnVerticalChangedListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarFragment$eFJm5m1txtISSi8Cx3m3pc8Nvjw
            @Override // com.android.systemui.statusbar.phone.NavigationBarView.OnVerticalChangedListener
            public final void onVerticalChanged(boolean z) {
                this.f$0.onVerticalChanged(z);
            }
        });
        this.mNavigationBarView.setOnTouchListener(new View.OnTouchListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarFragment$X9JO9eLzlFoQkYf8XrZG-l2EMsk
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view2, MotionEvent motionEvent) {
                return this.f$0.onNavigationTouch(view2, motionEvent);
            }
        });
        if (bundle != null) {
            this.mNavigationBarView.getLightTransitionsController().restoreState(bundle);
        }
        this.mNavigationBarView.setNavigationIconHints(this.mNavigationIconHints);
        this.mNavigationBarView.setWindowVisible(isNavBarWindowVisible());
        prepareNavigationBarView();
        checkNavBarModes();
        IntentFilter intentFilter = new IntentFilter("android.intent.action.SCREEN_OFF");
        intentFilter.addAction("android.intent.action.SCREEN_ON");
        intentFilter.addAction("android.intent.action.USER_SWITCHED");
        getContext().registerReceiverAsUser(this.mBroadcastReceiver, UserHandle.ALL, intentFilter, null, null);
        notifyNavigationBarScreenOn();
        this.mOverviewProxyService.addCallback(this.mOverviewProxyListener);
        updateSystemUiStateFlags(-1);
        if (this.mIsOnDefaultDisplay) {
            this.mNavigationBarView.getRotateSuggestionButton().setListener(this.mRotationButtonListener);
            RotationButtonController rotationButtonController = this.mNavigationBarView.getRotationButtonController();
            rotationButtonController.addRotationCallback(this.mRotationWatcher);
            if (display != null && rotationButtonController.isRotationLocked()) {
                rotationButtonController.setRotationLockedAtAngle(display.getRotation());
            }
        } else {
            this.mDisabledFlags2 |= 16;
        }
        setDisabled2Flags(this.mDisabledFlags2);
    }

    @Override // android.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        NavigationBarView navigationBarView = this.mNavigationBarView;
        if (navigationBarView != null) {
            navigationBarView.getBarTransitions().destroy();
            this.mNavigationBarView.getLightTransitionsController().destroy(getContext());
        }
        this.mOverviewProxyService.removeCallback(this.mOverviewProxyListener);
        getContext().unregisterReceiver(this.mBroadcastReceiver);
    }

    @Override // android.app.Fragment
    public void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        bundle.putInt(EXTRA_DISABLE_STATE, this.mDisabledFlags1);
        bundle.putInt(EXTRA_DISABLE2_STATE, this.mDisabledFlags2);
        bundle.putInt(EXTRA_SYSTEM_UI_VISIBILITY, this.mSystemUiVisibility);
        NavigationBarView navigationBarView = this.mNavigationBarView;
        if (navigationBarView != null) {
            navigationBarView.getLightTransitionsController().saveState(bundle);
        }
    }

    @Override // android.app.Fragment, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        Locale locale = getContext().getResources().getConfiguration().locale;
        int layoutDirectionFromLocale = TextUtils.getLayoutDirectionFromLocale(locale);
        if (!locale.equals(this.mLocale) || layoutDirectionFromLocale != this.mLayoutDirection) {
            this.mLocale = locale;
            this.mLayoutDirection = layoutDirectionFromLocale;
            refreshLayout(layoutDirectionFromLocale);
        }
        repositionNavigationBar();
    }

    @Override // android.app.Fragment
    public void dump(String str, FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        if (this.mNavigationBarView != null) {
            printWriter.print("  mNavigationBarWindowState=");
            printWriter.println(StatusBarManager.windowStateToString(this.mNavigationBarWindowState));
            printWriter.print("  mNavigationBarMode=");
            printWriter.println(BarTransitions.modeToString(this.mNavigationBarMode));
            StatusBar.dumpBarTransitions(printWriter, "mNavigationBarView", this.mNavigationBarView.getBarTransitions());
        }
        printWriter.print("  mNavigationBarView=");
        NavigationBarView navigationBarView = this.mNavigationBarView;
        if (navigationBarView == null) {
            printWriter.println(PictorialWallpaperInfo.NULL);
        } else {
            navigationBarView.dump(fileDescriptor, printWriter, strArr);
        }
    }

    /* JADX WARN: Code duplicated, block: B:16:0x001a  */
    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void setImeWindowStatus(int i, IBinder iBinder, int i2, int i3, boolean z) {
        if (i != this.mDisplayId) {
            return;
        }
        boolean z2 = (i2 & 2) != 0;
        int i4 = this.mNavigationIconHints;
        if (i3 == 0 || i3 == 1 || i3 == 2) {
            if (z2) {
                i4 |= 1;
            } else {
                i4 &= -2;
            }
        } else if (i3 == 3) {
            i4 &= -2;
        }
        int i5 = z ? 2 | i4 : i4 & (-3);
        if (i5 == this.mNavigationIconHints) {
            return;
        }
        this.mNavigationIconHints = i5;
        NavigationBarView navigationBarView = this.mNavigationBarView;
        if (navigationBarView != null) {
            navigationBarView.setNavigationIconHints(i5);
        }
        checkBarModes();
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void setWindowState(int i, int i2, int i3) {
        if (i != this.mDisplayId || this.mNavigationBarView == null || i2 != 2 || this.mNavigationBarWindowState == i3) {
            return;
        }
        this.mNavigationBarWindowState = i3;
        updateSystemUiStateFlags(-1);
        this.mNavigationBarView.setWindowVisible(isNavBarWindowVisible());
        ColorOSNavigationBarManager.getInstance().onFragmentWindowStateChanged(i3);
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void onRotationProposal(int i, boolean z) {
        int rotation = this.mNavigationBarView.getDisplay().getRotation();
        boolean zHasDisable2RotateSuggestionFlag = RotationButtonController.hasDisable2RotateSuggestionFlag(this.mDisabledFlags2);
        RotationButtonController rotationButtonController = this.mNavigationBarView.getRotationButtonController();
        rotationButtonController.getRotationButton();
        if (zHasDisable2RotateSuggestionFlag) {
            return;
        }
        rotationButtonController.onRotationProposal(i, rotation, z);
    }

    public void restoreSystemUiVisibilityState() {
        int iComputeBarMode = computeBarMode(0, this.mSystemUiVisibility);
        if (iComputeBarMode != -1) {
            this.mNavigationBarMode = iComputeBarMode;
        }
        checkNavBarModes();
        this.mAutoHideController.touchAutoHide();
        this.mLightBarController.onNavigationVisibilityChanged(this.mSystemUiVisibility, 0, true, this.mNavigationBarMode, false);
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void setSystemUiVisibility(int i, int i2, int i3, int i4, int i5, Rect rect, Rect rect2, boolean z) {
        if (i != this.mDisplayId) {
            return;
        }
        int i6 = this.mSystemUiVisibility;
        int i7 = ((~i5) & i6) | (i2 & i5);
        boolean z2 = false;
        if ((i7 ^ i6) != 0) {
            this.mSystemUiVisibility = i7;
            int iComputeBarMode = getView() == null ? -1 : computeBarMode(i6, i7);
            z2 = iComputeBarMode != -1;
            if (z2) {
                int i8 = this.mNavigationBarMode;
                if (i8 != iComputeBarMode) {
                    if (i8 == 4 || i8 == 6) {
                        this.mNavigationBarView.hideRecentsOnboarding();
                    }
                    this.mNavigationBarMode = iComputeBarMode;
                    checkNavBarModes();
                }
                this.mAutoHideController.touchAutoHide();
            }
        }
        boolean z3 = z2;
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "setSystemUiVisibility oldVal:" + Integer.toHexString(i6) + " newVal:" + Integer.toHexString(i7) + " nbModeChanged:" + z3 + " mNavigationBarMode:" + this.mNavigationBarMode);
        this.mLightBarController.onNavigationVisibilityChanged(i2, i5, z3, this.mNavigationBarMode, z);
    }

    private int computeBarMode(int i, int i2) {
        int iBarMode = barMode(i);
        int iBarMode2 = barMode(i2);
        if (iBarMode == iBarMode2) {
            return -1;
        }
        return iBarMode2;
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void disable(int i, int i2, int i3, boolean z) {
        int i4;
        if (i != this.mDisplayId) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "disable: , displayId: " + i + ", state1: " + i2 + ", state2: " + i3 + ", animate: " + z);
        int i5 = 56623104 & i2;
        if (i5 != this.mDisabledFlags1) {
            this.mDisabledFlags1 = i5;
            NavigationBarView navigationBarView = this.mNavigationBarView;
            if (navigationBarView != null) {
                navigationBarView.setDisabledFlags(i2);
            }
            updateScreenPinningGestures();
        }
        if (!this.mIsOnDefaultDisplay || (i4 = i3 & 16) == this.mDisabledFlags2) {
            return;
        }
        this.mDisabledFlags2 = i4;
        setDisabled2Flags(i4);
    }

    private void setDisabled2Flags(int i) {
        NavigationBarView navigationBarView = this.mNavigationBarView;
        if (navigationBarView != null) {
            navigationBarView.getRotationButtonController().onDisable2FlagChanged(i);
        }
    }

    private void refreshLayout(int i) {
        NavigationBarView navigationBarView = this.mNavigationBarView;
        if (navigationBarView != null) {
            navigationBarView.setLayoutDirection(i);
        }
    }

    private boolean shouldDisableNavbarGestures() {
        return (this.mDeviceProvisionedController.isDeviceProvisioned() && (this.mDisabledFlags1 & 33554432) == 0) ? false : true;
    }

    private void repositionNavigationBar() {
        NavigationBarView navigationBarView = this.mNavigationBarView;
        if (navigationBarView == null || !navigationBarView.isAttachedToWindow()) {
            return;
        }
        prepareNavigationBarView();
        this.mWindowManager.updateViewLayout((View) this.mNavigationBarView.getParent(), ((View) this.mNavigationBarView.getParent()).getLayoutParams());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateScreenPinningGestures() {
        NavigationBarView navigationBarView = this.mNavigationBarView;
        if (navigationBarView == null) {
            return;
        }
        boolean zIsRecentsButtonVisible = navigationBarView.isRecentsButtonVisible();
        ButtonDispatcher backButton = this.mNavigationBarView.getBackButton();
        if (zIsRecentsButtonVisible) {
            backButton.setOnLongClickListener(new $$Lambda$NavigationBarFragment$dtGeJfWz2E4_XAoQgX8peIw4kU8(this));
        } else {
            backButton.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarFragment$oZtQ9jE1OTI8AtitIxsN6ETT4sc
                @Override // android.view.View.OnLongClickListener
                public final boolean onLongClick(View view) {
                    return this.f$0.onLongPressBackHome(view);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyNavigationBarScreenOn() {
        this.mNavigationBarView.updateNavButtonIcons();
    }

    private void prepareNavigationBarView() {
        this.mNavigationBarView.reorient();
        this.mNavigationBarView.setStatusBar(this.mStatusBar);
        this.mNavigationBarView.updateHideIconVisibility();
        ButtonDispatcher recentsButton = this.mNavigationBarView.getRecentsButton();
        recentsButton.setOnClickListener(new View.OnClickListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarFragment$0mmLLxBq7RxotphHQB_RtYb4SpQ
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.onRecentsClick(view);
            }
        });
        recentsButton.setOnTouchListener(new View.OnTouchListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarFragment$VEqqEZFjg0f3lWOW2BJ66Oo_2aE
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return this.f$0.onRecentsTouch(view, motionEvent);
            }
        });
        recentsButton.setLongClickable(true);
        recentsButton.setOnLongClickListener(new $$Lambda$NavigationBarFragment$dtGeJfWz2E4_XAoQgX8peIw4kU8(this));
        this.mNavigationBarView.getBackButton().setLongClickable(true);
        ButtonDispatcher homeButton = this.mNavigationBarView.getHomeButton();
        homeButton.setOnTouchListener(new View.OnTouchListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarFragment$y_1OHmWTpLl8uCcO3A0Am620g94
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return this.f$0.onHomeTouch(view, motionEvent);
            }
        });
        homeButton.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$8vcstZEv0YyG7EUTK_UrsNSFXRo
            @Override // android.view.View.OnLongClickListener
            public final boolean onLongClick(View view) {
                return this.f$0.onHomeLongClick(view);
            }
        });
        ButtonDispatcher accessibilityButton = this.mNavigationBarView.getAccessibilityButton();
        accessibilityButton.setOnClickListener(new View.OnClickListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarFragment$Ylizyb5K7ZQr77j1Ehc8SUjcI6E
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.onAccessibilityClick(view);
            }
        });
        accessibilityButton.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarFragment$RtBTLxltRKo37YrTKiaCXCxwRDg
            @Override // android.view.View.OnLongClickListener
            public final boolean onLongClick(View view) {
                return this.f$0.onAccessibilityLongClick(view);
            }
        });
        updateAccessibilityServicesState(this.mAccessibilityManager);
        this.mNavigationBarView.getHideButton().setOnClickListener(new View.OnClickListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarFragment$fItMcsneQ6DJLfpJLT-4i0yWwg0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.onHideClick(view);
            }
        });
        updateScreenPinningGestures();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean onHomeTouch(View view, MotionEvent motionEvent) {
        if (this.mHomeBlockedThisTouch && motionEvent.getActionMasked() != 0) {
            return true;
        }
        int action = motionEvent.getAction();
        if (action != 0) {
            if (action == 1 || action == 3) {
                this.mStatusBar.awakenDreams();
            }
        } else if (!ColorOSFeatureOption.isOppoSystemuiNavigationBarUi()) {
            this.mHomeBlockedThisTouch = false;
            TelecomManager telecomManager = (TelecomManager) getContext().getSystemService(TelecomManager.class);
            if (telecomManager != null && telecomManager.isRinging() && this.mStatusBar.isKeyguardShowing()) {
                LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "Ignoring HOME; there's a ringing incoming call. No heads up");
                this.mHomeBlockedThisTouch = true;
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onVerticalChanged(boolean z) {
        this.mStatusBar.setQsScrimEnabled(!z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean onNavigationTouch(View view, MotionEvent motionEvent) {
        this.mAutoHideController.checkUserAutoHide(motionEvent);
        return false;
    }

    @VisibleForTesting
    boolean onHomeLongClick(View view) {
        if (!this.mNavigationBarView.isRecentsButtonVisible() && ActivityManagerWrapper.getInstance().isScreenPinningActive()) {
            return onLongPressBackHome(view);
        }
        if (shouldDisableNavbarGestures()) {
            return false;
        }
        this.mMetricsLogger.action(239);
        if (ColorOSFeatureOption.isOppoSystemuiNavigationBarUi()) {
            this.mStatusBar.awakenDreams();
            return true;
        }
        Bundle bundle = new Bundle();
        bundle.putInt(AssistManager.INVOCATION_TYPE_KEY, 5);
        this.mAssistManager.startAssist(bundle);
        this.mStatusBar.awakenDreams();
        NavigationBarView navigationBarView = this.mNavigationBarView;
        if (navigationBarView != null) {
            navigationBarView.abortCurrentGesture();
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean onRecentsTouch(View view, MotionEvent motionEvent) {
        int action = motionEvent.getAction() & 255;
        if (action == 0) {
            this.mCommandQueue.preloadRecentApps();
            return false;
        }
        if (action == 3) {
            this.mCommandQueue.cancelPreloadRecentApps();
            return false;
        }
        if (action != 1 || view.isPressed()) {
            return false;
        }
        this.mCommandQueue.cancelPreloadRecentApps();
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onRecentsClick(View view) {
        if (LatencyTracker.isEnabled(getContext())) {
            LatencyTracker.getInstance(getContext()).onActionStart(1);
        }
        this.mStatusBar.awakenDreams();
        this.mCommandQueue.toggleRecentApps();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean onLongPressBackHome(View view) {
        return onLongPressNavigationButtons(view, R.id.back, R.id.home);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean onLongPressBackRecents(View view) {
        return onLongPressNavigationButtons(view, R.id.back, R.id.recent_apps);
    }

    /* JADX WARN: Code duplicated, block: B:22:0x005e  */
    private boolean onLongPressNavigationButtons(View view, int i, int i2) {
        boolean z;
        ButtonDispatcher homeButton;
        try {
            IActivityTaskManager service = ActivityTaskManager.getService();
            boolean zIsTouchExplorationEnabled = this.mAccessibilityManager.isTouchExplorationEnabled();
            boolean zIsInLockTaskMode = service.isInLockTaskMode();
            try {
                if (zIsInLockTaskMode && !zIsTouchExplorationEnabled) {
                    long jCurrentTimeMillis = System.currentTimeMillis();
                    if (jCurrentTimeMillis - this.mLastLockToAppLongPress >= 200) {
                        if (view.getId() != i) {
                            z = false;
                        } else {
                            if (i2 == R.id.recent_apps) {
                                homeButton = this.mNavigationBarView.getRecentsButton();
                            } else {
                                homeButton = this.mNavigationBarView.getHomeButton();
                            }
                            if (homeButton.getCurrentView() == null || homeButton.getCurrentView().isPressed()) {
                                z = false;
                            } else {
                                z = true;
                            }
                        }
                        this.mLastLockToAppLongPress = jCurrentTimeMillis;
                    } else {
                        service.stopSystemLockTaskMode();
                        this.mNavigationBarView.updateNavButtonIcons();
                        this.mNavigationBarView.getRecentsButton().abortCurrentGesture();
                        return true;
                    }
                } else if (view.getId() == i) {
                    z = true;
                } else if (!zIsTouchExplorationEnabled || !zIsInLockTaskMode) {
                    if (view.getId() == i2) {
                        if (i2 == R.id.recent_apps) {
                            return onLongPressRecents();
                        }
                        return onHomeLongClick(this.mNavigationBarView.getHomeButton().getCurrentView());
                    }
                    z = false;
                } else {
                    service.stopSystemLockTaskMode();
                    this.mNavigationBarView.updateNavButtonIcons();
                    this.mNavigationBarView.getRecentsButton().abortCurrentGesture();
                    return true;
                }
                if (z) {
                    KeyButtonView keyButtonView = (KeyButtonView) view;
                    keyButtonView.sendEvent(0, 128);
                    keyButtonView.sendAccessibilityEvent(2);
                    return true;
                }
            } catch (Throwable th) {
                throw th;
            }
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_NAVBAR, TAG, "Unable to reach activity manager", e);
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onAccessibilityClick(View view) {
        Display display = view.getDisplay();
        this.mAccessibilityManager.notifyAccessibilityButtonClicked(display != null ? display.getDisplayId() : 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean onAccessibilityLongClick(View view) {
        Intent intent = new Intent("com.android.internal.intent.action.CHOOSE_ACCESSIBILITY_BUTTON");
        intent.addFlags(268468224);
        view.getContext().startActivityAsUser(intent, UserHandle.CURRENT);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAccessibilityServicesState(AccessibilityManager accessibilityManager) {
        int a11yButtonState = getA11yButtonState(new boolean[1]);
        this.mNavigationBarView.setAccessibilityButtonState((a11yButtonState & 16) != 0, (a11yButtonState & 32) != 0);
        updateSystemUiStateFlags(a11yButtonState);
    }

    public void updateSystemUiStateFlags(int i) {
        if (i < 0) {
            i = getA11yButtonState(null);
        }
        boolean z = (i & 16) != 0;
        boolean z2 = (i & 32) != 0;
        this.mOverviewProxyService.setSystemUiStateFlag(16, z, this.mDisplayId);
        this.mOverviewProxyService.setSystemUiStateFlag(32, z2, this.mDisplayId);
        this.mOverviewProxyService.setSystemUiStateFlag(2, !isNavBarWindowVisible(), this.mDisplayId);
    }

    public int getA11yButtonState(boolean[] zArr) {
        int i;
        List<AccessibilityServiceInfo> enabledAccessibilityServiceList;
        int size;
        int i2;
        boolean z;
        try {
            i = Settings.Secure.getIntForUser(this.mContentResolver, "accessibility_display_magnification_navbar_enabled", -2) == 1 ? 1 : 0;
            while (true) {
                if (size < 0) {
                    break;
                }
                AccessibilityServiceInfo accessibilityServiceInfo = enabledAccessibilityServiceList.get(size);
                if ((accessibilityServiceInfo.flags & 256) != 0) {
                    i2++;
                }
                if (accessibilityServiceInfo.feedbackType != 0 && accessibilityServiceInfo.feedbackType != 16) {
                    z = true;
                }
                size--;
            }
        } catch (Settings.SettingNotFoundException unused) {
        }
        enabledAccessibilityServiceList = this.mAccessibilityManager.getEnabledAccessibilityServiceList(-1);
        size = enabledAccessibilityServiceList.size() - 1;
        i2 = i;
        z = false;
        if (zArr != null) {
            zArr[0] = z;
        }
        return (i2 < 1 ? 0 : 16) | (i2 >= 2 ? 32 : 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendAssistantAvailability(boolean z) {
        if (this.mOverviewProxyService.getProxy() != null) {
            try {
                this.mOverviewProxyService.getProxy().onAssistantAvailable(z && QuickStepContract.isGesturalMode(this.mNavBarMode));
            } catch (RemoteException unused) {
                LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "Unable to send assistant availability data to launcher");
            }
        }
    }

    public void touchAutoDim() {
        getBarTransitions().setAutoDim(false);
        this.mHandler.removeCallbacks(this.mAutoDim);
        int state = this.mStatusBarStateController.getState();
        if (state == 1 || state == 2) {
            return;
        }
        this.mHandler.postDelayed(this.mAutoDim, AUTODIM_TIMEOUT_MS);
    }

    public void setLightBarController(LightBarController lightBarController) {
        this.mLightBarController = lightBarController;
        this.mLightBarController.setNavigationBar(this.mNavigationBarView.getLightTransitionsController());
    }

    public void setAutoHideController(AutoHideController autoHideController) {
        this.mAutoHideController = autoHideController;
        this.mAutoHideController.setNavigationBar(this);
    }

    public boolean isSemiTransparent() {
        return this.mNavigationBarMode == 1;
    }

    private void checkBarModes() {
        if (this.mIsOnDefaultDisplay) {
            this.mStatusBar.checkBarModes();
        } else {
            checkNavBarModes();
        }
    }

    public boolean isNavBarWindowVisible() {
        return this.mNavigationBarWindowState == 0;
    }

    public void checkNavBarModes() {
        boolean z = this.mStatusBar.isDeviceInteractive() && this.mNavigationBarWindowState != 2;
        NavigationBarView navigationBarView = this.mNavigationBarView;
        if (navigationBarView != null) {
            navigationBarView.getBarTransitions().transitionTo(this.mNavigationBarMode, z);
        }
    }

    @Override // com.android.systemui.statusbar.phone.NavigationModeController.ModeChangedListener
    public void onNavigationModeChanged(int i) {
        this.mNavBarMode = i;
        updateScreenPinningGestures();
        if (ActivityManagerWrapper.getInstance().getCurrentUserId() != 0) {
            this.mHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarFragment$NAJe_hU0PesszyJ9wLZ6PYoS4_0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onNavigationModeChanged$2$NavigationBarFragment();
                }
            });
        }
    }

    public /* synthetic */ void lambda$onNavigationModeChanged$2$NavigationBarFragment() {
        FragmentHostManager.get(this.mNavigationBarView).reloadFragments();
    }

    public void disableAnimationsDuringHide(long j) {
        this.mNavigationBarView.setLayoutTransitionsEnabled(false);
        this.mNavigationBarView.postDelayed(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationBarFragment$i3mhmHWtnMuMGNO528iejYx75q0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$disableAnimationsDuringHide$3$NavigationBarFragment();
            }
        }, j + 448);
    }

    public /* synthetic */ void lambda$disableAnimationsDuringHide$3$NavigationBarFragment() {
        this.mNavigationBarView.setLayoutTransitionsEnabled(true);
    }

    public void transitionTo(int i, boolean z) {
        getBarTransitions().transitionTo(i, z);
    }

    public NavigationBarTransitions getBarTransitions() {
        return this.mNavigationBarView.getBarTransitions();
    }

    public void finishBarAnimations() {
        this.mNavigationBarView.getBarTransitions().finishAnimations();
    }

    private class MagnificationContentObserver extends ContentObserver {
        public MagnificationContentObserver(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            NavigationBarFragment navigationBarFragment = NavigationBarFragment.this;
            navigationBarFragment.updateAccessibilityServicesState(navigationBarFragment.mAccessibilityManager);
        }
    }

    public /* synthetic */ void lambda$new$4$NavigationBarFragment(Integer num) {
        NavigationBarView navigationBarView = this.mNavigationBarView;
        if (navigationBarView == null || !navigationBarView.needsReorient(num.intValue())) {
            return;
        }
        repositionNavigationBar();
    }

    public static View create(Context context, final FragmentHostManager.FragmentListener fragmentListener) {
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(-1, -1, 2019, 545521768, -3);
        layoutParams.token = new Binder();
        layoutParams.setTitle(TAG + context.getDisplayId());
        layoutParams.accessibilityTitle = context.getString(R.string.nav_bar);
        layoutParams.windowAnimations = 0;
        layoutParams.privateFlags = layoutParams.privateFlags | 16777216;
        View viewInflate = LayoutInflater.from(context).inflate(R.layout.navigation_bar_window, (ViewGroup) null);
        if (viewInflate == null) {
            return null;
        }
        viewInflate.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() { // from class: com.android.systemui.statusbar.phone.NavigationBarFragment.5
            @Override // android.view.View.OnAttachStateChangeListener
            public void onViewAttachedToWindow(View view) {
                FragmentHostManager fragmentHostManager = FragmentHostManager.get(view);
                fragmentHostManager.getFragmentManager().beginTransaction().replace(R.id.navigation_bar_frame, NavigationBarFragment.this, NavigationBarFragment.TAG).commit();
                fragmentHostManager.addTagListener(NavigationBarFragment.TAG, fragmentListener);
            }

            @Override // android.view.View.OnAttachStateChangeListener
            public void onViewDetachedFromWindow(View view) {
                FragmentHostManager.removeAndDestroy(view);
            }
        });
        ((WindowManager) context.getSystemService(WindowManager.class)).addView(viewInflate, layoutParams);
        return viewInflate;
    }

    @VisibleForTesting
    int getNavigationIconHints() {
        return this.mNavigationIconHints;
    }

    public void setColorNavigationBarController(IColorNavigationBarController iColorNavigationBarController) {
        this.mColorNavigationBarController = iColorNavigationBarController;
        IColorNavigationBarController iColorNavigationBarController2 = this.mColorNavigationBarController;
        if (iColorNavigationBarController2 != null) {
            iColorNavigationBarController2.setNavigationBar(this.mNavigationBarView);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onHideClick(View view) {
        IColorNavigationBarController iColorNavigationBarController;
        if (ColorOSNavigationBarManager.getInstance().canShowAndHideNavBar() && (iColorNavigationBarController = this.mColorNavigationBarController) != null) {
            iColorNavigationBarController.toggleVirtualKeyImmersive();
            NavigationBarStatisticUtil.NavBarClickHelper navBarClickHelper = NavigationBarStatisticUtil.NavBarClickHelper.getInstance(getContext());
            if (navBarClickHelper != null) {
                navBarClickHelper.onReceive(NavigationBarStatisticUtil.NavBarClickHelper.HIDE_CODE, false);
            }
        }
    }

    public NavigationBarView getNavigationBarView() {
        return this.mNavigationBarView;
    }
}
