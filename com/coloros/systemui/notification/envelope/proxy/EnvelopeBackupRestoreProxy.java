package com.coloros.systemui.notification.envelope.proxy;

import android.content.Context;
import android.util.ArraySet;
import com.coloros.systemui.common.backuprestore.plugin.AbsBackupRestoreProxy;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.EnvelopeHelper;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class EnvelopeBackupRestoreProxy extends AbsBackupRestoreProxy {
    private static final String ENVELOPE_AUTO_OPEN = "envelope_auto_open";
    private static final String ENVELOPE_COUNT = "envelope_count";
    private static final String ENVELOPE_ENABLED = "envelope_assistant_enable";
    private static final String ENVELOPE_SOUND_ENABLED = "envelope_notice_sound_enable";

    @Override // com.coloros.systemui.common.backuprestore.plugin.AbsBackupRestoreProxy
    protected ArraySet<String> loadKeys() {
        ArraySet<String> arraySet = new ArraySet<>();
        arraySet.add("envelope_assistant_enable");
        arraySet.add("envelope_notice_sound_enable");
        arraySet.add("envelope_auto_open");
        arraySet.add(ENVELOPE_COUNT);
        return arraySet;
    }

    @Override // com.coloros.systemui.common.backuprestore.plugin.AbsBackupRestoreProxy
    protected HashMap<String, String> onBackup(Context context) {
        HashMap<String, String> map = new HashMap<>();
        String string = Integer.toString(EnvelopeSettingsValueProxy.getEnvelopeAssistantEnable(context));
        String string2 = Integer.toString(EnvelopeSettingsValueProxy.getEnvelopeNoticeSoundEnable(context));
        String string3 = Integer.toString(EnvelopeSettingsValueProxy.getEnvelopeAutoOpenEnable(context));
        String string4 = Integer.toString(EnvelopeSettingsValueProxy.getEnvelopeCount(context));
        map.put("envelope_assistant_enable", string);
        map.put("envelope_notice_sound_enable", string2);
        map.put("envelope_auto_open", string3);
        int i = context.getSharedPreferences(EnvelopeHelper.ENVELOPE_PRE_KEY, 0).getInt(EnvelopeHelper.ENVELOPE_COUNT_KEY, 0);
        if (((EnvelopeHelper) NotificationCenterManager.getInstance().getHelper(EnvelopeHelper.class)).isUpgradeFromOldVersion(context)) {
            map.put(ENVELOPE_COUNT, Integer.toString(i));
        } else {
            map.put(ENVELOPE_COUNT, string4);
        }
        return map;
    }

    @Override // com.coloros.systemui.common.backuprestore.plugin.AbsBackupRestoreProxy
    protected void onRestore(Context context, HashMap<String, String> map) {
        int safeIntValue = getSafeIntValue(map, "envelope_assistant_enable");
        int safeIntValue2 = getSafeIntValue(map, "envelope_notice_sound_enable");
        int safeIntValue3 = getSafeIntValue(map, "envelope_auto_open");
        int safeIntValue4 = getSafeIntValue(map, ENVELOPE_COUNT);
        if (safeIntValue != -1) {
            EnvelopeSettingsValueProxy.setEnvelopeAssistantEnable(context, safeIntValue);
        }
        if (safeIntValue2 != -1) {
            EnvelopeSettingsValueProxy.setEnvelopeNoticeSoundEnable(context, safeIntValue2);
        }
        if (safeIntValue3 != -1) {
            EnvelopeSettingsValueProxy.setEnvelopeAutoOpenEnable(context, safeIntValue3);
        }
        if (safeIntValue4 != -1) {
            EnvelopeSettingsValueProxy.setEnvelopeCount(context, safeIntValue4);
        }
    }
}
