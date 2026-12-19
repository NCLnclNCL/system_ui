package com.aiunit.aon.utils.common;

import android.text.TextUtils;

/* JADX INFO: loaded from: classes.dex */
public class CVSysProp {
    private static final String DEBUG_OFF = "0";
    private static final String DEBUG_ON = "1";
    private static final String METHOD_GET = "get";
    private static final String PROPERTY_DEBUG_ON = "persist.sys.oppo.debug.on";
    private static final String SYSTEM_PROPERTIES_CLASS_NAME = "android.os.SystemProperties";
    private static final String TAG = "CVSysProp";

    private static String getProp(String str, String str2) {
        String str3 = (String) CVReflect.on(SYSTEM_PROPERTIES_CLASS_NAME).call(METHOD_GET, str, str2).get();
        return !TextUtils.isEmpty(str3) ? str3 : str2;
    }

    static boolean isDebugOn() {
        String prop = getProp(PROPERTY_DEBUG_ON, "0");
        CVLog.i(TAG, "debugOnFlag is:" + prop);
        return "1".equals(prop);
    }
}
