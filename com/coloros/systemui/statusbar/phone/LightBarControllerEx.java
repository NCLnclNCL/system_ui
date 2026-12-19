package com.coloros.systemui.statusbar.phone;

/* JADX INFO: loaded from: classes2.dex */
public class LightBarControllerEx {
    private static final String TAG = "LightStatusBarController";
    private static final LightBarControllerEx sLightBarControllerEx = new LightBarControllerEx();
    private Callback mCallback;
    private boolean mIsLight = false;

    public interface Callback {
        void updateNavIconLight();
    }

    public static LightBarControllerEx getInstance() {
        return sLightBarControllerEx;
    }

    private LightBarControllerEx() {
    }

    public void setCallback(Callback callback) {
        this.mCallback = callback;
    }

    public void setNavIconLight(boolean z) {
        this.mIsLight = z;
        Callback callback = this.mCallback;
        if (callback != null) {
            callback.updateNavIconLight();
        }
    }

    public boolean isNavIconLight() {
        return this.mIsLight;
    }
}
