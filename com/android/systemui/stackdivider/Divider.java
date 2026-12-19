package com.android.systemui.stackdivider;

import android.content.res.Configuration;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;
import android.view.IDockedStackListener;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.WindowManagerGlobal;
import com.android.systemui.R;
import com.android.systemui.SystemUI;
import com.android.systemui.recents.Recents;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.stackdivider.DividerMenu;
import com.coloros.systemui.stackdivider.ISplitScreenListener;
import com.coloros.systemui.stackdivider.SplitToggleHelper;
import com.coloros.systemui.stackdivider.observer.EnterpriseSplitScreenObserver;
import com.coloros.systemui.stackdivider.observer.LauncherChangedObserver;
import com.coloros.systemui.stackdivider.util.StackDividerStatisticUtils;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class Divider extends SystemUI implements DividerView.DividerCallbacks {
    private static final int MSG_CONFIGURATION_CHANGE = 300;
    private static final int MSG_EXIT_DATA_TRACKING = 200;
    private static final int MSG_FOCUS_WINDOW_CHANGE = 100;
    private static final int MSG_INIT_DIVIDER = 400;
    private static final String TAG = "Divider";
    private EnterpriseSplitScreenObserver enterpriseSplitScreenSettingsValueObserver;
    private DividerMenu mDividerMenu;
    private DockDividerVisibilityListener mDockDividerVisibilityListener;
    private int mFocusWindow;
    private ForcedResizableInfoActivityController mForcedResizableController;
    private Handler mHandler;
    private LauncherChangedObserver mLauncherChangeObserver;
    private DividerView mView;
    private DividerWindowManager mWindowManager;
    private final DividerState mDividerState = new DividerState();
    private boolean mVisible = false;
    private boolean mMinimized = false;
    private boolean mAdjustedForIme = false;
    private boolean mHomeStackResizable = false;
    private List<ISplitScreenListener> mCallbacks = new ArrayList();
    private DividerMenu.DividerMenuCallback mDividerMenuCallback = new DividerMenu.DividerMenuCallback() { // from class: com.android.systemui.stackdivider.Divider.4
        @Override // com.coloros.systemui.stackdivider.DividerMenu.DividerMenuCallback
        public void onDividerMenuVisibilityChanged(boolean z) {
            if (Divider.this.mView != null) {
                Divider.this.mView.onDividerMenuVisibilityChanged(z);
            }
        }
    };

    @Override // com.android.systemui.SystemUI
    public void start() {
        HandlerThread handlerThread = new HandlerThread("DividerHandler");
        handlerThread.start();
        this.mHandler = new DividerHandler(handlerThread.getLooper());
        this.mHandler.sendEmptyMessage(400);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initDivider() {
        this.mWindowManager = new DividerWindowManager(this.mContext);
        putComponent(Divider.class, this);
        update(this.mContext.getResources().getConfiguration());
        this.mDockDividerVisibilityListener = new DockDividerVisibilityListener();
        try {
            WindowManagerGlobal.getWindowManagerService().registerDockedStackListener(this.mDockDividerVisibilityListener);
        } catch (Exception e) {
            Log.e(TAG, "Failed to register docked stack listener", e);
        }
        this.mForcedResizableController = new ForcedResizableInfoActivityController(this.mContext);
        SplitToggleHelper.getInstance();
        this.mDividerMenu = new DividerMenu(this.mContext);
        this.mDividerMenu.setDividerMenuCallback(this.mDividerMenuCallback);
        if (CustomizeFeatureOption.isOppoBusinessCustomSupport()) {
            this.enterpriseSplitScreenSettingsValueObserver = new EnterpriseSplitScreenObserver(this.mContext);
        }
        if (RealmeFeatureOption.isRealme()) {
            return;
        }
        this.mLauncherChangeObserver = new LauncherChangedObserver(this.mContext);
    }

    @Override // com.android.systemui.SystemUI
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if (this.mHandler.hasMessages(300)) {
            this.mHandler.removeMessages(300);
        }
        Message messageObtainMessage = this.mHandler.obtainMessage();
        messageObtainMessage.what = 300;
        messageObtainMessage.obj = configuration;
        this.mHandler.sendMessage(messageObtainMessage);
    }

    public DividerView getView() {
        return this.mView;
    }

    public boolean isMinimized() {
        return this.mMinimized;
    }

    public boolean isHomeStackResizable() {
        return this.mHomeStackResizable;
    }

    private void addDivider(Configuration configuration) {
        this.mView = (DividerView) LayoutInflater.from(this.mContext).inflate(R.layout.docked_stack_divider, (ViewGroup) null);
        this.mView.injectDependencies(this.mWindowManager, this.mDividerState, this);
        this.mView.setVisibility(this.mVisible ? 0 : 4);
        this.mView.setMinimizedDockStack(this.mMinimized, this.mHomeStackResizable);
        int dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(ResourceUtil.android_dimen_docked_stack_divider_thickness);
        boolean z = configuration.orientation == 2;
        this.mWindowManager.add(this.mView, z ? dimensionPixelSize : -1, z ? -1 : dimensionPixelSize);
    }

    private void removeDivider() {
        DividerView dividerView = this.mView;
        if (dividerView != null) {
            dividerView.onDividerRemoved();
        }
        this.mWindowManager.remove();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void update(Configuration configuration) {
        removeMenu();
        removeDivider();
        addDivider(configuration);
        if (this.mMinimized) {
            this.mView.setMinimizedDockStack(true, this.mHomeStackResizable);
            updateTouchable();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateVisibility(final boolean z) {
        this.mView.post(new Runnable() { // from class: com.android.systemui.stackdivider.Divider.1
            @Override // java.lang.Runnable
            public void run() {
                boolean z2 = Divider.this.mVisible;
                boolean z3 = z;
                if (z2 != z3) {
                    Divider.this.mVisible = z3;
                    Divider.this.mView.setVisibility(z ? 0 : 4);
                    Divider.this.mView.setMinimizedDockStack(Divider.this.mMinimized, Divider.this.mHomeStackResizable);
                    if (Divider.this.mDividerMenu != null) {
                        Divider.this.mDividerMenu.setDockeStackVisible(z);
                    }
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateMinimizedDockedStack(final boolean z, final long j, final boolean z2) {
        DividerMenu dividerMenu = this.mDividerMenu;
        if (dividerMenu != null) {
            dividerMenu.setDockedStackMinimized(z, j);
        }
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "updateMinimizedDockedStack minimized=" + z + ";animDuration=" + j + ";isHomeStackResizable=" + z2);
        this.mView.post(new Runnable() { // from class: com.android.systemui.stackdivider.Divider.2
            @Override // java.lang.Runnable
            public void run() {
                Divider.this.mHomeStackResizable = z2;
                boolean z3 = Divider.this.mMinimized;
                boolean z4 = z;
                if (z3 != z4) {
                    Divider.this.mMinimized = z4;
                    Divider.this.updateTouchable();
                    if (j > 0) {
                        Divider.this.mView.setMinimizedDockStack(z, j, z2);
                    } else {
                        Divider.this.mView.setMinimizedDockStack(z, z2);
                    }
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyDockedStackExistsChanged(final boolean z) {
        this.mView.post(new Runnable() { // from class: com.android.systemui.stackdivider.Divider.3
            @Override // java.lang.Runnable
            public void run() {
                Divider.this.mForcedResizableController.notifyDockedStackExistsChanged(z);
                if (Divider.this.mDividerMenu != null) {
                    Divider.this.mDividerMenu.setDockedStackExistsState(z);
                }
                Divider.this.mView.notifyDockedStackExistsChanged(z);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTouchable() {
        this.mWindowManager.setTouchable((this.mHomeStackResizable || !this.mMinimized) && !this.mAdjustedForIme);
    }

    public void onRecentsActivityStarting() {
        DividerView dividerView = this.mView;
        if (dividerView != null) {
            dividerView.post(new Runnable() { // from class: com.android.systemui.stackdivider.-$$Lambda$Divider$G7-BqF7QyMA3SqgyOkK2kTjEnog
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onRecentsActivityStarting$0$Divider();
                }
            });
        }
    }

    public /* synthetic */ void lambda$onRecentsActivityStarting$0$Divider() {
        this.mView.onRecentsActivityStarting();
    }

    public void onRecentsDrawn() {
        DividerView dividerView = this.mView;
        if (dividerView != null) {
            dividerView.post(new Runnable() { // from class: com.android.systemui.stackdivider.-$$Lambda$Divider$IeZ5n_hYuDwwg_o1tJPmPne47n8
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onRecentsDrawn$1$Divider();
                }
            });
        }
    }

    public /* synthetic */ void lambda$onRecentsDrawn$1$Divider() {
        this.mView.onRecentsDrawn();
    }

    public void onUndockingTask() {
        DividerView dividerView = this.mView;
        if (dividerView != null) {
            dividerView.post(new Runnable() { // from class: com.android.systemui.stackdivider.-$$Lambda$Divider$vA8lAIh6sa0nX0QB_Ba58ATMfPU
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onUndockingTask$2$Divider();
                }
            });
        }
    }

    public /* synthetic */ void lambda$onUndockingTask$2$Divider() {
        this.mView.onUndockingTask();
    }

    public void onDockedFirstAnimationFrame() {
        DividerView dividerView = this.mView;
        if (dividerView != null) {
            dividerView.post(new Runnable() { // from class: com.android.systemui.stackdivider.-$$Lambda$Divider$8pQU6gcZgLxjM7bMI8TlYGX3Mz8
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onDockedFirstAnimationFrame$3$Divider();
                }
            });
        }
    }

    public /* synthetic */ void lambda$onDockedFirstAnimationFrame$3$Divider() {
        this.mView.onDockedFirstAnimationFrame();
    }

    public void onDockedTopTask() {
        DividerView dividerView = this.mView;
        if (dividerView != null) {
            dividerView.post(new Runnable() { // from class: com.android.systemui.stackdivider.-$$Lambda$Divider$dz4pVDQrHJtr2hH5Hyuq8bP5IKY
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onDockedTopTask$4$Divider();
                }
            });
        }
    }

    public /* synthetic */ void lambda$onDockedTopTask$4$Divider() {
        this.mView.onDockedTopTask();
    }

    public void onAppTransitionFinished() {
        this.mForcedResizableController.onAppTransitionFinished();
    }

    @Override // com.android.systemui.stackdivider.DividerView.DividerCallbacks
    public void onDraggingStart() {
        this.mForcedResizableController.onDraggingStart();
        DividerMenu dividerMenu = this.mDividerMenu;
        if (dividerMenu != null) {
            dividerMenu.onDraggingStart();
        }
    }

    @Override // com.android.systemui.stackdivider.DividerView.DividerCallbacks
    public void onDraggingEnd() {
        this.mForcedResizableController.onDraggingEnd();
        DividerMenu dividerMenu = this.mDividerMenu;
        if (dividerMenu != null) {
            dividerMenu.onDraggingEnd();
        }
    }

    @Override // com.android.systemui.stackdivider.DividerView.DividerCallbacks
    public void growRecents() {
        Recents recents = (Recents) getComponent(Recents.class);
        if (recents != null) {
            recents.growRecents();
        }
    }

    @Override // com.android.systemui.SystemUI
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.print("  mVisible=");
        printWriter.println(this.mVisible);
        printWriter.print("  mMinimized=");
        printWriter.println(this.mMinimized);
        printWriter.print("  mAdjustedForIme=");
        printWriter.println(this.mAdjustedForIme);
    }

    class DockDividerVisibilityListener extends IDockedStackListener.Stub {
        DockDividerVisibilityListener() {
        }

        public void onDividerVisibilityChanged(boolean z) throws RemoteException {
            Divider.this.updateVisibility(z);
            Iterator it = Divider.this.mCallbacks.iterator();
            while (it.hasNext()) {
                ((ISplitScreenListener) it.next()).onDividerVisibilityChanged(z);
            }
        }

        public void onDockedStackExistsChanged(boolean z) throws RemoteException {
            StackDividerStatisticUtils.onDockedStackExistsChanged(Divider.this.mContext, z, Divider.this.mHandler, 200);
            Divider.this.notifyDockedStackExistsChanged(z);
            Iterator it = Divider.this.mCallbacks.iterator();
            while (it.hasNext()) {
                ((ISplitScreenListener) it.next()).onDockedStackExistsChanged(z);
            }
        }

        public void onDockedStackMinimizedChanged(boolean z, long j, boolean z2) throws RemoteException {
            StackDividerStatisticUtils.onDockedStackMinimizedChanged(Divider.this.mContext, z);
            Divider.this.mHomeStackResizable = z2;
            Divider.this.updateMinimizedDockedStack(z, j, z2);
            Iterator it = Divider.this.mCallbacks.iterator();
            while (it.hasNext()) {
                ((ISplitScreenListener) it.next()).onDockedStackMinimizedChanged(z, j, z2);
            }
        }

        public void onAdjustedForImeChanged(final boolean z, final long j) throws RemoteException {
            Divider.this.mView.post(new Runnable() { // from class: com.android.systemui.stackdivider.-$$Lambda$Divider$DockDividerVisibilityListener$fZDE4rhC5s3QEgR-7YXeKi_feiY
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onAdjustedForImeChanged$0$Divider$DockDividerVisibilityListener(z, j);
                }
            });
            Iterator it = Divider.this.mCallbacks.iterator();
            while (it.hasNext()) {
                ((ISplitScreenListener) it.next()).onAdjustedForImeChanged(z, j);
            }
        }

        public /* synthetic */ void lambda$onAdjustedForImeChanged$0$Divider$DockDividerVisibilityListener(boolean z, long j) {
            if (Divider.this.mAdjustedForIme != z) {
                Divider.this.mAdjustedForIme = z;
                Divider.this.updateTouchable();
                if (Divider.this.mMinimized) {
                    return;
                }
                if (j > 0) {
                    Divider.this.mView.setAdjustedForIme(z, j);
                } else {
                    Divider.this.mView.setAdjustedForIme(z);
                }
            }
        }

        public /* synthetic */ void lambda$onDockSideChanged$1$Divider$DockDividerVisibilityListener(int i) {
            Divider.this.mView.notifyDockSideChanged(i);
        }

        public void onDockSideChanged(final int i) throws RemoteException {
            Divider.this.mView.post(new Runnable() { // from class: com.android.systemui.stackdivider.-$$Lambda$Divider$DockDividerVisibilityListener$cPiHgQdgCDQeKAQTEdGGnGaaM_c
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onDockSideChanged$1$Divider$DockDividerVisibilityListener(i);
                }
            });
            Iterator it = Divider.this.mCallbacks.iterator();
            while (it.hasNext()) {
                ((ISplitScreenListener) it.next()).onDockSideChanged(i);
            }
        }
    }

    public void onUndockingTask(final int i) {
        DividerView dividerView = this.mView;
        if (dividerView != null) {
            dividerView.post(new Runnable() { // from class: com.android.systemui.stackdivider.-$$Lambda$Divider$DwjY_OOJ4wFjhfpXK6VEKyULlVE
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onUndockingTask$5$Divider(i);
                }
            });
        }
    }

    public /* synthetic */ void lambda$onUndockingTask$5$Divider(int i) {
        removeMenu();
        this.mView.onUndockingTask(i);
    }

    public int getFocusWindow() {
        return this.mFocusWindow;
    }

    public void onMultiWindowFocusChanged(int i) {
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "onMultiWindowFocusChanged focuswin:" + i);
        this.mFocusWindow = i;
        if (this.mHandler.hasMessages(100)) {
            this.mHandler.removeMessages(100);
        }
        this.mHandler.sendEmptyMessageDelayed(100, 50L);
    }

    private class DividerHandler extends Handler {
        DividerHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            super.handleMessage(message);
            int i = message.what;
            if (i == 100) {
                if (Divider.this.mView != null) {
                    Divider.this.mView.setFocusWindow(Divider.this.mFocusWindow);
                }
                if (Divider.this.mDividerMenu != null) {
                    Divider.this.mDividerMenu.setFocusWindow(Divider.this.mFocusWindow);
                    return;
                }
                return;
            }
            if (i == 200) {
                StackDividerStatisticUtils.onSplitScreenExited(Divider.this.mContext);
            } else if (i == 300) {
                Divider.this.update((Configuration) message.obj);
            } else {
                if (i != 400) {
                    return;
                }
                Divider.this.initDivider();
            }
        }
    }

    public void showMenuIfNeed() {
        DividerMenu dividerMenu = this.mDividerMenu;
        if (dividerMenu != null) {
            dividerMenu.showMenuIfNeed();
        }
    }

    public void removeMenu() {
        DividerMenu dividerMenu = this.mDividerMenu;
        if (dividerMenu != null) {
            dividerMenu.removeMenu();
        }
    }

    public void hideMenu() {
        DividerMenu dividerMenu = this.mDividerMenu;
        if (dividerMenu != null) {
            dividerMenu.hideMenu();
        }
    }

    public void onMinimizedDockStackResizeEnd() {
        DividerMenu dividerMenu = this.mDividerMenu;
        if (dividerMenu != null) {
            dividerMenu.onMinimizedDockStackResizeEnd();
        }
    }

    public DividerHandleView getDividerHandlerView() {
        DividerView dividerView = this.mView;
        if (dividerView != null) {
            return dividerView.getHandleView();
        }
        return null;
    }

    public void addCallback(ISplitScreenListener iSplitScreenListener) {
        this.mCallbacks.add(iSplitScreenListener);
    }

    public void removeCallback(ISplitScreenListener iSplitScreenListener) {
        this.mCallbacks.remove(iSplitScreenListener);
    }
}
