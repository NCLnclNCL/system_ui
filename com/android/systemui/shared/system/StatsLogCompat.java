package com.android.systemui.shared.system;

import android.util.StatsLog;

/* JADX INFO: loaded from: classes2.dex */
public class StatsLogCompat {
    public static void write(int i, int i2, int i3, byte[] bArr, boolean z) {
        StatsLog.write(19, i, i2, i3, bArr, z);
    }

    public static void write(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10) {
        StatsLog.write(179, i, i2, i3, i4, i5, i6, i7, i8, i9, i10);
    }
}
