package com.coloros.systemui.common.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.SuperPowerNotificationHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes2.dex */
public class SuperPowerWhiteListObserver extends AbstractObserver {
    private static final String SETTINGS_SUPER_POWER_WHITELIST_KEY = "super_power_notification_whitelist";
    private static volatile SuperPowerWhiteListObserver sInstance;
    private List<String> mSuperPowerWhiteList = new ArrayList();

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return SETTINGS_SUPER_POWER_WHITELIST_KEY;
    }

    private SuperPowerWhiteListObserver() {
    }

    public static SuperPowerWhiteListObserver getInstance() {
        if (sInstance == null) {
            synchronized (SuperPowerWhiteListObserver.class) {
                if (sInstance == null) {
                    sInstance = new SuperPowerWhiteListObserver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        super.onChange(z);
        String secureStringValue = MultiUserContentHelper.getSecureStringValue(this.mWeakCtx.get(), getKey(), 0);
        if (secureStringValue == null || secureStringValue.isEmpty() || secureStringValue.equals("{}")) {
            return;
        }
        Set setKeySet = null;
        try {
            setKeySet = new JSONObject(secureStringValue).keySet();
        } catch (JSONException unused) {
        }
        if (setKeySet != null) {
            this.mSuperPowerWhiteList.clear();
            this.mSuperPowerWhiteList.addAll(setKeySet);
            SuperPowerNotificationHelper superPowerNotificationHelper = (SuperPowerNotificationHelper) NotificationCenterManager.getInstance().getHelper(SuperPowerNotificationHelper.class);
            if (superPowerNotificationHelper != null) {
                superPowerNotificationHelper.updateSuperPowerWhiteList();
            }
        }
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getSecureUri(this.mKey);
    }

    public List<String> getSuperPowerWhiteList() {
        return this.mSuperPowerWhiteList;
    }
}
