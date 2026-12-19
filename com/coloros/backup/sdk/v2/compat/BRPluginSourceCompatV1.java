package com.coloros.backup.sdk.v2.compat;

import android.content.Context;
import android.util.SparseArray;
import com.coloros.backup.sdk.BackupAgent;
import com.coloros.backup.sdk.BackupAgentManager;
import com.coloros.backup.sdk.v2.host.BRPluginServiceInfo;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class BRPluginSourceCompatV1 {
    public static List<BRPluginServiceInfo> getBRPluginServiceInfos(Context context, int i) {
        SparseArray restoreAgentsAlwaysUpdate;
        BackupAgentManager backupAgentManager = BackupAgentManager.getInstance(context);
        if (i == 0) {
            restoreAgentsAlwaysUpdate = backupAgentManager.getBackupAgentsAlwaysUpdate();
        } else {
            restoreAgentsAlwaysUpdate = i == 1 ? backupAgentManager.getRestoreAgentsAlwaysUpdate() : null;
        }
        ArrayList arrayList = new ArrayList();
        if (restoreAgentsAlwaysUpdate != null) {
            int size = restoreAgentsAlwaysUpdate.size();
            for (int i2 = 0; i2 < size; i2++) {
                arrayList.add(new BRPluginServiceInfoCompatV1((BackupAgent) restoreAgentsAlwaysUpdate.valueAt(i2)));
            }
        }
        return arrayList;
    }
}
