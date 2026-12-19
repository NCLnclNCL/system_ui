package com.coloros.systemui.common.receiver;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.text.TextUtils;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.aod.aodclock.util.AodUpdateUtils;
import com.coloros.systemui.provider.ProviderUtil;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class RomUpdateReceiver extends AbstractReceiver {
    private static final String ACTION_ROM_UPDATE = "oppo.intent.action.ROM_UPDATE_CONFIG_SUCCESS";
    private static final String EXTRA_CONFIG_SUCCESS = "ROM_UPDATE_CONFIG_LIST";
    private static final String TAG = "RomUpdateReceiver";
    private static volatile RomUpdateReceiver sInstance;

    private RomUpdateReceiver() {
        addListener(new IReceiverListener() { // from class: com.coloros.systemui.common.receiver.-$$Lambda$RomUpdateReceiver$iW10csndW8gi6muQUJGt1bXFWNo
            @Override // com.coloros.systemui.common.receiver.IReceiverListener
            public final void onReceive(Context context, Intent intent) {
                this.f$0.handleIntent(context, intent);
            }
        });
    }

    public static RomUpdateReceiver getInstance() {
        if (sInstance == null) {
            synchronized (RomUpdateReceiver.class) {
                if (sInstance == null) {
                    sInstance = new RomUpdateReceiver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected String[] getActions() {
        return new String[]{ACTION_ROM_UPDATE};
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Type inference failed for: r0v16, types: [com.coloros.systemui.common.receiver.RomUpdateReceiver$4] */
    /* JADX WARN: Type inference failed for: r0v18, types: [com.coloros.systemui.common.receiver.RomUpdateReceiver$3] */
    /* JADX WARN: Type inference failed for: r0v20, types: [com.coloros.systemui.common.receiver.RomUpdateReceiver$2] */
    /* JADX WARN: Type inference failed for: r0v22, types: [com.coloros.systemui.common.receiver.RomUpdateReceiver$1] */
    /* JADX WARN: Type inference failed for: r7v4, types: [com.coloros.systemui.common.receiver.RomUpdateReceiver$5] */
    public void handleIntent(final Context context, Intent intent) {
        String action = intent.getAction();
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "receive action: " + action);
        if (TextUtils.isEmpty(action)) {
            return;
        }
        ArrayList<String> stringArrayListExtra = intent.getStringArrayListExtra(EXTRA_CONFIG_SUCCESS);
        if (stringArrayListExtra == null || stringArrayListExtra.isEmpty()) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "list null or empty");
            return;
        }
        if (stringArrayListExtra.contains(ProviderUtil.SHOW_NAVIGATIONBAR_HIDE_NAV_ICON_KEY)) {
            LogUtil.internal(LogUtil.TAG_COMMON, TAG, "changeTableNameList contians sys_systemui_showhidenavigationbaricon_blacklist");
            new AsyncTask<Void, Void, Void>() { // from class: com.coloros.systemui.common.receiver.RomUpdateReceiver.1
                /* JADX INFO: Access modifiers changed from: protected */
                @Override // android.os.AsyncTask
                public Void doInBackground(Void... voidArr) throws Throwable {
                    ProviderUtil.downloadDataFromFile(context, ProviderUtil.SHOW_NAVIGATIONBAR_HIDE_NAV_ICON_KEY);
                    return null;
                }
            }.execute(new Void[0]);
        }
        if (stringArrayListExtra.contains(ProviderUtil.NAVIGATIONBAR_BG_COLOR_LIST_KEY)) {
            LogUtil.internal(LogUtil.TAG_COMMON, TAG, "changeTableNameList contians sys_systemui_navigationbar_whitelist");
            new AsyncTask<Void, Void, Void>() { // from class: com.coloros.systemui.common.receiver.RomUpdateReceiver.2
                /* JADX INFO: Access modifiers changed from: protected */
                @Override // android.os.AsyncTask
                public Void doInBackground(Void... voidArr) throws Throwable {
                    ProviderUtil.downloadDataFromFile(context, ProviderUtil.NAVIGATIONBAR_BG_COLOR_LIST_KEY);
                    return null;
                }
            }.execute(new Void[0]);
        }
        if (stringArrayListExtra.contains(ProviderUtil.QUICK_SETTINGS_TILE_KEY)) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "changeTableNameList contians sys_systemui_quicksettingstile_blacklist");
            new AsyncTask<Void, Void, Void>() { // from class: com.coloros.systemui.common.receiver.RomUpdateReceiver.3
                /* JADX INFO: Access modifiers changed from: protected */
                @Override // android.os.AsyncTask
                public Void doInBackground(Void... voidArr) throws Throwable {
                    ProviderUtil.downloadDataFromFile(context, ProviderUtil.QUICK_SETTINGS_TILE_KEY);
                    return null;
                }
            }.execute(new Void[0]);
        }
        if (stringArrayListExtra.contains(AodConstants.AOD_SETTINGS_TILE_KEY) && AodFeatureOptions.isIsPreventedScreenBurn()) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "changeTableNameList contians sys_aod_prevent_burn_settings");
            new AsyncTask<Void, Void, Void>() { // from class: com.coloros.systemui.common.receiver.RomUpdateReceiver.4
                /* JADX INFO: Access modifiers changed from: protected */
                @Override // android.os.AsyncTask
                public Void doInBackground(Void... voidArr) {
                    LogUtil.normal(LogUtil.TAG_AOD, RomUpdateReceiver.TAG, "doInBackground: downloadAodDataFromFile AOD_SETTINGS_TILE_KEY ");
                    AodUpdateUtils.downloadAodDataFromFile(context, AodConstants.AOD_SETTINGS_TILE_KEY);
                    return null;
                }
            }.execute(new Void[0]);
        }
        if (stringArrayListExtra.contains(ProviderUtil.AIR_VIEW_CONFIGS_KEY)) {
            LogUtil.normal(LogUtil.TAG_AV, TAG, "changeTableNameList contians apps_airview_configs");
            new AsyncTask<Void, Void, Void>() { // from class: com.coloros.systemui.common.receiver.RomUpdateReceiver.5
                /* JADX INFO: Access modifiers changed from: protected */
                @Override // android.os.AsyncTask
                public Void doInBackground(Void... voidArr) throws Throwable {
                    LogUtil.normal(LogUtil.TAG_AV, RomUpdateReceiver.TAG, "doInBackground： downloadDataFromFile->apps_airview_configs");
                    ProviderUtil.downloadDataFromFile(context, ProviderUtil.AIR_VIEW_CONFIGS_KEY);
                    return null;
                }
            }.execute(new Void[0]);
        }
    }
}
