package com.android.systemui.shared.system;

import android.view.ThreadedRenderer;

/* JADX INFO: loaded from: classes2.dex */
public class ThreadedRendererCompat {
    public static int EGL_CONTEXT_PRIORITY_HIGH_IMG = 12545;
    public static int EGL_CONTEXT_PRIORITY_LOW_IMG = 12547;
    public static int EGL_CONTEXT_PRIORITY_MEDIUM_IMG = 12546;

    public static void setContextPriority(int i) {
        ThreadedRenderer.setContextPriority(i);
    }
}
