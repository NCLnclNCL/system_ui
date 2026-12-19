package com.android.systemui.shared.plugins;

import android.content.Context;
import android.os.Looper;

/* JADX INFO: loaded from: classes2.dex */
public interface PluginInitializer {
    Looper getBgLooper();

    PluginEnabler getPluginEnabler(Context context);

    String[] getWhitelistedPlugins(Context context);

    void handleWtfs();

    void onPluginManagerInit();
}
