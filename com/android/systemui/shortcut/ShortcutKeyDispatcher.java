package com.android.systemui.shortcut;

import android.os.RemoteException;
import android.util.Log;
import android.view.IWindowManager;
import android.view.WindowManagerGlobal;
import com.android.internal.policy.DividerSnapAlgorithm;
import com.android.systemui.SystemUI;
import com.android.systemui.recents.Recents;
import com.android.systemui.stackdivider.Divider;
import com.android.systemui.stackdivider.DividerView;

/* JADX INFO: loaded from: classes2.dex */
public class ShortcutKeyDispatcher extends SystemUI implements ShortcutKeyServiceProxy.Callbacks {
    private static final String TAG = "ShortcutKeyDispatcher";
    private ShortcutKeyServiceProxy mShortcutKeyServiceProxy = new ShortcutKeyServiceProxy(this);
    private IWindowManager mWindowManagerService = WindowManagerGlobal.getWindowManagerService();
    protected final long META_MASK = 281474976710656L;
    protected final long ALT_MASK = 8589934592L;
    protected final long CTRL_MASK = 17592186044416L;
    protected final long SHIFT_MASK = 4294967296L;
    protected final long SC_DOCK_LEFT = 281474976710727L;
    protected final long SC_DOCK_RIGHT = 281474976710728L;

    public void registerShortcutKey(long j) {
        try {
            this.mWindowManagerService.registerShortcutKey(j, this.mShortcutKeyServiceProxy);
        } catch (RemoteException unused) {
        }
    }

    @Override // com.android.systemui.shortcut.ShortcutKeyServiceProxy.Callbacks
    public void onShortcutKeyPressed(long j) {
        int i = this.mContext.getResources().getConfiguration().orientation;
        if ((j == 281474976710727L || j == 281474976710728L) && i == 2) {
            handleDockKey(j);
        }
    }

    @Override // com.android.systemui.SystemUI
    public void start() {
        registerShortcutKey(281474976710727L);
        registerShortcutKey(281474976710728L);
    }

    private void handleDockKey(final long j) {
        try {
            if (this.mWindowManagerService.getDockedStackSide() == -1) {
                ((Recents) getComponent(Recents.class)).splitPrimaryTask(j == 281474976710727L ? 0 : 1, null, -1);
            } else {
                final DividerView view = ((Divider) getComponent(Divider.class)).getView();
                view.post(new Runnable() { // from class: com.android.systemui.shortcut.-$$Lambda$ShortcutKeyDispatcher$HQmQi35L1PB87x7ueG_9dd9LOq4
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$handleDockKey$0$ShortcutKeyDispatcher(view, j);
                    }
                });
            }
        } catch (RemoteException unused) {
            Log.e(TAG, "handleDockKey() failed.");
        }
    }

    public /* synthetic */ void lambda$handleDockKey$0$ShortcutKeyDispatcher(DividerView dividerView, long j) {
        DividerSnapAlgorithm.SnapTarget nextTarget;
        DividerSnapAlgorithm snapAlgorithm = dividerView.getSnapAlgorithm();
        DividerSnapAlgorithm.SnapTarget snapTargetCalculateNonDismissingSnapTarget = snapAlgorithm.calculateNonDismissingSnapTarget(dividerView.getCurrentPosition());
        if (j == 281474976710727L) {
            nextTarget = snapAlgorithm.getPreviousTarget(snapTargetCalculateNonDismissingSnapTarget);
        } else {
            nextTarget = snapAlgorithm.getNextTarget(snapTargetCalculateNonDismissingSnapTarget);
        }
        dividerView.startDragging(true, false);
        dividerView.stopDragging(nextTarget.position, 0.0f, false, true);
    }
}
