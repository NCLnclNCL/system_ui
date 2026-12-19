package com.coloros.systemui.stackdivider.proxy;

import android.content.Context;
import android.util.ArraySet;
import com.coloros.systemui.common.backuprestore.plugin.AbsBackupRestoreProxy;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class SplitScreenSettingsBackupRestoreProxy extends AbsBackupRestoreProxy {
    private static final String FINGER_SWITCH_STATE = "finger_switch_state";
    private static final String SPLIT_SCREEN_STATE = "split_screen_state";

    @Override // com.coloros.systemui.common.backuprestore.plugin.AbsBackupRestoreProxy
    protected ArraySet<String> loadKeys() {
        ArraySet<String> arraySet = new ArraySet<>();
        arraySet.add(SPLIT_SCREEN_STATE);
        arraySet.add(FINGER_SWITCH_STATE);
        return arraySet;
    }

    @Override // com.coloros.systemui.common.backuprestore.plugin.AbsBackupRestoreProxy
    protected HashMap<String, String> onBackup(Context context) {
        HashMap<String, String> map = new HashMap<>();
        String string = Integer.toString(SplitScreenSettingsValueProxy.getSplitScreenEnable(context));
        String string2 = Integer.toString(SplitScreenSettingsValueProxy.getSplitScreenFingersEnable(context));
        map.put(SPLIT_SCREEN_STATE, string);
        map.put(FINGER_SWITCH_STATE, string2);
        return map;
    }

    @Override // com.coloros.systemui.common.backuprestore.plugin.AbsBackupRestoreProxy
    protected void onRestore(Context context, HashMap<String, String> map) {
        int safeIntValue = getSafeIntValue(map, SPLIT_SCREEN_STATE);
        int safeIntValue2 = getSafeIntValue(map, FINGER_SWITCH_STATE);
        if (safeIntValue != -1) {
            SplitScreenSettingsValueProxy.setSplitScreenEnable(context, safeIntValue);
        }
        if (safeIntValue2 != -1) {
            if (safeIntValue == 0) {
                SplitScreenSettingsValueProxy.setSplitScreenFingersEnable(context, 0);
            } else {
                SplitScreenSettingsValueProxy.setSplitScreenFingersEnable(context, safeIntValue2);
            }
        }
    }
}
