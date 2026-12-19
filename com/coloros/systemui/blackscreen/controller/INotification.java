package com.coloros.systemui.blackscreen.controller;

import android.content.Context;

/* JADX INFO: loaded from: classes2.dex */
public interface INotification {
    void init(Context context, IBrightness iBrightness);

    void release();
}
