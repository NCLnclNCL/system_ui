package com.android.keyguard.base;

import android.app.PendingIntent;
import android.content.Intent;

/* JADX INFO: loaded from: classes.dex */
public interface HostCallback {
    void deliverIntent(Intent intent, PendingIntent pendingIntent);

    void keyguardDone(boolean z, int i);

    void userActivity();
}
