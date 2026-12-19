package com.coloros.systemui.notification.helper;

import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.service.notification.StatusBarNotification;
import com.android.systemui.shared.system.ActivityManagerWrapper;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.IMultiUserListener;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.multiluser.MultiUserManager;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.smallApp.SmallAppUtil;

/* JADX INFO: loaded from: classes2.dex */
public class SmallAppHelper extends Helper {
    private static final String TAG = "SmallAppHelper";
    private boolean mIsRegister;
    private final IMultiUserListener mMultiUserListener;
    private ContentObserver mObserver;
    private Context mUserContext;

    public SmallAppHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mIsRegister = false;
        this.mMultiUserListener = new IMultiUserListener() { // from class: com.coloros.systemui.notification.helper.SmallAppHelper.2
            @Override // com.coloros.systemui.common.multiluser.IMultiUserListener
            public void onSwitched(int i) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, SmallAppHelper.TAG, "on user switched update small app info");
                if (SmallAppHelper.this.mIsRegister) {
                    SmallAppHelper.this.mUserContext.getContentResolver().unregisterContentObserver(SmallAppHelper.this.mObserver);
                    SmallAppHelper.this.mIsRegister = false;
                }
                SmallAppHelper.this.registerContentObserverAsUser();
                SmallAppUtil.updateSmallAppInfo();
            }
        };
        MultiUserManager.getInstance().addListener(this.mMultiUserListener);
    }

    @Override // com.coloros.systemui.notification.helper.Helper
    public void initHelper(Handler handler) {
        if (this.mObserver == null) {
            this.mObserver = new ContentObserver(handler) { // from class: com.coloros.systemui.notification.helper.SmallAppHelper.1
                @Override // android.database.ContentObserver
                public void onChange(boolean z) {
                    super.onChange(z);
                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, SmallAppHelper.TAG, "onChange() selfChange = " + z);
                    SmallAppUtil.updateSmallAppInfo();
                }
            };
        }
        registerContentObserverAsUser();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerContentObserverAsUser() {
        try {
            this.mUserContext = MultiUserContentHelper.getCurrentUserContext(this.mContext);
            int currentUserId = ActivityManagerWrapper.getInstance().getCurrentUserId();
            if (this.mUserContext != null) {
                this.mUserContext.getContentResolver().registerContentObserver(Uri.parse(SmallAppUtil.URI_ALL_APP), true, this.mObserver, currentUserId);
            } else {
                this.mContext.getContentResolver().registerContentObserver(Uri.parse(SmallAppUtil.URI_ALL_APP), true, this.mObserver, currentUserId);
            }
            this.mIsRegister = true;
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "Notification--listenNotificationCenterChange--smallApp--e:" + e.getMessage(), e);
        }
    }

    public boolean ismIsRegister() {
        return this.mIsRegister;
    }

    public static boolean isSmallApp(StatusBarNotification statusBarNotification) {
        if (statusBarNotification == null || statusBarNotification.getNotification() == null) {
            return false;
        }
        return statusBarNotification.getNotification().extras.getBoolean("small_app", false);
    }

    public static String getSmallAppPkg(StatusBarNotification statusBarNotification) {
        return (statusBarNotification == null || statusBarNotification.getNotification() == null) ? "" : statusBarNotification.getNotification().extras.getString("small_app_package", "");
    }
}
