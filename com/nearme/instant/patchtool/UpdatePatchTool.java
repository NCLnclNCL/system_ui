package com.nearme.instant.patchtool;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import com.heytap.instant.upgrade.log.LogHelper;
import com.heytap.instant.upgrade.stat.CdoStatManager;
import com.heytap.instant.upgrade.stat.StatEvents;
import com.heytap.instant.upgrade.util.Util;
import java.io.File;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class UpdatePatchTool {
    public static final String TAG = "upgrade_patch";

    private static int createNewPatchedFile(String str, String str2, String str3) {
        return PatchTool.patch(str, str2, str3, "", 4294967296L);
    }

    public static File createPatchedFile(Context context, File file, File file2) {
        PackageInfo packageInfo;
        CdoStatManager.onEvent(StatEvents.PatchEvents.PATCH_STARTED);
        try {
            packageInfo = context.getApplicationContext().getPackageManager().getPackageInfo(Util.getPackageName(context), 0);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            packageInfo = null;
        }
        if (packageInfo != null) {
            try {
                File file3 = new File(packageInfo.applicationInfo.sourceDir);
                if (!file2.exists()) {
                    return null;
                }
                int iCreateNewPatchedFile = createNewPatchedFile(file3.getAbsolutePath(), file.getAbsolutePath(), file2.getAbsolutePath());
                if (iCreateNewPatchedFile == 0) {
                    LogHelper.w(TAG, "patch success !");
                    CdoStatManager.onEvent(StatEvents.CATEGORY, StatEvents.PatchEvents.PATCH_SCCESS, new HashMap());
                    return file;
                }
                HashMap map = new HashMap();
                map.put(StatEvents.PatchEvents.KEY_REMARK, "patchCode : " + String.valueOf(iCreateNewPatchedFile));
                CdoStatManager.onEvent(StatEvents.CATEGORY, StatEvents.PatchEvents.PATCH_FAIL, map);
                LogHelper.w(TAG, "patch failed : " + iCreateNewPatchedFile);
            } catch (Exception e2) {
                LogHelper.w(TAG, "patch exception : " + e2);
                e2.printStackTrace();
                HashMap map2 = new HashMap();
                map2.put(StatEvents.PatchEvents.KEY_REMARK, e2.getMessage());
                CdoStatManager.onEvent(StatEvents.CATEGORY, StatEvents.PatchEvents.PATCH_FAIL, map2);
            }
        }
        return null;
    }
}
