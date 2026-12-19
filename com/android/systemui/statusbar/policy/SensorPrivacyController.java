package com.android.systemui.statusbar.policy;

/* JADX INFO: loaded from: classes2.dex */
public interface SensorPrivacyController extends CallbackController<OnSensorPrivacyChangedListener> {

    public interface OnSensorPrivacyChangedListener {
        void onSensorPrivacyChanged(boolean z);
    }

    boolean isSensorPrivacyEnabled();
}
