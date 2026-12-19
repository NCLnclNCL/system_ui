package com.coloros.systemui.qs;

import android.content.Context;
import com.coloros.systemui.provider.ProviderUtil;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class AppQsTileBlackList {
    private static List<String> sAppQuickSettingsBlackList = new ArrayList();
    private static List<String> sDefaultQuickSettingsBlackList = new ArrayList();

    public static void init(Context context) {
        initDefaultQuickSettingsBlackList();
        initQuickSettingsBlackList(context);
    }

    private static void initDefaultQuickSettingsBlackList() {
        sDefaultQuickSettingsBlackList.add("custom(com.bluewhale.vpn.shadowsocks/.bg.TileService)");
    }

    public static void setAppQuickSettingsBlackList(List<String> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        sAppQuickSettingsBlackList.clear();
        sAppQuickSettingsBlackList.addAll(list);
    }

    public static List<String> getAppQuickSettingsBlackList() {
        if (sAppQuickSettingsBlackList.isEmpty()) {
            return sDefaultQuickSettingsBlackList;
        }
        return sAppQuickSettingsBlackList;
    }

    public static List<String> getdefaultQuickSettingsBlackList() {
        return sDefaultQuickSettingsBlackList;
    }

    private static void initQuickSettingsBlackList(Context context) {
        List<String> listFromLocalRomupdateFile = ProviderUtil.getListFromLocalRomupdateFile(context, ProviderUtil.QUICK_SETTINGS_TILE_KEY);
        if (listFromLocalRomupdateFile != null && !listFromLocalRomupdateFile.isEmpty()) {
            sAppQuickSettingsBlackList.clear();
            sAppQuickSettingsBlackList.addAll(listFromLocalRomupdateFile);
        } else if (sAppQuickSettingsBlackList.isEmpty()) {
            sAppQuickSettingsBlackList.addAll(sDefaultQuickSettingsBlackList);
        }
    }

    public static boolean isBlackListTile(String str) {
        return getAppQuickSettingsBlackList().contains(str);
    }
}
