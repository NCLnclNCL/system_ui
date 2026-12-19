package com.android.systemui.statusbar;

/* JADX INFO: loaded from: classes2.dex */
public interface InflationTask {
    void abort();

    default void supersedeTask(InflationTask inflationTask) {
    }
}
