package com.coloros.systemui.keyguard.combineunlock;

import android.content.Context;
import com.coloros.systemui.keyguard.statistic.KeyguardStatistic;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardCombineUnlockStatistic {
    private static final String CODE_KEYGUARD_COMBINEUNLOCK_RESULT = "combine_unlock_result";
    public static final int COMBINE_UNLOCK_RESULT_FACE_SUCCESS = 2;
    public static final int COMBINE_UNLOCK_RESULT_FAIL = 3;
    public static final int COMBINE_UNLOCK_RESULT_FP_SUCCESS = 1;
    public static final int COMBINE_UNLOCK_RESULT_START = 0;

    public static void collectDataOfCombineUnlockResult(final Context context, final int i) {
        KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.keyguard.combineunlock.-$$Lambda$KeyguardCombineUnlockStatistic$78psVuuooHOLjA5T8fqz50C1pcE
            @Override // java.lang.Runnable
            public final void run() {
                KeyguardCombineUnlockStatistic.lambda$collectDataOfCombineUnlockResult$0(i, context);
            }
        });
    }

    static /* synthetic */ void lambda$collectDataOfCombineUnlockResult$0(int i, Context context) {
        HashMap map = new HashMap();
        map.put(CODE_KEYGUARD_COMBINEUNLOCK_RESULT, String.valueOf(i));
        KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_COMBINE_UNLOCK, map);
    }
}
