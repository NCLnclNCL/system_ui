package com.android.systemui.pip.phone;

/* JADX INFO: loaded from: classes2.dex */
public abstract class PipTouchGesture {
    void onDown(PipTouchState pipTouchState) {
    }

    boolean onMove(PipTouchState pipTouchState) {
        return false;
    }

    boolean onUp(PipTouchState pipTouchState) {
        return false;
    }
}
