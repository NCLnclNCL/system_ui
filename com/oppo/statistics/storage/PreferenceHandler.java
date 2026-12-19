package com.oppo.statistics.storage;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import com.oppo.statistics.util.ApkInfoUtil;

/* JADX INFO: loaded from: classes.dex */
public class PreferenceHandler {
    public static final String ACTIVITY_END_TIME = "activity.end.time";
    public static final String ACTIVITY_START_TIME = "activity.start.time";
    public static final String CURRENT_ACTIVITY = "current.activity";
    public static final String EVENT_START = "event.start";
    public static final String KVEVENT_START = "kv.start";
    public static final String PAGEVISIT_DURATION = "pagevisit.duration";
    public static final String PAGEVISIT_ROUTES = "pagevisit.routes";
    public static final String PAGEVISIT_START_TIME = "pagevisit.start.time";
    public static final String SESSION_TIMEOUT = "session.timeout";
    public static final int SESSION_TIMEOUT_DEFAULT = 30;
    public static final String SSOID = "ssoid";

    public static SharedPreferences getSettingPref(Context context) {
        if (context == null) {
            return null;
        }
        return context.getSharedPreferences("nearme_setting_" + ApkInfoUtil.getPackageName(context), 0);
    }

    public static void setLong(Context context, String str, long j) {
        SharedPreferences settingPref;
        if (context == null || TextUtils.isEmpty(str) || (settingPref = getSettingPref(context)) == null) {
            return;
        }
        SharedPreferences.Editor editorEdit = settingPref.edit();
        editorEdit.putLong(str, j);
        editorEdit.apply();
    }

    public static long getLong(Context context, String str, long j) {
        SharedPreferences settingPref;
        return (context == null || TextUtils.isEmpty(str) || (settingPref = getSettingPref(context)) == null) ? j : settingPref.getLong(str, j);
    }

    public static void setString(Context context, String str, String str2) {
        SharedPreferences settingPref;
        if (context == null || TextUtils.isEmpty(str) || (settingPref = getSettingPref(context)) == null) {
            return;
        }
        SharedPreferences.Editor editorEdit = settingPref.edit();
        editorEdit.putString(str, str2);
        editorEdit.apply();
    }

    public static String getString(Context context, String str, String str2) {
        SharedPreferences settingPref;
        return (context == null || TextUtils.isEmpty(str) || (settingPref = getSettingPref(context)) == null) ? str2 : settingPref.getString(str, str2);
    }

    public static SharedPreferences getFunctionPref(Context context) {
        if (context == null) {
            return null;
        }
        return context.getSharedPreferences("nearme_func_" + ApkInfoUtil.getPackageName(context), 0);
    }

    public static String getPageVisitRoutes(Context context) {
        SharedPreferences functionPref = getFunctionPref(context);
        return functionPref != null ? functionPref.getString(PAGEVISIT_ROUTES, "") : "";
    }

    public static void setPageVisitRoutes(Context context, String str) {
        SharedPreferences functionPref = getFunctionPref(context);
        if (functionPref != null) {
            SharedPreferences.Editor editorEdit = functionPref.edit();
            editorEdit.putString(PAGEVISIT_ROUTES, str);
            editorEdit.commit();
        }
    }

    public static long getActivityStartTime(Context context) {
        SharedPreferences functionPref = getFunctionPref(context);
        if (functionPref != null) {
            return functionPref.getLong(ACTIVITY_START_TIME, -1L);
        }
        return -1L;
    }

    public static void setActivityStartTime(Context context, long j) {
        SharedPreferences functionPref = getFunctionPref(context);
        if (functionPref != null) {
            SharedPreferences.Editor editorEdit = functionPref.edit();
            editorEdit.putLong(ACTIVITY_START_TIME, j);
            editorEdit.commit();
        }
    }

    public static long getActivityEndTime(Context context) {
        SharedPreferences functionPref = getFunctionPref(context);
        if (functionPref != null) {
            return functionPref.getLong(ACTIVITY_END_TIME, -1L);
        }
        return -1L;
    }

    public static void setActivityEndTime(Context context, long j) {
        SharedPreferences functionPref = getFunctionPref(context);
        if (functionPref != null) {
            SharedPreferences.Editor editorEdit = functionPref.edit();
            editorEdit.putLong(ACTIVITY_END_TIME, j);
            editorEdit.commit();
        }
    }

    public static String getCurrentActivity(Context context) {
        SharedPreferences functionPref = getFunctionPref(context);
        return functionPref != null ? functionPref.getString(CURRENT_ACTIVITY, "") : "";
    }

    public static void setCurrentActivity(Context context, String str) {
        SharedPreferences functionPref = getFunctionPref(context);
        if (functionPref != null) {
            SharedPreferences.Editor editorEdit = functionPref.edit();
            editorEdit.putString(CURRENT_ACTIVITY, str);
            editorEdit.commit();
        }
    }

    public static long getEventStart(Context context, String str, String str2) {
        SharedPreferences functionPref = getFunctionPref(context);
        if (functionPref == null) {
            return 0L;
        }
        return functionPref.getLong(EVENT_START + str + "_" + str2, 0L);
    }

    public static void setEventStart(Context context, String str, String str2, long j) {
        SharedPreferences functionPref = getFunctionPref(context);
        if (functionPref != null) {
            SharedPreferences.Editor editorEdit = functionPref.edit();
            editorEdit.putLong(EVENT_START + str + "_" + str2, j);
            editorEdit.commit();
        }
    }

    public static String getKVEventStart(Context context, String str, String str2) {
        SharedPreferences functionPref = getFunctionPref(context);
        if (functionPref == null) {
            return "";
        }
        return functionPref.getString(KVEVENT_START + str + "_" + str2, "");
    }

    public static void setKVEventStart(Context context, String str, String str2, String str3) {
        SharedPreferences functionPref = getFunctionPref(context);
        if (functionPref != null) {
            SharedPreferences.Editor editorEdit = functionPref.edit();
            editorEdit.putString(KVEVENT_START + str + "_" + str3, str2);
            editorEdit.commit();
        }
    }

    public static int getPageVisitDuration(Context context) {
        SharedPreferences functionPref = getFunctionPref(context);
        if (functionPref != null) {
            return functionPref.getInt(PAGEVISIT_DURATION, 0);
        }
        return -1;
    }

    public static void setPageVisitDuration(Context context, int i) {
        SharedPreferences functionPref = getFunctionPref(context);
        if (functionPref != null) {
            SharedPreferences.Editor editorEdit = functionPref.edit();
            editorEdit.putInt(PAGEVISIT_DURATION, i);
            editorEdit.commit();
        }
    }

    public static void setPageVisitStartTime(Context context, long j) {
        SharedPreferences functionPref = getFunctionPref(context);
        if (functionPref != null) {
            SharedPreferences.Editor editorEdit = functionPref.edit();
            editorEdit.putLong(PAGEVISIT_START_TIME, j);
            editorEdit.commit();
        }
    }

    public static long getPageVisitStartTime(Context context) {
        SharedPreferences functionPref = getFunctionPref(context);
        if (functionPref != null) {
            return functionPref.getLong(PAGEVISIT_START_TIME, 0L);
        }
        return 0L;
    }

    public static String getSsoID(Context context) {
        SharedPreferences settingPref = getSettingPref(context);
        return settingPref != null ? settingPref.getString(SSOID, "0") : "0";
    }

    public static void setSsoID(Context context, String str) {
        SharedPreferences settingPref = getSettingPref(context);
        if (settingPref != null) {
            SharedPreferences.Editor editorEdit = settingPref.edit();
            editorEdit.putString(SSOID, str);
            editorEdit.commit();
        }
    }

    public static void setSsoID(Context context) {
        SharedPreferences settingPref = getSettingPref(context);
        if (settingPref != null) {
            SharedPreferences.Editor editorEdit = settingPref.edit();
            editorEdit.putString(SSOID, "0");
            editorEdit.commit();
        }
    }

    public static void setSessionTimeout(Context context, int i) {
        SharedPreferences settingPref = getSettingPref(context);
        if (settingPref != null) {
            SharedPreferences.Editor editorEdit = settingPref.edit();
            editorEdit.putInt(SESSION_TIMEOUT, i);
            editorEdit.commit();
        }
    }

    public static int getSessionTimeout(Context context) {
        SharedPreferences settingPref = getSettingPref(context);
        if (settingPref != null) {
            return settingPref.getInt(SESSION_TIMEOUT, 30);
        }
        return 30;
    }
}
