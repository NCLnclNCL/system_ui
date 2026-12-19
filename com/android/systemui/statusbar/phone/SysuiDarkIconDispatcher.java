package com.android.systemui.statusbar.phone;

import com.android.systemui.Dumpable;
import com.android.systemui.plugins.DarkIconDispatcher;

/* JADX INFO: loaded from: classes2.dex */
public interface SysuiDarkIconDispatcher extends DarkIconDispatcher, Dumpable {
    LightBarTransitionsController getTransitionsController();
}
