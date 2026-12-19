package com.coloros.systemui.stackdivider;

/* JADX INFO: loaded from: classes2.dex */
public interface ISplitScreenListener {
    default void onAdjustedForImeChanged(boolean z, long j) {
    }

    default void onDividerVisibilityChanged(boolean z) {
    }

    default void onDockSideChanged(int i) {
    }

    default void onDockedStackExistsChanged(boolean z) {
    }

    default void onDockedStackMinimizedChanged(boolean z, long j, boolean z2) {
    }
}
