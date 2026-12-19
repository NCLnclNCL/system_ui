package com.android.systemui.statusbar;

import android.content.ComponentName;
import android.content.Context;
import android.graphics.Rect;
import android.hardware.biometrics.IBiometricServiceReceiverInternal;
import android.hardware.display.DisplayManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.util.Pair;
import android.util.SparseArray;
import android.view.inputmethod.InputMethodSystemProperty;
import androidx.annotation.VisibleForTesting;
import com.android.internal.os.SomeArgs;
import com.android.internal.statusbar.IStatusBar;
import com.android.internal.statusbar.StatusBarIcon;
import com.android.systemui.SystemUI;
import com.android.systemui.statusbar.phone.StatusBar;
import com.android.systemui.statusbar.policy.CallbackController;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.ColorCommandQueue;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class CommandQueue extends IStatusBar.Stub implements CallbackController<Callbacks>, DisplayManager.DisplayListener {
    public static final int FLAG_EXCLUDE_COMPAT_MODE_PANEL = 16;
    public static final int FLAG_EXCLUDE_INPUT_METHODS_PANEL = 8;
    public static final int FLAG_EXCLUDE_NONE = 0;
    public static final int FLAG_EXCLUDE_NOTIFICATION_PANEL = 4;
    public static final int FLAG_EXCLUDE_RECENTS_PANEL = 2;
    public static final int FLAG_EXCLUDE_SEARCH_PANEL = 1;
    private static final int INDEX_MASK = 65535;
    private static final int MSG_ADD_QS_TILE = 1769472;
    private static final int MSG_APP_TRANSITION_CANCELLED = 1310720;
    private static final int MSG_APP_TRANSITION_FINISHED = 2031616;
    private static final int MSG_APP_TRANSITION_PENDING = 1245184;
    private static final int MSG_APP_TRANSITION_STARTING = 1376256;
    private static final int MSG_ASSIST_DISCLOSURE = 1441792;
    private static final int MSG_BIOMETRIC_AUTHENTICATED = 2621440;
    private static final int MSG_BIOMETRIC_ERROR = 2752512;
    private static final int MSG_BIOMETRIC_HELP = 2686976;
    private static final int MSG_BIOMETRIC_HIDE = 2818048;
    private static final int MSG_BIOMETRIC_SHOW = 2555904;
    private static final int MSG_CAMERA_LAUNCH_GESTURE = 1572864;
    private static final int MSG_CANCEL_PRELOAD_RECENT_APPS = 720896;
    private static final int MSG_CLICK_QS_TILE = 1900544;
    private static final int MSG_COLLAPSE_PANELS = 262144;
    private static final int MSG_DISABLE = 131072;
    private static final int MSG_DISMISS_KEYBOARD_SHORTCUTS = 2097152;
    private static final int MSG_DISPLAY_READY = 458752;
    private static final int MSG_EXPAND_NOTIFICATIONS = 196608;
    private static final int MSG_EXPAND_SETTINGS = 327680;
    private static final int MSG_HANDLE_SYSTEM_KEY = 2162688;
    private static final int MSG_HIDE_RECENT_APPS = 917504;
    private static final int MSG_ICON = 65536;
    private static final int MSG_MASK = -65536;
    private static final int MSG_PRELOAD_RECENT_APPS = 655360;
    private static final int MSG_RECENTS_ANIMATION_STATE_CHANGED = 3080192;
    private static final int MSG_REMOVE_QS_TILE = 1835008;
    private static final int MSG_ROTATION_PROPOSAL = 2490368;
    private static final int MSG_SET_SYSTEMUI_VISIBILITY = 393216;
    private static final int MSG_SET_TOP_APP_HIDES_STATUS_BAR = 2424832;
    private static final int MSG_SET_WINDOW_STATE = 786432;
    private static final int MSG_SHIFT = 16;
    private static final int MSG_SHOW_CHARGING_ANIMATION = 2883584;
    private static final int MSG_SHOW_GLOBAL_ACTIONS = 2228224;
    private static final int MSG_SHOW_IME_BUTTON = 524288;
    private static final int MSG_SHOW_PICTURE_IN_PICTURE_MENU = 1703936;
    private static final int MSG_SHOW_PINNING_TOAST_ENTER_EXIT = 2949120;
    private static final int MSG_SHOW_PINNING_TOAST_ESCAPE = 3014656;
    private static final int MSG_SHOW_RECENT_APPS = 851968;
    private static final int MSG_SHOW_SCREEN_PIN_REQUEST = 1179648;
    private static final int MSG_SHOW_SHUTDOWN_UI = 2359296;
    private static final int MSG_START_ASSIST = 1507328;
    private static final int MSG_TOGGLE_APP_SPLIT_SCREEN = 1966080;
    private static final int MSG_TOGGLE_KEYBOARD_SHORTCUTS = 1638400;
    private static final int MSG_TOGGLE_PANEL = 2293760;
    private static final int MSG_TOGGLE_RECENT_APPS = 589824;
    private static final int MSG_TOP_APP_WINDOW_CHANGED = 3145728;
    private static final int OP_REMOVE_ICON = 2;
    private static final int OP_SET_ICON = 1;
    private static final String SHOW_IME_SWITCHER_KEY = "showImeSwitcherKey";
    private static final String TAG = "CommandQueue";
    protected final Object mLock = new Object();
    private ArrayList<Callbacks> mCallbacks = new ArrayList<>();
    protected Handler mHandler = new H(Looper.getMainLooper());
    private SparseArray<Pair<Integer, Integer>> mDisplayDisabled = new SparseArray<>();
    private int mLastUpdatedImeDisplayId = -1;

    public interface Callbacks {
        default void addQsTile(ComponentName componentName) {
        }

        default void animateCollapsePanels(int i, boolean z) {
        }

        default void animateExpandNotificationsPanel() {
        }

        default void animateExpandSettingsPanel(String str) {
        }

        default void appTransitionCancelled(int i) {
        }

        default void appTransitionFinished(int i) {
        }

        default void appTransitionPending(int i, boolean z) {
        }

        default void appTransitionStarting(int i, long j, long j2, boolean z) {
        }

        default void cancelPreloadRecentApps() {
        }

        default void clickTile(ComponentName componentName) {
        }

        default void disable(int i, int i2, int i3, boolean z) {
        }

        default void dismissKeyboardShortcutsMenu() {
        }

        default void handleShowGlobalActionsMenu() {
        }

        default void handleShowShutdownUi(boolean z, String str) {
        }

        default void handleSystemKey(int i) {
        }

        default void hideBiometricDialog() {
        }

        default void hideRecentApps(boolean z, boolean z2) {
        }

        default void onBiometricAuthenticated(boolean z, String str) {
        }

        default void onBiometricError(String str) {
        }

        default void onBiometricHelp(String str) {
        }

        default void onCameraLaunchGestureDetected(int i) {
        }

        default void onDisplayReady(int i) {
        }

        default void onDisplayRemoved(int i) {
        }

        default void onRecentsAnimationStateChanged(boolean z) {
        }

        default void onRotationProposal(int i, boolean z) {
        }

        default void preloadRecentApps() {
        }

        default void remQsTile(ComponentName componentName) {
        }

        default void removeIcon(String str) {
        }

        default void setIcon(String str, StatusBarIcon statusBarIcon) {
        }

        default void setImeWindowStatus(int i, IBinder iBinder, int i2, int i3, boolean z) {
        }

        default void setSystemUiVisibility(int i, int i2, int i3, int i4, int i5, Rect rect, Rect rect2, boolean z) {
        }

        default void setTopAppHidesStatusBar(boolean z) {
        }

        default void setWindowState(int i, int i2, int i3) {
        }

        default void showAssistDisclosure() {
        }

        default void showBiometricDialog(Bundle bundle, IBiometricServiceReceiverInternal iBiometricServiceReceiverInternal, int i, boolean z, int i2) {
        }

        default void showPictureInPictureMenu() {
        }

        default void showPinningEnterExitToast(boolean z) {
        }

        default void showPinningEscapeToast() {
        }

        default void showRecentApps(boolean z) {
        }

        default void showScreenPinningRequest(int i) {
        }

        default void showWirelessChargingAnimation(int i) {
        }

        default void startAssist(Bundle bundle) {
        }

        default void toggleKeyboardShortcutsMenu(int i) {
        }

        default void togglePanel() {
        }

        default void toggleRecentApps() {
        }

        default void toggleSplitScreen() {
        }

        default void topAppWindowChanged(int i, boolean z) {
        }
    }

    @Override // android.hardware.display.DisplayManager.DisplayListener
    public void onDisplayAdded(int i) {
    }

    @Override // android.hardware.display.DisplayManager.DisplayListener
    public void onDisplayChanged(int i) {
    }

    @VisibleForTesting
    public CommandQueue(Context context) {
        ((DisplayManager) context.getSystemService(DisplayManager.class)).registerDisplayListener(this, this.mHandler);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "constructor");
        setDisabled(0, 0, 0);
    }

    @Override // android.hardware.display.DisplayManager.DisplayListener
    public void onDisplayRemoved(int i) {
        synchronized (this.mLock) {
            this.mDisplayDisabled.remove(i);
        }
        for (int size = this.mCallbacks.size() - 1; size >= 0; size--) {
            this.mCallbacks.get(size).onDisplayRemoved(i);
        }
    }

    public boolean panelsEnabled() {
        boolean z = false;
        int disabled1 = getDisabled1(0);
        int disabled2 = getDisabled2(0);
        if ((65536 & disabled1) == 0 && (disabled2 & 4) == 0 && !StatusBar.ONLY_CORE_APPS) {
            z = true;
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "panelsEnabled--flags-disabled1:" + disabled1 + ",disabled2:" + disabled2 + ",ONLY_CORE_APPS:" + StatusBar.ONLY_CORE_APPS + ",enable:" + z);
        return z;
    }

    @Override // com.android.systemui.statusbar.policy.CallbackController
    public void addCallback(Callbacks callbacks) {
        this.mCallbacks.add(callbacks);
        for (int i = 0; i < this.mDisplayDisabled.size(); i++) {
            int iKeyAt = this.mDisplayDisabled.keyAt(i);
            callbacks.disable(iKeyAt, getDisabled1(iKeyAt), getDisabled2(iKeyAt), false);
        }
    }

    @Override // com.android.systemui.statusbar.policy.CallbackController
    public void removeCallback(Callbacks callbacks) {
        this.mCallbacks.remove(callbacks);
    }

    public void setIcon(String str, StatusBarIcon statusBarIcon) {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(65536, 1, 0, new Pair(str, statusBarIcon)).sendToTarget();
        }
    }

    public void removeIcon(String str) {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(65536, 2, 0, str).sendToTarget();
        }
    }

    public void disable(int i, int i2, int i3, boolean z) {
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "disable: \nstate1: " + i2 + "\nstate2: " + i3 + "\nanimate: " + z);
        synchronized (this.mLock) {
            setDisabled(i, i2, i3);
            this.mHandler.removeMessages(131072);
            SomeArgs someArgsObtain = SomeArgs.obtain();
            someArgsObtain.argi1 = i;
            someArgsObtain.argi2 = i2;
            someArgsObtain.argi3 = i3;
            someArgsObtain.argi4 = z ? 1 : 0;
            Message messageObtainMessage = this.mHandler.obtainMessage(131072, someArgsObtain);
            if (Looper.myLooper() == this.mHandler.getLooper()) {
                this.mHandler.handleMessage(messageObtainMessage);
                messageObtainMessage.recycle();
            } else {
                messageObtainMessage.sendToTarget();
            }
        }
    }

    public void disable(int i, int i2, int i3) {
        synchronized (this.mLock) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "disable from remote: \nstate1: " + i2 + "\nstate2: " + i3);
            disableNotLocked(i, i2, i3, true);
        }
    }

    public void disableNotLocked(int i, int i2, int i3, boolean z) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "disable: \nstate1: " + i2 + "\nstate2: " + i3 + "\nanimate: " + z);
        setDisabled(i, i2, i3);
        this.mHandler.removeMessages(131072);
        SomeArgs someArgsObtain = SomeArgs.obtain();
        someArgsObtain.argi1 = i;
        someArgsObtain.argi2 = i2;
        someArgsObtain.argi3 = i3;
        someArgsObtain.argi4 = z ? 1 : 0;
        Message messageObtainMessage = this.mHandler.obtainMessage(131072, someArgsObtain);
        if (Looper.myLooper() == this.mHandler.getLooper()) {
            this.mHandler.handleMessage(messageObtainMessage);
            messageObtainMessage.recycle();
        } else {
            messageObtainMessage.sendToTarget();
        }
    }

    public void recomputeDisableFlags(int i, boolean z) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "recomputeDisableFlags: \ndisplayId: " + i + "\nanimate: " + z);
        synchronized (this.mLock) {
            disableNotLocked(i, getDisabled1(i), getDisabled2(i), z);
        }
    }

    private void setDisabled(int i, int i2, int i3) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "setDisabled: \ndisplayId: " + i + "\ndisabled1: " + i2 + "\ndisabled2: " + i3);
        this.mDisplayDisabled.put(i, new Pair<>(Integer.valueOf(i2), Integer.valueOf(i3)));
    }

    private int getDisabled1(int i) {
        return ((Integer) getDisabled(i).first).intValue();
    }

    private int getDisabled2(int i) {
        return ((Integer) getDisabled(i).second).intValue();
    }

    private Pair<Integer, Integer> getDisabled(int i) {
        Pair<Integer, Integer> pair = this.mDisplayDisabled.get(i);
        if (pair != null) {
            return pair;
        }
        Pair<Integer, Integer> pair2 = new Pair<>(0, 0);
        this.mDisplayDisabled.put(i, pair2);
        return pair2;
    }

    public void animateExpandNotificationsPanel() {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(MSG_EXPAND_NOTIFICATIONS);
            this.mHandler.sendEmptyMessage(MSG_EXPAND_NOTIFICATIONS);
        }
    }

    public void animateCollapsePanels() {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(262144);
            this.mHandler.obtainMessage(262144, 0, 0).sendToTarget();
        }
    }

    public void animateCollapsePanels(int i, boolean z) {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(262144);
            this.mHandler.obtainMessage(262144, i, z ? 1 : 0).sendToTarget();
        }
    }

    public void togglePanel() {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(MSG_TOGGLE_PANEL);
            this.mHandler.obtainMessage(MSG_TOGGLE_PANEL, 0, 0).sendToTarget();
        }
    }

    public void animateExpandSettingsPanel(String str) {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(327680);
            this.mHandler.obtainMessage(327680, str).sendToTarget();
        }
    }

    public void setSystemUiVisibility(int i, int i2, int i3, int i4, int i5, Rect rect, Rect rect2, boolean z) {
        synchronized (this.mLock) {
            SomeArgs someArgsObtain = SomeArgs.obtain();
            someArgsObtain.argi1 = i;
            someArgsObtain.argi2 = i2;
            someArgsObtain.argi3 = i3;
            someArgsObtain.argi4 = i4;
            someArgsObtain.argi5 = i5;
            someArgsObtain.argi6 = z ? 1 : 0;
            someArgsObtain.arg1 = rect;
            someArgsObtain.arg2 = rect2;
            this.mHandler.obtainMessage(MSG_SET_SYSTEMUI_VISIBILITY, someArgsObtain).sendToTarget();
        }
    }

    public void topAppWindowChanged(int i, boolean z) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            synchronized (this.mLock) {
                this.mHandler.removeMessages(MSG_TOP_APP_WINDOW_CHANGED);
                this.mHandler.obtainMessage(MSG_TOP_APP_WINDOW_CHANGED, z ? 1 : 0, 0, null).sendToTarget();
            }
        }
    }

    public void setImeWindowStatus(int i, IBinder iBinder, int i2, int i3, boolean z) {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(524288);
            SomeArgs someArgsObtain = SomeArgs.obtain();
            someArgsObtain.argi1 = i;
            someArgsObtain.argi2 = i2;
            someArgsObtain.argi3 = i3;
            someArgsObtain.argi4 = z ? 1 : 0;
            someArgsObtain.arg1 = iBinder;
            this.mHandler.obtainMessage(524288, someArgsObtain).sendToTarget();
        }
    }

    public void showRecentApps(boolean z) {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(MSG_SHOW_RECENT_APPS);
            this.mHandler.obtainMessage(MSG_SHOW_RECENT_APPS, z ? 1 : 0, 0, null).sendToTarget();
        }
    }

    public void hideRecentApps(boolean z, boolean z2) {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(MSG_HIDE_RECENT_APPS);
            this.mHandler.obtainMessage(MSG_HIDE_RECENT_APPS, z ? 1 : 0, z2 ? 1 : 0, null).sendToTarget();
        }
    }

    public void toggleSplitScreen() {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(MSG_TOGGLE_APP_SPLIT_SCREEN);
            this.mHandler.obtainMessage(MSG_TOGGLE_APP_SPLIT_SCREEN, 0, 0, null).sendToTarget();
        }
    }

    public void toggleRecentApps() {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(MSG_TOGGLE_RECENT_APPS);
            Message messageObtainMessage = this.mHandler.obtainMessage(MSG_TOGGLE_RECENT_APPS, 0, 0, null);
            messageObtainMessage.setAsynchronous(true);
            messageObtainMessage.sendToTarget();
        }
    }

    public void preloadRecentApps() {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(MSG_PRELOAD_RECENT_APPS);
            this.mHandler.obtainMessage(MSG_PRELOAD_RECENT_APPS, 0, 0, null).sendToTarget();
        }
    }

    public void cancelPreloadRecentApps() {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(MSG_CANCEL_PRELOAD_RECENT_APPS);
            this.mHandler.obtainMessage(MSG_CANCEL_PRELOAD_RECENT_APPS, 0, 0, null).sendToTarget();
        }
    }

    public void dismissKeyboardShortcutsMenu() {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(2097152);
            this.mHandler.obtainMessage(2097152).sendToTarget();
        }
    }

    public void toggleKeyboardShortcutsMenu(int i) {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(MSG_TOGGLE_KEYBOARD_SHORTCUTS);
            this.mHandler.obtainMessage(MSG_TOGGLE_KEYBOARD_SHORTCUTS, i, 0).sendToTarget();
        }
    }

    public void showPictureInPictureMenu() {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(MSG_SHOW_PICTURE_IN_PICTURE_MENU);
            this.mHandler.obtainMessage(MSG_SHOW_PICTURE_IN_PICTURE_MENU).sendToTarget();
        }
    }

    public void setWindowState(int i, int i2, int i3) {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(MSG_SET_WINDOW_STATE, i, i2, Integer.valueOf(i3)).sendToTarget();
        }
    }

    public void showScreenPinningRequest(int i) {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(MSG_SHOW_SCREEN_PIN_REQUEST, i, 0, null).sendToTarget();
        }
    }

    public void appTransitionPending(int i) {
        appTransitionPending(i, false);
    }

    public void appTransitionPending(int i, boolean z) {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(MSG_APP_TRANSITION_PENDING, i, z ? 1 : 0).sendToTarget();
        }
    }

    public void appTransitionCancelled(int i) {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(MSG_APP_TRANSITION_CANCELLED, i, 0).sendToTarget();
        }
    }

    public void appTransitionStarting(int i, long j, long j2) {
        appTransitionStarting(i, j, j2, false);
    }

    public void appTransitionStarting(int i, long j, long j2, boolean z) {
        synchronized (this.mLock) {
            SomeArgs someArgsObtain = SomeArgs.obtain();
            someArgsObtain.argi1 = i;
            someArgsObtain.argi2 = z ? 1 : 0;
            someArgsObtain.arg1 = Long.valueOf(j);
            someArgsObtain.arg2 = Long.valueOf(j2);
            this.mHandler.obtainMessage(MSG_APP_TRANSITION_STARTING, someArgsObtain).sendToTarget();
        }
    }

    public void appTransitionFinished(int i) {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(MSG_APP_TRANSITION_FINISHED, i, 0).sendToTarget();
        }
    }

    public void showAssistDisclosure() {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(MSG_ASSIST_DISCLOSURE);
            this.mHandler.obtainMessage(MSG_ASSIST_DISCLOSURE).sendToTarget();
        }
    }

    public void startAssist(Bundle bundle) {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(MSG_START_ASSIST);
            this.mHandler.obtainMessage(MSG_START_ASSIST, bundle).sendToTarget();
        }
    }

    public void onCameraLaunchGestureDetected(int i) {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(MSG_CAMERA_LAUNCH_GESTURE);
            this.mHandler.obtainMessage(MSG_CAMERA_LAUNCH_GESTURE, i, 0).sendToTarget();
        }
    }

    public void addQsTile(ComponentName componentName) {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(MSG_ADD_QS_TILE, componentName).sendToTarget();
        }
    }

    public void remQsTile(ComponentName componentName) {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(MSG_REMOVE_QS_TILE, componentName).sendToTarget();
        }
    }

    public void clickQsTile(ComponentName componentName) {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(MSG_CLICK_QS_TILE, componentName).sendToTarget();
        }
    }

    public void handleSystemKey(int i) {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(MSG_HANDLE_SYSTEM_KEY, i, 0).sendToTarget();
        }
    }

    public void showPinningEnterExitToast(boolean z) {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(MSG_SHOW_PINNING_TOAST_ENTER_EXIT, Boolean.valueOf(z)).sendToTarget();
        }
    }

    public void showPinningEscapeToast() {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(MSG_SHOW_PINNING_TOAST_ESCAPE).sendToTarget();
        }
    }

    public void showGlobalActionsMenu() {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(MSG_SHOW_GLOBAL_ACTIONS);
            this.mHandler.obtainMessage(MSG_SHOW_GLOBAL_ACTIONS).sendToTarget();
        }
    }

    public void setTopAppHidesStatusBar(boolean z) {
        this.mHandler.removeMessages(MSG_SET_TOP_APP_HIDES_STATUS_BAR);
        this.mHandler.obtainMessage(MSG_SET_TOP_APP_HIDES_STATUS_BAR, z ? 1 : 0, 0).sendToTarget();
    }

    public void showShutdownUi(boolean z, String str) {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(MSG_SHOW_SHUTDOWN_UI);
            this.mHandler.obtainMessage(MSG_SHOW_SHUTDOWN_UI, z ? 1 : 0, 0, str).sendToTarget();
        }
    }

    public void showWirelessChargingAnimation(int i) {
        this.mHandler.removeMessages(MSG_SHOW_CHARGING_ANIMATION);
        this.mHandler.obtainMessage(MSG_SHOW_CHARGING_ANIMATION, i, 0).sendToTarget();
    }

    public void onProposedRotationChanged(int i, boolean z) {
        synchronized (this.mLock) {
            this.mHandler.removeMessages(MSG_ROTATION_PROPOSAL);
            this.mHandler.obtainMessage(MSG_ROTATION_PROPOSAL, i, z ? 1 : 0, null).sendToTarget();
        }
    }

    public void showBiometricDialog(Bundle bundle, IBiometricServiceReceiverInternal iBiometricServiceReceiverInternal, int i, boolean z, int i2) {
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "showBiometricDialog");
        synchronized (this.mLock) {
            SomeArgs someArgsObtain = SomeArgs.obtain();
            someArgsObtain.arg1 = bundle;
            someArgsObtain.arg2 = iBiometricServiceReceiverInternal;
            someArgsObtain.argi1 = i;
            someArgsObtain.arg3 = Boolean.valueOf(z);
            someArgsObtain.argi2 = i2;
            this.mHandler.obtainMessage(MSG_BIOMETRIC_SHOW, someArgsObtain).sendToTarget();
        }
    }

    public void onBiometricAuthenticated(boolean z, String str) {
        synchronized (this.mLock) {
            SomeArgs someArgsObtain = SomeArgs.obtain();
            someArgsObtain.arg1 = Boolean.valueOf(z);
            someArgsObtain.arg2 = str;
            this.mHandler.obtainMessage(MSG_BIOMETRIC_AUTHENTICATED, someArgsObtain).sendToTarget();
        }
    }

    public void onBiometricHelp(String str) {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(MSG_BIOMETRIC_HELP, str).sendToTarget();
        }
    }

    public void onBiometricError(String str) {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(MSG_BIOMETRIC_ERROR, str).sendToTarget();
        }
    }

    public void hideBiometricDialog() {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(MSG_BIOMETRIC_HIDE).sendToTarget();
        }
    }

    public void onDisplayReady(int i) {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(MSG_DISPLAY_READY, i, 0).sendToTarget();
        }
    }

    public void onRecentsAnimationStateChanged(boolean z) {
        synchronized (this.mLock) {
            this.mHandler.obtainMessage(MSG_RECENTS_ANIMATION_STATE_CHANGED, z ? 1 : 0, 0).sendToTarget();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleShowImeButton(int i, IBinder iBinder, int i2, int i3, boolean z) {
        int i4;
        if (i == -1) {
            return;
        }
        if (!InputMethodSystemProperty.MULTI_CLIENT_IME_ENABLED && (i4 = this.mLastUpdatedImeDisplayId) != i && i4 != -1) {
            sendImeInvisibleStatusForPrevNavBar();
        }
        for (int i5 = 0; i5 < this.mCallbacks.size(); i5++) {
            this.mCallbacks.get(i5).setImeWindowStatus(i, iBinder, i2, i3, z);
        }
        this.mLastUpdatedImeDisplayId = i;
    }

    private void sendImeInvisibleStatusForPrevNavBar() {
        for (int i = 0; i < this.mCallbacks.size(); i++) {
            this.mCallbacks.get(i).setImeWindowStatus(this.mLastUpdatedImeDisplayId, null, 4, 0, false);
        }
    }

    private final class H extends Handler {
        private H(Looper looper) {
            super(looper);
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what & (-65536);
            LogUtil.normal(LogUtil.TAG_COMMON, CommandQueue.TAG, "handleMessage--what:" + i);
            int i2 = 0;
            switch (i) {
                case 65536:
                    int i3 = message.arg1;
                    if (i3 == 1) {
                        Pair pair = (Pair) message.obj;
                        while (i2 < CommandQueue.this.mCallbacks.size()) {
                            ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).setIcon((String) pair.first, (StatusBarIcon) pair.second);
                            i2++;
                        }
                        break;
                    } else if (i3 == 2) {
                        while (i2 < CommandQueue.this.mCallbacks.size()) {
                            ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).removeIcon((String) message.obj);
                            i2++;
                        }
                        break;
                    }
                    break;
                case 131072:
                    SomeArgs someArgs = (SomeArgs) message.obj;
                    for (int i4 = 0; i4 < CommandQueue.this.mCallbacks.size(); i4++) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i4)).disable(someArgs.argi1, someArgs.argi2, someArgs.argi3, someArgs.argi4 != 0);
                    }
                    break;
                case CommandQueue.MSG_EXPAND_NOTIFICATIONS /* 196608 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).animateExpandNotificationsPanel();
                        i2++;
                    }
                    break;
                case 262144:
                    for (int i5 = 0; i5 < CommandQueue.this.mCallbacks.size(); i5++) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i5)).animateCollapsePanels(message.arg1, message.arg2 != 0);
                    }
                    break;
                case 327680:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).animateExpandSettingsPanel((String) message.obj);
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_SET_SYSTEMUI_VISIBILITY /* 393216 */:
                    SomeArgs someArgs2 = (SomeArgs) message.obj;
                    for (int i6 = 0; i6 < CommandQueue.this.mCallbacks.size(); i6++) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i6)).setSystemUiVisibility(someArgs2.argi1, someArgs2.argi2, someArgs2.argi3, someArgs2.argi4, someArgs2.argi5, (Rect) someArgs2.arg1, (Rect) someArgs2.arg2, someArgs2.argi6 == 1);
                    }
                    someArgs2.recycle();
                    break;
                case CommandQueue.MSG_DISPLAY_READY /* 458752 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).onDisplayReady(message.arg1);
                        i2++;
                    }
                    break;
                case 524288:
                    SomeArgs someArgs3 = (SomeArgs) message.obj;
                    CommandQueue.this.handleShowImeButton(someArgs3.argi1, (IBinder) someArgs3.arg1, someArgs3.argi2, someArgs3.argi3, someArgs3.argi4 != 0);
                    break;
                case CommandQueue.MSG_TOGGLE_RECENT_APPS /* 589824 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).toggleRecentApps();
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_PRELOAD_RECENT_APPS /* 655360 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).preloadRecentApps();
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_CANCEL_PRELOAD_RECENT_APPS /* 720896 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).cancelPreloadRecentApps();
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_SET_WINDOW_STATE /* 786432 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).setWindowState(message.arg1, message.arg2, ((Integer) message.obj).intValue());
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_SHOW_RECENT_APPS /* 851968 */:
                    for (int i7 = 0; i7 < CommandQueue.this.mCallbacks.size(); i7++) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i7)).showRecentApps(message.arg1 != 0);
                    }
                    break;
                case CommandQueue.MSG_HIDE_RECENT_APPS /* 917504 */:
                    for (int i8 = 0; i8 < CommandQueue.this.mCallbacks.size(); i8++) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i8)).hideRecentApps(message.arg1 != 0, message.arg2 != 0);
                    }
                    break;
                case CommandQueue.MSG_SHOW_SCREEN_PIN_REQUEST /* 1179648 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).showScreenPinningRequest(message.arg1);
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_APP_TRANSITION_PENDING /* 1245184 */:
                    for (int i9 = 0; i9 < CommandQueue.this.mCallbacks.size(); i9++) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i9)).appTransitionPending(message.arg1, message.arg2 != 0);
                    }
                    break;
                case CommandQueue.MSG_APP_TRANSITION_CANCELLED /* 1310720 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).appTransitionCancelled(message.arg1);
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_APP_TRANSITION_STARTING /* 1376256 */:
                    SomeArgs someArgs4 = (SomeArgs) message.obj;
                    for (int i10 = 0; i10 < CommandQueue.this.mCallbacks.size(); i10++) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i10)).appTransitionStarting(someArgs4.argi1, ((Long) someArgs4.arg1).longValue(), ((Long) someArgs4.arg2).longValue(), someArgs4.argi2 != 0);
                    }
                    break;
                case CommandQueue.MSG_ASSIST_DISCLOSURE /* 1441792 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).showAssistDisclosure();
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_START_ASSIST /* 1507328 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).startAssist((Bundle) message.obj);
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_CAMERA_LAUNCH_GESTURE /* 1572864 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).onCameraLaunchGestureDetected(message.arg1);
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_TOGGLE_KEYBOARD_SHORTCUTS /* 1638400 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).toggleKeyboardShortcutsMenu(message.arg1);
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_SHOW_PICTURE_IN_PICTURE_MENU /* 1703936 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).showPictureInPictureMenu();
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_ADD_QS_TILE /* 1769472 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).addQsTile((ComponentName) message.obj);
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_REMOVE_QS_TILE /* 1835008 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).remQsTile((ComponentName) message.obj);
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_CLICK_QS_TILE /* 1900544 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).clickTile((ComponentName) message.obj);
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_TOGGLE_APP_SPLIT_SCREEN /* 1966080 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).toggleSplitScreen();
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_APP_TRANSITION_FINISHED /* 2031616 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).appTransitionFinished(message.arg1);
                        i2++;
                    }
                    break;
                case 2097152:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).dismissKeyboardShortcutsMenu();
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_HANDLE_SYSTEM_KEY /* 2162688 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).handleSystemKey(message.arg1);
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_SHOW_GLOBAL_ACTIONS /* 2228224 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).handleShowGlobalActionsMenu();
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_TOGGLE_PANEL /* 2293760 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).togglePanel();
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_SHOW_SHUTDOWN_UI /* 2359296 */:
                    for (int i11 = 0; i11 < CommandQueue.this.mCallbacks.size(); i11++) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i11)).handleShowShutdownUi(message.arg1 != 0, (String) message.obj);
                    }
                    break;
                case CommandQueue.MSG_SET_TOP_APP_HIDES_STATUS_BAR /* 2424832 */:
                    for (int i12 = 0; i12 < CommandQueue.this.mCallbacks.size(); i12++) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i12)).setTopAppHidesStatusBar(message.arg1 != 0);
                    }
                    break;
                case CommandQueue.MSG_ROTATION_PROPOSAL /* 2490368 */:
                    for (int i13 = 0; i13 < CommandQueue.this.mCallbacks.size(); i13++) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i13)).onRotationProposal(message.arg1, message.arg2 != 0);
                    }
                    break;
                case CommandQueue.MSG_BIOMETRIC_SHOW /* 2555904 */:
                    CommandQueue.this.mHandler.removeMessages(CommandQueue.MSG_BIOMETRIC_ERROR);
                    CommandQueue.this.mHandler.removeMessages(CommandQueue.MSG_BIOMETRIC_HELP);
                    CommandQueue.this.mHandler.removeMessages(CommandQueue.MSG_BIOMETRIC_AUTHENTICATED);
                    SomeArgs someArgs5 = (SomeArgs) message.obj;
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).showBiometricDialog((Bundle) someArgs5.arg1, (IBiometricServiceReceiverInternal) someArgs5.arg2, someArgs5.argi1, ((Boolean) someArgs5.arg3).booleanValue(), someArgs5.argi2);
                        i2++;
                    }
                    someArgs5.recycle();
                    break;
                case CommandQueue.MSG_BIOMETRIC_AUTHENTICATED /* 2621440 */:
                    SomeArgs someArgs6 = (SomeArgs) message.obj;
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).onBiometricAuthenticated(((Boolean) someArgs6.arg1).booleanValue(), (String) someArgs6.arg2);
                        i2++;
                    }
                    someArgs6.recycle();
                    break;
                case CommandQueue.MSG_BIOMETRIC_HELP /* 2686976 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).onBiometricHelp((String) message.obj);
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_BIOMETRIC_ERROR /* 2752512 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).onBiometricError((String) message.obj);
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_BIOMETRIC_HIDE /* 2818048 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).hideBiometricDialog();
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_SHOW_CHARGING_ANIMATION /* 2883584 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).showWirelessChargingAnimation(message.arg1);
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_SHOW_PINNING_TOAST_ENTER_EXIT /* 2949120 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).showPinningEnterExitToast(((Boolean) message.obj).booleanValue());
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_SHOW_PINNING_TOAST_ESCAPE /* 3014656 */:
                    while (i2 < CommandQueue.this.mCallbacks.size()) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i2)).showPinningEscapeToast();
                        i2++;
                    }
                    break;
                case CommandQueue.MSG_RECENTS_ANIMATION_STATE_CHANGED /* 3080192 */:
                    for (int i14 = 0; i14 < CommandQueue.this.mCallbacks.size(); i14++) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i14)).onRecentsAnimationStateChanged(message.arg1 > 0);
                    }
                    break;
                case CommandQueue.MSG_TOP_APP_WINDOW_CHANGED /* 3145728 */:
                    for (int i15 = 0; i15 < CommandQueue.this.mCallbacks.size(); i15++) {
                        ((Callbacks) CommandQueue.this.mCallbacks.get(i15)).topAppWindowChanged(message.arg1, message.arg2 != 0);
                    }
                    break;
            }
        }
    }

    public static class CommandQueueStart extends SystemUI {
        @Override // com.android.systemui.SystemUI
        public void start() {
            putComponent(CommandQueue.class, new ColorCommandQueue(this.mContext));
        }
    }

    public void setDisabledLocked(int i, int i2, int i3) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "setDisabledLocked: \ndisplayId: " + i + "\ndisabled1: " + i2 + "\ndisabled2: " + i3);
        synchronized (this.mLock) {
            setDisabled(i, i2, i3);
        }
    }
}
