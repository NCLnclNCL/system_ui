package com.coloros.systemui.keyguard;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardCrashHandler {
    private static final int COUNT_TIME_INTERVAL = 60000;
    private static final String CRASH_KEY_NAME = "crash_time";
    private static final String CRASH_TIME_STAMP = "crash_time_stamp";
    private static final int MAX_CRASH_TIME = 10;
    private static final String SP_FILE_NAME = "keyguard_crash";
    private static final String TAG = "KeyguardCrashHandler";

    private static class InnerClass {
        private static final KeyguardCrashHandler INSTANCE = new KeyguardCrashHandler();

        private InnerClass() {
        }
    }

    private KeyguardCrashHandler() {
    }

    public static KeyguardCrashHandler getInstance() {
        return InnerClass.INSTANCE;
    }

    public void countCrashTimes(Context context) {
        if (KeyguardUtils.isDefaultKeyguardInSettings(context)) {
            return;
        }
        SharedPreferences sharedPreferences = context.getSharedPreferences(SP_FILE_NAME, 0);
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (jElapsedRealtime - sharedPreferences.getLong(CRASH_TIME_STAMP, jElapsedRealtime) < 60000) {
            int i = sharedPreferences.getInt(CRASH_KEY_NAME, 0);
            KgdLogUtil.normal(TAG, "countCrashTimes lastCount = " + i);
            if (i >= 10) {
                KeyguardUtils.getKeyguardUtils(context).recoverToDefaultKeyguardSettings(context);
                clear(context);
                return;
            } else {
                SharedPreferences.Editor editorEdit = sharedPreferences.edit();
                editorEdit.putInt(CRASH_KEY_NAME, i + 1);
                editorEdit.putLong(CRASH_TIME_STAMP, jElapsedRealtime);
                editorEdit.commit();
                return;
            }
        }
        clear(context);
    }

    public void clear(Context context) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(SP_FILE_NAME, 0).edit();
        editorEdit.putInt(CRASH_KEY_NAME, 0);
        editorEdit.putLong(CRASH_TIME_STAMP, SystemClock.elapsedRealtime());
        editorEdit.apply();
    }
}
