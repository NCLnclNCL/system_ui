package com.coloros.systemui.statusbar.phone;

import android.widget.FrameLayout;

/* JADX INFO: loaded from: classes2.dex */
public interface IPhoneStatusBarViewEx {
    default boolean isColorOS() {
        return false;
    }

    default void updateContentsPadding(int i) {
    }

    default void updateSafeInsets(FrameLayout.LayoutParams layoutParams, int i) {
    }
}
