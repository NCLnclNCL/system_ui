package com.oppo.statistics.record;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class AppLifecycleCallbacks implements Application.ActivityLifecycleCallbacks {
    private int mActivityCount;

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityCreated(Activity activity, Bundle bundle) {
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityDestroyed(Activity activity) {
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityPaused(Activity activity) {
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {
    }

    private static class Holder {
        private static final AppLifecycleCallbacks INSTANCE = new AppLifecycleCallbacks();

        private Holder() {
        }
    }

    private AppLifecycleCallbacks() {
        this.mActivityCount = 0;
    }

    public static AppLifecycleCallbacks getInstance() {
        return Holder.INSTANCE;
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityStarted(Activity activity) {
        this.mActivityCount++;
        Log.d("DCS-", "test onActivityStarted mActivityCount=" + this.mActivityCount);
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityResumed(Activity activity) {
        Log.d("DCS-", "test onActivityResumed mActivityCount=" + this.mActivityCount);
        if (isAppBoot()) {
            StatIdManager.getInstance().refreshAppSessionIdIfNeed(activity.getApplicationContext());
        }
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityStopped(Activity activity) {
        this.mActivityCount--;
        Log.d("DCS-", "test onActivityStopped mActivityCount=" + this.mActivityCount);
        if (isAppExit()) {
            StatIdManager.getInstance().onAppExit(activity.getApplicationContext());
        }
    }

    private boolean isAppBoot() {
        return this.mActivityCount == 1;
    }

    private boolean isAppExit() {
        return this.mActivityCount == 0;
    }
}
