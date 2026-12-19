package com.coloros.systemui.keyguard.onscreenfingerprint;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.ArrayMap;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.statistic.KeyguardStatistic;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.oppo.statistics.util.TimeInfoUtil;

/* JADX INFO: loaded from: classes2.dex */
public class OnScreenFpStatistic {
    private static final String CODE_KEYGUARD_FINGERPRINT_AUTHEN_ATTEMPTS_OF_FAILED = "fingerprint_unlock_failed_attempts";
    private static final String CODE_KEYGUARD_FINGERPRINT_AUTHEN_FAILED_REASON = "fingerprint_unlock_failed_reason";
    private static final String CODE_KEYGUARD_FINGERPRINT_UNLOCK_RESULT = "fingerprint_unlock_result";
    private static final String CODE_KEYGUARD_FINGERPRINT_UNLOCK_WITH_SCREEN_STATE = "screen_state_while_fingerprint_unlock";
    private static final long COMMIT_THRESHOLD = 180000;
    private static final int DATA_COLLECT_FINGERPRINT_FAILED = 2;
    private static final int DATA_COLLECT_FINGERPRINT_SCREEN_OFF = 1;
    private static final int DATA_COLLECT_FINGERPRINT_SCREEN_ON = 2;
    private static final int DATA_COLLECT_FINGERPRINT_SUCCESS = 1;
    private static final String FP_LAST_SEND_COUNT_TIMESTAMP = "last_send_fp_count_timestamp";
    private static final String FP_SCREEN_OFF_SHOW_TOTAL_TIME = "fp_screen_off_show_total_time";
    private static final String USER_DATA_FP_COLLECTION_INFO = "user_data_fp_collection_info";
    private static long sFpShowTotalTime = -1;
    private static long sFpShowTotalTimeCommitTimestamp = -1;

    public static void onTimeChanged(final Context context) {
        KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.-$$Lambda$OnScreenFpStatistic$gtU_u249n-9liodzib5dPfieZ60
            @Override // java.lang.Runnable
            public final void run() {
                OnScreenFpStatistic.lambda$onTimeChanged$0(context);
            }
        });
    }

    static /* synthetic */ void lambda$onTimeChanged$0(Context context) {
        long jCurrentTimeMillis = System.currentTimeMillis();
        boolean zIsUnlockWithFingerprintPossible = KeyguardUpdateMonitor.getInstance(context).isUnlockWithFingerprintPossible(KeyguardUpdateMonitor.getCurrentUser());
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint() && zIsUnlockWithFingerprintPossible) {
            long fpTotalScreenOffShowTimeStamp = readFpTotalScreenOffShowTimeStamp(context);
            if (fpTotalScreenOffShowTimeStamp == 0) {
                writeFpTotalScreenOffShowTimeStamp(context);
                return;
            }
            if (jCurrentTimeMillis - fpTotalScreenOffShowTimeStamp <= TimeInfoUtil.MILLISECOND_OF_A_DAY) {
                if (fpTotalScreenOffShowTimeStamp - jCurrentTimeMillis > TimeInfoUtil.MILLISECOND_OF_A_DAY) {
                    writeFpTotalScreenOffShowTimeStamp(context);
                    return;
                }
                return;
            }
            long fpScreenOffShowTotalTime = readFpScreenOffShowTotalTime(context);
            resetFpScreenOffShowTotalTime(context);
            writeFpTotalScreenOffShowTimeStamp(context);
            ArrayMap arrayMap = new ArrayMap(1);
            arrayMap.put(KeyguardStatistic.EVENT_FP_TOTAL_SCREEN_OFF_SHOW_TIME, String.valueOf(fpScreenOffShowTotalTime));
            KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_FP_TOTAL_SCREEN_OFF_SHOW_TIME, arrayMap);
            ArrayMap arrayMap2 = new ArrayMap(1);
            arrayMap2.put(KeyguardStatistic.EVENT_FINGERPRINT_THEME_STYLE, OnScreenFingerprintBaseControl.VALUE_ANIM_PREFIX + OnScreenFingerprintOpticalAnimCtrl.getInstance(context).mThemeStyle);
            KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_FINGERPRINT_THEME_STYLE, arrayMap2);
        }
    }

    public static void collectDataOfFingerprintUnlockFailed(Context context, int i, boolean z) {
        collectDataOfFingerprintUnlockFailed(context, i, z, null);
    }

    public static void collectDataOfFingerprintUnlockFailed(Context context, int i, boolean z, CharSequence charSequence) {
        ArrayMap arrayMap = new ArrayMap();
        arrayMap.put(CODE_KEYGUARD_FINGERPRINT_UNLOCK_RESULT, String.valueOf(2));
        if (z) {
            arrayMap.put(CODE_KEYGUARD_FINGERPRINT_UNLOCK_WITH_SCREEN_STATE, String.valueOf(2));
        } else {
            arrayMap.put(CODE_KEYGUARD_FINGERPRINT_UNLOCK_WITH_SCREEN_STATE, String.valueOf(1));
        }
        arrayMap.put(CODE_KEYGUARD_FINGERPRINT_AUTHEN_FAILED_REASON, charSequence == null ? "unknown" : charSequence.toString());
        arrayMap.put(CODE_KEYGUARD_FINGERPRINT_AUTHEN_ATTEMPTS_OF_FAILED, String.valueOf(i));
        KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_FINGERPRINT_UNLOCK, arrayMap);
    }

    public static void collectDataOfFingerprintUnlockSucceed(boolean z, Context context) {
        ArrayMap arrayMap = new ArrayMap();
        if (z) {
            arrayMap.put(CODE_KEYGUARD_FINGERPRINT_UNLOCK_WITH_SCREEN_STATE, String.valueOf(2));
        } else {
            arrayMap.put(CODE_KEYGUARD_FINGERPRINT_UNLOCK_WITH_SCREEN_STATE, String.valueOf(1));
        }
        arrayMap.put(CODE_KEYGUARD_FINGERPRINT_UNLOCK_RESULT, String.valueOf(1));
        KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_FINGERPRINT_UNLOCK, arrayMap);
    }

    private static void writeFpTotalScreenOffShowTimeStamp(Context context) {
        if (context != null) {
            long jCurrentTimeMillis = System.currentTimeMillis();
            SharedPreferences.Editor editorEdit = context.getSharedPreferences(USER_DATA_FP_COLLECTION_INFO, 0).edit();
            editorEdit.putLong(FP_LAST_SEND_COUNT_TIMESTAMP, jCurrentTimeMillis);
            editorEdit.apply();
        }
    }

    private static long readFpTotalScreenOffShowTimeStamp(Context context) {
        if (context != null) {
            return context.getSharedPreferences(USER_DATA_FP_COLLECTION_INFO, 0).getLong(FP_LAST_SEND_COUNT_TIMESTAMP, 0L);
        }
        return -1L;
    }

    private static void resetFpScreenOffShowTotalTime(Context context) {
        if (context != null) {
            SharedPreferences.Editor editorEdit = context.getSharedPreferences(USER_DATA_FP_COLLECTION_INFO, 0).edit();
            editorEdit.putLong(FP_SCREEN_OFF_SHOW_TOTAL_TIME, 0L);
            editorEdit.apply();
        }
        sFpShowTotalTime = 0L;
    }

    public static void writeFpScreenOffShowTotalTime(Context context, long j) {
        if (context != null) {
            SharedPreferences sharedPreferences = context.getSharedPreferences(USER_DATA_FP_COLLECTION_INFO, 0);
            if (sFpShowTotalTime < 0) {
                sFpShowTotalTime = sharedPreferences.getLong(FP_SCREEN_OFF_SHOW_TOTAL_TIME, 0L);
                sFpShowTotalTimeCommitTimestamp = sFpShowTotalTime;
            }
            sFpShowTotalTime += j;
            long j2 = sFpShowTotalTime;
            if (j2 - sFpShowTotalTimeCommitTimestamp > COMMIT_THRESHOLD) {
                sFpShowTotalTimeCommitTimestamp = j2;
                SharedPreferences.Editor editorEdit = sharedPreferences.edit();
                editorEdit.putLong(FP_SCREEN_OFF_SHOW_TOTAL_TIME, sFpShowTotalTime);
                editorEdit.apply();
            }
        }
    }

    private static long readFpScreenOffShowTotalTime(Context context) {
        if (context != null) {
            return context.getSharedPreferences(USER_DATA_FP_COLLECTION_INFO, 0).getLong(FP_SCREEN_OFF_SHOW_TOTAL_TIME, 0L);
        }
        return -1L;
    }
}
