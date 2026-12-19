package com.coloros.systemui.common.backuprestore.plugin;

import android.content.Context;
import android.text.TextUtils;
import android.util.ArraySet;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public abstract class AbsBackupRestoreProxy {
    protected final String TAG = getClass().getSimpleName();

    protected abstract ArraySet<String> loadKeys();

    protected abstract HashMap<String, String> onBackup(Context context);

    protected abstract void onRestore(Context context, HashMap<String, String> map);

    protected int getSafeIntValue(HashMap<String, String> map, String str) {
        if (map != null) {
            String str2 = map.get(str);
            if (!TextUtils.isEmpty(str2)) {
                try {
                    return Integer.parseInt(str2);
                } catch (NumberFormatException unused) {
                }
            }
        }
        return -1;
    }

    protected boolean getSafeBooleanValue(HashMap<String, String> map, String str) {
        if (map != null) {
            return Boolean.valueOf(map.get(str)).booleanValue();
        }
        return false;
    }

    protected String getSafeStringValue(HashMap<String, String> map, String str) {
        String str2;
        return (map == null || (str2 = map.get(str)) == null) ? "" : str2;
    }
}
