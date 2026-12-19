package com.android.systemui.dock;

/* JADX INFO: loaded from: classes2.dex */
public interface DockManager {
    public static final int STATE_DOCKED = 1;
    public static final int STATE_DOCKED_HIDE = 2;
    public static final int STATE_NONE = 0;

    public interface DockEventListener {
        void onEvent(int i);
    }

    void addListener(DockEventListener dockEventListener);

    boolean isDocked();

    void removeListener(DockEventListener dockEventListener);
}
