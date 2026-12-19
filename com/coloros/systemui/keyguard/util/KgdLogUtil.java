package com.coloros.systemui.keyguard.util;

import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class KgdLogUtil {
    public static void normal(String str, String str2) {
        LogUtil.normal(LogUtil.TAG_KEYGUARD, str, str2);
    }

    public static void normal(String str, LogUtil.IDebug iDebug) {
        LogUtil.normal(LogUtil.TAG_KEYGUARD, str, iDebug);
    }

    public static void wraning(String str, String str2) {
        LogUtil.wraning(LogUtil.TAG_KEYGUARD, str, str2);
    }

    public static void internal(String str, String str2) {
        LogUtil.internal(LogUtil.TAG_KEYGUARD, str, str2);
    }

    public static void internal(String str, LogUtil.IDebug iDebug) {
        LogUtil.internal(LogUtil.TAG_KEYGUARD, str, iDebug);
    }

    public static void trace(String str, String str2, Throwable th) {
        LogUtil.trace(LogUtil.TAG_KEYGUARD, str, str2, th);
    }
}
