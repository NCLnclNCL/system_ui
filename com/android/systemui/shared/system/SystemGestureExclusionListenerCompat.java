package com.android.systemui.shared.system;

import android.graphics.Region;
import android.os.RemoteException;
import android.util.Log;
import android.view.ISystemGestureExclusionListener;
import android.view.WindowManagerGlobal;

/* JADX INFO: loaded from: classes2.dex */
public abstract class SystemGestureExclusionListenerCompat {
    private static final String TAG = "SGEListenerCompat";
    private final int mDisplayId;
    private ISystemGestureExclusionListener mGestureExclusionListener = new ISystemGestureExclusionListener.Stub() { // from class: com.android.systemui.shared.system.SystemGestureExclusionListenerCompat.1
        @Override // android.view.ISystemGestureExclusionListener
        public void onSystemGestureExclusionChanged(int i, Region region) {
            Log.d(SystemGestureExclusionListenerCompat.TAG, " displayId:" + i + "; systemGestureExclusion:" + region);
            if (i == SystemGestureExclusionListenerCompat.this.mDisplayId) {
                SystemGestureExclusionListenerCompat.this.onExclusionChanged(region);
            }
        }

        @Override // android.view.ISystemGestureExclusionListener
        public void onSystemGestureExclusionChanged(int i, Region region, Region region2) {
            Log.d(SystemGestureExclusionListenerCompat.TAG, " displayId:" + i + "; systemGestureExclusion:" + region + "; unrestrictedOrNull = " + region2);
            onSystemGestureExclusionChanged(i, region);
        }
    };
    private boolean mRegistered;

    public abstract void onExclusionChanged(Region region);

    public SystemGestureExclusionListenerCompat(int i) {
        this.mDisplayId = i;
    }

    public void register() {
        if (this.mRegistered) {
            return;
        }
        try {
            WindowManagerGlobal.getWindowManagerService().registerSystemGestureExclusionListener(this.mGestureExclusionListener, this.mDisplayId);
            this.mRegistered = true;
        } catch (RemoteException e) {
            Log.e(TAG, "Failed to register window manager callbacks", e);
        }
    }

    public void unregister() {
        if (this.mRegistered) {
            try {
                WindowManagerGlobal.getWindowManagerService().unregisterSystemGestureExclusionListener(this.mGestureExclusionListener, this.mDisplayId);
                this.mRegistered = false;
            } catch (RemoteException e) {
                Log.e(TAG, "Failed to unregister window manager callbacks", e);
            }
        }
    }
}
