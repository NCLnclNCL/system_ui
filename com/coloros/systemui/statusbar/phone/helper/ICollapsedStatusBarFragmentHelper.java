package com.coloros.systemui.statusbar.phone.helper;

import android.view.View;
import com.android.systemui.statusbar.phone.StatusBar;
import com.android.systemui.statusbar.policy.KeyguardMonitor;

/* JADX INFO: loaded from: classes2.dex */
public interface ICollapsedStatusBarFragmentHelper {
    int adjustDisableFlags(int i, boolean z);

    int animateHiddenState();

    boolean isSureShowNotificationIconAreaDelay();

    void onDestroy();

    void setContentDescriptionType(View view, String str);

    void setCustomOperatorNameView(View view);

    void setCustomOperatorNameVisibility(int i, int i2, boolean z);

    void setNotificationIconAreaDelay(boolean z);

    void showNotificationIconArea(View view, View view2, boolean z, KeyguardMonitor keyguardMonitor);

    void showNotificationIconAreaDelayOrNot(StatusBar statusBar, View view, View view2, boolean z, KeyguardMonitor keyguardMonitor);
}
