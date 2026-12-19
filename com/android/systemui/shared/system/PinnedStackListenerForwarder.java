package com.android.systemui.shared.system;

import android.content.pm.ParceledListSlice;
import android.graphics.Rect;
import android.os.RemoteException;
import android.view.IPinnedStackController;
import android.view.IPinnedStackListener;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class PinnedStackListenerForwarder extends IPinnedStackListener.Stub {
    private List<IPinnedStackListener> mListeners = new ArrayList();

    public void addListener(IPinnedStackListener iPinnedStackListener) {
        this.mListeners.add(iPinnedStackListener);
    }

    public void removeListener(IPinnedStackListener iPinnedStackListener) {
        this.mListeners.remove(iPinnedStackListener);
    }

    public void onListenerRegistered(IPinnedStackController iPinnedStackController) throws RemoteException {
        Iterator<IPinnedStackListener> it = this.mListeners.iterator();
        while (it.hasNext()) {
            it.next().onListenerRegistered(iPinnedStackController);
        }
    }

    public void onMovementBoundsChanged(Rect rect, Rect rect2, Rect rect3, boolean z, boolean z2, int i) throws RemoteException {
        Iterator<IPinnedStackListener> it = this.mListeners.iterator();
        while (it.hasNext()) {
            it.next().onMovementBoundsChanged(rect, rect2, rect3, z, z2, i);
        }
    }

    public void onImeVisibilityChanged(boolean z, int i) throws RemoteException {
        Iterator<IPinnedStackListener> it = this.mListeners.iterator();
        while (it.hasNext()) {
            it.next().onImeVisibilityChanged(z, i);
        }
    }

    public void onShelfVisibilityChanged(boolean z, int i) throws RemoteException {
        Iterator<IPinnedStackListener> it = this.mListeners.iterator();
        while (it.hasNext()) {
            it.next().onShelfVisibilityChanged(z, i);
        }
    }

    public void onMinimizedStateChanged(boolean z) throws RemoteException {
        Iterator<IPinnedStackListener> it = this.mListeners.iterator();
        while (it.hasNext()) {
            it.next().onMinimizedStateChanged(z);
        }
    }

    public void onActionsChanged(ParceledListSlice parceledListSlice) throws RemoteException {
        Iterator<IPinnedStackListener> it = this.mListeners.iterator();
        while (it.hasNext()) {
            it.next().onActionsChanged(parceledListSlice);
        }
    }
}
