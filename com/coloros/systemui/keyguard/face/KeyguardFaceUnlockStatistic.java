package com.coloros.systemui.keyguard.face;

import android.content.Context;
import com.coloros.systemui.keyguard.statistic.KeyguardStatistic;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardFaceUnlockStatistic {
    private static final String CODE_KEYGUARD_FACEUNLOCK_FAIL = "faceunlock_fail";
    private static final String CODE_KEYGUARD_FACEUNLOCK_START = "faceunlock_start";
    public static final String CODE_KEYGUARD_FACE_FILLLIGHT_RESULT = "face_filllight_result";

    public static void collectDataOfFaceUnlockStartEvent(final Context context, final int i) {
        KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.keyguard.face.-$$Lambda$KeyguardFaceUnlockStatistic$9AysTX9z_eCNQwpce3zO-im6fzA
            @Override // java.lang.Runnable
            public final void run() {
                KeyguardFaceUnlockStatistic.lambda$collectDataOfFaceUnlockStartEvent$0(i, context);
            }
        });
    }

    static /* synthetic */ void lambda$collectDataOfFaceUnlockStartEvent$0(int i, Context context) {
        HashMap map = new HashMap();
        map.put(CODE_KEYGUARD_FACEUNLOCK_START, String.valueOf(i));
        KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_FACEVERIFY_UNLOCK, map);
    }

    public static void collectDataOfFaceUnlockFailEvent(final Context context, final int i) {
        KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.keyguard.face.-$$Lambda$KeyguardFaceUnlockStatistic$nc2w7PbXeaZ-CcZr-h5sh0DNql8
            @Override // java.lang.Runnable
            public final void run() {
                KeyguardFaceUnlockStatistic.lambda$collectDataOfFaceUnlockFailEvent$1(i, context);
            }
        });
    }

    static /* synthetic */ void lambda$collectDataOfFaceUnlockFailEvent$1(int i, Context context) {
        HashMap map = new HashMap();
        map.put(CODE_KEYGUARD_FACEUNLOCK_FAIL, String.valueOf(i));
        KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_FACEVERIFY_UNLOCK, map);
    }

    public static void collectDataOfFaceUnlockFailEventWhileFillLight(final Context context, final boolean z, final int i) {
        if (KeyguardFaceUnlockFillLightCtrl.getInstance(context).isShow()) {
            KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.keyguard.face.-$$Lambda$KeyguardFaceUnlockStatistic$HkGhFq1XCAUNk71X5p4eoe-Yiik
                @Override // java.lang.Runnable
                public final void run() {
                    KeyguardFaceUnlockStatistic.lambda$collectDataOfFaceUnlockFailEventWhileFillLight$2(z, i, context);
                }
            });
        }
    }

    static /* synthetic */ void lambda$collectDataOfFaceUnlockFailEventWhileFillLight$2(boolean z, int i, Context context) {
        HashMap map = new HashMap();
        if (z) {
            i = -100;
        }
        map.put(CODE_KEYGUARD_FACE_FILLLIGHT_RESULT, String.valueOf(i));
        KeyguardStatistic.sendEventData(context, KeyguardStatistic.EVENT_FACE_FILLLIGHT, map);
    }
}
