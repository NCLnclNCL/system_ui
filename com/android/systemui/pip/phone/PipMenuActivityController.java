package com.android.systemui.pip.phone;

import android.app.ActivityManager;
import android.app.ActivityOptions;
import android.app.ActivityTaskManager;
import android.app.IActivityManager;
import android.app.RemoteAction;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ParceledListSlice;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.Messenger;
import android.os.Parcelable;
import android.os.RemoteException;
import android.os.SystemClock;
import android.os.UserHandle;
import android.util.Log;
import com.android.systemui.shared.system.InputConsumerController;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
public class PipMenuActivityController {
    private static final boolean DEBUG = false;
    public static final String EXTRA_ACTIONS = "actions";
    public static final String EXTRA_ALLOW_TIMEOUT = "allow_timeout";
    public static final String EXTRA_CONTROLLER_MESSENGER = "messenger";
    public static final String EXTRA_DISMISS_FRACTION = "dismiss_fraction";
    public static final String EXTRA_MENU_STATE = "menu_state";
    public static final String EXTRA_MOVEMENT_BOUNDS = "movement_bounds";
    public static final String EXTRA_STACK_BOUNDS = "stack_bounds";
    public static final String EXTRA_WILL_RESIZE_MENU = "resize_menu_on_show";
    public static final int MENU_STATE_CLOSE = 1;
    public static final int MENU_STATE_FULL = 2;
    public static final int MENU_STATE_NONE = 0;
    public static final int MESSAGE_DISMISS_PIP = 103;
    public static final int MESSAGE_EXPAND_PIP = 101;
    public static final int MESSAGE_MENU_STATE_CHANGED = 100;
    public static final int MESSAGE_MINIMIZE_PIP = 102;
    public static final int MESSAGE_REGISTER_INPUT_CONSUMER = 105;
    public static final int MESSAGE_SHOW_MENU = 107;
    public static final int MESSAGE_UNREGISTER_INPUT_CONSUMER = 106;
    public static final int MESSAGE_UPDATE_ACTIVITY_CALLBACK = 104;
    private static final long START_ACTIVITY_REQUEST_TIMEOUT_MS = 300;
    private static final String TAG = "PipMenuActController";
    private IActivityManager mActivityManager;
    private ParceledListSlice mAppActions;
    private Context mContext;
    private InputConsumerController mInputConsumerController;
    private ParceledListSlice mMediaActions;
    private PipMediaController mMediaController;
    private int mMenuState;
    private Runnable mOnAnimationEndRunnable;
    private boolean mStartActivityRequested;
    private long mStartActivityRequestedTime;
    private Messenger mToActivityMessenger;
    private ArrayList<Listener> mListeners = new ArrayList<>();
    private Bundle mTmpDismissFractionData = new Bundle();
    private Handler mHandler = new AnonymousClass1();
    private Messenger mMessenger = new Messenger(this.mHandler);
    private Runnable mStartActivityRequestedTimeoutRunnable = new Runnable() { // from class: com.android.systemui.pip.phone.-$$Lambda$PipMenuActivityController$46Yr3xVHMZsGyZiGhSKF_IPBnzk
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$0$PipMenuActivityController();
        }
    };
    private PipMediaController.ActionListener mMediaActionListener = new PipMediaController.ActionListener() { // from class: com.android.systemui.pip.phone.PipMenuActivityController.2
        @Override // com.android.systemui.pip.phone.PipMediaController.ActionListener
        public void onMediaActionsChanged(List<RemoteAction> list) {
            PipMenuActivityController.this.mMediaActions = new ParceledListSlice(list);
            PipMenuActivityController.this.updateMenuActions();
        }
    };

    public interface Listener {
        void onPipDismiss();

        void onPipExpand();

        void onPipMenuStateChanged(int i, boolean z);

        void onPipMinimize();

        void onPipShowMenu();
    }

    /* JADX INFO: renamed from: com.android.systemui.pip.phone.PipMenuActivityController$1, reason: invalid class name */
    class AnonymousClass1 extends Handler {
        AnonymousClass1() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            switch (message.what) {
                case 100:
                    PipMenuActivityController.this.onMenuStateChanged(message.arg1, true);
                    break;
                case 101:
                    PipMenuActivityController.this.mListeners.forEach(new Consumer() { // from class: com.android.systemui.pip.phone.-$$Lambda$PipMenuActivityController$1$8btqC3E6FFjbjLWUhiNmbnKUlfI
                        @Override // java.util.function.Consumer
                        public final void accept(Object obj) {
                            ((PipMenuActivityController.Listener) obj).onPipExpand();
                        }
                    });
                    break;
                case 102:
                    PipMenuActivityController.this.mListeners.forEach(new Consumer() { // from class: com.android.systemui.pip.phone.-$$Lambda$PipMenuActivityController$1$o9fLqvuiKIYwdsSexRT0X4Ty0V4
                        @Override // java.util.function.Consumer
                        public final void accept(Object obj) {
                            ((PipMenuActivityController.Listener) obj).onPipMinimize();
                        }
                    });
                    break;
                case 103:
                    PipMenuActivityController.this.mListeners.forEach(new Consumer() { // from class: com.android.systemui.pip.phone.-$$Lambda$PipMenuActivityController$1$rDXDKqpw1CLC0fwevwYEng68Bps
                        @Override // java.util.function.Consumer
                        public final void accept(Object obj) {
                            ((PipMenuActivityController.Listener) obj).onPipDismiss();
                        }
                    });
                    break;
                case 104:
                    PipMenuActivityController.this.mToActivityMessenger = message.replyTo;
                    PipMenuActivityController.this.setStartActivityRequested(false);
                    if (PipMenuActivityController.this.mOnAnimationEndRunnable != null) {
                        PipMenuActivityController.this.mOnAnimationEndRunnable.run();
                        PipMenuActivityController.this.mOnAnimationEndRunnable = null;
                    }
                    if (PipMenuActivityController.this.mToActivityMessenger == null) {
                        PipMenuActivityController.this.onMenuStateChanged(0, true);
                    }
                    break;
                case 105:
                    PipMenuActivityController.this.mInputConsumerController.registerInputConsumer();
                    break;
                case 106:
                    PipMenuActivityController.this.mInputConsumerController.unregisterInputConsumer();
                    break;
                case 107:
                    PipMenuActivityController.this.mListeners.forEach(new Consumer() { // from class: com.android.systemui.pip.phone.-$$Lambda$PipMenuActivityController$1$nEDJFK5X-9H1WAx_9S8qUwV6KLY
                        @Override // java.util.function.Consumer
                        public final void accept(Object obj) {
                            ((PipMenuActivityController.Listener) obj).onPipShowMenu();
                        }
                    });
                    break;
            }
        }
    }

    public /* synthetic */ void lambda$new$0$PipMenuActivityController() {
        setStartActivityRequested(false);
        Runnable runnable = this.mOnAnimationEndRunnable;
        if (runnable != null) {
            runnable.run();
            this.mOnAnimationEndRunnable = null;
        }
        Log.e(TAG, "Expected start menu activity request timed out");
    }

    public PipMenuActivityController(Context context, IActivityManager iActivityManager, PipMediaController pipMediaController, InputConsumerController inputConsumerController) {
        this.mContext = context;
        this.mActivityManager = iActivityManager;
        this.mMediaController = pipMediaController;
        this.mInputConsumerController = inputConsumerController;
    }

    public boolean isMenuActivityVisible() {
        return this.mToActivityMessenger != null;
    }

    public void onActivityPinned() {
        if (this.mMenuState == 0) {
            this.mInputConsumerController.registerInputConsumer();
        }
    }

    public void onActivityUnpinned() {
        hideMenu();
        setStartActivityRequested(false);
    }

    public void onPinnedStackAnimationEnded() {
        if (this.mToActivityMessenger != null) {
            Message messageObtain = Message.obtain();
            messageObtain.what = 6;
            try {
                this.mToActivityMessenger.send(messageObtain);
            } catch (RemoteException e) {
                Log.e(TAG, "Could not notify menu pinned animation ended", e);
            }
        }
    }

    public void addListener(Listener listener) {
        if (this.mListeners.contains(listener)) {
            return;
        }
        this.mListeners.add(listener);
    }

    public void setDismissFraction(float f) {
        if (this.mToActivityMessenger != null) {
            this.mTmpDismissFractionData.clear();
            this.mTmpDismissFractionData.putFloat(EXTRA_DISMISS_FRACTION, f);
            Message messageObtain = Message.obtain();
            messageObtain.what = 5;
            messageObtain.obj = this.mTmpDismissFractionData;
            try {
                this.mToActivityMessenger.send(messageObtain);
                return;
            } catch (RemoteException e) {
                Log.e(TAG, "Could not notify menu to update dismiss fraction", e);
                return;
            }
        }
        if (!this.mStartActivityRequested || isStartActivityRequestedElapsed()) {
            startMenuActivity(0, null, null, false, false);
        }
    }

    public void showMenu(int i, Rect rect, Rect rect2, boolean z, boolean z2) {
        if (this.mToActivityMessenger != null) {
            Bundle bundle = new Bundle();
            bundle.putInt(EXTRA_MENU_STATE, i);
            bundle.putParcelable(EXTRA_STACK_BOUNDS, rect);
            bundle.putParcelable(EXTRA_MOVEMENT_BOUNDS, rect2);
            bundle.putBoolean(EXTRA_ALLOW_TIMEOUT, z);
            bundle.putBoolean(EXTRA_WILL_RESIZE_MENU, z2);
            Message messageObtain = Message.obtain();
            messageObtain.what = 1;
            messageObtain.obj = bundle;
            try {
                this.mToActivityMessenger.send(messageObtain);
                return;
            } catch (RemoteException e) {
                Log.e(TAG, "Could not notify menu to show", e);
                return;
            }
        }
        if (!this.mStartActivityRequested || isStartActivityRequestedElapsed()) {
            startMenuActivity(i, rect, rect2, z, z2);
        }
    }

    public void pokeMenu() {
        if (this.mToActivityMessenger != null) {
            Message messageObtain = Message.obtain();
            messageObtain.what = 2;
            try {
                this.mToActivityMessenger.send(messageObtain);
            } catch (RemoteException e) {
                Log.e(TAG, "Could not notify poke menu", e);
            }
        }
    }

    public void hideMenu() {
        if (this.mToActivityMessenger != null) {
            Message messageObtain = Message.obtain();
            messageObtain.what = 3;
            try {
                this.mToActivityMessenger.send(messageObtain);
            } catch (RemoteException e) {
                Log.e(TAG, "Could not notify menu to hide", e);
            }
        }
    }

    public void hideMenu(Runnable runnable, Runnable runnable2) {
        if (this.mStartActivityRequested) {
            this.mOnAnimationEndRunnable = runnable2;
            runnable.run();
            this.mHandler.removeCallbacks(this.mStartActivityRequestedTimeoutRunnable);
            this.mHandler.postDelayed(this.mStartActivityRequestedTimeoutRunnable, 300L);
            return;
        }
        if (this.mMenuState == 0 || this.mToActivityMessenger == null) {
            return;
        }
        runnable.run();
        Message messageObtain = Message.obtain();
        messageObtain.what = 3;
        messageObtain.obj = runnable2;
        try {
            this.mToActivityMessenger.send(messageObtain);
        } catch (RemoteException e) {
            Log.e(TAG, "Could not notify hide menu", e);
        }
    }

    public void hideMenuWithoutResize() {
        onMenuStateChanged(0, false);
    }

    public void setAppActions(ParceledListSlice parceledListSlice) {
        this.mAppActions = parceledListSlice;
        updateMenuActions();
    }

    private ParceledListSlice resolveMenuActions() {
        if (isValidActions(this.mAppActions)) {
            return this.mAppActions;
        }
        return this.mMediaActions;
    }

    private void startMenuActivity(int i, Rect rect, Rect rect2, boolean z, boolean z2) {
        try {
            ActivityManager.StackInfo stackInfo = ActivityTaskManager.getService().getStackInfo(2, 0);
            if (stackInfo != null && stackInfo.taskIds != null && stackInfo.taskIds.length > 0) {
                Intent intent = new Intent(this.mContext, (Class<?>) PipMenuActivity.class);
                intent.putExtra(EXTRA_CONTROLLER_MESSENGER, this.mMessenger);
                intent.putExtra(EXTRA_ACTIONS, (Parcelable) resolveMenuActions());
                if (rect != null) {
                    intent.putExtra(EXTRA_STACK_BOUNDS, rect);
                }
                if (rect2 != null) {
                    intent.putExtra(EXTRA_MOVEMENT_BOUNDS, rect2);
                }
                intent.putExtra(EXTRA_MENU_STATE, i);
                intent.putExtra(EXTRA_ALLOW_TIMEOUT, z);
                intent.putExtra(EXTRA_WILL_RESIZE_MENU, z2);
                ActivityOptions activityOptionsMakeCustomAnimation = ActivityOptions.makeCustomAnimation(this.mContext, 0, 0);
                activityOptionsMakeCustomAnimation.setLaunchTaskId(stackInfo.taskIds[stackInfo.taskIds.length - 1]);
                activityOptionsMakeCustomAnimation.setTaskOverlay(true, true);
                this.mContext.startActivityAsUser(intent, activityOptionsMakeCustomAnimation.toBundle(), UserHandle.CURRENT);
                setStartActivityRequested(true);
                return;
            }
            Log.e(TAG, "No PIP tasks found");
        } catch (RemoteException e) {
            setStartActivityRequested(false);
            Log.e(TAG, "Error showing PIP menu activity", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateMenuActions() {
        if (this.mToActivityMessenger != null) {
            Rect rect = null;
            try {
                ActivityManager.StackInfo stackInfo = ActivityTaskManager.getService().getStackInfo(2, 0);
                if (stackInfo != null) {
                    rect = stackInfo.bounds;
                }
            } catch (RemoteException e) {
                Log.e(TAG, "Error showing PIP menu activity", e);
            }
            Bundle bundle = new Bundle();
            bundle.putParcelable(EXTRA_STACK_BOUNDS, rect);
            bundle.putParcelable(EXTRA_ACTIONS, resolveMenuActions());
            Message messageObtain = Message.obtain();
            messageObtain.what = 4;
            messageObtain.obj = bundle;
            try {
                this.mToActivityMessenger.send(messageObtain);
            } catch (RemoteException e2) {
                Log.e(TAG, "Could not notify menu activity to update actions", e2);
            }
        }
    }

    private boolean isValidActions(ParceledListSlice parceledListSlice) {
        return parceledListSlice != null && parceledListSlice.getList().size() > 0;
    }

    private boolean isStartActivityRequestedElapsed() {
        return SystemClock.uptimeMillis() - this.mStartActivityRequestedTime >= 300;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onMenuStateChanged(final int i, final boolean z) {
        if (i == 0) {
            this.mInputConsumerController.registerInputConsumer();
        } else {
            this.mInputConsumerController.unregisterInputConsumer();
        }
        if (i != this.mMenuState) {
            this.mListeners.forEach(new Consumer() { // from class: com.android.systemui.pip.phone.-$$Lambda$PipMenuActivityController$oZuzXTzYX29YiUgUX8-q8QZcGtw
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    ((PipMenuActivityController.Listener) obj).onPipMenuStateChanged(i, z);
                }
            });
            if (i == 2) {
                this.mMediaController.addListener(this.mMediaActionListener);
            } else {
                this.mMediaController.removeListener(this.mMediaActionListener);
            }
        }
        this.mMenuState = i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setStartActivityRequested(boolean z) {
        this.mHandler.removeCallbacks(this.mStartActivityRequestedTimeoutRunnable);
        this.mStartActivityRequested = z;
        this.mStartActivityRequestedTime = z ? SystemClock.uptimeMillis() : 0L;
    }

    public void dump(PrintWriter printWriter, String str) {
        String str2 = str + "  ";
        printWriter.println(str + TAG);
        printWriter.println(str2 + "mMenuState=" + this.mMenuState);
        printWriter.println(str2 + "mToActivityMessenger=" + this.mToActivityMessenger);
        printWriter.println(str2 + "mListeners=" + this.mListeners.size());
        printWriter.println(str2 + "mStartActivityRequested=" + this.mStartActivityRequested);
        printWriter.println(str2 + "mStartActivityRequestedTime=" + this.mStartActivityRequestedTime);
    }
}
