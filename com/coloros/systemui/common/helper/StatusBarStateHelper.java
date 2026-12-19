package com.coloros.systemui.common.helper;

/* JADX INFO: loaded from: classes2.dex */
public class StatusBarStateHelper {
    private static int sBarState = 1;

    public static void setBarState(int i) {
        sBarState = i;
    }

    public static int getBarState() {
        return sBarState;
    }
}
