package com.coloros.systemui.notification.helper;

import android.app.Notification;
import android.app.NotificationChannel;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.service.notification.StatusBarNotification;
import com.android.systemui.statusbar.notification.collection.NotificationData;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.coloros.common.thread.ThreadManager;
import com.coloros.common.util.LogUtil;
import com.coloros.notification.INotificationCenter;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.smallApp.SmallApp;
import com.coloros.systemui.notification.smallApp.SmallAppUtil;
import com.coloros.systemui.notification.util.MCSUtil;
import com.coloros.systemui.notification.util.NotificationConstants;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationCenterHelper extends Helper {
    private static final int CONNECT_DELAY_TIME = 500;
    private static final String NAME_CLASS = "com.coloros.notification.NotificationCenterService";
    private static final String NAME_PACKAGE = "com.coloros.notificationmanager";
    private static final String TAG = "NotificationCenterHelper";
    private static INotificationCenter sINotificationCenter;
    private static NotificationData sNotificationData;
    private static HashMap<String, Integer> sStowRecord = new HashMap<>();
    private Runnable mBinderRunnable;
    private Context mContext;
    private ManagerConnection mManagerConnection;
    private boolean mShowingStow;

    /* JADX INFO: Access modifiers changed from: private */
    interface NormAppGetter<T> {
        T get(StatusBarNotification statusBarNotification, NotificationChannel notificationChannel, String str, int i, String str2);
    }

    private interface NormAppSetter<T> {
        void set(String str, int i, String str2, T t);
    }

    /* JADX INFO: Access modifiers changed from: private */
    interface SmallAppGetter<T> {
        T get(SmallApp smallApp);
    }

    private interface SmallAppSetter<T> {
        void set(SmallApp smallApp, T t);
    }

    public NotificationCenterHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mManagerConnection = new ManagerConnection();
        this.mBinderRunnable = new Runnable() { // from class: com.coloros.systemui.notification.helper.NotificationCenterHelper.1
            @Override // java.lang.Runnable
            public void run() {
                NotificationCenterHelper.this.bind();
            }
        };
        this.mContext = context;
        sStowRecord.clear();
        bind();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void bind() {
        if (sINotificationCenter == null) {
            Intent intent = new Intent();
            intent.setComponent(new ComponentName(NAME_PACKAGE, NAME_CLASS));
            Context context = this.mContext;
            if (context != null) {
                try {
                    context.bindService(intent, this.mManagerConnection, 1);
                    return;
                } catch (Exception unused) {
                    LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "unable to start service");
                    return;
                }
            }
            log("bind failed--invalid context:null");
            return;
        }
        log("bind do not need");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void bindInHandler() {
        if (ThreadManager.getInstance().getMainHandler().hasCallbacks(this.mBinderRunnable)) {
            return;
        }
        ThreadManager.getInstance().getMainHandler().postDelayed(this.mBinderRunnable, 500L);
    }

    public void setFold(StatusBarNotification statusBarNotification, boolean z) {
        set(statusBarNotification, new NormAppSetter<Boolean>() { // from class: com.coloros.systemui.notification.helper.NotificationCenterHelper.2
            @Override // com.coloros.systemui.notification.helper.NotificationCenterHelper.NormAppSetter
            public void set(String str, int i, String str2, Boolean bool) {
                NotificationCenterHelper.this.setFoldNorm(str, i, str2, bool.booleanValue());
            }
        }, new SmallAppSetter<Boolean>() { // from class: com.coloros.systemui.notification.helper.NotificationCenterHelper.3
            @Override // com.coloros.systemui.notification.helper.NotificationCenterHelper.SmallAppSetter
            public void set(SmallApp smallApp, Boolean bool) {
                smallApp.setFold(bool.booleanValue());
            }
        }, Boolean.valueOf(z));
    }

    public void setStowOption(StatusBarNotification statusBarNotification, int i) {
        NotificationStowHelper notificationStowHelper;
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "setStowOption pkg: " + statusBarNotification.getPackageName() + ",uid: " + statusBarNotification.getUid() + ",userId: " + statusBarNotification.getUserId() + ",option: " + i);
        if (isSmallApp(statusBarNotification)) {
            SmallApp smallApp = SmallAppUtil.getSmallApp(this.mContext, getSmallAppPkg(statusBarNotification));
            if (smallApp != null) {
                smallApp.setStowOption(i);
                SmallAppUtil.updateSmallApp(this.mContext, smallApp);
                return;
            }
            return;
        }
        if (sINotificationCenter != null) {
            try {
                sStowRecord.put(getStowMapKey(statusBarNotification), Integer.valueOf(i));
                sINotificationCenter.setStowOption(statusBarNotification.getPackageName(), statusBarNotification.getUid(), i);
                if (this.mNotificationCenterManager == null || (notificationStowHelper = (NotificationStowHelper) this.mNotificationCenterManager.getHelper(NotificationStowHelper.class)) == null) {
                    return;
                }
                notificationStowHelper.setNotificationStowValue(statusBarNotification.getPackageName(), statusBarNotification.getUid(), i);
                return;
            } catch (RemoteException e) {
                log("setStowOption Exception--" + e.getMessage());
                return;
            }
        }
        bindInHandler();
    }

    public static String getStowMapKey(int i, String str) {
        return i + "_" + str;
    }

    public void updateStowRecord(String str, int i, int i2) {
        sStowRecord.put(getStowMapKey(i, str), Integer.valueOf(i2));
    }

    public static String getStowMapKey(StatusBarNotification statusBarNotification) {
        return getStowMapKey(statusBarNotification.getUid(), statusBarNotification.getPackageName());
    }

    public int getStowOption(StatusBarNotification statusBarNotification) {
        if (isSmallApp(statusBarNotification)) {
            SmallApp smallApp = SmallAppUtil.getSmallApp(this.mContext, getSmallAppPkg(statusBarNotification));
            if (smallApp != null) {
                return smallApp.getStowOption();
            }
            return 0;
        }
        INotificationCenter iNotificationCenter = sINotificationCenter;
        if (iNotificationCenter != null) {
            try {
                return iNotificationCenter.getStowOption(statusBarNotification.getPackageName(), statusBarNotification.getUid());
            } catch (RemoteException e) {
                log("Exception--" + e.getMessage());
                return 0;
            }
        }
        bindInHandler();
        return 0;
    }

    public boolean shouldStowed(StatusBarNotification statusBarNotification) {
        return shouldStowedBySmartSort(statusBarNotification) || MCSUtil.isLowPriority(statusBarNotification);
    }

    public void setNotificationStowOption(Notification notification, int i) {
        if (notification != null) {
            notification.extras.putInt(NotificationConstants.KEY_OPTION_STOW, i);
        }
    }

    private boolean shouldStowedBySmartSort(StatusBarNotification statusBarNotification) {
        if (statusBarNotification.getNotification() == null) {
            return false;
        }
        String stowMapKey = getStowMapKey(statusBarNotification);
        if (sStowRecord.containsKey(stowMapKey)) {
            if (sStowRecord.get(stowMapKey).intValue() != -1) {
                return false;
            }
        } else {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "ERROR!! stow record should has the key--" + stowMapKey + " , but it didn't, so we check again");
            if (checkEntryInStowMap(statusBarNotification) != -1) {
                return false;
            }
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setFoldNorm(String str, int i, String str2, boolean z) {
        INotificationCenter iNotificationCenter = sINotificationCenter;
        if (iNotificationCenter != null) {
            try {
                iNotificationCenter.setFold(str, i, str2, z);
                return;
            } catch (Exception e) {
                log("setFold: service is not available--" + e.getMessage());
                return;
            }
        }
        log("setFold: service is not available--binding service");
        bindInHandler();
    }

    public boolean isFold(StatusBarNotification statusBarNotification) {
        return ((Boolean) get(statusBarNotification, new NormAppGetter() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$NotificationCenterHelper$sBvJDk0LFW4QxgTHuEi377xj22o
            @Override // com.coloros.systemui.notification.helper.NotificationCenterHelper.NormAppGetter
            public final Object get(StatusBarNotification statusBarNotification2, NotificationChannel notificationChannel, String str, int i, String str2) {
                return Boolean.valueOf(this.f$0.isFoldNorm(statusBarNotification2, notificationChannel, str, i, str2));
            }
        }, new SmallAppGetter() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$fjUQ0MlYvEYNY4URFyljeoNyBxQ
            @Override // com.coloros.systemui.notification.helper.NotificationCenterHelper.SmallAppGetter
            public final Object get(SmallApp smallApp) {
                return Boolean.valueOf(smallApp.isFold());
            }
        }, false)).booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isFoldNorm(StatusBarNotification statusBarNotification, NotificationChannel notificationChannel, String str, int i, String str2) {
        return ((Boolean) reflectCall(notificationChannel, "isFold", false, null, null)).booleanValue();
    }

    private NotificationChannel getChannel(StatusBarNotification statusBarNotification) {
        NotificationData notificationData = sNotificationData;
        if (notificationData == null || statusBarNotification == null) {
            return null;
        }
        return notificationData.getChannel(statusBarNotification.getKey());
    }

    public String getChannelName(StatusBarNotification statusBarNotification) {
        return (String) get(statusBarNotification, new NormAppGetter() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$NotificationCenterHelper$ei3oCYrpAoM97bTPUc5aH0P3Lo8
            @Override // com.coloros.systemui.notification.helper.NotificationCenterHelper.NormAppGetter
            public final Object get(StatusBarNotification statusBarNotification2, NotificationChannel notificationChannel, String str, int i, String str2) {
                return this.f$0.getChannelNameNorm(statusBarNotification2, notificationChannel, str, i, str2);
            }
        }, new SmallAppGetter() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$BWn9B3SlEyp1KRLL911uRvaEBHc
            @Override // com.coloros.systemui.notification.helper.NotificationCenterHelper.SmallAppGetter
            public final Object get(SmallApp smallApp) {
                return smallApp.getChannelName();
            }
        }, "");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getChannelNameNorm(StatusBarNotification statusBarNotification, NotificationChannel notificationChannel, String str, int i, String str2) {
        return notificationChannel.getName().toString();
    }

    public boolean canShowBanner(StatusBarNotification statusBarNotification) {
        return ((Boolean) get(statusBarNotification, new NormAppGetter() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$NotificationCenterHelper$I1HBSb7anfXhOZwXjzm7vcNJvQE
            @Override // com.coloros.systemui.notification.helper.NotificationCenterHelper.NormAppGetter
            public final Object get(StatusBarNotification statusBarNotification2, NotificationChannel notificationChannel, String str, int i, String str2) {
                return Boolean.valueOf(this.f$0.canShowBannerNorm(statusBarNotification2, notificationChannel, str, i, str2));
            }
        }, new SmallAppGetter() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$9BAJURez2AiJbWKkIX-WlkVU8rU
            @Override // com.coloros.systemui.notification.helper.NotificationCenterHelper.SmallAppGetter
            public final Object get(SmallApp smallApp) {
                return Boolean.valueOf(smallApp.isBanner());
            }
        }, true)).booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean canShowBannerNorm(StatusBarNotification statusBarNotification, NotificationChannel notificationChannel, String str, int i, String str2) {
        return ((Boolean) reflectCall(notificationChannel, "canShowBanner", false, null, null)).booleanValue();
    }

    public int getLockscreenVisibility(StatusBarNotification statusBarNotification) {
        return ((Integer) get(statusBarNotification, new NormAppGetter() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$NotificationCenterHelper$8AcAQqnQjPDs9EgOUJojKE4h9Jo
            @Override // com.coloros.systemui.notification.helper.NotificationCenterHelper.NormAppGetter
            public final Object get(StatusBarNotification statusBarNotification2, NotificationChannel notificationChannel, String str, int i, String str2) {
                return Integer.valueOf(this.f$0.getLockscreenVisibilityNorm(statusBarNotification2, notificationChannel, str, i, str2));
            }
        }, new SmallAppGetter() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$D08Mh2twG1y69kiBCS1Hc6wA8B4
            @Override // com.coloros.systemui.notification.helper.NotificationCenterHelper.SmallAppGetter
            public final Object get(SmallApp smallApp) {
                return Integer.valueOf(smallApp.getLockscreenVisibility());
            }
        }, 1)).intValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getLockscreenVisibilityNorm(StatusBarNotification statusBarNotification, NotificationChannel notificationChannel, String str, int i, String str2) {
        return notificationChannel.getLockscreenVisibility();
    }

    public boolean isChangeableFold(StatusBarNotification statusBarNotification) {
        return ((Boolean) get(statusBarNotification, new NormAppGetter() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$NotificationCenterHelper$DuRSiycaZLuLMtFHib6smbr_J4s
            @Override // com.coloros.systemui.notification.helper.NotificationCenterHelper.NormAppGetter
            public final Object get(StatusBarNotification statusBarNotification2, NotificationChannel notificationChannel, String str, int i, String str2) {
                return Boolean.valueOf(this.f$0.isChangeableFoldNorm(statusBarNotification2, notificationChannel, str, i, str2));
            }
        }, new SmallAppGetter() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$DaVyNxPKALkuLgf1r0mGyaZhhsU
            @Override // com.coloros.systemui.notification.helper.NotificationCenterHelper.SmallAppGetter
            public final Object get(SmallApp smallApp) {
                return Boolean.valueOf(smallApp.isChangeableFold());
            }
        }, true)).booleanValue();
    }

    public boolean canShowIcon(StatusBarNotification statusBarNotification) {
        return ((Boolean) get(statusBarNotification, new NormAppGetter() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$NotificationCenterHelper$bIRi4WY4Lwy3Fs2XPOxQNXdk7Ho
            @Override // com.coloros.systemui.notification.helper.NotificationCenterHelper.NormAppGetter
            public final Object get(StatusBarNotification statusBarNotification2, NotificationChannel notificationChannel, String str, int i, String str2) {
                return Boolean.valueOf(this.f$0.canShowIconNorm(statusBarNotification2, notificationChannel, str, i, str2));
            }
        }, new SmallAppGetter() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$keqGaqzo_pJZTvfeZBuK7JVX4sI
            @Override // com.coloros.systemui.notification.helper.NotificationCenterHelper.SmallAppGetter
            public final Object get(SmallApp smallApp) {
                return Boolean.valueOf(smallApp.isShowIcon());
            }
        }, false)).booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean canShowIconNorm(StatusBarNotification statusBarNotification, NotificationChannel notificationChannel, String str, int i, String str2) {
        return ((Boolean) reflectCall(notificationChannel, "canShowIcon", false, null, null)).booleanValue();
    }

    public static void setNotificationData(NotificationData notificationData) {
        sNotificationData = notificationData;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isChangeableFoldNorm(StatusBarNotification statusBarNotification, NotificationChannel notificationChannel, String str, int i, String str2) {
        return ((Boolean) reflectCall(notificationChannel, "isChangeableFold", true, null, null)).booleanValue();
    }

    public boolean isSmallApp(StatusBarNotification statusBarNotification) {
        if (statusBarNotification == null || statusBarNotification.getNotification() == null) {
            return false;
        }
        return statusBarNotification.getNotification().extras.getBoolean("small_app", false);
    }

    public String getSmallAppPkg(StatusBarNotification statusBarNotification) {
        return (statusBarNotification == null || statusBarNotification.getNotification() == null) ? "" : statusBarNotification.getNotification().extras.getString("small_app_package", "");
    }

    public boolean isShowingStow() {
        return this.mShowingStow;
    }

    public void setShowingStow(boolean z) {
        this.mShowingStow = z;
    }

    public boolean shouldShowingStowIcon(ArrayList<NotificationEntry> arrayList) {
        if (arrayList != null && !isShowingStow()) {
            Iterator<NotificationEntry> it = arrayList.iterator();
            while (it.hasNext()) {
                if (shouldStowed(it.next().notification)) {
                    return true;
                }
            }
        }
        return false;
    }

    private <T> T get(StatusBarNotification statusBarNotification, NormAppGetter<T> normAppGetter, SmallAppGetter<T> smallAppGetter, T t) {
        if (statusBarNotification != null) {
            try {
                if (isSmallApp(statusBarNotification)) {
                    SmallApp smallApp = SmallAppUtil.getSmallApp(this.mContext, getSmallAppPkg(statusBarNotification));
                    if (smallApp != null) {
                        t = smallAppGetter.get(smallApp);
                    }
                } else {
                    String packageName = statusBarNotification.getPackageName();
                    int uid = statusBarNotification.getUid();
                    String channelId = statusBarNotification.getNotification().getChannelId();
                    NotificationChannel channel = getChannel(statusBarNotification);
                    if (channel != null) {
                        t = normAppGetter.get(statusBarNotification, channel, packageName, uid, channelId);
                    }
                }
            } catch (Exception e) {
                log("Notification--get: error:" + e.getMessage() + "->" + statusBarNotification);
            }
        }
        return t;
    }

    private <T> void set(StatusBarNotification statusBarNotification, NormAppSetter<T> normAppSetter, SmallAppSetter smallAppSetter, T t) {
        if (statusBarNotification != null) {
            try {
                if (isSmallApp(statusBarNotification)) {
                    SmallApp smallApp = SmallAppUtil.getSmallApp(this.mContext, getSmallAppPkg(statusBarNotification));
                    if (smallApp != null) {
                        smallAppSetter.set(smallApp, t);
                        SmallAppUtil.updateSmallApp(this.mContext, smallApp);
                    }
                } else {
                    normAppSetter.set(statusBarNotification.getPackageName(), statusBarNotification.getUid(), statusBarNotification.getNotification().getChannelId(), t);
                }
            } catch (Exception e) {
                log("set: error:" + e.getMessage() + "->" + statusBarNotification);
            }
        }
    }

    private static void log(String str) {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--" + str);
    }

    private static void log(String str, Throwable th) {
        if (th != null) {
            LogUtil.trace(LogUtil.TAG_NOTIFICATION, TAG, "Notification--" + str, th);
            return;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification--" + str);
    }

    public static <R> R reflectCall(Object obj, String str, R r, Class<?>[] clsArr, Object[] objArr) {
        try {
            R r2 = (R) obj.getClass().getMethod(str, clsArr).invoke(obj, objArr);
            if (r2 != null) {
                return r2;
            }
            reflectException("this method returned NULL", obj, str, r, clsArr, objArr);
            return r;
        } catch (Exception e) {
            log("reflect error:" + e.getMessage());
            reflectException(e.getMessage(), obj, str, r, clsArr, objArr);
            return r;
        }
    }

    private static <R> void reflectException(String str, Object obj, String str2, R r, Class<?>[] clsArr, Object[] objArr) {
        log("reflectCallException: " + str + "-->object=" + obj + ",method=" + str2 + ",forNullOrExceptionReturn=" + r + ",clazz=" + Arrays.toString(clsArr) + ",args=" + Arrays.toString(objArr), null);
    }

    public int checkEntryInStowMap(StatusBarNotification statusBarNotification) {
        if (statusBarNotification != null && statusBarNotification.getNotification() != null) {
            String stowMapKey = getStowMapKey(statusBarNotification);
            if (!sStowRecord.containsKey(stowMapKey)) {
                int stowOption = getStowOption(statusBarNotification);
                sStowRecord.put(stowMapKey, Integer.valueOf(stowOption));
                return stowOption;
            }
            return sStowRecord.get(stowMapKey).intValue();
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "ERROR!! checkEntryInStowMap !! null notification");
        return 0;
    }

    private class ManagerConnection implements ServiceConnection {
        public ManagerConnection() {
        }

        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            INotificationCenter unused = NotificationCenterHelper.sINotificationCenter = INotificationCenter.Stub.asInterface(iBinder);
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            INotificationCenter unused = NotificationCenterHelper.sINotificationCenter = null;
            NotificationCenterHelper.this.bindInHandler();
        }
    }
}
