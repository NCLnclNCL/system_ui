package com.coloros.systemui.keyguard.face;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardFaceUnlockViewControl extends KeyguardFaceUnlockSwitchListener {
    private static final String TAG = "KeyguardFaceUnlockViewControl";
    protected Handler mMainHandler;

    protected KeyguardFaceUnlockViewControl(Context context) {
        super(context);
        this.mMainHandler = new Handler(Looper.getMainLooper());
    }

    protected void execInMainThread(Runnable runnable) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runnable.run();
        } else {
            this.mMainHandler.postAtFrontOfQueue(runnable);
        }
    }
}
