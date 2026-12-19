package com.android.systemui.statusbar.policy;

/* JADX INFO: loaded from: classes2.dex */
public interface DataSaverController extends CallbackController<Listener> {

    public interface Listener {
        void onDataSaverChanged(boolean z);
    }

    boolean isDataSaverEnabled();

    void setDataSaverEnabled(boolean z);
}
