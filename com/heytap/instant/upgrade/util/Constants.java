package com.heytap.instant.upgrade.util;

import android.content.Context;
import android.text.TextUtils;
import com.heytap.instant.upgrade.exception.CheckMd5Exception;
import com.oppo.music.provider.MediaUtil;
import com.oppo.music.service.ServiceConst;

/* JADX INFO: loaded from: classes.dex */
public class Constants {
    public static final String API_CHANNEL = "2401";
    public static final String API_INNER_UPGRADE = "/upgrade/v3/inner";
    public static final String API_OAK = "a8a14c2671fc940f";
    public static final String API_SECRET = "f8b7217af4d716ed6f6a914d2440f5aa";
    public static final String APK_DOWNLOAD_DIR = ".sysdir/";
    public static final String APK_DOWNLOAD_PATH = ".sysdir/file";
    public static final int COMPLETE = 2;
    public static boolean DEBUG = false;
    public static final int DOWNLOADING = 0;
    public static String DOWNLOAD_NEW_URL = "";
    public static final String NEW_APK_FILE_PATH = ".sysdir/newApk";
    public static String PACKAGE_NAME = "";
    public static final int PATCHING_FILE = 4;
    public static final String PATCH_FILE_DOWNLOAD_PATH = ".sysdir/patchFile.patch";
    public static final int PAUSE = 1;
    public static String ROOT_SERVER_URL = null;
    public static int SERVER_DECISION = 0;
    private static final int SERVER_DEV = 2;
    private static final int SERVER_GAMMA = 3;
    private static final int SERVER_NORMAL = 0;
    private static final int SERVER_TEST = 1;
    public static String SERVER_URL = null;
    private static final String Store_Root_Dev = "https://172.17.100.23:18806";
    private static final String Store_Root_Release_CN = "https://api-cn.open.heytapmobi.com";
    private static final String Store_Root_Release_Intl = "https://api-gl.cdo.heytapmobi.com";
    private static final String Store_Root_Test_CN = "https://cn-store-test.wanyol.com";
    private static final String Store_Root_Test_Intl = "https://awsstore.wanyol.com";
    public static final String TAG = "upgrade";
    public static final int UPGRADE_MODULE_VERSION_CODE = 220;
    public static final String UPGRADE_MODULE_VERSION_NAME = "V2.2.4";

    public static String getDownloadStatusString(int i) {
        if (i == 0) {
            return MediaUtil.Download.TABLE_NAME;
        }
        if (i == 1) {
            return ServiceConst.CMD_PAUSE;
        }
        if (i != 2) {
            return i != 4 ? "unknown" : CheckMd5Exception.FILE_PATCH;
        }
        return "complete";
    }

    public static String getServerUrl(Context context) {
        if (TextUtils.isEmpty(SERVER_URL)) {
            synchronized (Constants.class) {
                if (TextUtils.isEmpty(SERVER_URL)) {
                    SERVER_URL = initServerUrl(context, SERVER_DECISION);
                }
            }
        }
        return SERVER_URL;
    }

    /* JADX WARN: Code duplicated, block: B:23:0x004c A[PHI: r7
  0x004c: PHI (r7v4 java.lang.StringBuilder) = (r7v1 java.lang.StringBuilder), (r7v10 java.lang.StringBuilder) binds: [B:39:0x007f, B:21:0x0049] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:36:0x0075 A[PHI: r7
  0x0075: PHI (r7v6 java.lang.StringBuilder) = (r7v5 java.lang.StringBuilder), (r7v9 java.lang.StringBuilder) binds: [B:35:0x0073, B:27:0x005d] A[DONT_GENERATE, DONT_INLINE]] */
    private static String initServerUrl(Context context, int i) {
        StringBuilder sb;
        if (ROOT_SERVER_URL != null) {
            return ROOT_SERVER_URL + API_INNER_UPGRADE;
        }
        String region = Util.getRegion(context);
        boolean z = (TextUtils.isEmpty(region) || region.toLowerCase().equals("cn")) ? false : true;
        String str = Store_Root_Release_Intl;
        if (i != 0) {
            String str2 = Store_Root_Test_CN;
            String str3 = Store_Root_Test_Intl;
            if (i == 1) {
                sb = new StringBuilder();
                if (z) {
                    str2 = Store_Root_Test_Intl;
                }
                sb.append(str2);
            } else if (i == 2) {
                sb = new StringBuilder();
                if (!z) {
                    str3 = Store_Root_Dev;
                }
                sb.append(str3);
            } else if (i != 3) {
                sb = new StringBuilder();
                if (!z) {
                    str = Store_Root_Release_CN;
                }
                sb.append(str);
            } else {
                sb = new StringBuilder();
                if (z) {
                    str2 = Store_Root_Test_Intl;
                }
                sb.append(str2);
            }
        } else {
            sb = new StringBuilder();
            if (!z) {
                str = Store_Root_Release_CN;
            }
            sb.append(str);
        }
        sb.append(API_INNER_UPGRADE);
        return sb.toString();
    }

    public static void setRootServiceUrl(String str) {
        ROOT_SERVER_URL = str;
    }
}
