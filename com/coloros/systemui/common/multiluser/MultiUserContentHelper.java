package com.coloros.systemui.common.multiluser;

import android.content.Context;
import android.content.pm.PackageManager;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.UserHandle;
import android.os.UserManager;
import android.provider.Settings;
import com.android.systemui.shared.system.ActivityManagerWrapper;
import com.coloros.common.util.LogUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
public class MultiUserContentHelper {
    private static final String TAG = "MultiUserContentHelper";
    private static volatile boolean sTraversing;
    private static final List<MultiUserContentHolder> HOLDERS_PENDING_ADD = new ArrayList();
    private static final List<MultiUserContentHolder> HOLDERS_PENDING_DELETE = new ArrayList();
    private static final List<MultiUserContentHolder> HOLDERS_REGISTERED = new ArrayList();
    private static final IMultiUserListener LISTENER = new IMultiUserListener() { // from class: com.coloros.systemui.common.multiluser.MultiUserContentHelper.1
        @Override // com.coloros.systemui.common.multiluser.IMultiUserListener
        public void onSwitched(int i) {
            MultiUserContentHelper.updateSync();
        }
    };
    private static volatile Object sLock = new Object();

    public static void registerMultiUserListener() {
        MultiUserManager.getInstance().addListener(LISTENER);
    }

    public static void registerAsSecure(Context context, String str, boolean z, ContentObserver contentObserver) {
        register(context, getSecureUri(str), z, contentObserver);
    }

    public static void registerAsSystem(Context context, String str, boolean z, ContentObserver contentObserver) {
        register(context, getSystemUri(str), z, contentObserver);
    }

    public static void registerAsGlobal(Context context, String str, boolean z, ContentObserver contentObserver) {
        register(context, getGlobalUri(str), z, contentObserver);
    }

    public static void register(Context context, Uri uri, boolean z, ContentObserver contentObserver) {
        try {
            context.getContentResolver().registerContentObserver(uri, z, contentObserver);
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "register() e = " + e.getMessage(), e);
        }
    }

    public static void register(Context context, Uri uri, boolean z, ContentObserver contentObserver, int i) {
        try {
            context.getContentResolver().registerContentObserver(uri, z, contentObserver, i);
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "register() e = " + e.getMessage(), e);
        }
    }

    public static void registerForUserSwitch(Context context, Uri uri, boolean z, ContentObserver contentObserver) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "registerForUserSwitch1()");
        unregister(context, contentObserver);
        contentObserver.onChange(false);
        register(context, uri, z, contentObserver);
        MultiUserContentHolder multiUserContentHolder = new MultiUserContentHolder(context, contentObserver, uri, z);
        synchronized (sLock) {
            if (sTraversing) {
                HOLDERS_PENDING_ADD.add(multiUserContentHolder);
            } else {
                HOLDERS_REGISTERED.add(multiUserContentHolder);
            }
        }
    }

    public static void registerForUserSwitch(Context context, Uri uri, boolean z, ContentObserver contentObserver, int i) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "registerForUserSwitch2()");
        unregister(context, contentObserver);
        contentObserver.onChange(false);
        register(context, uri, z, contentObserver, i);
        MultiUserContentHolder multiUserContentHolder = new MultiUserContentHolder(context, contentObserver, uri, z);
        multiUserContentHolder.setUserId(i);
        synchronized (sLock) {
            if (sTraversing) {
                HOLDERS_PENDING_ADD.add(multiUserContentHolder);
            } else {
                HOLDERS_REGISTERED.add(multiUserContentHolder);
            }
        }
    }

    public static void unregister(Context context, ContentObserver contentObserver) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "unregister()");
        context.getContentResolver().unregisterContentObserver(contentObserver);
        synchronized (sLock) {
            for (MultiUserContentHolder multiUserContentHolder : HOLDERS_REGISTERED) {
                if (multiUserContentHolder.isTarget(contentObserver)) {
                    if (sTraversing) {
                        HOLDERS_PENDING_DELETE.add(multiUserContentHolder);
                    } else {
                        HOLDERS_REGISTERED.remove(multiUserContentHolder);
                    }
                    return;
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void updateSync() {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "updateSync()");
        synchronized (sLock) {
            sTraversing = true;
            HOLDERS_REGISTERED.forEach(new Consumer() { // from class: com.coloros.systemui.common.multiluser.-$$Lambda$5P7Xc9pMJloc0bz9HGTYPS7ORfM
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    ((MultiUserContentHolder) obj).onUserSwitch();
                }
            });
            HOLDERS_REGISTERED.removeAll(HOLDERS_PENDING_DELETE);
            HOLDERS_REGISTERED.addAll(HOLDERS_PENDING_ADD);
            HOLDERS_PENDING_DELETE.clear();
            HOLDERS_PENDING_ADD.clear();
            sTraversing = false;
        }
    }

    public static Uri getSecureUri(String str) {
        return Settings.Secure.getUriFor(str);
    }

    public static Uri getSystemUri(String str) {
        return Settings.System.getUriFor(str);
    }

    public static Uri getGlobalUri(String str) {
        return Settings.Global.getUriFor(str);
    }

    public static int getSecureIntValue(Context context, String str, int i) {
        return getSecureIntValue(context, str, i, -2);
    }

    public static int getSecureIntValue(Context context, String str, int i, int i2) {
        return Settings.Secure.getIntForUser(context.getContentResolver(), str, i, i2);
    }

    public static void setSecureIntValue(Context context, String str, int i) {
        setSecureIntValue(context, str, i, -2);
    }

    public static void setSecureIntValue(Context context, String str, int i, int i2) {
        Settings.Secure.putIntForUser(context.getContentResolver(), str, i, i2);
    }

    public static String getSecureStringValue(Context context, String str, int i) {
        return Settings.Secure.getStringForUser(context.getContentResolver(), str, i);
    }

    public static void setSecureStringValue(Context context, String str, String str2, int i) {
        Settings.Secure.putStringForUser(context.getContentResolver(), str, str2, i);
    }

    public static int getSystemIntValue(Context context, String str, int i) {
        return getSystemIntValue(context, str, i, -2);
    }

    public static int getSystemIntValue(Context context, String str, int i, int i2) {
        return Settings.System.getIntForUser(context.getContentResolver(), str, i, i2);
    }

    public static void setSystemIntValue(Context context, String str, int i) {
        setSystemIntValue(context, str, i, -2);
    }

    public static void setSystemIntValue(Context context, String str, int i, int i2) {
        Settings.System.putIntForUser(context.getContentResolver(), str, i, i2);
    }

    public static String getSystemStringValue(Context context, String str) {
        return getSystemStringValue(context, str, -2);
    }

    public static String getSystemStringValue(Context context, String str, int i) {
        return Settings.System.getStringForUser(context.getContentResolver(), str, i);
    }

    public static void setSystemStringValue(Context context, String str, String str2) {
        setSystemStringValue(context, str, str2, -2);
    }

    public static void setSystemStringValue(Context context, String str, String str2, int i) {
        Settings.System.putStringForUser(context.getContentResolver(), str, str2, i);
    }

    public static int getGlobalIntValue(Context context, String str, int i) {
        return Settings.Global.getInt(context.getContentResolver(), str, i);
    }

    public static void setGlobalIntValue(Context context, String str, int i) {
        Settings.Global.putInt(context.getContentResolver(), str, i);
    }

    public static Context getCurrentUserContext(Context context) {
        int currentUserId = ActivityManagerWrapper.getInstance().getCurrentUserId();
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "getCurrentUserContext: contextUser=" + context.getUserId() + " currentUser=" + currentUserId);
        if (context.getUserId() == currentUserId) {
            return context;
        }
        try {
            return context.createPackageContextAsUser(context.getPackageName(), 0, UserHandle.of(currentUserId));
        } catch (PackageManager.NameNotFoundException unused) {
            return null;
        }
    }

    public static boolean isCurrentUserUnlocked(Context context) {
        int currentUserId = ActivityManagerWrapper.getInstance().getCurrentUserId();
        boolean zIsUserUnlocked = UserManager.get(context).isUserUnlocked(currentUserId);
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "isCurrentUserUnlocked: userId=" + currentUserId + " result=" + zIsUserUnlocked);
        return zIsUserUnlocked;
    }
}
