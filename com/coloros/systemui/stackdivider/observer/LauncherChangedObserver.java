package com.coloros.systemui.stackdivider.observer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ResolveInfo;
import android.os.UserHandle;
import com.android.systemui.shared.system.ActivityManagerWrapper;
import com.android.systemui.shared.system.PackageManagerWrapper;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.IMultiUserListener;
import com.coloros.systemui.common.multiluser.MultiUserManager;
import com.coloros.systemui.stackdivider.proxy.SplitScreenSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class LauncherChangedObserver {
    public static String TAG = "LauncherChangedObserver";
    private static volatile LauncherChangedObserver sInstance;
    private final Context mContext;
    private final BroadcastReceiver mPreferredActivityChangeReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.stackdivider.observer.LauncherChangedObserver.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            LauncherChangedObserver.this.updateDefaultLauncherMode();
        }
    };

    public LauncherChangedObserver(Context context) {
        this.mContext = context;
        updateDefaultLauncherMode();
        this.mContext.registerReceiverAsUser(this.mPreferredActivityChangeReceiver, UserHandle.ALL, new IntentFilter(PackageManagerWrapper.ACTION_PREFERRED_ACTIVITY_CHANGED), null, null);
        MultiUserManager.getInstance().addListener(new IMultiUserListener() { // from class: com.coloros.systemui.stackdivider.observer.LauncherChangedObserver.2
            @Override // com.coloros.systemui.common.multiluser.IMultiUserListener
            public void onSwitched(int i) {
                LauncherChangedObserver.this.updateDefaultLauncherMode();
            }
        });
    }

    private Intent getHomeIntent() {
        Intent intent = new Intent("android.intent.action.MAIN");
        intent.addCategory("android.intent.category.HOME");
        intent.addCategory("android.intent.category.DEFAULT");
        return intent;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:17:0x004a  */
    public void updateDefaultLauncherMode() {
        int i;
        ResolveInfo resolveInfoResolveActivityByUserId = PackageManagerWrapper.getInstance().resolveActivityByUserId(getHomeIntent(), 786432, ActivityManagerWrapper.getInstance().getCurrentUserId());
        int defaultLauncherMode = SplitScreenSettingsValueProxy.getDefaultLauncherMode(this.mContext);
        if (resolveInfoResolveActivityByUserId == null || resolveInfoResolveActivityByUserId.activityInfo.applicationInfo == null) {
            i = 0;
        } else {
            if (!((resolveInfoResolveActivityByUserId.activityInfo.applicationInfo.flags & 1) != 0)) {
                i = 1;
            } else if (resolveInfoResolveActivityByUserId.activityInfo.name == null || !resolveInfoResolveActivityByUserId.activityInfo.name.contains("ResolverActivity")) {
                i = 0;
            } else {
                i = 3;
            }
        }
        if (resolveInfoResolveActivityByUserId == null) {
            LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "updateDefaultLauncherMode result info is null!");
            i = 0;
        }
        if (defaultLauncherMode != i) {
            SplitScreenSettingsValueProxy.setDefaultLauncherMode(this.mContext, i);
            SplitScreenSettingsValueProxy.setSplitScreenEnable(this.mContext, i != 0 ? 0 : 1);
        }
    }

    public void destroy() {
        this.mContext.getApplicationContext().unregisterReceiver(this.mPreferredActivityChangeReceiver);
    }
}
