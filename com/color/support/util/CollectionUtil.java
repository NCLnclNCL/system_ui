package com.color.support.util;

import androidx.annotation.NonNull;

/* JADX INFO: loaded from: classes2.dex */
public class CollectionUtil {
    public static int sum(@NonNull int[] iArr) {
        int i = 0;
        for (int i2 : iArr) {
            i += i2;
        }
        return i;
    }
}
