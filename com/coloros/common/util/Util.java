package com.coloros.common.util;

import android.app.ActivityManager;
import android.app.OppoActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.database.Cursor;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Looper;
import android.os.RemoteException;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.IOppoWindowManagerImpl;
import android.view.OppoWindowManager;
import android.view.WindowManager;
import android.view.WindowManagerGlobal;
import androidx.slice.core.SliceHints;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.color.commons.text.SensitiveWordsUpdate;
import com.color.compat.view.WindowManagerNative;
import com.color.screenshot.ColorScreenshotManager;
import com.coloros.backup.sdk.v2.host.process.BREngine;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl;
import com.coloros.systemui.statusbar.utils.StatusBarUtils;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class Util {
    private static final String CHARGE_TECHNOLOGY_NODE = "/sys/class/power_supply/battery/charge_technology";
    private static final int CHARGE_TECHNOLOGY_SUPERVOOC2_NODE = 3;
    private static final int CHARGE_TECHNOLOGY_SUPERVOOC_NODE = 2;
    public static final String COLUMN_NAME_XML = "xml";
    private static final String CONFIG_VERSION = "systembar_config_version";
    public static final int DISPLAY_SIZE_LARGE = 2;
    public static final int DISPLAY_SIZE_NORMAL = 1;
    public static final int DISPLAY_SIZE_SMALL = 0;
    public static final int DISPLAY_SIZE_UNKNOWN = -1;
    private static final String PATTERN = "yyyy-MM-dd HH:mm:ss";
    public static final String QUICK_SETTINGS_TILE_NAME = "sys_systemui_quicksettingstile_blacklist.xml";
    private static final String XML_KEY_VERSION = "version";
    private static Boolean sIsLeftHoleExist;
    public static final Uri ROM_UPDATE_CONTENT_URI = Uri.parse(SensitiveWordsUpdate.NOTE_SENSITIVE_WORDS_URI);
    private static boolean sIsSupportSupervooc = false;
    private static boolean sIsSupportSupervooc2 = false;

    public static void loadUtilOption() {
        int numericValue = Character.getNumericValue(readNode(CHARGE_TECHNOLOGY_NODE));
        if (numericValue == 2) {
            sIsSupportSupervooc = true;
        } else if (numericValue == 3) {
            sIsSupportSupervooc2 = true;
        }
    }

    public static boolean isSupportSupervooc() {
        return sIsSupportSupervooc;
    }

    public static boolean isSupportSupervooc2() {
        return sIsSupportSupervooc2;
    }

    public static boolean isLandscape(Context context) {
        return context != null && context.getResources().getConfiguration().orientation == 2;
    }

    public static boolean isLeftHoleExist() {
        if (sIsLeftHoleExist == null) {
            sIsLeftHoleExist = Boolean.valueOf(RealmeFeatureOption.isRealme() && StatusBarUtils.getScreenHoleWidth() > 0);
        }
        return sIsLeftHoleExist.booleanValue();
    }

    public static String getCurrentTopAppPackageName() {
        ComponentName topActivityComponentName;
        try {
            topActivityComponentName = new OppoActivityManager().getTopActivityComponentName();
        } catch (RemoteException e) {
            LogUtil.normal(LogUtil.TAG, BREngine.TAG, "getCurrentTopAppPackageName: " + e.getMessage());
            topActivityComponentName = null;
        }
        return topActivityComponentName != null ? topActivityComponentName.getPackageName() : "";
    }

    public static String getCurrentTopActivityNameInActivityStack(Context context) {
        ComponentName topActivityComponentName;
        try {
            topActivityComponentName = new OppoActivityManager().getTopActivityComponentName();
        } catch (RemoteException e) {
            LogUtil.normal(LogUtil.TAG, BREngine.TAG, "getCurrentTopActivityNameInActivityStack： " + e.getMessage());
            topActivityComponentName = null;
        }
        return topActivityComponentName != null ? topActivityComponentName.getClassName() : "";
    }

    public static boolean isInMultiWindowMode() {
        int dockedStackSide;
        try {
            dockedStackSide = WindowManagerGlobal.getWindowManagerService().getDockedStackSide();
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, BREngine.TAG, "Failed to get dock side: " + e.getMessage(), e);
            dockedStackSide = -1;
        }
        return dockedStackSide != -1;
    }

    public static String getFocusWindow(Context context) {
        try {
            return new IOppoWindowManagerImpl().getCurrentFocus();
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, BREngine.TAG, "getFocusWindow error : " + e.getMessage(), e);
            return "";
        }
    }

    public static boolean isScreenShotEditWindow(Context context) {
        try {
            ColorScreenshotManager colorScreenshotManager = (ColorScreenshotManager) context.getSystemService("color_screenshot");
            return colorScreenshotManager != null && colorScreenshotManager.isScreenshotEdit();
        } catch (NoSuchMethodError unused) {
            LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, "ColorScreenshotManager no method isScreenshotEdit!!");
            return false;
        }
    }

    public static String getCurrTimeAsStr() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
    }

    public static boolean isInFreeformMode() {
        boolean zIsInFreeformMode;
        try {
            zIsInFreeformMode = new OppoWindowManager().isInFreeformMode();
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, BREngine.TAG, "isInFreeformMode RemoteException:" + e.getMessage(), e);
            zIsInFreeformMode = false;
        }
        Log.d(BREngine.TAG, "isInFreeformMode result:" + zIsInFreeformMode);
        return zIsInFreeformMode;
    }

    public static boolean isWindowIgnoreHomeMenuKey() {
        int focusedWindowIgnoreHomeMenuKey = WindowManagerNative.LayoutParamsNative.UNSET_ANY_KEY;
        try {
            focusedWindowIgnoreHomeMenuKey = new OppoWindowManager().getFocusedWindowIgnoreHomeMenuKey();
            LogUtil.normal(LogUtil.TAG_NAVBAR, BREngine.TAG, "isWindowIgnoreHomeMenuKey " + focusedWindowIgnoreHomeMenuKey);
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_NAVBAR, BREngine.TAG, "isWindowIgnoreHomeMenuKey e:", e);
        }
        return focusedWindowIgnoreHomeMenuKey == WindowManagerNative.LayoutParamsNative.IGNORE_HOME_MENU_KEY;
    }

    public static boolean isActivityAtTop(String str, Context context) {
        String currentTopActivityNameInActivityStack = getCurrentTopActivityNameInActivityStack(context);
        return currentTopActivityNameInActivityStack != null && currentTopActivityNameInActivityStack.equals(str);
    }

    public static Typeface getCommonColorFont() {
        try {
            return Typeface.createFromFile("/system/fonts/ColorFont-Medium.ttf");
        } catch (Exception unused) {
            return Typeface.DEFAULT;
        }
    }

    public static Intent getExplicitIntent(Context context, Intent intent) {
        List<ResolveInfo> listQueryIntentServices = context.getPackageManager().queryIntentServices(intent, 0);
        if (listQueryIntentServices == null || listQueryIntentServices.size() != 1) {
            Log.w(BREngine.TAG, "resolveInfos null or empty");
            return null;
        }
        ResolveInfo resolveInfo = listQueryIntentServices.get(0);
        ComponentName componentName = new ComponentName(resolveInfo.serviceInfo.packageName, resolveInfo.serviceInfo.name);
        Intent intent2 = new Intent(intent);
        intent2.setComponent(componentName);
        return intent2;
    }

    public static boolean isPkgInstalled(Context context, String str) {
        boolean z = false;
        try {
            if (context.getPackageManager().getApplicationInfo(str, 0) != null) {
                z = true;
            }
        } catch (PackageManager.NameNotFoundException unused) {
        }
        Log.d(BREngine.TAG, "isPkgInstalled_isPkgInstalled = " + z);
        return z;
    }

    public static int getPid(Context context, String str) {
        for (ActivityManager.RunningAppProcessInfo runningAppProcessInfo : ((ActivityManager) context.getSystemService(SliceHints.HINT_ACTIVITY)).getRunningAppProcesses()) {
            if (runningAppProcessInfo.processName.equals(str)) {
                return runningAppProcessInfo.pid;
            }
        }
        return -1;
    }

    /* JADX WARN: Code duplicated, block: B:45:0x008c A[Catch: IOException -> 0x0095, TryCatch #2 {IOException -> 0x0095, blocks: (B:43:0x0087, B:45:0x008c, B:47:0x0091), top: B:53:0x0087 }] */
    /* JADX WARN: Code duplicated, block: B:47:0x0091 A[Catch: IOException -> 0x0095, TRY_LEAVE, TryCatch #2 {IOException -> 0x0095, blocks: (B:43:0x0087, B:45:0x008c, B:47:0x0091), top: B:53:0x0087 }] */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r4v0 */
    /* JADX WARN: Type inference failed for: r4v1 */
    /* JADX WARN: Type inference failed for: r4v10 */
    /* JADX WARN: Type inference failed for: r4v11, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r4v12 */
    /* JADX WARN: Type inference failed for: r4v13 */
    /* JADX WARN: Type inference failed for: r4v14 */
    /* JADX WARN: Type inference failed for: r4v15 */
    /* JADX WARN: Type inference failed for: r4v16 */
    /* JADX WARN: Type inference failed for: r4v17 */
    /* JADX WARN: Type inference failed for: r4v18 */
    /* JADX WARN: Type inference failed for: r4v19 */
    /* JADX WARN: Type inference failed for: r4v2 */
    /* JADX WARN: Type inference failed for: r4v20 */
    /* JADX WARN: Type inference failed for: r4v3, types: [java.io.BufferedReader] */
    /* JADX WARN: Type inference failed for: r4v4 */
    /* JADX WARN: Type inference failed for: r4v5, types: [java.io.BufferedReader] */
    /* JADX WARN: Type inference failed for: r4v6, types: [java.io.BufferedReader] */
    /* JADX WARN: Type inference failed for: r4v7 */
    /* JADX WARN: Type inference failed for: r4v8 */
    /* JADX WARN: Type inference failed for: r4v9 */
    /* JADX WARN: Type inference failed for: r7v0, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r7v1 */
    /* JADX WARN: Type inference failed for: r7v10 */
    /* JADX WARN: Type inference failed for: r7v11 */
    /* JADX WARN: Type inference failed for: r7v12 */
    /* JADX WARN: Type inference failed for: r7v13, types: [java.io.InputStreamReader, java.io.Reader] */
    /* JADX WARN: Type inference failed for: r7v2, types: [java.io.InputStreamReader] */
    /* JADX WARN: Type inference failed for: r7v4, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r7v5 */
    /* JADX WARN: Type inference failed for: r7v6 */
    /* JADX WARN: Type inference failed for: r7v7 */
    /* JADX WARN: Type inference failed for: r7v8, types: [java.io.InputStreamReader] */
    /* JADX WARN: Type inference failed for: r7v9, types: [java.io.InputStreamReader] */
    public static char readNode(String str) throws Throwable {
        FileInputStream fileInputStream;
        String str2 = "readNode,final close IOException!";
        char cCharAt = 0;
        ?? line = 0;
        line = 0;
        line = 0;
        line = 0;
        line = 0;
        line = 0;
        line = 0;
        line = 0;
        line = 0;
        line = 0;
        try {
            try {
                try {
                    fileInputStream = new FileInputStream((String) str);
                    try {
                        str = new InputStreamReader(fileInputStream, StandardCharsets.UTF_8);
                        try {
                            BufferedReader bufferedReader = new BufferedReader(str);
                            try {
                                line = bufferedReader.readLine();
                                cCharAt = line != 0 ? line.charAt(0) : (char) 0;
                                bufferedReader.close();
                                str.close();
                            } catch (FileNotFoundException unused) {
                                line = bufferedReader;
                                LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, "readNode,FileNotFoundException!");
                                if (line != 0) {
                                    line.close();
                                }
                                if (str != 0) {
                                    str.close();
                                }
                                if (fileInputStream != null) {
                                }
                                StringBuilder sb = new StringBuilder();
                                str2 = "readNode, prop = ";
                                sb.append("readNode, prop = ");
                                sb.append(cCharAt);
                                str = sb.toString();
                                LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, (String) str);
                                return cCharAt;
                            } catch (IOException unused2) {
                                line = bufferedReader;
                                LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, "readNode,IOException!");
                                if (line != 0) {
                                    line.close();
                                }
                                if (str != 0) {
                                    str.close();
                                }
                                if (fileInputStream != null) {
                                }
                                StringBuilder sb2 = new StringBuilder();
                                str2 = "readNode, prop = ";
                                sb2.append("readNode, prop = ");
                                sb2.append(cCharAt);
                                str = sb2.toString();
                                LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, (String) str);
                                return cCharAt;
                            } catch (Throwable th) {
                                th = th;
                                line = bufferedReader;
                                if (line != 0) {
                                    try {
                                        line.close();
                                        if (str != 0) {
                                            str.close();
                                        }
                                        if (fileInputStream != null) {
                                            fileInputStream.close();
                                        }
                                    } catch (IOException unused3) {
                                        LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, str2);
                                        throw th;
                                    }
                                } else {
                                    if (str != 0) {
                                        str.close();
                                    }
                                    if (fileInputStream != null) {
                                        fileInputStream.close();
                                    }
                                }
                                throw th;
                            }
                        } catch (FileNotFoundException unused4) {
                        } catch (IOException unused5) {
                        }
                    } catch (FileNotFoundException unused6) {
                        str = 0;
                    } catch (IOException unused7) {
                        str = 0;
                    } catch (Throwable th2) {
                        th = th2;
                        str = 0;
                    }
                } catch (FileNotFoundException unused8) {
                    str = 0;
                    fileInputStream = null;
                } catch (IOException unused9) {
                    str = 0;
                    fileInputStream = null;
                } catch (Throwable th3) {
                    th = th3;
                    str = 0;
                    fileInputStream = null;
                }
                fileInputStream.close();
                StringBuilder sb3 = new StringBuilder();
                str2 = "readNode, prop = ";
                sb3.append("readNode, prop = ");
                sb3.append(cCharAt);
                str = sb3.toString();
                LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, (String) str);
                return cCharAt;
            } catch (Throwable th4) {
                th = th4;
            }
        } catch (IOException unused10) {
            LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, "readNode,final close IOException!");
        }
    }

    public static void saveStrToFile(Context context, String str, String str2) throws Throwable {
        if (context == null || str == null || str2 == null) {
            return;
        }
        File filesDir = context.getFilesDir();
        LogUtil.internal(LogUtil.TAG_COMMON, BREngine.TAG, "saveStrToFile: filePath.exists()" + filesDir.exists());
        if (!filesDir.exists()) {
            try {
                filesDir.mkdirs();
            } catch (Exception e) {
                LogUtil.trace(LogUtil.TAG_COMMON, BREngine.TAG, "failed create path, e = " + e.getMessage(), e);
            }
        }
        LogUtil.internal(LogUtil.TAG_COMMON, BREngine.TAG, "saveStrToFile:" + filesDir + "/" + str);
        File file = new File(filesDir, str);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e2) {
                LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, "failed write file " + e2);
            }
        }
        writeStrToFile(file, str2);
    }

    private static void writeStrToFile(File file, String str) throws Throwable {
        StringBuilder sb;
        if (file == null) {
            return;
        }
        FileOutputStream fileOutputStream = null;
        try {
            try {
                FileOutputStream fileOutputStream2 = new FileOutputStream(file);
                try {
                    fileOutputStream2.write(str.getBytes(StandardCharsets.UTF_8));
                    fileOutputStream2.flush();
                    try {
                        fileOutputStream2.close();
                    } catch (IOException e) {
                        e = e;
                        sb = new StringBuilder();
                        sb.append("failed write file ");
                        sb.append(e);
                        LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, sb.toString());
                    }
                } catch (IOException e2) {
                    e = e2;
                    fileOutputStream = fileOutputStream2;
                    LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, "failed write file " + e);
                    if (fileOutputStream != null) {
                        try {
                            fileOutputStream.close();
                        } catch (IOException e3) {
                            e = e3;
                            sb = new StringBuilder();
                            sb.append("failed write file ");
                            sb.append(e);
                            LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, sb.toString());
                        }
                    }
                } catch (IllegalArgumentException e4) {
                    e = e4;
                    fileOutputStream = fileOutputStream2;
                    LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, "failed write file " + e);
                    if (fileOutputStream != null) {
                        try {
                            fileOutputStream.close();
                        } catch (IOException e5) {
                            e = e5;
                            sb = new StringBuilder();
                            sb.append("failed write file ");
                            sb.append(e);
                            LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, sb.toString());
                        }
                    }
                } catch (IllegalStateException e6) {
                    e = e6;
                    fileOutputStream = fileOutputStream2;
                    LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, "failed write file " + e);
                    if (fileOutputStream != null) {
                        try {
                            fileOutputStream.close();
                        } catch (IOException e7) {
                            e = e7;
                            sb = new StringBuilder();
                            sb.append("failed write file ");
                            sb.append(e);
                            LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, sb.toString());
                        }
                    }
                } catch (Exception e8) {
                    e = e8;
                    fileOutputStream = fileOutputStream2;
                    LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, "failed write file " + e);
                    if (fileOutputStream != null) {
                        try {
                            fileOutputStream.close();
                        } catch (IOException e9) {
                            e = e9;
                            sb = new StringBuilder();
                            sb.append("failed write file ");
                            sb.append(e);
                            LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, sb.toString());
                        }
                    }
                } catch (Throwable th) {
                    th = th;
                    fileOutputStream = fileOutputStream2;
                    if (fileOutputStream != null) {
                        try {
                            fileOutputStream.close();
                        } catch (IOException e10) {
                            LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, "failed write file " + e10);
                        }
                    }
                    throw th;
                }
            } catch (IOException e11) {
                e = e11;
            } catch (IllegalArgumentException e12) {
                e = e12;
            } catch (IllegalStateException e13) {
                e = e13;
            } catch (Exception e14) {
                e = e14;
            }
        } catch (Throwable th2) {
            th = th2;
        }
    }

    /* JADX WARN: Code duplicated, block: B:8:0x0040 A[Catch: Exception -> 0x004f, TryCatch #0 {Exception -> 0x004f, blocks: (B:5:0x002e, B:7:0x0034, B:10:0x004a, B:8:0x0040), top: B:18:0x002e }] */
    public static String getDataFromProvider(Context context, String str) {
        Cursor cursorQuery;
        String string;
        String[] strArr = {COLUMN_NAME_XML};
        try {
            cursorQuery = context.getContentResolver().query(ROM_UPDATE_CONTENT_URI, strArr, "filtername=\"" + str + "\"", null, null);
            if (cursorQuery != null) {
                try {
                    if (cursorQuery.getCount() > 0) {
                        int columnIndex = cursorQuery.getColumnIndex(COLUMN_NAME_XML);
                        cursorQuery.moveToNext();
                        string = cursorQuery.getString(columnIndex);
                    } else {
                        LogUtil.normal(LogUtil.TAG_NAVBAR, BREngine.TAG, "The Filtrate app cursor is null !!!");
                        string = null;
                    }
                } catch (Exception unused) {
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                    LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, "We can not get Filtrate app data from provider");
                    return null;
                }
            } else {
                LogUtil.normal(LogUtil.TAG_NAVBAR, BREngine.TAG, "The Filtrate app cursor is null !!!");
                string = null;
            }
            if (cursorQuery != null) {
                cursorQuery.close();
            }
            return string;
        } catch (Exception unused2) {
            cursorQuery = null;
        }
    }

    public static String getDataVersionFromProvider(Context context, String str) {
        LogUtil.internal(LogUtil.TAG_NAVBAR, BREngine.TAG, "getDataVersionFromProvider configName:" + str);
        String string = "";
        String[] strArr = {"version"};
        Cursor cursorQuery = null;
        try {
            cursorQuery = context.getContentResolver().query(ROM_UPDATE_CONTENT_URI, strArr, "filtername=\"" + str + "\"", null, null);
            if (cursorQuery != null && cursorQuery.getCount() > 0) {
                int columnIndex = cursorQuery.getColumnIndex("version");
                cursorQuery.moveToNext();
                string = cursorQuery.getString(columnIndex);
            } else {
                LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, "Config " + str + " cursor is null !!!");
            }
            if (cursorQuery != null) {
                cursorQuery.close();
            }
        } catch (Exception unused) {
            if (cursorQuery != null) {
                cursorQuery.close();
            }
            LogUtil.normal(LogUtil.TAG_COMMON, BREngine.TAG, "We can not get data version with " + str + " from provider");
        }
        return string;
    }

    public static void setLocalVersion(Context context, String str) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(CONFIG_VERSION, 0).edit();
        editorEdit.putString("local_version", str);
        editorEdit.commit();
    }

    public static String getLocalVersion(Context context) {
        return context.getSharedPreferences(CONFIG_VERSION, 0).getString("local_version", "");
    }

    public static void setRomupdateVersion(Context context, String str, String str2) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(CONFIG_VERSION, 0).edit();
        editorEdit.putString("romupdate_version_" + str2, str);
        editorEdit.commit();
    }

    public static String getRomupdateVersion(Context context, String str) {
        return context.getSharedPreferences(CONFIG_VERSION, 0).getString("romupdate_version_" + str, "");
    }

    public static int getDisplaySizeType(Context context) {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        ((WindowManager) context.getSystemService(WindowManager.class)).getDefaultDisplay().getMetrics(displayMetrics);
        int i = displayMetrics.densityDpi;
        try {
            int initialDisplayDensity = WindowManagerGlobal.getWindowManagerService().getInitialDisplayDensity(0);
            if (i == 0 || initialDisplayDensity == 0) {
                return -1;
            }
            int i2 = i - initialDisplayDensity;
            if (i2 < 0) {
                return 0;
            }
            return i2 == 0 ? 1 : 2;
        } catch (RemoteException e) {
            LogUtil.normal(LogUtil.TAG, BREngine.TAG, e.getMessage());
            return -1;
        }
    }

    public static boolean disableHomeAndMenuInCollectFinger(Context context) {
        return OnScreenFingerprintControl.shouldNavigationBarAdjustForFingerprintIcon() && !KeyguardUpdateMonitor.getInstance(context).isKeyguardShowing() && NavBarSettingsValueProxy.getEnterFingerPrintLockPageState(context) == 1;
    }

    public static boolean checkThread() {
        return Looper.myLooper() == Looper.getMainLooper();
    }
}
