package com.coloros.systemui.notification.smallApp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.SmallAppHelper;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class SmallAppUtil {
    private static final String TAG = "SystemUi_SmallAppUtil";
    public static final String URI_ALL_APP = "content://com.nearme.instant.setting/notification";
    private static final Object sLockObject = new Object();
    private static final Map<String, SmallApp> sSmallAppMap = new HashMap();

    public static void initSmallAppInfo(Context context) {
        synchronized (sLockObject) {
            sSmallAppMap.clear();
            Cursor cursorQuery = null;
            try {
                try {
                    Context currentUserContext = MultiUserContentHelper.getCurrentUserContext(context);
                    if (currentUserContext != null) {
                        context = currentUserContext;
                    }
                    cursorQuery = context.getContentResolver().query(Uri.parse(URI_ALL_APP), null, null, null, null);
                    if (cursorQuery != null && cursorQuery.moveToFirst()) {
                        do {
                            SmallApp smallAppCreateByCursor = SmallApp.createByCursor(cursorQuery);
                            if (smallAppCreateByCursor != null) {
                                sSmallAppMap.put(smallAppCreateByCursor.getPackageName(), smallAppCreateByCursor);
                            }
                        } while (cursorQuery.moveToNext());
                    }
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                } catch (Exception e) {
                    LogUtil.trace(LogUtil.TAG_COMMON, TAG, "initSmallAppInfo-e:" + e.getMessage(), e);
                    if (cursorQuery != null) {
                    }
                }
                if (LogUtil.sNormal) {
                    Log.i(TAG, "initSmallAppInfo:" + sSmallAppMap);
                }
            } catch (Throwable th) {
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                throw th;
            }
        }
    }

    public static void updateSmallAppInfo() {
        synchronized (sLockObject) {
            sSmallAppMap.clear();
        }
    }

    public static SmallApp getSmallApp(Context context, String str) {
        SmallApp smallAppFromProvider;
        SmallAppHelper smallAppHelper;
        if (TextUtils.isEmpty(str)) {
            return null;
        }
        synchronized (sLockObject) {
            smallAppFromProvider = sSmallAppMap.containsKey(str) ? sSmallAppMap.get(str) : null;
            if (smallAppFromProvider == null) {
                smallAppFromProvider = getSmallAppFromProvider(context, str);
            }
            if (smallAppFromProvider != null) {
                sSmallAppMap.put(str, smallAppFromProvider);
            }
            if (smallAppFromProvider != null && (smallAppHelper = (SmallAppHelper) NotificationCenterManager.getInstance().getHelper(SmallAppHelper.class)) != null && !smallAppHelper.ismIsRegister()) {
                smallAppHelper.initHelper(new Handler());
            }
        }
        return smallAppFromProvider;
    }

    /* JADX WARN: Code duplicated, block: B:27:0x007b  */
    public static SmallApp getSmallAppFromProvider(Context context, String str) throws Throwable {
        Cursor cursorQuery;
        SmallApp smallAppCreateByCursor = null;
        try {
            Context currentUserContext = MultiUserContentHelper.getCurrentUserContext(context);
            if (currentUserContext != null) {
                context = currentUserContext;
            }
            cursorQuery = context.getContentResolver().query(Uri.parse("content://com.nearme.instant.setting/notification/" + str), null, null, null, null);
            if (cursorQuery != null) {
                try {
                    try {
                        if (cursorQuery.moveToFirst()) {
                            smallAppCreateByCursor = SmallApp.createByCursor(cursorQuery);
                        }
                    } catch (Throwable th) {
                        th = th;
                        if (cursorQuery != null) {
                            cursorQuery.close();
                        }
                        throw th;
                    }
                } catch (Exception e) {
                    e = e;
                    LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getSmallApp-e:" + e.getMessage(), e);
                    if (cursorQuery != null) {
                    }
                    Log.i(TAG, "getSmallApp:" + smallAppCreateByCursor);
                    return smallAppCreateByCursor;
                }
            }
            if (cursorQuery != null) {
                cursorQuery.close();
            }
        } catch (Exception e2) {
            e = e2;
            cursorQuery = null;
        } catch (Throwable th2) {
            th = th2;
            cursorQuery = null;
            if (cursorQuery != null) {
                cursorQuery.close();
            }
            throw th;
        }
        Log.i(TAG, "getSmallApp:" + smallAppCreateByCursor);
        return smallAppCreateByCursor;
    }

    public static void updateSmallApp(Context context, SmallApp smallApp) {
        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put(SmallApp.NOTIFY, Boolean.valueOf(smallApp.isNotify()));
            contentValues.put(SmallApp.BADGE, Boolean.valueOf(smallApp.isBadge()));
            contentValues.put("banner", Boolean.valueOf(smallApp.isBanner()));
            contentValues.put(SmallApp.HIDEDETAIL, Boolean.valueOf(smallApp.isHideDetail()));
            contentValues.put(SmallApp.LIGHT, Boolean.valueOf(smallApp.isLight()));
            contentValues.put(SmallApp.LOCKSCREEN, Boolean.valueOf(smallApp.isLockScreen()));
            contentValues.put(SmallApp.VIBRATE, Boolean.valueOf(smallApp.isVibrate()));
            contentValues.put(SmallApp.PRIORITY, Boolean.valueOf(smallApp.isPriprity()));
            contentValues.put(SmallApp.DOT, Boolean.valueOf(smallApp.isCircleBadge()));
            contentValues.put(SmallApp.RING, Boolean.valueOf(smallApp.isSound()));
            if (!smallApp.isPropertiesOnOs6NotAvailable()) {
                contentValues.put(SmallApp.SHOW_ICON, Boolean.valueOf(smallApp.isShowIcon()));
                contentValues.put(SmallApp.CHANGEABLE_SHOW_ICON, Boolean.valueOf(smallApp.isChangeableShowIcon()));
                contentValues.put(SmallApp.FOLD, Boolean.valueOf(smallApp.isFold()));
                contentValues.put(SmallApp.CHANGEABLE_FOLD, Boolean.valueOf(smallApp.isChangeableFold()));
            }
            if (!smallApp.isPropertiesOnOs7NotAvailable()) {
                contentValues.put(SmallApp.STOW, Integer.valueOf(smallApp.getStowOption()));
            }
            Context currentUserContext = MultiUserContentHelper.getCurrentUserContext(context);
            if (currentUserContext != null) {
                context = currentUserContext;
            }
            context.getContentResolver().update(Uri.parse("content://com.nearme.instant.setting/notification/" + smallApp.getPackageName()), contentValues, null, null);
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "updateSmallApp-e:" + e.getMessage(), e);
        }
    }
}
