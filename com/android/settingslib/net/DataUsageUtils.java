package com.android.settingslib.net;

import android.content.Context;
import android.net.NetworkTemplate;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class DataUsageUtils {
    private static final String TAG = "DataUsageUtils";

    public static NetworkTemplate getMobileTemplate(Context context, int i) {
        TelephonyManager telephonyManagerCreateForSubscriptionId = ((TelephonyManager) context.getSystemService(TelephonyManager.class)).createForSubscriptionId(i);
        SubscriptionInfo activeSubscriptionInfo = ((SubscriptionManager) context.getSystemService(SubscriptionManager.class)).getActiveSubscriptionInfo(i);
        NetworkTemplate networkTemplateBuildTemplateMobileAll = NetworkTemplate.buildTemplateMobileAll(telephonyManagerCreateForSubscriptionId.getSubscriberId(i));
        if (activeSubscriptionInfo == null) {
            Log.i(TAG, "Subscription is not active: " + i);
            return networkTemplateBuildTemplateMobileAll;
        }
        return NetworkTemplate.normalize(networkTemplateBuildTemplateMobileAll, telephonyManagerCreateForSubscriptionId.getMergedSubscriberIds());
    }
}
