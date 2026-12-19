package com.coloros.systemui.qs.helper;

import android.app.ActivityManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ServiceInfo;
import android.content.res.Resources;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import com.android.systemui.DemoMode;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.fragments.FragmentHostManager;
import com.android.systemui.qs.QSTileHost;
import com.android.systemui.qs.external.CustomTile;
import com.android.systemui.statusbar.phone.AutoTileManager;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.phone.StatusBar;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.AppInfoUtil;
import com.coloros.common.util.LogUtil;
import com.coloros.customize.systemui.qs.tiles.ColorAirplaneModeTileEx;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.notification.NotificationFeatureOption;
import com.coloros.systemui.qs.AppQsTileBlackList;
import com.coloros.systemui.qs.ColorQSContainerImpl;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class QSTileHostHelper {
    private static final String ALEXA_PACKAGE_NAME = "com.amazon.dee.app";
    private static final String ALI_PACKAGE_NAME = "com.eg.android.AlipayGphone";
    private static final String CALCULATOR_PACKAGE_NAME = "com.android.calculator2";
    private static final String CALCULATOR_PACKAGE_NAME_NEW = "com.coloros.calculator";
    private static final String KEY_VOWIFI_TIlESERVICE_ENABLE = "custom_vowifi_tileservice_enable";
    private static final String NEW_SPEECH_TILE_STRING = "custom(com.heytap.speechassist/.service.SpeechTileService)";
    private static final String NIGHT_MODE_TILE_STRING = "custom(com.color.eyeprotect/com.color.darkmode.tile.DarkModeTileService)";
    private static final String OLD_SPEECH__TILE_STRING = "custom(com.coloros.speechassist/.SpeechTileService)";
    private static final String PERSIST_SYS_ACCESSFLAG = "access_color_setting";
    private static final String TAG = "QSTileHostHelper";
    private static final String TENCENT_PACKAGE_NAME = "com.tencent.mm";
    private static final String VOWIFI_SPEC = "custom(com.android.phone/com.android.simsettings.demands.tileservice.WifiCallingTileService)";
    private static final String VOWIFI_SPEC_ONE = "custom(com.android.phone/com.android.simsettings.demands.tileservice.WifiCallingTileServiceSlotOne)";
    private static final String VOWIFI_SPEC_TWO = "custom(com.android.phone/com.android.simsettings.demands.tileservice.WifiCallingTileServiceSlotTwo)";
    private Context mContext;
    private final QSTileHost mHost;
    private List<String> mLastTiles;
    private final ContentObserver mSettingsObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.qs.helper.QSTileHostHelper.1
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            ColorQSContainerImpl qsContainer = QSFragmentHelperImpl.getInstance().getQsContainer();
            if (qsContainer != null) {
                FragmentHostManager.get(qsContainer).reloadFragments();
            }
        }
    };
    private final ContentObserver mVoWifiTileServiceObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.qs.helper.QSTileHostHelper.2
        @Override // android.database.ContentObserver
        public void onChange(boolean z, Uri uri) {
            if (uri.equals(Settings.Secure.getUriFor(QSTileHostHelper.KEY_VOWIFI_TIlESERVICE_ENABLE))) {
                boolean z2 = Settings.Secure.getInt(QSTileHostHelper.this.mContext.getContentResolver(), QSTileHostHelper.KEY_VOWIFI_TIlESERVICE_ENABLE, 0) == 1;
                LogUtil.normal(LogUtil.TAG_STATUSBAR, QSTileHostHelper.TAG, "mVoWifiTileServiceObserver enable=" + z2);
                if (z2) {
                    QSTileHostHelper.this.addVoWifiTile();
                }
            }
        }
    };
    private final BroadcastReceiver mPackageChangeReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.qs.helper.QSTileHostHelper.3
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if ("android.intent.action.PACKAGE_REMOVED".equals(intent.getAction())) {
                String encodedSchemeSpecificPart = intent.getData().getEncodedSchemeSpecificPart();
                if (intent.getBooleanExtra("android.intent.extra.REPLACING", false)) {
                    LogUtil.internal(LogUtil.TAG_STATUSBAR, QSTileHostHelper.TAG, "package updating, pkgName=" + encodedSchemeSpecificPart + ",action=" + intent.getAction());
                    return;
                }
                LogUtil.normal(LogUtil.TAG_STATUSBAR, QSTileHostHelper.TAG, "PACKAGE changed pkgName=" + encodedSchemeSpecificPart + " " + intent.getAction());
                if (encodedSchemeSpecificPart.equals("com.tencent.mm")) {
                    ArrayList<String> arrayList = new ArrayList<>();
                    arrayList.add("weixinpay");
                    arrayList.add("weixinscan");
                    QSTileHostHelper.this.removeTile(arrayList);
                }
                if (encodedSchemeSpecificPart.equals(QSTileHostHelper.ALI_PACKAGE_NAME)) {
                    ArrayList<String> arrayList2 = new ArrayList<>();
                    arrayList2.add("aliscan");
                    arrayList2.add("alipay");
                    QSTileHostHelper.this.removeTile(arrayList2);
                }
                if (encodedSchemeSpecificPart.equals(QSTileHostHelper.CALCULATOR_PACKAGE_NAME) || encodedSchemeSpecificPart.equals(QSTileHostHelper.CALCULATOR_PACKAGE_NAME_NEW)) {
                    QSTileHostHelper.this.mHost.removeTile("calculator");
                }
                if (RealmeFeatureOption.isAlexaSupport() && QSTileHostHelper.ALEXA_PACKAGE_NAME.equals(encodedSchemeSpecificPart)) {
                    QSTileHostHelper.this.mHost.removeTile("alexa");
                    return;
                }
                return;
            }
            if ("android.intent.action.PACKAGE_ADDED".equals(intent.getAction())) {
                String encodedSchemeSpecificPart2 = intent.getData().getEncodedSchemeSpecificPart();
                if (RealmeFeatureOption.isAlexaSupport() && QSTileHostHelper.ALEXA_PACKAGE_NAME.equals(encodedSchemeSpecificPart2)) {
                    QSTileHostHelper.this.mHost.addTile("alexa");
                }
            }
        }
    };

    public QSTileHostHelper(Context context, QSTileHost qSTileHost) {
        this.mContext = context;
        this.mHost = qSTileHost;
        registerPackageChangeReceivers();
        this.mContext.getContentResolver().registerContentObserver(Settings.System.getUriFor("access_color_setting"), false, this.mSettingsObserver, -1);
        this.mContext.getContentResolver().registerContentObserver(Settings.Secure.getUriFor(KEY_VOWIFI_TIlESERVICE_ENABLE), false, this.mVoWifiTileServiceObserver, -1);
        if (CustomizeFeatureOption.isAirplanemodeConfirm()) {
            ((ColorAirplaneModeTileEx) ColorOSSystemUiManager.getInstance().getComponent(ColorAirplaneModeTileEx.class)).registerReceiver();
        }
    }

    public boolean filterSpecs(List<String> list) {
        List<String> appQuickSettingsBlackList = AppQsTileBlackList.getAppQuickSettingsBlackList();
        String stockTileString = getStockTileString(this.mContext);
        if (list.contains(AutoTileManager.NIGHT)) {
            list.add(list.indexOf(AutoTileManager.NIGHT), "custom(com.color.eyeprotect/.services.ColorEyeProtectTileService)");
        }
        if (list.contains(OLD_SPEECH__TILE_STRING)) {
            list.add(list.indexOf(OLD_SPEECH__TILE_STRING), NEW_SPEECH_TILE_STRING);
        }
        Iterator<String> it = list.iterator();
        boolean z = false;
        while (it.hasNext()) {
            String next = it.next();
            if (next.startsWith(CustomTile.PREFIX)) {
                if (!AppInfoUtil.isPackageExist(this.mContext, next.substring(7, next.indexOf("/"))) || QSTileFilterHelper.getInstance().filterRemoveSpecs(next)) {
                    it.remove();
                    z = true;
                }
            } else if (!stockTileString.contains(next) || appQuickSettingsBlackList.contains(next)) {
                it.remove();
                z = true;
            }
        }
        if (list.contains("googlenow") && !FeatureOption.isOppoVersionExp()) {
            list.remove("googlenow");
            z = true;
        }
        if (list.contains(DemoMode.COMMAND_BATTERY) && NotificationFeatureOption.isDisablePowerSave()) {
            list.remove(DemoMode.COMMAND_BATTERY);
            z = true;
        }
        if (list.contains("airplane") && StatusBarFeatureOption.isAirplanemodeDisable()) {
            list.remove("airplane");
            z = true;
        }
        if (list.contains(NIGHT_MODE_TILE_STRING) && StatusBarFeatureOption.isNightModeDisable()) {
            list.remove(NIGHT_MODE_TILE_STRING);
            z = true;
        }
        if (z) {
            Settings.Secure.putStringForUser(this.mContext.getContentResolver(), QSTileHost.TILES_SETTING, TextUtils.join(NavigationBarInflaterView.BUTTON_SEPARATOR, list), ActivityManager.getCurrentUser());
        }
        this.mLastTiles = list;
        return z;
    }

    private void registerPackageChangeReceivers() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.PACKAGE_REMOVED");
        intentFilter.addAction("android.intent.action.PACKAGE_FULLY_REMOVED");
        intentFilter.addAction("android.intent.action.PACKAGE_ADDED");
        intentFilter.addDataScheme("package");
        this.mContext.registerReceiver(this.mPackageChangeReceiver, intentFilter);
    }

    public void removeTile(ArrayList<String> arrayList) {
        if (arrayList == null || arrayList.isEmpty()) {
            return;
        }
        String stringForUser = Settings.Secure.getStringForUser(this.mContext.getContentResolver(), QSTileHost.TILES_SETTING, ActivityManager.getCurrentUser());
        if (stringForUser == null) {
            stringForUser = getDefaultTileString(this.mContext);
        }
        ArrayList arrayList2 = new ArrayList(Arrays.asList(stringForUser.split(NavigationBarInflaterView.BUTTON_SEPARATOR)));
        for (String str : arrayList) {
            if (arrayList2.contains(str)) {
                arrayList2.remove(str);
            }
        }
        Settings.Secure.putStringForUser(this.mContext.getContentResolver(), QSTileHost.TILES_SETTING, TextUtils.join(NavigationBarInflaterView.BUTTON_SEPARATOR, arrayList2), ActivityManager.getCurrentUser());
    }

    public void checkDefaultCustomTileAvailable() {
        AsyncTask.execute(new Runnable() { // from class: com.coloros.systemui.qs.helper.-$$Lambda$QSTileHostHelper$jdCTRffuTdThFB3OSb0jsNpcfmA
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$checkDefaultCustomTileAvailable$0$QSTileHostHelper();
            }
        });
    }

    public /* synthetic */ void lambda$checkDefaultCustomTileAvailable$0$QSTileHostHelper() {
        this.mContext.getResources();
        String stringForUser = Settings.Secure.getStringForUser(this.mContext.getContentResolver(), QSTileHost.TILES_SETTING, ActivityManager.getCurrentUser());
        ArrayList<String> arrayList = new ArrayList<>();
        if (stringForUser == null) {
            stringForUser = getDefaultTileString(this.mContext);
        }
        for (String str : stringForUser.split(NavigationBarInflaterView.BUTTON_SEPARATOR)) {
            if (str.startsWith(CustomTile.PREFIX) && !isComponentAvailable(ComponentName.unflattenFromString(str.substring(7, str.length() - 1)))) {
                Log.w(TAG, "checkDefaultComponentAvailable remove tileSpec " + str);
                arrayList.add(str);
            }
        }
        removeTile(arrayList);
    }

    private boolean isComponentAvailable(ComponentName componentName) {
        try {
            ServiceInfo serviceInfo = this.mContext.getPackageManager().getServiceInfo(componentName, 786432);
            if (serviceInfo == null) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Can't find component " + componentName);
            }
            return serviceInfo != null;
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Can't find component " + componentName);
            return false;
        }
    }

    public static void checkQsSettingList(Context context, List<String> list) {
        String stringForUser = Settings.Secure.getStringForUser(context.getContentResolver(), QSTileHost.TILES_SETTING, ActivityManager.getCurrentUser());
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "check Black list, settingString=" + stringForUser);
        if (stringForUser == null) {
            stringForUser = getDefaultTileString(context);
        }
        ArrayList arrayList = new ArrayList(Arrays.asList(stringForUser.split(NavigationBarInflaterView.BUTTON_SEPARATOR)));
        boolean z = false;
        for (String str : list) {
            if (arrayList.contains(str)) {
                arrayList.remove(str);
                z = true;
            }
        }
        if (z) {
            Settings.Secure.putStringForUser(context.getContentResolver(), QSTileHost.TILES_SETTING, TextUtils.join(NavigationBarInflaterView.BUTTON_SEPARATOR, arrayList), ActivityManager.getCurrentUser());
        }
    }

    public void startAssist() {
        if (this.mHost.mStatusBar == null) {
            this.mHost.mStatusBar = (StatusBar) SysUiServiceProvider.getComponent(this.mContext, StatusBar.class);
        }
        this.mHost.mStatusBar.startAssist(new Bundle());
    }

    public static String getDefaultTileString(Context context) {
        Resources resources = context.getResources();
        if (CustomizeFeatureOption.isSpainTelecomTileOrder()) {
            return resources.getString(R.string.quick_settings_tiles_spain_default);
        }
        if (FeatureOption.isLightOs()) {
            return resources.getString(R.string.quick_settings_tiles_light_os_default);
        }
        return resources.getString(R.string.quick_settings_tiles_default);
    }

    public static String getStockTileString(Context context) {
        return context.getString(RealmeFeatureOption.isRealme() ? R.string.quick_settings_tiles_stock_realme : R.string.quick_settings_tiles_stock);
    }

    public void destroy() {
        this.mContext.unregisterReceiver(this.mPackageChangeReceiver);
        this.mContext.getContentResolver().unregisterContentObserver(this.mSettingsObserver);
        this.mContext.getContentResolver().unregisterContentObserver(this.mVoWifiTileServiceObserver);
        if (CustomizeFeatureOption.isAirplanemodeConfirm()) {
            ((ColorAirplaneModeTileEx) ColorOSSystemUiManager.getInstance().getComponent(ColorAirplaneModeTileEx.class)).unregisterReceiver();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addVoWifiTile() {
        List<String> list;
        if (this.mHost == null || (list = this.mLastTiles) == null || list.isEmpty()) {
            return;
        }
        ArrayList arrayList = new ArrayList(this.mLastTiles);
        int i = !CustomizeFeatureOption.isVowifiTileFirst() ? 1 : 0;
        if (isComponentAvailable(CustomTile.getComponentFromSpec(VOWIFI_SPEC))) {
            arrayList.add(i, VOWIFI_SPEC);
            this.mHost.changeTiles(this.mLastTiles, arrayList);
        }
        if (isComponentAvailable(CustomTile.getComponentFromSpec(VOWIFI_SPEC_ONE))) {
            arrayList.add(i, VOWIFI_SPEC_ONE);
            this.mHost.changeTiles(this.mLastTiles, arrayList);
        }
        if (isComponentAvailable(CustomTile.getComponentFromSpec(VOWIFI_SPEC_TWO))) {
            int iIndexOf = this.mHost.indexOf(VOWIFI_SPEC_ONE);
            if (iIndexOf != -1) {
                i = iIndexOf + 1;
            }
            arrayList.add(i, VOWIFI_SPEC_TWO);
            this.mHost.changeTiles(this.mLastTiles, arrayList);
        }
    }
}
