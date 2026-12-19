package com.coloros.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.os.Environment;
import android.os.SystemProperties;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.util.Xml;
import com.coloros.common.util.LogUtil;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.xmlpull.v1.XmlPullParser;

/* JADX INFO: loaded from: classes2.dex */
public class OppoThemeApplyUtil {
    private static final String ACTION_APPLY_THEME = "com.nearme.themespace.applytheme";
    private static final int ALREADY_DEFAULT_THEME_APPLIED = 1;
    private static final int ALREADY_DEVICE_PROVISIONED = 1;
    private static final String CUSTOMIZED_DEFAULT_THEME_PATH = "data/theme_bak/customized_theme";
    private static final String DEFAULT_PATH_THEME = "default";
    private static final String DEFAULT_THEME_APPLIED = "default_theme_applied";
    private static final String DEFAULT_THEME_PATH = "Defult_Theme";
    private static final String DEFAULT_THEME_PATH_IN_Q = "/theme_bak/customized_theme";
    private static final String INNER_THEME_DIR = "/system/media/themeInner/";
    private static final String IS_FROM_CUSTOMIZED_DEFAULT_THEME = "IS_FROM_911";
    private static final String IS_FROM_PHONE_COLOR_DEFAULT_THEME = "is_from_phone_color_default_theme";
    private static final int MAX_RETRY_COUNT = 3;
    private static final int NOT_DEFAULT_THEME_APPLIED = 0;
    private static final int NO_DEVICE_PROVISIONED = 0;
    private static final String OPPO_CUSTOM_ROOT_PATH = "/oppo_custom";
    private static final String PACKAGE_THEMESPACE = "com.heytap.themestore";
    private static final String PHONE_COLOR_MAPS_FILE_NAME = "phone_color_default_theme_maps";
    private static final String PHONE_COLOR_MAPS_FILE_SUFFIX = ".xml";
    private static final String PRJ_VERSION_FILE_NAME = "/proc/oppoVersion/prjVersion";
    private static final String PROP_DEFAULT_THEME_APPLIED = "oppo.theme.default.applied";
    private static final String PROP_HW_PHONE_COLOR = "ro.hw.phone.color";
    private static final long[] RETRY_INTERVALS = {5000, 2000};
    private static final String TAG = "OppoThemeApplyUtil";
    private static final String TAG_COLOR_DESCRIPTION = "ColorDescription";
    private static final String TAG_COLOR_DESCRIPTION_CN = "ColorDescriptionCN";
    private static final String TAG_DEFAULT_THEME = "DefaultTheme";
    private static final String TAG_PHONE_COLOR = "PhoneColor";
    private static final String TAG_PHONE_COLORS = "PhoneColors";
    private static final String THEME_FILE_SUFFIX = ".theme";
    private static final String THEME_PATH = "THEME_PATH";
    private static final String THREAD_NAME = "apply_oppo_theme";
    private static final String XML_ENCODING = "UTF-8";

    public static void checkOppoDefaultTheme(final Context context) {
        if (context == null) {
            Log.e(TAG, "checkOppoDefaultTheme: The context is null!");
        } else {
            new Thread(new Runnable() { // from class: com.coloros.utils.OppoThemeApplyUtil.1
                @Override // java.lang.Runnable
                public void run() throws Throwable {
                    boolean z;
                    String str;
                    String str2;
                    String defaultThemePath;
                    boolean z2;
                    try {
                        File file = new File(OppoThemeApplyUtil.getDefaultThemePath());
                        if (file.exists()) {
                            String[] list = file.list();
                            if (list == null || list.length <= 0) {
                                Log.w(OppoThemeApplyUtil.TAG, "run: No theme files in path of customized default theme path.");
                                z2 = false;
                            } else {
                                z2 = true;
                            }
                            z = z2;
                        } else {
                            z = false;
                        }
                        if (z) {
                            str = null;
                        } else {
                            String str3 = SystemProperties.get(OppoThemeApplyUtil.PROP_HW_PHONE_COLOR);
                            if (TextUtils.isEmpty(str3)) {
                                LogUtil.normal(LogUtil.TAG_COMMON, OppoThemeApplyUtil.TAG, "run: Not set phone color.");
                                return;
                            }
                            str = str3;
                        }
                        Log.i(OppoThemeApplyUtil.TAG, "run: isNeedCustomizedDefaultTheme = " + z + " , hwPhoneColor = " + str);
                        int i = 0;
                        Intent explicitIntent = null;
                        for (int i2 = 0; Settings.Global.getInt(context.getContentResolver(), "device_provisioned", i2) != 1; i2 = 0) {
                            if (SystemProperties.getInt(OppoThemeApplyUtil.PROP_DEFAULT_THEME_APPLIED, i2) == 1) {
                                Log.i(OppoThemeApplyUtil.TAG, "run: It is already applied default theme.");
                                return;
                            }
                            if (explicitIntent == null) {
                                explicitIntent = OppoThemeApplyUtil.getExplicitIntent(context, new Intent(OppoThemeApplyUtil.ACTION_APPLY_THEME));
                                if (explicitIntent == null) {
                                    Log.w(OppoThemeApplyUtil.TAG, "run: Has no service to apply theme.");
                                    return;
                                }
                                if (z) {
                                    defaultThemePath = OppoThemeApplyUtil.getDefaultThemePath();
                                    File file2 = new File(defaultThemePath);
                                    File[] fileArrListFiles = file2.exists() ? file2.listFiles() : null;
                                    if (fileArrListFiles != null && fileArrListFiles.length > 0) {
                                        Arrays.sort(fileArrListFiles, new ComparatorByName());
                                        int length = fileArrListFiles.length;
                                        for (int i3 = i2; i3 < length; i3++) {
                                            File file3 = fileArrListFiles[i3];
                                            if (file3.getAbsolutePath().endsWith(OppoThemeApplyUtil.THEME_FILE_SUFFIX)) {
                                                defaultThemePath = file3.getAbsolutePath();
                                                Log.w(OppoThemeApplyUtil.TAG, "defaultThemeFile = " + defaultThemePath);
                                                break;
                                            }
                                        }
                                    }
                                } else {
                                    String strFindPhoneColorDefaultTheme = OppoThemeApplyUtil.findPhoneColorDefaultTheme(str);
                                    Log.i(OppoThemeApplyUtil.TAG, "run: colorDefaultTheme = " + strFindPhoneColorDefaultTheme);
                                    if (TextUtils.isEmpty(strFindPhoneColorDefaultTheme)) {
                                        Log.e(OppoThemeApplyUtil.TAG, "run: Has no default theme! The color of phone is " + str);
                                        return;
                                    }
                                    if ("default".equals(strFindPhoneColorDefaultTheme)) {
                                        str2 = OppoThemeApplyUtil.DEFAULT_THEME_PATH;
                                    } else {
                                        str2 = OppoThemeApplyUtil.INNER_THEME_DIR + strFindPhoneColorDefaultTheme + OppoThemeApplyUtil.THEME_FILE_SUFFIX;
                                        if (!new File(str2).exists()) {
                                            Log.e(OppoThemeApplyUtil.TAG, "run: Has default theme file is not exist! defaultThemeFile = " + str2);
                                            return;
                                        }
                                    }
                                    defaultThemePath = str2;
                                    Log.i(OppoThemeApplyUtil.TAG, "run: defaultThemeFile = " + defaultThemePath);
                                }
                                explicitIntent.putExtra(OppoThemeApplyUtil.THEME_PATH, defaultThemePath);
                                explicitIntent.setPackage(OppoThemeApplyUtil.PACKAGE_THEMESPACE);
                                if (z) {
                                    explicitIntent.putExtra(OppoThemeApplyUtil.IS_FROM_CUSTOMIZED_DEFAULT_THEME, true);
                                } else {
                                    explicitIntent.putExtra(OppoThemeApplyUtil.IS_FROM_PHONE_COLOR_DEFAULT_THEME, true);
                                }
                            }
                            Intent intent = explicitIntent;
                            try {
                                context.startService(intent);
                            } catch (Exception e) {
                                LogUtil.trace(LogUtil.TAG_COMMON, OppoThemeApplyUtil.TAG, "run: Starting service got an exception! e = " + e.getMessage(), e);
                            }
                            i++;
                            Log.i(OppoThemeApplyUtil.TAG, "run: Try " + i + " time...");
                            if (i < 3) {
                                try {
                                    Thread.sleep(OppoThemeApplyUtil.RETRY_INTERVALS[i - 1]);
                                } catch (Exception e2) {
                                    LogUtil.trace(LogUtil.TAG_COMMON, OppoThemeApplyUtil.TAG, "run: Sleeping service got an exception! e = " + e2.getMessage(), e2);
                                }
                                explicitIntent = intent;
                            } else {
                                Log.i(OppoThemeApplyUtil.TAG, "run: Already retry max count!");
                                return;
                            }
                        }
                        LogUtil.normal(LogUtil.TAG_COMMON, OppoThemeApplyUtil.TAG, "run: It is already device provisioned.");
                    } catch (Exception e3) {
                        LogUtil.trace(LogUtil.TAG_COMMON, OppoThemeApplyUtil.TAG, "run: Got an exception when applying default oppo theme! e = " + e3.getMessage(), e3);
                    }
                }
            }, THREAD_NAME).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:10:0x003e  */
    /* JADX WARN: Code duplicated, block: B:29:0x00a9  */
    public static String findPhoneColorDefaultTheme(String str) throws Throwable {
        String str2;
        File file;
        String str3;
        FileInputStream fileInputStream = null;
        strNextText = null;
        String strNextText = null;
        FileInputStream fileInputStream2 = null;
        try {
            if (TextUtils.isEmpty(str)) {
                Log.d(TAG, "findPhoneColorDefaultTheme: The phoneColorName is empty!");
                return null;
            }
            try {
                String prjVersion = getPrjVersion();
                if (TextUtils.isEmpty(prjVersion)) {
                    file = null;
                } else {
                    file = new File("/system/media/themeInner/phone_color_default_theme_maps_" + prjVersion + PHONE_COLOR_MAPS_FILE_SUFFIX);
                    if (!file.exists()) {
                        file = null;
                    }
                }
                if (file == null) {
                    file = new File("/system/media/themeInner/phone_color_default_theme_maps.xml");
                    if (!file.exists()) {
                        Log.e(TAG, "findPhoneColorDefaultTheme: The phone color map file is not exists!");
                        return null;
                    }
                }
                Log.i(TAG, "findPhoneColorDefaultTheme: prjVersion = " + prjVersion + " , phoneColorMapFile = " + file);
                FileInputStream fileInputStream3 = new FileInputStream(file);
                try {
                    XmlPullParser xmlPullParserNewPullParser = Xml.newPullParser();
                    xmlPullParserNewPullParser.setInput(fileInputStream3, XML_ENCODING);
                    String str4 = null;
                    for (int eventType = xmlPullParserNewPullParser.getEventType(); eventType != 1; eventType = xmlPullParserNewPullParser.next()) {
                        if (eventType != 0 && eventType == 2) {
                            if (TAG_PHONE_COLOR.equals(xmlPullParserNewPullParser.getName())) {
                                str3 = new String(xmlPullParserNewPullParser.getAttributeValue(0));
                                if (!str.equals(str3)) {
                                    str3 = str4;
                                }
                            } else {
                                str3 = str4;
                            }
                            if (str3 != null && TAG_DEFAULT_THEME.equals(xmlPullParserNewPullParser.getName())) {
                                strNextText = xmlPullParserNewPullParser.nextText();
                            }
                            str4 = str3;
                        }
                        if (strNextText != null) {
                            break;
                        }
                    }
                    try {
                        fileInputStream3.close();
                    } catch (Exception e) {
                        LogUtil.trace(LogUtil.TAG_COMMON, TAG, "findPhoneColorDefaultTheme: Closing inputStream. e = " + e.getMessage(), e);
                    }
                    str2 = strNextText;
                } catch (Exception e2) {
                    e = e2;
                    String str5 = strNextText;
                    fileInputStream2 = fileInputStream3;
                    str2 = str5;
                    LogUtil.trace(LogUtil.TAG_COMMON, TAG, "findPhoneColorDefaultTheme: e = " + e.getMessage(), e);
                    if (fileInputStream2 != null) {
                        try {
                            fileInputStream2.close();
                        } catch (Exception e3) {
                            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "findPhoneColorDefaultTheme: Closing inputStream. e = " + e3.getMessage(), e3);
                        }
                    }
                } catch (Throwable th) {
                    th = th;
                    fileInputStream = fileInputStream3;
                    if (fileInputStream != null) {
                        try {
                            fileInputStream.close();
                        } catch (Exception e4) {
                            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "findPhoneColorDefaultTheme: Closing inputStream. e = " + e4.getMessage(), e4);
                        }
                    }
                    throw th;
                }
            } catch (Exception e5) {
                e = e5;
                str2 = null;
            }
            Log.i(TAG, "findPhoneColorDefaultTheme: defaultTheme = " + str2);
            return str2;
        } catch (Throwable th2) {
            th = th2;
        }
    }

    /* JADX WARN: Code duplicated, block: B:43:0x00a7 A[Catch: IOException -> 0x00a3, TryCatch #12 {IOException -> 0x00a3, blocks: (B:39:0x009f, B:43:0x00a7, B:45:0x00ac), top: B:89:0x009f }] */
    /* JADX WARN: Code duplicated, block: B:45:0x00ac A[Catch: IOException -> 0x00a3, TRY_LEAVE, TryCatch #12 {IOException -> 0x00a3, blocks: (B:39:0x009f, B:43:0x00a7, B:45:0x00ac), top: B:89:0x009f }] */
    /* JADX WARN: Code duplicated, block: B:58:0x00de A[Catch: IOException -> 0x00da, TryCatch #1 {IOException -> 0x00da, blocks: (B:54:0x00d6, B:58:0x00de, B:60:0x00e3), top: B:83:0x00d6 }] */
    /* JADX WARN: Code duplicated, block: B:60:0x00e3 A[Catch: IOException -> 0x00da, TRY_LEAVE, TryCatch #1 {IOException -> 0x00da, blocks: (B:54:0x00d6, B:58:0x00de, B:60:0x00e3), top: B:83:0x00d6 }] */
    /* JADX WARN: Code duplicated, block: B:70:0x0109 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:71:0x010b A[Catch: IOException -> 0x0107, TryCatch #9 {IOException -> 0x0107, blocks: (B:67:0x0103, B:71:0x010b, B:73:0x0110), top: B:87:0x0103 }] */
    /* JADX WARN: Code duplicated, block: B:73:0x0110 A[Catch: IOException -> 0x0107, TRY_LEAVE, TryCatch #9 {IOException -> 0x0107, blocks: (B:67:0x0103, B:71:0x010b, B:73:0x0110), top: B:87:0x0103 }] */
    /* JADX WARN: Code duplicated, block: B:87:0x0103 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    private static String getPrjVersion() throws Throwable {
        FileInputStream fileInputStream;
        InputStreamReader inputStreamReader;
        BufferedReader bufferedReader;
        FileInputStream fileInputStream2;
        InputStreamReader inputStreamReader2;
        StringBuilder sb;
        File file = new File(PRJ_VERSION_FILE_NAME);
        String str = "";
        if (file.exists()) {
            BufferedReader bufferedReader2 = null;
            bufferedReader2 = null;
            bufferedReader2 = null;
            bufferedReader2 = null;
            bufferedReader2 = null;
            bufferedReader2 = null;
            FileInputStream fileInputStream3 = null;
            try {
                fileInputStream2 = new FileInputStream(file);
                try {
                    inputStreamReader = new InputStreamReader(fileInputStream2, StandardCharsets.UTF_8);
                    try {
                        bufferedReader = new BufferedReader(inputStreamReader);
                        try {
                            String line = bufferedReader.readLine();
                            try {
                                bufferedReader.close();
                                inputStreamReader.close();
                                fileInputStream2.close();
                            } catch (IOException e) {
                                LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getPrjVersion: Close e = " + e.getMessage(), e);
                            }
                            str = line;
                        } catch (FileNotFoundException e2) {
                            inputStreamReader2 = inputStreamReader;
                            e = e2;
                            bufferedReader2 = bufferedReader;
                            try {
                                LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getPrjVersion: e = " + e.getMessage(), e);
                                if (bufferedReader2 != null) {
                                    try {
                                        bufferedReader2.close();
                                        if (inputStreamReader2 != null) {
                                            inputStreamReader2.close();
                                        }
                                        if (fileInputStream2 != null) {
                                            fileInputStream2.close();
                                        }
                                    } catch (IOException e3) {
                                        e = e3;
                                        sb = new StringBuilder();
                                        sb.append("getPrjVersion: Close e = ");
                                        sb.append(e.getMessage());
                                        LogUtil.trace(LogUtil.TAG_COMMON, TAG, sb.toString(), e);
                                    }
                                } else {
                                    if (inputStreamReader2 != null) {
                                        inputStreamReader2.close();
                                    }
                                    if (fileInputStream2 != null) {
                                        fileInputStream2.close();
                                    }
                                }
                            } catch (Throwable th) {
                                th = th;
                                fileInputStream = fileInputStream2;
                                inputStreamReader = inputStreamReader2;
                                if (bufferedReader2 != null) {
                                    try {
                                        bufferedReader2.close();
                                        if (inputStreamReader != null) {
                                            inputStreamReader.close();
                                        }
                                        if (fileInputStream != null) {
                                            fileInputStream.close();
                                        }
                                    } catch (IOException e4) {
                                        LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getPrjVersion: Close e = " + e4.getMessage(), e4);
                                        throw th;
                                    }
                                } else {
                                    if (inputStreamReader != null) {
                                        inputStreamReader.close();
                                    }
                                    if (fileInputStream != null) {
                                        fileInputStream.close();
                                    }
                                }
                                throw th;
                            }
                        } catch (IOException e5) {
                            e = e5;
                            fileInputStream3 = fileInputStream2;
                            try {
                                LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getPrjVersion: e = " + e.getMessage(), e);
                                if (bufferedReader != null) {
                                    try {
                                        bufferedReader.close();
                                        if (inputStreamReader != null) {
                                            inputStreamReader.close();
                                        }
                                        if (fileInputStream3 != null) {
                                            fileInputStream3.close();
                                        }
                                    } catch (IOException e6) {
                                        e = e6;
                                        sb = new StringBuilder();
                                        sb.append("getPrjVersion: Close e = ");
                                        sb.append(e.getMessage());
                                        LogUtil.trace(LogUtil.TAG_COMMON, TAG, sb.toString(), e);
                                    }
                                } else {
                                    if (inputStreamReader != null) {
                                        inputStreamReader.close();
                                    }
                                    if (fileInputStream3 != null) {
                                        fileInputStream3.close();
                                    }
                                }
                            } catch (Throwable th2) {
                                th = th2;
                                fileInputStream = fileInputStream3;
                                bufferedReader2 = bufferedReader;
                                if (bufferedReader2 != null) {
                                    bufferedReader2.close();
                                    if (inputStreamReader != null) {
                                        inputStreamReader.close();
                                    }
                                    if (fileInputStream != null) {
                                        fileInputStream.close();
                                    }
                                } else {
                                    if (inputStreamReader != null) {
                                        inputStreamReader.close();
                                    }
                                    if (fileInputStream != null) {
                                        fileInputStream.close();
                                    }
                                }
                                throw th;
                            }
                        } catch (Throwable th3) {
                            th = th3;
                            bufferedReader2 = bufferedReader;
                            inputStreamReader = inputStreamReader;
                            fileInputStream = fileInputStream2;
                            if (bufferedReader2 != null) {
                                bufferedReader2.close();
                                if (inputStreamReader != null) {
                                    inputStreamReader.close();
                                }
                                if (fileInputStream != null) {
                                    fileInputStream.close();
                                }
                            } else {
                                if (inputStreamReader != null) {
                                    inputStreamReader.close();
                                }
                                if (fileInputStream != null) {
                                    fileInputStream.close();
                                }
                            }
                            throw th;
                        }
                    } catch (FileNotFoundException e7) {
                        inputStreamReader2 = inputStreamReader;
                        e = e7;
                    } catch (IOException e8) {
                        e = e8;
                        bufferedReader = null;
                    } catch (Throwable th4) {
                        th = th4;
                    }
                } catch (FileNotFoundException e9) {
                    e = e9;
                    inputStreamReader2 = null;
                } catch (IOException e10) {
                    e = e10;
                    bufferedReader = null;
                    fileInputStream3 = fileInputStream2;
                    inputStreamReader = null;
                } catch (Throwable th5) {
                    th = th5;
                    fileInputStream = fileInputStream2;
                    inputStreamReader = null;
                }
            } catch (FileNotFoundException e11) {
                e = e11;
                fileInputStream2 = null;
                inputStreamReader2 = null;
            } catch (IOException e12) {
                e = e12;
                inputStreamReader = null;
                bufferedReader = null;
            } catch (Throwable th6) {
                th = th6;
                fileInputStream = null;
                inputStreamReader = null;
            }
        } else {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "getPrjVersion: The prjVersionFile is not exist!");
        }
        return !TextUtils.isEmpty(str) ? str.trim() : str;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Intent getExplicitIntent(Context context, Intent intent) {
        List<ResolveInfo> listQueryIntentServices = context.getPackageManager().queryIntentServices(intent, 0);
        if (listQueryIntentServices == null || listQueryIntentServices.size() != 1) {
            Log.w(TAG, "resolveInfos null or empty");
            return null;
        }
        ResolveInfo resolveInfo = listQueryIntentServices.get(0);
        ComponentName componentName = new ComponentName(resolveInfo.serviceInfo.packageName, resolveInfo.serviceInfo.name);
        Intent intent2 = new Intent(intent);
        intent2.setComponent(componentName);
        return intent2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String getDefaultThemePath() {
        File file = new File(getOppoCustomDirectory().getAbsolutePath() + DEFAULT_THEME_PATH_IN_Q);
        return file.exists() ? file.getAbsolutePath() : CUSTOMIZED_DEFAULT_THEME_PATH;
    }

    public static File getOppoCustomDirectory() {
        try {
            Method method = Environment.class.getMethod("getOppoCustomDirectory", new Class[0]);
            method.setAccessible(true);
            Object objInvoke = method.invoke(null, new Object[0]);
            if (objInvoke != null) {
                return (File) objInvoke;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new File(OPPO_CUSTOM_ROOT_PATH);
    }

    public static class ComparatorByName implements Comparator<File>, Serializable {
        @Override // java.util.Comparator
        public int compare(File file, File file2) {
            if (file.getName().compareTo(file2.getName()) > 0) {
                return 1;
            }
            return file.getName().compareTo(file2.getName()) < 0 ? -1 : 0;
        }
    }
}
