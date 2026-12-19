package com.color.compat.app.backup;

import android.app.backup.BackupAgent;
import android.content.Context;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.app.backup.BackupAgentWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class BackupAgentNative {
    private static final String TAG = "BackupAgentNative";

    private BackupAgentNative() {
    }

    @RequiresApi(api = 29)
    public static void attach(BackupAgent backupAgent, Context context) {
        try {
            if (VersionUtils.isQ()) {
                BackupAgentWrapper.attach(backupAgent, context);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }
}
