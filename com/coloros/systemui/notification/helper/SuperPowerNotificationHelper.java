package com.coloros.systemui.notification.helper;

import android.content.Context;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.observer.SuperPowerSaveSettingsObserver;
import com.coloros.systemui.common.observer.SuperPowerWhiteListObserver;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.util.NotificationUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes2.dex */
public class SuperPowerNotificationHelper extends Helper {
    private static final String SUPER_POWER_SAVE_PKG = "packageName";
    private static final String SUPER_POWER_SAVE_USER = "user";
    private static final String[] SUPER_POWER_SPACE_WHITELIST = {"com.android.calendar", "com.coloros.note", "com.coloros.alarmclock", "com.coloros.calendar", "com.coloros.favorite"};
    private static final String TAG = "SuperPowerNotificationHelper";
    private Context mContext;
    private String mSuperPowerListString;
    private List<String> mSuperPowerWhiteList;

    public SuperPowerNotificationHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mContext = context;
        this.mSuperPowerWhiteList = new ArrayList();
        updateSuperPowerList();
        updateSuperPowerWhiteList();
    }

    public boolean isNeedToBlockInSuperPowerMode(String str, int i) {
        if (!SuperPowerSaveSettingsObserver.getInstance().isSuperPowerSaveState() || !NotificationUtil.isSuperPowerModeAllowed(this.mContext)) {
            return false;
        }
        boolean z = true;
        try {
            JSONArray jSONArray = new JSONArray(this.mSuperPowerListString);
            for (int i2 = 0; i2 < jSONArray.length(); i2++) {
                JSONObject jSONObject = jSONArray.getJSONObject(i2);
                String strOptString = jSONObject.optString(SUPER_POWER_SAVE_PKG);
                int iOptInt = jSONObject.optInt(SUPER_POWER_SAVE_USER);
                if (str.equals(strOptString) && iOptInt == i) {
                    try {
                        LogUtil.internal(LogUtil.TAG_COMMON, "SuperPowerMode", "this notification can be showed" + str);
                        z = false;
                        break;
                    } catch (Exception unused) {
                        return false;
                    }
                }
            }
            if (this.mSuperPowerWhiteList.contains(str)) {
                return false;
            }
        } catch (Exception unused2) {
        }
        return z;
    }

    public void updateSuperPowerList() {
        this.mSuperPowerListString = CommonSettingsValueProxy.getSuperPowerListState(this.mContext);
    }

    public void updateSuperPowerWhiteList() {
        this.mSuperPowerWhiteList.clear();
        this.mSuperPowerWhiteList.addAll(SuperPowerWhiteListObserver.getInstance().getSuperPowerWhiteList());
        if (this.mSuperPowerWhiteList.size() == 0) {
            this.mSuperPowerWhiteList.addAll(Arrays.asList(SUPER_POWER_SPACE_WHITELIST));
        }
        Iterator<String> it = this.mSuperPowerWhiteList.iterator();
        while (it.hasNext()) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "updateSuperPowerWhiteList: " + it.next());
        }
    }
}
