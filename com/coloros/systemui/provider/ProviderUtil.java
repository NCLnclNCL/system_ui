package com.coloros.systemui.provider;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.Uri;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.airview.AirViewObserverManager;
import com.coloros.systemui.airview.RomUpdateParserUtils;
import com.coloros.systemui.navbar.AppNavigationBarList;
import com.coloros.systemui.provider.Dao.NavigationBarColorDao;
import com.coloros.systemui.qs.AppQsTileBlackList;
import com.coloros.systemui.qs.helper.QSTileHostHelper;
import com.coloros.systemui.statusbar.utils.StatusBarAnimBlackList;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

/* JADX INFO: loaded from: classes2.dex */
@SuppressLint({"SdCardPath"})
public class ProviderUtil {
    public static final String AIR_VIEW_CONFIGS_KEY = "apps_airview_configs";
    public static final String AIR_VIEW_CONFIGS_NAME = "apps_airview_configs.xml";
    public static final String DISABLE_STAT_ANIM_NAME = "disable_status_bar_anim";
    public static final String NAVIGATIONBAR_BG_COLOR_LIST_KEY = "sys_systemui_navigationbar_whitelist";
    public static final String NAVIGATIONBAR_BG_COLOR_LIST_NAME = "sys_systemui_navigationbar_whitelist.xml";
    public static final String NAVIGATIONBAR_LIST_ENABLE_TOGGLE = "isOpen";
    public static final String NAVIGATIONBAR_PKG_NAME = "pkg";
    public static final String OPPO_COMPONENT_SAFE = "oppo.permission.OPPO_COMPONENT_SAFE";
    public static final String QUICK_SETTINGS_TILE_KEY = "sys_systemui_quicksettingstile_blacklist";
    public static final String QUICK_SETTINGS_TILE_NAME = "sys_systemui_quicksettingstile_blacklist.xml";
    public static final String SHOW_NAVIGATIONBAR_HIDE_NAV_ICON_KEY = "sys_systemui_showhidenavigationbaricon_blacklist";
    public static final String SHOW_NAVIGATIONBAR_HIDE_NAV_ICON_NAME = "sys_systemui_showhidenavigationbaricon_blacklist.xml";
    public static final String TAG = "SystemUI.ProviderUtil";

    public static void downloadDataFromFile(Context context, String str) throws Throwable {
        String dataVersionFromProvider = Util.getDataVersionFromProvider(context, str);
        String romupdateVersion = Util.getRomupdateVersion(context, str);
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "downloadDataFromDb remoteConfigVersion:" + dataVersionFromProvider + " localConfigVersion:" + romupdateVersion);
        if (dataVersionFromProvider.compareTo(romupdateVersion) >= 0) {
            String dataFromProvider = Util.getDataFromProvider(context, str);
            LogUtil.internal(LogUtil.TAG_COMMON, TAG, "xmlValue = " + dataFromProvider);
            if (dataFromProvider != null) {
                LogUtil.normal(LogUtil.TAG_AV, TAG, "downloadDataFromFile: fileKey " + str);
                if (str.equals(NAVIGATIONBAR_BG_COLOR_LIST_KEY)) {
                    Util.saveStrToFile(context, NAVIGATIONBAR_BG_COLOR_LIST_NAME, dataFromProvider);
                    NavigationBarColorDao.getInstance().setContext(context);
                    NavigationBarColorDao.getInstance().loadNavigationBarColor();
                    context.getContentResolver().notifyChange(Uri.parse("content://com.oppo.systemui/navigationbar"), null);
                } else if (str.equals(SHOW_NAVIGATIONBAR_HIDE_NAV_ICON_KEY)) {
                    Util.saveStrToFile(context, SHOW_NAVIGATIONBAR_HIDE_NAV_ICON_NAME, dataFromProvider);
                    AppNavigationBarList.setAppShowHideNavIconList(getListFromLocalRomupdateFile(context, SHOW_NAVIGATIONBAR_HIDE_NAV_ICON_KEY));
                } else if (str.equals(QUICK_SETTINGS_TILE_KEY)) {
                    Util.saveStrToFile(context, "sys_systemui_quicksettingstile_blacklist.xml", dataFromProvider);
                    List<String> listFromLocalRomupdateFile = getListFromLocalRomupdateFile(context, QUICK_SETTINGS_TILE_KEY);
                    AppQsTileBlackList.setAppQuickSettingsBlackList(listFromLocalRomupdateFile);
                    QSTileHostHelper.checkQsSettingList(context, listFromLocalRomupdateFile);
                    StatusBarAnimBlackList.INSTANCE.setStatusBarAnimBlackList(listFromLocalRomupdateFile);
                } else if (str.equals(AIR_VIEW_CONFIGS_KEY)) {
                    LogUtil.normal(LogUtil.TAG_AV, TAG, "downloadDataFromFile: AIR_VIEW_CONFIGS_KEY");
                    Util.saveStrToFile(context, AIR_VIEW_CONFIGS_NAME, dataFromProvider);
                    RomUpdateParserUtils.loadGameAppsData(context);
                    AirViewObserverManager.getInstance().setSupportGameSet(RomUpdateParserUtils.getGamePackageNameList(context));
                }
            }
            Util.setRomupdateVersion(context, dataVersionFromProvider, str);
        }
    }

    /* JADX WARN: Code duplicated, block: B:88:0x017e A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Multi-variable type inference failed */
    public static synchronized List<String> getListFromLocalRomupdateFile(Context context, String str) {
        File file;
        FileReader fileReader;
        Throwable th;
        FileReader fileReader2;
        Exception e;
        String str2;
        String str3;
        String str4;
        ArrayList arrayList = new ArrayList();
        if (str.equals(SHOW_NAVIGATIONBAR_HIDE_NAV_ICON_KEY)) {
            File filesDir = context.getFilesDir();
            String str5 = SHOW_NAVIGATIONBAR_HIDE_NAV_ICON_NAME;
            file = new File(filesDir, SHOW_NAVIGATIONBAR_HIDE_NAV_ICON_NAME);
            fileReader = str5;
            if (!file.exists()) {
                return AppNavigationBarList.getDefaultAppShowHideNavIconList();
            }
        } else {
            if (!str.equals(QUICK_SETTINGS_TILE_KEY)) {
                return arrayList;
            }
            file = new File(context.getFilesDir(), "sys_systemui_quicksettingstile_blacklist.xml");
            fileReader = "sys_systemui_quicksettingstile_blacklist.xml";
            if (!file.exists()) {
                return AppQsTileBlackList.getdefaultQuickSettingsBlackList();
            }
        }
        try {
            try {
                try {
                    fileReader2 = new FileReader(file);
                    try {
                        XmlPullParser xmlPullParserNewPullParser = XmlPullParserFactory.newInstance().newPullParser();
                        xmlPullParserNewPullParser.setInput(fileReader2);
                        for (int eventType = xmlPullParserNewPullParser.getEventType(); eventType != 1; eventType = xmlPullParserNewPullParser.next()) {
                            if (eventType != 0 && eventType == 2) {
                                if (xmlPullParserNewPullParser.getName().equals(NAVIGATIONBAR_LIST_ENABLE_TOGGLE)) {
                                    LogUtil.internal(LogUtil.TAG_COMMON, TAG, "isOpen = " + xmlPullParserNewPullParser.nextText());
                                } else if (xmlPullParserNewPullParser.getName().equals("pkg") || xmlPullParserNewPullParser.getName().equals(DISABLE_STAT_ANIM_NAME)) {
                                    xmlPullParserNewPullParser.next();
                                    String attributeValue = xmlPullParserNewPullParser.getAttributeValue(null, "value");
                                    LogUtil.internal(LogUtil.TAG_COMMON, TAG, "getListFromLocalRomupdateFile_value = " + attributeValue);
                                    if (attributeValue != null && !attributeValue.equals("")) {
                                        arrayList.add(attributeValue);
                                    }
                                }
                            }
                        }
                        try {
                            fileReader2.close();
                        } catch (IOException e2) {
                            e = e2;
                            str2 = LogUtil.TAG_COMMON;
                            str3 = TAG;
                            str4 = "Got execption close permReader." + e.getMessage();
                            LogUtil.trace(str2, str3, str4, e);
                        }
                    } catch (Exception e3) {
                        e = e3;
                        LogUtil.trace(LogUtil.TAG_COMMON, TAG, "Got execption parsing permissions." + e.getMessage(), e);
                        if (fileReader2 != null) {
                            try {
                                fileReader2.close();
                            } catch (IOException e4) {
                                e = e4;
                                str2 = LogUtil.TAG_COMMON;
                                str3 = TAG;
                                str4 = "Got execption close permReader." + e.getMessage();
                                LogUtil.trace(str2, str3, str4, e);
                            }
                        }
                    }
                } catch (Exception e5) {
                    fileReader2 = null;
                    e = e5;
                } catch (Throwable th2) {
                    fileReader = 0;
                    th = th2;
                    if (fileReader != 0) {
                        try {
                            fileReader.close();
                        } catch (IOException e6) {
                            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "Got execption close permReader." + e6.getMessage(), e6);
                        }
                    }
                    throw th;
                }
                if (!str.equals(SHOW_NAVIGATIONBAR_HIDE_NAV_ICON_KEY) || !arrayList.isEmpty()) {
                    return arrayList;
                }
                return AppNavigationBarList.getDefaultAppShowHideNavIconList();
            } catch (FileNotFoundException unused) {
                LogUtil.normal(LogUtil.TAG_COMMON, TAG, "Couldn't find or open alarm_filter_packages file " + file);
                return null;
            }
        } catch (Throwable th3) {
            th = th3;
            if (fileReader != 0) {
                fileReader.close();
            }
            throw th;
        }
    }
}
