package com.android.systemui.pip.tv;

import android.app.ActivityManager;
import android.app.ActivityTaskManager;
import android.app.IActivityManager;
import android.app.IActivityTaskManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ParceledListSlice;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Rect;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.os.Debug;
import android.os.Handler;
import android.os.Parcelable;
import android.os.RemoteException;
import android.os.UserHandle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Pair;
import android.view.IPinnedStackController;
import android.view.IPinnedStackListener;
import android.view.IWindowManager;
import android.view.WindowManagerGlobal;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.UiOffloadThread;
import com.android.systemui.pip.BasePipManager;
import com.android.systemui.shared.system.ActivityManagerWrapper;
import com.android.systemui.shared.system.TaskStackChangeListener;
import com.android.systemui.shared.system.WindowManagerWrapper;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class PipManager implements BasePipManager {
    private static final int CLOSE_PIP_WHEN_MEDIA_SESSION_GONE_TIMEOUT_MS = 3000;
    private static final int INVALID_RESOURCE_TYPE = -1;
    static final int PLAYBACK_STATE_PAUSED = 1;
    static final int PLAYBACK_STATE_PLAYING = 0;
    static final int PLAYBACK_STATE_UNAVAILABLE = 2;
    private static final String SETTINGS_PACKAGE_AND_CLASS_DELIMITER = "/";
    public static final int STATE_NO_PIP = 0;
    public static final int STATE_PIP = 1;
    public static final int STATE_PIP_MENU = 2;
    public static final int SUSPEND_PIP_RESIZE_REASON_WAITING_FOR_MENU_ACTIVITY_FINISH = 1;
    public static final int SUSPEND_PIP_RESIZE_REASON_WAITING_FOR_OVERLAY_ACTIVITY_FINISH = 2;
    private static final int TASK_ID_NO_PIP = -1;
    private static PipManager sPipManager;
    private static List<Pair<String, String>> sSettingsPackageAndClassNamePairList;
    private IActivityManager mActivityManager;
    private IActivityTaskManager mActivityTaskManager;
    private Context mContext;
    private Rect mCurrentPipBounds;
    private ParceledListSlice mCustomActions;
    private int mImeHeightAdjustment;
    private boolean mImeVisible;
    private boolean mInitialized;
    private String[] mLastPackagesResourceGranted;
    private MediaSessionManager mMediaSessionManager;
    private Rect mMenuModePipBounds;
    private Rect mPipBounds;
    private ComponentName mPipComponentName;
    private MediaController mPipMediaController;
    private PipNotification mPipNotification;
    private Rect mSettingsPipBounds;
    private int mSuspendPipResizingReason;
    private IWindowManager mWindowManager;
    private static final String TAG = "PipManager";
    static final boolean DEBUG = Log.isLoggable(TAG, 3);
    private int mState = 0;
    private int mResumeResizePinnedStackRunnableState = 0;
    private final Handler mHandler = new Handler();
    private List<Listener> mListeners = new ArrayList();
    private List<MediaListener> mMediaListeners = new ArrayList();
    private Rect mDefaultPipBounds = new Rect();
    private int mLastOrientation = 0;
    private int mPipTaskId = -1;
    private int mPinnedStackId = -1;
    private final PinnedStackListener mPinnedStackListener = new PinnedStackListener();
    private final Runnable mResizePinnedStackRunnable = new Runnable() { // from class: com.android.systemui.pip.tv.PipManager.1
        @Override // java.lang.Runnable
        public void run() {
            PipManager pipManager = PipManager.this;
            pipManager.resizePinnedStack(pipManager.mResumeResizePinnedStackRunnableState);
        }
    };
    private final Runnable mClosePipRunnable = new Runnable() { // from class: com.android.systemui.pip.tv.PipManager.2
        @Override // java.lang.Runnable
        public void run() {
            PipManager.this.closePip();
        }
    };
    private final BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() { // from class: com.android.systemui.pip.tv.PipManager.3
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if ("android.intent.action.MEDIA_RESOURCE_GRANTED".equals(intent.getAction())) {
                String[] stringArrayExtra = intent.getStringArrayExtra("android.intent.extra.PACKAGES");
                int intExtra = intent.getIntExtra("android.intent.extra.MEDIA_RESOURCE_TYPE", -1);
                if (stringArrayExtra == null || stringArrayExtra.length <= 0 || intExtra != 0) {
                    return;
                }
                PipManager.this.handleMediaResourceGranted(stringArrayExtra);
            }
        }
    };
    private final MediaSessionManager.OnActiveSessionsChangedListener mActiveMediaSessionListener = new MediaSessionManager.OnActiveSessionsChangedListener() { // from class: com.android.systemui.pip.tv.PipManager.4
        @Override // android.media.session.MediaSessionManager.OnActiveSessionsChangedListener
        public void onActiveSessionsChanged(List<MediaController> list) {
            PipManager.this.updateMediaController(list);
        }
    };
    private TaskStackChangeListener mTaskStackListener = new TaskStackChangeListener() { // from class: com.android.systemui.pip.tv.PipManager.5
        @Override // com.android.systemui.shared.system.TaskStackChangeListener
        public void onTaskStackChanged() {
            if (PipManager.DEBUG) {
                Log.d(PipManager.TAG, "onTaskStackChanged()");
            }
            if (PipManager.this.getState() != 0) {
                ActivityManager.StackInfo pinnedStackInfo = PipManager.this.getPinnedStackInfo();
                boolean z = false;
                if (pinnedStackInfo == null || pinnedStackInfo.taskIds == null) {
                    Log.w(PipManager.TAG, "There is nothing in pinned stack");
                    PipManager.this.closePipInternal(false);
                    return;
                }
                for (int length = pinnedStackInfo.taskIds.length - 1; length >= 0; length--) {
                    if (pinnedStackInfo.taskIds[length] == PipManager.this.mPipTaskId) {
                        z = true;
                        break;
                    }
                }
                if (!z) {
                    PipManager.this.closePipInternal(true);
                    return;
                }
            }
            if (PipManager.this.getState() == 1) {
                Rect rect = PipManager.this.isSettingsShown() ? PipManager.this.mSettingsPipBounds : PipManager.this.mDefaultPipBounds;
                if (PipManager.this.mPipBounds != rect) {
                    PipManager.this.mPipBounds = rect;
                    PipManager.this.resizePinnedStack(1);
                }
            }
        }

        @Override // com.android.systemui.shared.system.TaskStackChangeListener
        public void onActivityPinned(String str, int i, int i2, int i3) {
            if (PipManager.DEBUG) {
                Log.d(PipManager.TAG, "onActivityPinned()");
            }
            ActivityManager.StackInfo pinnedStackInfo = PipManager.this.getPinnedStackInfo();
            if (pinnedStackInfo == null) {
                Log.w(PipManager.TAG, "Cannot find pinned stack");
                return;
            }
            if (PipManager.DEBUG) {
                Log.d(PipManager.TAG, "PINNED_STACK:" + pinnedStackInfo);
            }
            PipManager.this.mPinnedStackId = pinnedStackInfo.stackId;
            PipManager.this.mPipTaskId = pinnedStackInfo.taskIds[pinnedStackInfo.taskIds.length - 1];
            PipManager.this.mPipComponentName = ComponentName.unflattenFromString(pinnedStackInfo.taskNames[pinnedStackInfo.taskNames.length - 1]);
            PipManager.this.mState = 1;
            PipManager pipManager = PipManager.this;
            pipManager.mCurrentPipBounds = pipManager.mPipBounds;
            PipManager.this.mMediaSessionManager.addOnActiveSessionsChangedListener(PipManager.this.mActiveMediaSessionListener, null);
            PipManager pipManager2 = PipManager.this;
            pipManager2.updateMediaController(pipManager2.mMediaSessionManager.getActiveSessions(null));
            for (int size = PipManager.this.mListeners.size() - 1; size >= 0; size--) {
                ((Listener) PipManager.this.mListeners.get(size)).onPipEntered();
            }
            PipManager.this.updatePipVisibility(true);
        }

        @Override // com.android.systemui.shared.system.TaskStackChangeListener
        public void onPinnedActivityRestartAttempt(boolean z) {
            if (PipManager.DEBUG) {
                Log.d(PipManager.TAG, "onPinnedActivityRestartAttempt()");
            }
            PipManager.this.movePipToFullscreen();
        }

        @Override // com.android.systemui.shared.system.TaskStackChangeListener
        public void onPinnedStackAnimationEnded() {
            if (PipManager.DEBUG) {
                Log.d(PipManager.TAG, "onPinnedStackAnimationEnded()");
            }
            if (PipManager.this.getState() != 2) {
                return;
            }
            PipManager.this.showPipMenu();
        }
    };

    public interface Listener {
        void onMoveToFullscreen();

        void onPipActivityClosed();

        void onPipEntered();

        void onPipMenuActionsChanged(ParceledListSlice parceledListSlice);

        void onPipResizeAboutToStart();

        void onShowPipMenu();
    }

    public interface MediaListener {
        void onMediaControllerChanged();
    }

    /* JADX INFO: Access modifiers changed from: private */
    class PinnedStackListener extends IPinnedStackListener.Stub {
        public void onListenerRegistered(IPinnedStackController iPinnedStackController) {
        }

        public void onMinimizedStateChanged(boolean z) {
        }

        public void onShelfVisibilityChanged(boolean z, int i) {
        }

        private PinnedStackListener() {
        }

        public void onImeVisibilityChanged(boolean z, int i) {
            if (PipManager.this.mState != 1 || PipManager.this.mImeVisible == z) {
                return;
            }
            if (z) {
                PipManager.this.mPipBounds.offset(0, -i);
                PipManager.this.mImeHeightAdjustment = i;
            } else {
                PipManager.this.mPipBounds.offset(0, PipManager.this.mImeHeightAdjustment);
            }
            PipManager.this.mImeVisible = z;
            PipManager.this.resizePinnedStack(1);
        }

        public void onMovementBoundsChanged(Rect rect, final Rect rect2, Rect rect3, boolean z, boolean z2, int i) {
            PipManager.this.mHandler.post(new Runnable() { // from class: com.android.systemui.pip.tv.-$$Lambda$PipManager$PinnedStackListener$_5-G38rv0jyzaZL9eAwuaWlTGU4
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onMovementBoundsChanged$0$PipManager$PinnedStackListener(rect2);
                }
            });
        }

        public /* synthetic */ void lambda$onMovementBoundsChanged$0$PipManager$PinnedStackListener(Rect rect) {
            PipManager.this.mDefaultPipBounds.set(rect);
        }

        public void onActionsChanged(ParceledListSlice parceledListSlice) {
            PipManager.this.mCustomActions = parceledListSlice;
            PipManager.this.mHandler.post(new Runnable() { // from class: com.android.systemui.pip.tv.-$$Lambda$PipManager$PinnedStackListener$KRSqnvGtvsFkEwCqcSExZLuYv1k
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onActionsChanged$1$PipManager$PinnedStackListener();
                }
            });
        }

        public /* synthetic */ void lambda$onActionsChanged$1$PipManager$PinnedStackListener() {
            for (int size = PipManager.this.mListeners.size() - 1; size >= 0; size--) {
                ((Listener) PipManager.this.mListeners.get(size)).onPipMenuActionsChanged(PipManager.this.mCustomActions);
            }
        }
    }

    private PipManager() {
    }

    @Override // com.android.systemui.pip.BasePipManager
    public void initialize(Context context) {
        if (this.mInitialized) {
            return;
        }
        this.mInitialized = true;
        this.mContext = context;
        this.mActivityManager = ActivityManager.getService();
        this.mActivityTaskManager = ActivityTaskManager.getService();
        this.mWindowManager = WindowManagerGlobal.getWindowManagerService();
        ActivityManagerWrapper.getInstance().registerTaskStackListener(this.mTaskStackListener);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.MEDIA_RESOURCE_GRANTED");
        this.mContext.registerReceiverAsUser(this.mBroadcastReceiver, UserHandle.ALL, intentFilter, null, null);
        if (sSettingsPackageAndClassNamePairList == null) {
            String[] stringArray = this.mContext.getResources().getStringArray(R.array.tv_pip_settings_class_name);
            sSettingsPackageAndClassNamePairList = new ArrayList();
            if (stringArray != null) {
                for (int i = 0; i < stringArray.length; i++) {
                    String[] strArrSplit = stringArray[i].split(SETTINGS_PACKAGE_AND_CLASS_DELIMITER);
                    int length = strArrSplit.length;
                    Pair<String, String> pairCreate = null;
                    if (length == 1) {
                        pairCreate = Pair.create(strArrSplit[0], null);
                    } else if (length == 2 && strArrSplit[1] != null) {
                        pairCreate = Pair.create(strArrSplit[0], strArrSplit[1].startsWith(".") ? strArrSplit[0] + strArrSplit[1] : strArrSplit[1]);
                    }
                    if (pairCreate != null) {
                        sSettingsPackageAndClassNamePairList.add(pairCreate);
                    } else {
                        Log.w(TAG, "Ignoring malformed settings name " + stringArray[i]);
                    }
                }
            }
        }
        Configuration configuration = this.mContext.getResources().getConfiguration();
        this.mLastOrientation = configuration.orientation;
        loadConfigurationsAndApply(configuration);
        this.mMediaSessionManager = (MediaSessionManager) this.mContext.getSystemService("media_session");
        try {
            this.mWindowManager.registerPinnedStackListener(0, this.mPinnedStackListener);
        } catch (RemoteException e) {
            Log.e(TAG, "Failed to register pinned stack listener", e);
        }
        this.mPipNotification = new PipNotification(context);
    }

    private void loadConfigurationsAndApply(Configuration configuration) {
        if (this.mLastOrientation != configuration.orientation) {
            this.mLastOrientation = configuration.orientation;
            return;
        }
        Resources resources = this.mContext.getResources();
        this.mSettingsPipBounds = Rect.unflattenFromString(resources.getString(R.string.pip_settings_bounds));
        this.mMenuModePipBounds = Rect.unflattenFromString(resources.getString(R.string.pip_menu_bounds));
        this.mPipBounds = isSettingsShown() ? this.mSettingsPipBounds : this.mDefaultPipBounds;
        resizePinnedStack(getPinnedStackInfo() == null ? 0 : 1);
    }

    @Override // com.android.systemui.pip.BasePipManager
    public void onConfigurationChanged(Configuration configuration) {
        loadConfigurationsAndApply(configuration);
        this.mPipNotification.onConfigurationChanged(this.mContext);
    }

    @Override // com.android.systemui.pip.BasePipManager
    public void showPictureInPictureMenu() {
        if (getState() == 1) {
            resizePinnedStack(2);
        }
    }

    public void closePip() {
        closePipInternal(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void closePipInternal(boolean z) {
        this.mState = 0;
        this.mPipTaskId = -1;
        this.mPipMediaController = null;
        this.mMediaSessionManager.removeOnActiveSessionsChangedListener(this.mActiveMediaSessionListener);
        if (z) {
            try {
                try {
                    this.mActivityTaskManager.removeStack(this.mPinnedStackId);
                } catch (RemoteException e) {
                    Log.e(TAG, "removeStack failed", e);
                }
                this.mPinnedStackId = -1;
            } catch (Throwable th) {
                this.mPinnedStackId = -1;
                throw th;
            }
        }
        for (int size = this.mListeners.size() - 1; size >= 0; size--) {
            this.mListeners.get(size).onPipActivityClosed();
        }
        this.mHandler.removeCallbacks(this.mClosePipRunnable);
        updatePipVisibility(false);
    }

    void movePipToFullscreen() {
        this.mPipTaskId = -1;
        for (int size = this.mListeners.size() - 1; size >= 0; size--) {
            this.mListeners.get(size).onMoveToFullscreen();
        }
        resizePinnedStack(0);
        updatePipVisibility(false);
    }

    public void suspendPipResizing(int i) {
        if (DEBUG) {
            Log.d(TAG, "suspendPipResizing() reason=" + i + " callers=" + Debug.getCallers(2));
        }
        this.mSuspendPipResizingReason = i | this.mSuspendPipResizingReason;
    }

    public void resumePipResizing(int i) {
        if ((this.mSuspendPipResizingReason & i) == 0) {
            return;
        }
        if (DEBUG) {
            Log.d(TAG, "resumePipResizing() reason=" + i + " callers=" + Debug.getCallers(2));
        }
        this.mSuspendPipResizingReason = (~i) & this.mSuspendPipResizingReason;
        this.mHandler.post(this.mResizePinnedStackRunnable);
    }

    void resizePinnedStack(int i) {
        if (DEBUG) {
            Log.d(TAG, "resizePinnedStack() state=" + i, new Exception());
        }
        boolean z = this.mState == 0;
        for (int size = this.mListeners.size() - 1; size >= 0; size--) {
            this.mListeners.get(size).onPipResizeAboutToStart();
        }
        if (this.mSuspendPipResizingReason != 0) {
            this.mResumeResizePinnedStackRunnableState = i;
            if (DEBUG) {
                Log.d(TAG, "resizePinnedStack() deferring mSuspendPipResizingReason=" + this.mSuspendPipResizingReason + " mResumeResizePinnedStackRunnableState=" + this.mResumeResizePinnedStackRunnableState);
                return;
            }
            return;
        }
        this.mState = i;
        int i2 = this.mState;
        if (i2 == 0) {
            this.mCurrentPipBounds = null;
            if (z) {
                return;
            }
        } else if (i2 != 1 && i2 == 2) {
            this.mCurrentPipBounds = this.mMenuModePipBounds;
        } else {
            this.mCurrentPipBounds = this.mPipBounds;
        }
        try {
            this.mActivityTaskManager.resizeStack(this.mPinnedStackId, this.mCurrentPipBounds, true, true, true, -1);
        } catch (RemoteException e) {
            Log.e(TAG, "resizeStack failed", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getState() {
        if (this.mSuspendPipResizingReason != 0) {
            return this.mResumeResizePinnedStackRunnableState;
        }
        return this.mState;
    }

    public Rect getPipBounds() {
        return this.mPipBounds;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showPipMenu() {
        if (DEBUG) {
            Log.d(TAG, "showPipMenu()");
        }
        this.mState = 2;
        for (int size = this.mListeners.size() - 1; size >= 0; size--) {
            this.mListeners.get(size).onShowPipMenu();
        }
        Intent intent = new Intent(this.mContext, (Class<?>) PipMenuActivity.class);
        intent.setFlags(268435456);
        intent.putExtra("custom_actions", (Parcelable) this.mCustomActions);
        this.mContext.startActivity(intent);
    }

    public void addListener(Listener listener) {
        this.mListeners.add(listener);
    }

    public void removeListener(Listener listener) {
        this.mListeners.remove(listener);
    }

    public void addMediaListener(MediaListener mediaListener) {
        this.mMediaListeners.add(mediaListener);
    }

    public void removeMediaListener(MediaListener mediaListener) {
        this.mMediaListeners.remove(mediaListener);
    }

    public boolean isPipShown() {
        return this.mState != 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public ActivityManager.StackInfo getPinnedStackInfo() {
        try {
            return ActivityTaskManager.getService().getStackInfo(2, 0);
        } catch (RemoteException e) {
            Log.e(TAG, "getStackInfo failed", e);
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMediaResourceGranted(String[] strArr) {
        if (getState() == 0) {
            this.mLastPackagesResourceGranted = strArr;
            return;
        }
        String[] strArr2 = this.mLastPackagesResourceGranted;
        boolean z = false;
        if (strArr2 != null) {
            boolean z2 = false;
            for (String str : strArr2) {
                for (String str2 : strArr) {
                    if (TextUtils.equals(str2, str)) {
                        z2 = true;
                        break;
                    }
                }
            }
            z = z2;
        }
        this.mLastPackagesResourceGranted = strArr;
        if (z) {
            return;
        }
        closePip();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateMediaController(List<MediaController> list) {
        MediaController mediaController;
        if (list == null || getState() == 0 || this.mPipComponentName == null) {
            mediaController = null;
            break;
        }
        int size = list.size() - 1;
        while (true) {
            if (size < 0) {
                mediaController = null;
                break;
            }
            mediaController = list.get(size);
            if (mediaController.getPackageName().equals(this.mPipComponentName.getPackageName())) {
                break;
            } else {
                size--;
            }
        }
        if (this.mPipMediaController != mediaController) {
            this.mPipMediaController = mediaController;
            for (int size2 = this.mMediaListeners.size() - 1; size2 >= 0; size2--) {
                this.mMediaListeners.get(size2).onMediaControllerChanged();
            }
            if (this.mPipMediaController == null) {
                this.mHandler.postDelayed(this.mClosePipRunnable, 3000L);
            } else {
                this.mHandler.removeCallbacks(this.mClosePipRunnable);
            }
        }
    }

    MediaController getMediaController() {
        return this.mPipMediaController;
    }

    int getPlaybackState() {
        MediaController mediaController = this.mPipMediaController;
        if (mediaController != null && mediaController.getPlaybackState() != null) {
            int state = this.mPipMediaController.getPlaybackState().getState();
            boolean z = state == 6 || state == 8 || state == 3 || state == 4 || state == 5 || state == 9 || state == 10;
            long actions = this.mPipMediaController.getPlaybackState().getActions();
            if (!z && (4 & actions) != 0) {
                return 1;
            }
            if (z && (actions & 2) != 0) {
                return 0;
            }
        }
        return 2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isSettingsShown() {
        String str;
        try {
            List tasks = this.mActivityTaskManager.getTasks(1);
            if (tasks.isEmpty()) {
                return false;
            }
            ComponentName componentName = ((ActivityManager.RunningTaskInfo) tasks.get(0)).topActivity;
            for (Pair<String, String> pair : sSettingsPackageAndClassNamePairList) {
                if (componentName.getPackageName().equals((String) pair.first) && ((str = (String) pair.second) == null || componentName.getClassName().equals(str))) {
                    return true;
                }
            }
            return false;
        } catch (RemoteException e) {
            Log.d(TAG, "Failed to detect top activity", e);
            return false;
        }
    }

    public static PipManager getInstance() {
        if (sPipManager == null) {
            sPipManager = new PipManager();
        }
        return sPipManager;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updatePipVisibility(final boolean z) {
        ((UiOffloadThread) Dependency.get(UiOffloadThread.class)).submit(new Runnable() { // from class: com.android.systemui.pip.tv.-$$Lambda$PipManager$B3cwmVrFFG3e6pUajgQn8FpuCeM
            @Override // java.lang.Runnable
            public final void run() {
                WindowManagerWrapper.getInstance().setPipVisibility(z);
            }
        });
    }
}
