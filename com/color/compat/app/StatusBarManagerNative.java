package com.color.compat.app;

import android.content.Context;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.app.StatusBarManagerWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class StatusBarManagerNative {
    private static final String TAG = "StatusBarManagerNative";
    private StatusBarManagerWrapper mWrapper;

    @RequiresApi(api = 29)
    public StatusBarManagerNative(Context context) {
        try {
            this.mWrapper = new StatusBarManagerWrapper(context);
        } catch (Throwable th) {
            Log.e(TAG, "StatusBarManagerNative: " + th.toString());
        }
    }

    @RequiresApi(api = 29)
    public void collapsePanels() {
        try {
            this.mWrapper.collapsePanels();
        } catch (Throwable th) {
            Log.e(TAG, "collapsePanels: " + th.toString());
        }
    }

    @RequiresApi(api = 29)
    public void expandNotificationsPanel() {
        try {
            this.mWrapper.expandNotificationsPanel();
        } catch (Throwable th) {
            Log.e(TAG, "expandNotificationsPanel: " + th.toString());
        }
    }

    @RequiresApi(api = 29)
    public void setShortcutsPanelState(int i) {
        try {
            this.mWrapper.setShortcutsPanelState(i);
        } catch (Throwable th) {
            Log.e(TAG, "setShortcutsPanelState: " + th.toString());
        }
    }
}
