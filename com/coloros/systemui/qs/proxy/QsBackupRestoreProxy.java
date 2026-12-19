package com.coloros.systemui.qs.proxy;

import android.app.ActivityManager;
import android.content.Context;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.ArraySet;
import com.android.systemui.qs.QSTileHost;
import com.coloros.systemui.common.backuprestore.plugin.AbsBackupRestoreProxy;
import com.coloros.systemui.qs.helper.QSTileHostHelper;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class QsBackupRestoreProxy extends AbsBackupRestoreProxy {
    @Override // com.coloros.systemui.common.backuprestore.plugin.AbsBackupRestoreProxy
    protected ArraySet<String> loadKeys() {
        ArraySet<String> arraySet = new ArraySet<>();
        arraySet.add(QSTileHost.TILES_SETTING);
        return arraySet;
    }

    @Override // com.coloros.systemui.common.backuprestore.plugin.AbsBackupRestoreProxy
    protected HashMap<String, String> onBackup(Context context) {
        HashMap<String, String> map = new HashMap<>();
        String stringForUser = Settings.Secure.getStringForUser(context.getContentResolver(), QSTileHost.TILES_SETTING, ActivityManager.getCurrentUser());
        if (stringForUser == null) {
            stringForUser = QSTileHostHelper.getDefaultTileString(context);
        }
        map.put(QSTileHost.TILES_SETTING, stringForUser);
        return map;
    }

    @Override // com.coloros.systemui.common.backuprestore.plugin.AbsBackupRestoreProxy
    protected void onRestore(Context context, HashMap<String, String> map) {
        String safeStringValue = getSafeStringValue(map, QSTileHost.TILES_SETTING);
        if (TextUtils.isEmpty(safeStringValue)) {
            return;
        }
        Settings.Secure.putStringForUser(context.getContentResolver(), QSTileHost.TILES_SETTING, safeStringValue, ActivityManager.getCurrentUser());
    }
}
