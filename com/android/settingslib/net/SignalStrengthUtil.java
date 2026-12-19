package com.android.settingslib.net;

import android.content.Context;
import android.telephony.SubscriptionManager;
import com.android.settingslib.internal.resource.InternalResourceLoad;

/* JADX INFO: loaded from: classes.dex */
public class SignalStrengthUtil {
    public static boolean shouldInflateSignalStrength(Context context, int i) {
        return SubscriptionManager.getResourcesForSubId(context, i).getBoolean(InternalResourceLoad.getBoolId(context, "config_inflateSignalStrength"));
    }
}
