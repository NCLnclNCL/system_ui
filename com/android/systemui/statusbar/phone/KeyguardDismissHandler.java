package com.android.systemui.statusbar.phone;

import com.android.systemui.plugins.ActivityStarter;

/* JADX INFO: loaded from: classes2.dex */
public interface KeyguardDismissHandler {
    void executeWhenUnlocked(ActivityStarter.OnDismissAction onDismissAction);
}
