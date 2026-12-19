package com.coloros.systemui.notification.util;

import android.app.Notification;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Bundle;
import android.os.UserHandle;
import android.service.notification.StatusBarNotification;
import android.text.TextUtils;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.android.systemui.media.NotificationPlayer;
import com.android.systemui.media.RingtonePlayer;
import com.android.systemui.statusbar.NotificationMediaManager;
import com.color.settingslib.provider.ColorSearchIndexablesContract;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.AppInfoUtil;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.aon.AonHelper;
import com.coloros.systemui.notification.helper.PrivacyHelper;
import com.oppo.music.provider.MediaUtil;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import oppo.util.OppoMultiLauncherUtil;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationUtil {
    private static final String IS_SYSTEM_SUPER_POWER_DISABLED_STRING = "oppo.superpowersave.disable";
    private static final String TAG = "Notification--Util";
    private static final String WECHAT_PKG = "com.tencent.mm";
    private static final String WECHAT_ROOM_TAG = "@chatroom";
    private static final String WECHAT_USER_KEY = "Main_User";
    public static boolean sIsSuperPowerModeSupport = true;
    private static float sKgdAnimationFraction = 1.0f;

    public static String getChannelName(StatusBarNotification statusBarNotification) {
        return "";
    }

    public static String getPathFromUri(Context context, Uri uri) throws Throwable {
        Cursor cursorQuery;
        try {
            String[] strArr = {MediaUtil.AudioThumb.AudioThumbColumns.DATA};
            cursorQuery = context.getContentResolver().query(uri, strArr, null, null, null);
            if (cursorQuery != null) {
                try {
                    if (cursorQuery.moveToFirst()) {
                        String string = cursorQuery.getString(cursorQuery.getColumnIndex(strArr[0]));
                        if (cursorQuery != null) {
                            cursorQuery.close();
                        }
                        return string;
                    }
                } catch (Exception unused) {
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                    return null;
                } catch (Throwable th) {
                    th = th;
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                    throw th;
                }
            }
            if (cursorQuery != null) {
                cursorQuery.close();
            }
            return null;
        } catch (Exception unused2) {
            cursorQuery = null;
        } catch (Throwable th2) {
            th = th2;
            cursorQuery = null;
        }
    }

    public static boolean isExternalFile(String str) {
        return str.startsWith("content://") && str.contains("media/external");
    }

    /* JADX WARN: Code duplicated, block: B:35:0x00b2 A[Catch: IOException -> 0x00ae, TRY_LEAVE, TryCatch #6 {IOException -> 0x00ae, blocks: (B:31:0x00aa, B:35:0x00b2), top: B:53:0x00aa }] */
    /* JADX WARN: Code duplicated, block: B:45:0x00d8 A[Catch: IOException -> 0x00d4, TRY_LEAVE, TryCatch #3 {IOException -> 0x00d4, blocks: (B:41:0x00d0, B:45:0x00d8), top: B:51:0x00d0 }] */
    public static String copyFileToPrivateDir(Context context, String str) throws Throwable {
        FileOutputStream fileOutputStream;
        FileInputStream fileInputStream;
        File file = new File(context.getFilesDir() + "/media");
        if (!file.exists()) {
            file.mkdirs();
        }
        File file2 = new File(str);
        String str2 = file.getPath() + "/" + file2.getName();
        try {
            fileInputStream = new FileInputStream(file2);
            try {
                fileOutputStream = new FileOutputStream(str2);
                try {
                    try {
                        byte[] bArr = new byte[1024];
                        while (true) {
                            int i = fileInputStream.read(bArr);
                            if (i > 0) {
                                fileOutputStream.write(bArr, 0, i);
                            } else {
                                try {
                                    break;
                                } catch (IOException e) {
                                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Exception: " + e.getMessage());
                                }
                            }
                            th = th;
                            if (fileInputStream != null) {
                                try {
                                    fileInputStream.close();
                                    if (fileOutputStream != null) {
                                        fileOutputStream.close();
                                    }
                                } catch (IOException e2) {
                                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Exception: " + e2.getMessage());
                                }
                            } else if (fileOutputStream != null) {
                                fileOutputStream.close();
                            }
                            throw th;
                        }
                        fileInputStream.close();
                        fileOutputStream.close();
                        return str2;
                    } catch (Throwable th) {
                        th = th;
                    }
                } catch (IOException e3) {
                    e = e3;
                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Exception: " + e.getMessage());
                    if (fileInputStream != null) {
                        try {
                            fileInputStream.close();
                            if (fileOutputStream != null) {
                                fileOutputStream.close();
                            }
                        } catch (IOException e4) {
                            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Exception: " + e4.getMessage());
                            return null;
                        }
                    } else if (fileOutputStream != null) {
                        fileOutputStream.close();
                    }
                    return null;
                }
            } catch (IOException e5) {
                e = e5;
                fileOutputStream = null;
            } catch (Throwable th2) {
                th = th2;
                fileOutputStream = null;
            }
        } catch (IOException e6) {
            e = e6;
            fileOutputStream = null;
            fileInputStream = null;
        } catch (Throwable th3) {
            th = th3;
            fileOutputStream = null;
            fileInputStream = null;
        }
    }

    /* JADX WARN: Code duplicated, block: B:33:0x006e  */
    public static String getSoundPath(Uri uri, Context context) throws Throwable {
        Cursor cursorQuery;
        if (uri == null || TextUtils.isEmpty(uri.toString())) {
            return null;
        }
        if (!uri.toString().startsWith("content://media/external/") && !uri.toString().startsWith("content://media/internal/")) {
            return uri.toString();
        }
        try {
            cursorQuery = context.getContentResolver().query(uri, new String[]{ColorSearchIndexablesContract.RawData.COLUMN_TITLE, MediaUtil.AudioThumb.AudioThumbColumns.DATA}, null, null, null);
            if (cursorQuery != null && cursorQuery != null) {
                try {
                    try {
                        if (cursorQuery.moveToFirst()) {
                            String string = cursorQuery.getString(1);
                            if (cursorQuery != null) {
                                cursorQuery.close();
                            }
                            return string;
                        }
                    } catch (Throwable th) {
                        th = th;
                        if (cursorQuery != null) {
                            cursorQuery.close();
                        }
                        throw th;
                    }
                } catch (Exception unused) {
                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "getContentResolver().query  error");
                    if (cursorQuery != null) {
                    }
                    return null;
                }
            }
            if (cursorQuery != null) {
                cursorQuery.close();
            }
        } catch (Exception unused2) {
            cursorQuery = null;
        } catch (Throwable th2) {
            th = th2;
            cursorQuery = null;
            if (cursorQuery != null) {
                cursorQuery.close();
            }
            throw th;
        }
        return null;
    }

    public String getMultiAppPkg(String str, int i) {
        if (!AppInfoUtil.isMultiAppUid(str, i)) {
            return str;
        }
        return str + NotificationConstants.MULTI_APP_SPLITER;
    }

    public static void setFraction(float f) {
        if (sKgdAnimationFraction != f) {
            sKgdAnimationFraction = f;
        }
    }

    public static float getFraction() {
        return sKgdAnimationFraction;
    }

    public static Drawable loadHeaderNotificationIcon(StatusBarNotification statusBarNotification, PackageManager packageManager, Context context, ApplicationInfo applicationInfo) {
        Icon smallIcon;
        Drawable drawableLoadDrawable;
        if (checkExtraSubtitleAppNamePremission(statusBarNotification, packageManager) && (smallIcon = statusBarNotification.getNotification().getSmallIcon()) != null && (drawableLoadDrawable = smallIcon.loadDrawable(context)) != null) {
            return drawableLoadDrawable;
        }
        try {
            ApplicationInfo applicationInfo2 = packageManager.getApplicationInfo(statusBarNotification.getPackageName(), 8192);
            Drawable drawable = packageManager.getDrawable(statusBarNotification.getPackageName(), applicationInfo2.icon, applicationInfo2);
            return drawable == null ? packageManager.getApplicationIcon(applicationInfo) : drawable;
        } catch (PackageManager.NameNotFoundException e) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "loadHeaderNotificationIcon: exception: " + e.getMessage());
            return packageManager.getApplicationIcon(applicationInfo);
        }
    }

    public static String loadHeaderAppName(StatusBarNotification statusBarNotification, PackageManager packageManager, ApplicationInfo applicationInfo) {
        if (UserHandle.getUserId(statusBarNotification.getUid()) == 999) {
            String aliasByPackage = OppoMultiLauncherUtil.getInstance().getAliasByPackage(statusBarNotification.getPackageName());
            if (!TextUtils.isEmpty(aliasByPackage)) {
                return aliasByPackage;
            }
        }
        String string = checkExtraSubtitleAppNamePremission(statusBarNotification, packageManager) ? statusBarNotification.getNotification().extras.getString("android.substName") : null;
        if (TextUtils.isEmpty(string)) {
            string = String.valueOf(packageManager.getApplicationLabel(applicationInfo));
        }
        if (TextUtils.isEmpty(string)) {
            return null;
        }
        return String.valueOf(string);
    }

    private static boolean checkExtraSubtitleAppNamePremission(StatusBarNotification statusBarNotification, PackageManager packageManager) {
        boolean z = false;
        if (statusBarNotification.getNotification().extras.containsKey("android.substName")) {
            String packageName = statusBarNotification.getPackageName();
            z = packageManager.checkPermission("android.permission.SUBSTITUTE_NOTIFICATION_APP_NAME", packageName) == 0;
            if (!z) {
                Log.w(TAG, "warning: pkg " + packageName + " attempting to substitute app name from '" + statusBarNotification.getPackageName() + "' without holding perm android.permission.SUBSTITUTE_NOTIFICATION_APP_NAME");
            }
        }
        return z;
    }

    public static boolean isSuperPowerModeAllowed(Context context) {
        sIsSuperPowerModeSupport = !context.getPackageManager().hasSystemFeature(IS_SYSTEM_SUPER_POWER_DISABLED_STRING);
        return sIsSuperPowerModeSupport;
    }

    public static long getCreationTime(Notification notification) {
        try {
            Field declaredField = Class.forName("android.app.Notification").getDeclaredField("creationTime");
            declaredField.setAccessible(true);
            return ((Long) declaredField.get(notification)).longValue();
        } catch (ClassNotFoundException | IllegalAccessException | NoSuchFieldException e) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "getCreationTime() notification error" + e.getMessage());
            return 0L;
        }
    }

    public static boolean needShowingPublicContent(StatusBarNotification statusBarNotification) {
        PrivacyHelper privacyHelper = (PrivacyHelper) NotificationCenterManager.getInstance().getHelper(PrivacyHelper.class);
        AonHelper aonHelper = (AonHelper) NotificationCenterManager.getInstance().getHelper(AonHelper.class);
        if (statusBarNotification == null || privacyHelper == null || aonHelper == null) {
            return false;
        }
        boolean zNeedEncrypted = privacyHelper.needEncrypted(statusBarNotification.getPackageName(), statusBarNotification.getUserId());
        boolean zIsAonEnable = aonHelper.isAonEnable();
        boolean zIsNotificationAonEnable = aonHelper.isNotificationAonEnable(statusBarNotification.getPackageName(), statusBarNotification.getUserId());
        if (zIsAonEnable) {
            if (zIsNotificationAonEnable) {
                if (!aonHelper.isEncryptForAon()) {
                    return false;
                }
            } else if (!zNeedEncrypted) {
                return false;
            }
        } else if (!zNeedEncrypted) {
            return false;
        }
        return true;
    }

    /* JADX WARN: Code duplicated, block: B:11:0x0043 A[PHI: r3
  0x0043: PHI (r3v4 java.lang.String) = (r3v2 java.lang.String), (r3v7 java.lang.String) binds: [B:17:0x0055, B:9:0x0036] A[DONT_GENERATE, DONT_INLINE]] */
    public static String handleWechatMessageContent(StatusBarNotification statusBarNotification, Bundle bundle) {
        String string;
        String string2;
        CharSequence[] charSequenceArray;
        String packageName = statusBarNotification.getPackageName();
        Class notificationStyle = statusBarNotification.getNotification().getNotificationStyle();
        if (bundle == null) {
            string = statusBarNotification.getNotification().extras.getString(NotificationCompat.EXTRA_TITLE) != null ? statusBarNotification.getNotification().extras.getString(NotificationCompat.EXTRA_TITLE) : "";
            if (statusBarNotification.getNotification().extras.getString(NotificationCompat.EXTRA_TEXT) != null) {
                string2 = statusBarNotification.getNotification().extras.getString(NotificationCompat.EXTRA_TEXT);
            } else {
                string2 = "";
            }
        } else {
            string = bundle.getString(NotificationCompat.EXTRA_TITLE) != null ? bundle.getString(NotificationCompat.EXTRA_TITLE) : "";
            if (bundle.getString(NotificationCompat.EXTRA_TEXT) != null) {
                string2 = bundle.getString(NotificationCompat.EXTRA_TEXT);
            } else {
                string2 = "";
            }
        }
        if (!"com.tencent.mm".equals(packageName) || statusBarNotification.getNotification().contentIntent == null || statusBarNotification.getNotification().contentIntent.getIntent() == null) {
            return (!Notification.InboxStyle.class.equals(notificationStyle) || bundle == null || (charSequenceArray = bundle.getCharSequenceArray(NotificationCompat.EXTRA_TEXT_LINES)) == null || charSequenceArray.length <= 0) ? string2 : charSequenceArray[charSequenceArray.length - 1].toString();
        }
        try {
            String stringExtra = statusBarNotification.getNotification().contentIntent.getIntent().getStringExtra("Main_User");
            if (!TextUtils.isEmpty(stringExtra) && !stringExtra.contains("@chatroom") && !TextUtils.isEmpty(string) && !TextUtils.isEmpty(string2)) {
                return string2.replace(string, "");
            }
        } catch (Exception unused) {
        }
        return string2;
    }

    public static void updateNotificationDebugLog() {
        if (LogUtil.sNormal) {
            NotificationPlayer.DEBUG = true;
            RingtonePlayer.LOGD = true;
        } else {
            NotificationPlayer.DEBUG = false;
            RingtonePlayer.LOGD = false;
        }
        if (FeatureOption.isPanicVersion()) {
            NotificationMediaManager.DEBUG_MEDIA = true;
        } else {
            NotificationMediaManager.DEBUG_MEDIA = false;
        }
    }
}
