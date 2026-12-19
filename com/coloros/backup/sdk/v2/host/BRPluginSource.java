package com.coloros.backup.sdk.v2.host;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.AssetManager;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.backup.sdk.v2.common.plugin.BRPluginConfig;
import com.coloros.backup.sdk.v2.common.plugin.BRPluginConfigParser;
import com.coloros.backup.sdk.v2.common.utils.BRLog;
import com.coloros.backup.sdk.v2.common.utils.FileUtils;
import com.coloros.backup.sdk.v2.compat.BRPluginSourceCompatV1;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class BRPluginSource {
    private static final String ASSETS_PLUGINS_PATH = "br_plugins";
    public static final String BR_BASE_DIR = "br_cache";
    private static final String BR_SERVICE = "com.coloros.br.service";
    public static final int COLOROS = 1;
    public static final String LOCAL_PLUGINS_DIR = "local_plugins";
    private static final String TAG = "BRPluginSource";
    public static final int THIRD = 2;
    private static BRPluginConfig[] sBRPluginConfigs;
    private static HashMap<String, List<BRPluginServiceInfo>> sChildPlugins;
    private static List<BRPluginServiceInfo> sNormalOrParentPlugins;

    /* JADX WARN: Code duplicated, block: B:118:0x024e A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:148:0x0273 A[SYNTHETIC] */
    public static BRPluginConfig[] getLocalBRPlugins(Context context, String str) throws Throwable {
        String[] list;
        String[] list2;
        int i;
        Throwable th;
        InputStream inputStreamOpen;
        String[] strArr;
        String str2 = "br_plugins/";
        BRPluginConfig[] bRPluginConfigArr = sBRPluginConfigs;
        if (bRPluginConfigArr != null) {
            return bRPluginConfigArr;
        }
        File fileInitBaseFolder = initBaseFolder(context);
        int i2 = 0;
        BRPluginConfig[] bRPluginConfigArr2 = new BRPluginConfig[0];
        ArrayList arrayList = new ArrayList();
        try {
            list = context.getAssets().list(ASSETS_PLUGINS_PATH);
        } catch (IOException e) {
            BRLog.w(TAG, "get local br plugins path error." + e.getMessage());
            list = null;
        }
        if (list == null) {
            return bRPluginConfigArr2;
        }
        int length = list.length;
        for (int i3 = 0; i3 < length; i3++) {
            BRLog.d(TAG, list[i3]);
            try {
                list2 = context.getAssets().list(str2 + list[i3]);
            } catch (IOException e2) {
                BRLog.w(TAG, "list local br plugins path error." + e2.getMessage());
                list2 = null;
            }
            if (list2 == null) {
                return bRPluginConfigArr2;
            }
            int length2 = list2.length;
            int i4 = i2;
            while (i4 < length2) {
                if (list2[i4].endsWith(".config")) {
                    BRLog.d(TAG, list2[i4]);
                    try {
                        try {
                            AssetManager assets = context.getAssets();
                            StringBuilder sb = new StringBuilder();
                            sb.append(str2);
                            try {
                                sb.append(list[i3]);
                                sb.append("/");
                                sb.append(list2[i4]);
                                inputStreamOpen = assets.open(sb.toString());
                                try {
                                    try {
                                        BRPluginConfig bRPluginConfig = BRPluginConfigParser.parse(inputStreamOpen);
                                        if (bRPluginConfig != null) {
                                            arrayList.add(bRPluginConfig);
                                            bRPluginConfigArr2 = bRPluginConfigArr2;
                                            try {
                                                String[] dexs = bRPluginConfig.getDexs();
                                                BRLog.d(TAG, "add success");
                                                if (dexs != null && dexs.length > 0) {
                                                    length = length;
                                                    try {
                                                        ArrayList arrayList2 = new ArrayList();
                                                        length2 = length2;
                                                        try {
                                                            StringBuilder sb2 = new StringBuilder();
                                                            arrayList = arrayList;
                                                            try {
                                                                sb2.append(fileInitBaseFolder.getAbsoluteFile());
                                                                sb2.append(File.separator);
                                                                sb2.append(str);
                                                                sb2.append(File.separator);
                                                                sb2.append(bRPluginConfig.getUniqueID());
                                                                File file = new File(sb2.toString());
                                                                FileUtils.mkdirs(file);
                                                                FileUtils.setPermissionsReadOnly(fileInitBaseFolder + File.separator + str);
                                                                FileUtils.setPermissionsReadOnly(file.getAbsolutePath());
                                                                int length3 = dexs.length;
                                                                int i5 = 0;
                                                                while (i5 < length3) {
                                                                    String str3 = dexs[i5];
                                                                    fileInitBaseFolder = fileInitBaseFolder;
                                                                    try {
                                                                        StringBuilder sb3 = new StringBuilder();
                                                                        sb3.append(str2);
                                                                        strArr = dexs;
                                                                        try {
                                                                            sb3.append(list[i3]);
                                                                            sb3.append("/");
                                                                            sb3.append(str3);
                                                                            BRLog.d(TAG, sb3.toString());
                                                                            AssetManager assets2 = context.getAssets();
                                                                            StringBuilder sb4 = new StringBuilder();
                                                                            sb4.append(str2);
                                                                            str2 = str2;
                                                                            try {
                                                                                sb4.append(list[i3]);
                                                                                sb4.append("/");
                                                                                sb4.append(str3);
                                                                                InputStream inputStreamOpen2 = assets2.open(sb4.toString());
                                                                                String str4 = file + File.separator + str3;
                                                                                FileUtils.copyFile(inputStreamOpen2, str4);
                                                                                FileUtils.setPermissionsReadOnly(str4);
                                                                                arrayList2.add(str4);
                                                                            } catch (IOException e3) {
                                                                                e = e3;
                                                                                e.printStackTrace();
                                                                            }
                                                                        } catch (IOException e4) {
                                                                            e = e4;
                                                                            str2 = str2;
                                                                        }
                                                                    } catch (IOException e5) {
                                                                        e = e5;
                                                                        str2 = str2;
                                                                        strArr = dexs;
                                                                    }
                                                                    try {
                                                                        i5++;
                                                                        fileInitBaseFolder = fileInitBaseFolder;
                                                                        dexs = strArr;
                                                                        str2 = str2;
                                                                    } catch (IOException e6) {
                                                                        e = e6;
                                                                        i = 0;
                                                                        e.printStackTrace();
                                                                        if (inputStreamOpen != null) {
                                                                            try {
                                                                                inputStreamOpen.close();
                                                                            } catch (IOException e7) {
                                                                                e7.printStackTrace();
                                                                            }
                                                                        }
                                                                        i4++;
                                                                        i2 = i;
                                                                        bRPluginConfigArr2 = bRPluginConfigArr2;
                                                                        length = length;
                                                                        length2 = length2;
                                                                        arrayList = arrayList;
                                                                        fileInitBaseFolder = fileInitBaseFolder;
                                                                        str2 = str2;
                                                                        str = str;
                                                                    }
                                                                }
                                                                str2 = str2;
                                                                fileInitBaseFolder = fileInitBaseFolder;
                                                                i = 0;
                                                                try {
                                                                    bRPluginConfig.putValue(BRPluginConfig.DEX_PATHS, (String[]) arrayList2.toArray(new String[0]));
                                                                } catch (IOException e8) {
                                                                    e = e8;
                                                                    e.printStackTrace();
                                                                    if (inputStreamOpen != null) {
                                                                        inputStreamOpen.close();
                                                                    }
                                                                }
                                                            } catch (IOException e9) {
                                                                e = e9;
                                                                str2 = str2;
                                                                fileInitBaseFolder = fileInitBaseFolder;
                                                            }
                                                        } catch (IOException e10) {
                                                            e = e10;
                                                            str2 = str2;
                                                            fileInitBaseFolder = fileInitBaseFolder;
                                                            arrayList = arrayList;
                                                        }
                                                    } catch (IOException e11) {
                                                        e = e11;
                                                        str2 = str2;
                                                        fileInitBaseFolder = fileInitBaseFolder;
                                                        length2 = length2;
                                                        i = 0;
                                                        e.printStackTrace();
                                                        if (inputStreamOpen != null) {
                                                            inputStreamOpen.close();
                                                        }
                                                        i4++;
                                                        i2 = i;
                                                        bRPluginConfigArr2 = bRPluginConfigArr2;
                                                        length = length;
                                                        length2 = length2;
                                                        arrayList = arrayList;
                                                        fileInitBaseFolder = fileInitBaseFolder;
                                                        str2 = str2;
                                                        str = str;
                                                    }
                                                } else {
                                                    str2 = str2;
                                                    fileInitBaseFolder = fileInitBaseFolder;
                                                    arrayList = arrayList;
                                                    length = length;
                                                    length2 = length2;
                                                    i = 0;
                                                    BRLog.w(TAG, "dexs is null");
                                                }
                                            } catch (IOException e12) {
                                                e = e12;
                                                length = length;
                                                length2 = length2;
                                                i = 0;
                                                e.printStackTrace();
                                                if (inputStreamOpen != null) {
                                                    inputStreamOpen.close();
                                                }
                                                i4++;
                                                i2 = i;
                                                bRPluginConfigArr2 = bRPluginConfigArr2;
                                                length = length;
                                                length2 = length2;
                                                arrayList = arrayList;
                                                fileInitBaseFolder = fileInitBaseFolder;
                                                str2 = str2;
                                                str = str;
                                            }
                                        } else {
                                            str2 = str2;
                                            fileInitBaseFolder = fileInitBaseFolder;
                                            bRPluginConfigArr2 = bRPluginConfigArr2;
                                            arrayList = arrayList;
                                            length = length;
                                            length2 = length2;
                                            i = 0;
                                            BRLog.w(TAG, "BRPluginConfigParser.parse(inputStream) failed:" + list[i3] + "/" + list2[i4]);
                                        }
                                        if (inputStreamOpen != null) {
                                            inputStreamOpen.close();
                                        }
                                    } catch (Throwable th2) {
                                        th = th2;
                                        if (inputStreamOpen != null) {
                                            try {
                                                inputStreamOpen.close();
                                                throw th;
                                            } catch (IOException e13) {
                                                e13.printStackTrace();
                                                throw th;
                                            }
                                        }
                                        throw th;
                                    }
                                } catch (IOException e14) {
                                    e = e14;
                                    bRPluginConfigArr2 = bRPluginConfigArr2;
                                }
                            } catch (IOException e15) {
                                e = e15;
                                i = 0;
                                inputStreamOpen = null;
                                e.printStackTrace();
                                if (inputStreamOpen != null) {
                                    inputStreamOpen.close();
                                }
                                i4++;
                                i2 = i;
                                bRPluginConfigArr2 = bRPluginConfigArr2;
                                length = length;
                                length2 = length2;
                                arrayList = arrayList;
                                fileInitBaseFolder = fileInitBaseFolder;
                                str2 = str2;
                                str = str;
                            }
                        } catch (Throwable th3) {
                            th = th3;
                            inputStreamOpen = null;
                        }
                    } catch (IOException e16) {
                        e = e16;
                        i = i2;
                    }
                } else {
                    str2 = str2;
                    fileInitBaseFolder = fileInitBaseFolder;
                    i = i2;
                    bRPluginConfigArr2 = bRPluginConfigArr2;
                    arrayList = arrayList;
                    length = length;
                    length2 = length2;
                }
                i4++;
                i2 = i;
                bRPluginConfigArr2 = bRPluginConfigArr2;
                length = length;
                length2 = length2;
                arrayList = arrayList;
                fileInitBaseFolder = fileInitBaseFolder;
                str2 = str2;
                str = str;
            }
        }
        ArrayList arrayList3 = arrayList;
        sBRPluginConfigs = (BRPluginConfig[]) arrayList3.toArray(new BRPluginConfig[arrayList3.size()]);
        return sBRPluginConfigs;
    }

    public static File initBaseFolder(Context context) {
        File dir = context.getDir(BR_BASE_DIR, 0);
        FileUtils.setPermissionsReadOnly(dir.getAbsolutePath());
        return dir;
    }

    public static BRPluginConfig[] getLocalBRPlugins(Context context) {
        return getLocalBRPlugins(context, LOCAL_PLUGINS_DIR);
    }

    private static Intent[] getBRServiceIntents() {
        return new Intent[]{new Intent(BR_SERVICE)};
    }

    public static List<ResolveInfo> getBRService(Context context) {
        Intent[] bRServiceIntents = getBRServiceIntents();
        PackageManager packageManager = context.getPackageManager();
        List<ResolveInfo> list = null;
        for (Intent intent : bRServiceIntents) {
            List<ResolveInfo> listQueryIntentServices = packageManager.queryIntentServices(intent, 128);
            if (list == null) {
                list = listQueryIntentServices;
            } else {
                list.addAll(listQueryIntentServices);
            }
        }
        return list;
    }

    public static List<BRPluginServiceInfo> getBRPluginServiceInfosCompat(Context context, int i, int i2) {
        List<BRPluginServiceInfo> listDeleteOriginalPlugin = deleteOriginalPlugin(mergePlugins(getBRPluginServiceInfos(context, i2), BRPluginSourceCompatV1.getBRPluginServiceInfos(context, i)));
        for (BRPluginServiceInfo bRPluginServiceInfo : listDeleteOriginalPlugin) {
            BRLog.d(TAG, "step 5 getBRPluginServiceInfosCompat: " + bRPluginServiceInfo.getUniqueID() + ", " + bRPluginServiceInfo);
        }
        return listDeleteOriginalPlugin;
    }

    public static List<BRPluginServiceInfo> getBRPluginServiceInfosCompat(Context context, int i) {
        return getBRPluginServiceInfosCompat(context, i, 1);
    }

    public static synchronized List<BRPluginServiceInfo> getBRPluginServiceInfos(Context context, int i) {
        if (sNormalOrParentPlugins != null) {
            return sNormalOrParentPlugins;
        }
        sNormalOrParentPlugins = new ArrayList();
        for (ResolveInfo resolveInfo : getBRService(context)) {
            BRPluginServiceInfo bRPluginServiceInfo = new BRPluginServiceInfo();
            bRPluginServiceInfo.setClass(resolveInfo.serviceInfo.packageName, resolveInfo.serviceInfo.name);
            bRPluginServiceInfo.setMetaData(resolveInfo.serviceInfo.metaData);
            String parentID = bRPluginServiceInfo.getParentID();
            if (!bRPluginServiceInfo.isParent()) {
                if (sChildPlugins == null) {
                    sChildPlugins = new HashMap<>();
                }
                List<BRPluginServiceInfo> arrayList = sChildPlugins.get(parentID);
                if (arrayList == null) {
                    arrayList = new ArrayList<>();
                    sChildPlugins.put(parentID, arrayList);
                }
                BRLog.d(TAG, "getChildPlugins add, " + bRPluginServiceInfo + ", " + parentID);
                arrayList.add(bRPluginServiceInfo);
            } else if ((((bRPluginServiceInfo.isColorOSSupport() ? 1 : 0) | (bRPluginServiceInfo.isThirdSupport() ? 2 : 0)) & i) == i) {
                sNormalOrParentPlugins.add(bRPluginServiceInfo);
                BRLog.d(TAG, "serviceInfos add, " + resolveInfo.serviceInfo.packageName + ", " + resolveInfo.serviceInfo.name + ", serviceInfo:" + bRPluginServiceInfo);
            }
        }
        return sNormalOrParentPlugins;
    }

    public static synchronized HashMap<String, List<BRPluginServiceInfo>> getChildBRPluginServiceInfos(Context context) {
        if (sChildPlugins != null) {
            return sChildPlugins;
        }
        getBRPluginServiceInfos(context, 1);
        return sChildPlugins;
    }

    private static List<BRPluginServiceInfo> mergePlugins(List<BRPluginServiceInfo> list, List<BRPluginServiceInfo> list2) {
        ArrayList arrayList = new ArrayList();
        arrayList.addAll(list);
        for (BRPluginServiceInfo bRPluginServiceInfo : list2) {
            boolean z = false;
            for (BRPluginServiceInfo bRPluginServiceInfo2 : list) {
                if (bRPluginServiceInfo2.getUniqueID().equals(bRPluginServiceInfo.getUniqueID())) {
                    z = true;
                    BRLog.w(TAG, "mergeList isRepeat, " + bRPluginServiceInfo2 + NavigationBarInflaterView.BUTTON_SEPARATOR + bRPluginServiceInfo);
                }
            }
            if (!z) {
                arrayList.add(bRPluginServiceInfo);
            }
        }
        return arrayList;
    }

    private static List<BRPluginServiceInfo> deleteOriginalPlugin(List<BRPluginServiceInfo> list) {
        ArrayList arrayList = new ArrayList();
        for (BRPluginServiceInfo bRPluginServiceInfo : list) {
            String originalID = bRPluginServiceInfo.getOriginalID();
            if (originalID != null && !"0".equals(originalID)) {
                arrayList.add(originalID);
                BRLog.d(TAG, "deleteInfo add, " + bRPluginServiceInfo);
            }
        }
        ArrayList arrayList2 = new ArrayList();
        for (BRPluginServiceInfo bRPluginServiceInfo2 : list) {
            if (!arrayList.contains(bRPluginServiceInfo2.getUniqueID())) {
                arrayList2.add(bRPluginServiceInfo2);
            }
        }
        return arrayList2;
    }
}
