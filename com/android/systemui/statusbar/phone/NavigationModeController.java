package com.android.systemui.statusbar.phone;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.om.IOverlayManager;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.ApkAssets;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.UserHandle;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.util.SparseBooleanArray;
import androidx.mediarouter.media.SystemMediaRouteProvider;
import com.android.systemui.Dumpable;
import com.android.systemui.R;
import com.android.systemui.UiOffloadThread;
import com.android.systemui.shared.system.ActivityManagerWrapper;
import com.android.systemui.shared.system.PackageManagerWrapper;
import com.android.systemui.shared.system.QuickStepContract;
import com.android.systemui.statusbar.policy.DeviceProvisionedController;
import com.android.systemui.util.NotificationChannels;
import com.coloros.common.util.ResourceUtil;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import javax.inject.Inject;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class NavigationModeController implements Dumpable {
    private static final boolean DEBUG = false;
    static final String PREFS_SWITCHED_FROM_GESTURE_NAV_KEY = "switched_from_gesture_nav";
    static final String SHARED_PREFERENCES_NAME = "navigation_mode_controller_preferences";
    private static final int SYSTEM_APP_MASK = 129;
    private static final String TAG = "NavigationModeController";
    private final Context mContext;
    private Context mCurrentUserContext;
    private final DeviceProvisionedController mDeviceProvisionedController;
    private String mLastDefaultLauncher;
    private final UiOffloadThread mUiOffloadThread;
    private SparseBooleanArray mRestoreGesturalNavBarMode = new SparseBooleanArray();
    private int mMode = 0;
    private ArrayList<ModeChangedListener> mListeners = new ArrayList<>();
    private BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: com.android.systemui.statusbar.phone.NavigationModeController.1
        /* JADX WARN: Code duplicated, block: B:13:0x0028  */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            byte b;
            String action = intent.getAction();
            int iHashCode = action.hashCode();
            if (iHashCode != -1946981856) {
                if (iHashCode == 1358685446 && action.equals(PackageManagerWrapper.ACTION_PREFERRED_ACTIVITY_CHANGED)) {
                    b = 1;
                } else {
                    b = -1;
                }
            } else if (action.equals("android.intent.action.OVERLAY_CHANGED")) {
                b = 0;
            } else {
                b = -1;
            }
            if (b == 0) {
                NavigationModeController.this.updateCurrentInteractionMode(true);
                return;
            }
            if (b != 1) {
                return;
            }
            NavigationModeController navigationModeController = NavigationModeController.this;
            String defaultLauncherPackageName = navigationModeController.getDefaultLauncherPackageName(navigationModeController.mCurrentUserContext);
            if (TextUtils.equals(NavigationModeController.this.mLastDefaultLauncher, defaultLauncherPackageName)) {
                return;
            }
            NavigationModeController.this.switchFromGestureNavModeIfNotSupportedByDefaultLauncher();
            NavigationModeController.this.showNotificationIfDefaultLauncherSupportsGestureNav();
            NavigationModeController.this.mLastDefaultLauncher = defaultLauncherPackageName;
        }
    };
    private final DeviceProvisionedController.DeviceProvisionedListener mDeviceProvisionedCallback = new DeviceProvisionedController.DeviceProvisionedListener() { // from class: com.android.systemui.statusbar.phone.NavigationModeController.2
        @Override // com.android.systemui.statusbar.policy.DeviceProvisionedController.DeviceProvisionedListener
        public void onDeviceProvisionedChanged() {
            NavigationModeController.this.restoreGesturalNavOverlayIfNecessary();
        }

        @Override // com.android.systemui.statusbar.policy.DeviceProvisionedController.DeviceProvisionedListener
        public void onUserSetupChanged() {
            NavigationModeController.this.restoreGesturalNavOverlayIfNecessary();
        }

        @Override // com.android.systemui.statusbar.policy.DeviceProvisionedController.DeviceProvisionedListener
        public void onUserSwitched() {
            NavigationModeController.this.updateCurrentInteractionMode(true);
            NavigationModeController.this.switchFromGestureNavModeIfNotSupportedByDefaultLauncher();
            NavigationModeController.this.deferGesturalNavOverlayIfNecessary();
        }
    };
    private final IOverlayManager mOverlayManager = IOverlayManager.Stub.asInterface(ServiceManager.getService("overlay"));

    public interface ModeChangedListener {
        void onNavigationModeChanged(int i);
    }

    public void removeListener(ModeChangedListener modeChangedListener) {
    }

    @Inject
    public NavigationModeController(Context context, DeviceProvisionedController deviceProvisionedController, UiOffloadThread uiOffloadThread) {
        this.mContext = context;
        this.mCurrentUserContext = context;
        this.mUiOffloadThread = uiOffloadThread;
        this.mDeviceProvisionedController = deviceProvisionedController;
        this.mDeviceProvisionedController.addCallback(this.mDeviceProvisionedCallback);
        IntentFilter intentFilter = new IntentFilter("android.intent.action.OVERLAY_CHANGED");
        intentFilter.addDataScheme("package");
        intentFilter.addDataSchemeSpecificPart(SystemMediaRouteProvider.PACKAGE_NAME, 0);
        this.mContext.registerReceiverAsUser(this.mReceiver, UserHandle.ALL, intentFilter, null, null);
        this.mContext.registerReceiverAsUser(this.mReceiver, UserHandle.ALL, new IntentFilter(PackageManagerWrapper.ACTION_PREFERRED_ACTIVITY_CHANGED), null, null);
        this.mLastDefaultLauncher = getDefaultLauncherPackageName(this.mContext);
        updateCurrentInteractionMode(false);
        switchFromGestureNavModeIfNotSupportedByDefaultLauncher();
        deferGesturalNavOverlayIfNecessary();
    }

    public void updateCurrentInteractionMode(boolean z) {
        this.mCurrentUserContext = getCurrentUserContext();
        final int currentInteractionMode = getCurrentInteractionMode(this.mCurrentUserContext);
        this.mMode = currentInteractionMode;
        this.mUiOffloadThread.submit(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationModeController$Az4iHIVUWwUXS_IGosEIyzFux8w
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateCurrentInteractionMode$0$NavigationModeController(currentInteractionMode);
            }
        });
        if (z) {
            for (int i = 0; i < this.mListeners.size(); i++) {
                this.mListeners.get(i).onNavigationModeChanged(currentInteractionMode);
            }
        }
    }

    public /* synthetic */ void lambda$updateCurrentInteractionMode$0$NavigationModeController(int i) {
        Settings.Secure.putString(this.mCurrentUserContext.getContentResolver(), "navigation_mode", String.valueOf(i));
    }

    public int addListener(ModeChangedListener modeChangedListener) {
        return getCurrentInteractionMode(this.mCurrentUserContext);
    }

    private int getCurrentInteractionMode(Context context) {
        return context.getResources().getInteger(ResourceUtil.android_integer_config_navBarInteractionMode);
    }

    public Context getCurrentUserContext() {
        int currentUserId = ActivityManagerWrapper.getInstance().getCurrentUserId();
        if (this.mContext.getUserId() == currentUserId) {
            return this.mContext;
        }
        try {
            return this.mContext.createPackageContextAsUser(this.mContext.getPackageName(), 0, UserHandle.of(currentUserId));
        } catch (PackageManager.NameNotFoundException unused) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deferGesturalNavOverlayIfNecessary() {
        int currentUser = this.mDeviceProvisionedController.getCurrentUser();
        this.mRestoreGesturalNavBarMode.put(currentUser, false);
        if (this.mDeviceProvisionedController.isDeviceProvisioned() && this.mDeviceProvisionedController.isCurrentUserSetup()) {
            return;
        }
        ArrayList arrayList = new ArrayList();
        try {
            arrayList.addAll(Arrays.asList(this.mOverlayManager.getDefaultOverlayPackages()));
        } catch (RemoteException unused) {
            Log.e(TAG, "deferGesturalNavOverlayIfNecessary: failed to fetch default overlays");
        }
        if (arrayList.contains(QuickStepContract.NAV_BAR_MODE_GESTURAL_OVERLAY)) {
            setModeOverlay(QuickStepContract.NAV_BAR_MODE_3BUTTON_OVERLAY, -2);
            this.mRestoreGesturalNavBarMode.put(currentUser, true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restoreGesturalNavOverlayIfNecessary() {
        int currentUser = this.mDeviceProvisionedController.getCurrentUser();
        if (this.mRestoreGesturalNavBarMode.get(currentUser)) {
            setModeOverlay(QuickStepContract.NAV_BAR_MODE_GESTURAL_OVERLAY, -2);
            this.mRestoreGesturalNavBarMode.put(currentUser, false);
        }
    }

    public void setModeOverlay(final String str, final int i) {
        this.mUiOffloadThread.submit(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NavigationModeController$XNbfE14hTqTsqzjGfhml_ek2wAw
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$setModeOverlay$1$NavigationModeController(str, i);
            }
        });
    }

    public /* synthetic */ void lambda$setModeOverlay$1$NavigationModeController(String str, int i) {
        try {
            this.mOverlayManager.setEnabledExclusiveInCategory(str, i);
        } catch (RemoteException unused) {
            Log.e(TAG, "Failed to enable overlay " + str + " for user " + i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchFromGestureNavModeIfNotSupportedByDefaultLauncher() {
        Boolean boolIsGestureNavSupportedByDefaultLauncher;
        if (getCurrentInteractionMode(this.mCurrentUserContext) != 2 || (boolIsGestureNavSupportedByDefaultLauncher = isGestureNavSupportedByDefaultLauncher(this.mCurrentUserContext)) == null || boolIsGestureNavSupportedByDefaultLauncher.booleanValue()) {
            return;
        }
        Log.d(TAG, "Switching system navigation to 3-button mode: defaultLauncher=" + getDefaultLauncherPackageName(this.mCurrentUserContext) + " contextUser=" + this.mCurrentUserContext.getUserId());
        setModeOverlay(QuickStepContract.NAV_BAR_MODE_3BUTTON_OVERLAY, -2);
        showNotification(this.mCurrentUserContext, R.string.notification_content_system_nav_changed);
        this.mCurrentUserContext.getSharedPreferences(SHARED_PREFERENCES_NAME, 0).edit().putBoolean(PREFS_SWITCHED_FROM_GESTURE_NAV_KEY, true).apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showNotificationIfDefaultLauncherSupportsGestureNav() {
        Boolean boolIsGestureNavSupportedByDefaultLauncher;
        if (this.mCurrentUserContext.getSharedPreferences(SHARED_PREFERENCES_NAME, 0).getBoolean(PREFS_SWITCHED_FROM_GESTURE_NAV_KEY, false) && getCurrentInteractionMode(this.mCurrentUserContext) != 2 && (boolIsGestureNavSupportedByDefaultLauncher = isGestureNavSupportedByDefaultLauncher(this.mCurrentUserContext)) != null && boolIsGestureNavSupportedByDefaultLauncher.booleanValue()) {
            showNotification(this.mCurrentUserContext, R.string.notification_content_gesture_nav_available);
            this.mCurrentUserContext.getSharedPreferences(SHARED_PREFERENCES_NAME, 0).edit().putBoolean(PREFS_SWITCHED_FROM_GESTURE_NAV_KEY, false).apply();
        }
    }

    private Boolean isGestureNavSupportedByDefaultLauncher(Context context) {
        String defaultLauncherPackageName = getDefaultLauncherPackageName(context);
        if (defaultLauncherPackageName == null) {
            return null;
        }
        if (isSystemApp(context, defaultLauncherPackageName)) {
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getDefaultLauncherPackageName(Context context) {
        ComponentName homeActivities = context.getPackageManager().getHomeActivities(new ArrayList());
        if (homeActivities == null) {
            return null;
        }
        return homeActivities.getPackageName();
    }

    private boolean isSystemApp(Context context, String str) {
        try {
            ApplicationInfo applicationInfo = context.getPackageManager().getApplicationInfo(str, 128);
            return (applicationInfo == null || (applicationInfo.flags & 129) == 0) ? false : true;
        } catch (PackageManager.NameNotFoundException unused) {
            return false;
        }
    }

    private void showNotification(Context context, int i) {
        ((NotificationManager) context.getSystemService(NotificationManager.class)).notify(TAG, 0, new Notification.Builder(this.mContext, NotificationChannels.ALERTS).setContentText(context.getResources().getString(i)).setStyle(new Notification.BigTextStyle()).setSmallIcon(R.drawable.ic_info).setAutoCancel(true).setContentIntent(PendingIntent.getActivity(context, 0, new Intent(), 0)).build());
    }

    @Override // com.android.systemui.Dumpable
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        String strJoin;
        printWriter.println("NavigationModeController:");
        printWriter.println("  mode=" + this.mMode);
        try {
            strJoin = String.join(", ", this.mOverlayManager.getDefaultOverlayPackages());
        } catch (RemoteException unused) {
            strJoin = "failed_to_fetch";
        }
        printWriter.println("  defaultOverlays=" + strJoin);
        dumpAssetPaths(this.mCurrentUserContext);
        printWriter.println("  defaultLauncher=" + this.mLastDefaultLauncher);
        printWriter.println("  previouslySwitchedFromGestureNav=" + this.mCurrentUserContext.getSharedPreferences(SHARED_PREFERENCES_NAME, 0).getBoolean(PREFS_SWITCHED_FROM_GESTURE_NAV_KEY, false));
    }

    private void dumpAssetPaths(Context context) {
        if (context == null) {
            return;
        }
        Log.d(TAG, "assetPaths=");
        for (ApkAssets apkAssets : context.getResources().getAssets().getApkAssets()) {
            Log.d(TAG, "    " + apkAssets.getAssetPath());
        }
    }
}
