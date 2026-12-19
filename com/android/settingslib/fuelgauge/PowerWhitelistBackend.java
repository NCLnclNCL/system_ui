package com.android.settingslib.fuelgauge;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.IDeviceIdleController;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.telecom.DefaultDialerManager;
import android.text.TextUtils;
import android.util.ArraySet;
import android.util.Log;
import androidx.annotation.VisibleForTesting;
import com.android.internal.telephony.SmsApplication;
import com.android.internal.util.ArrayUtils;

/* JADX INFO: loaded from: classes.dex */
public class PowerWhitelistBackend {
    private static final String DEVICE_IDLE_SERVICE = "deviceidle";
    private static final String TAG = "PowerWhitelistBackend";
    private static PowerWhitelistBackend sInstance;
    private final Context mAppContext;
    private final IDeviceIdleController mDeviceIdleService;
    private final ArraySet<String> mSysWhitelistedApps;
    private final ArraySet<String> mSysWhitelistedAppsExceptIdle;
    private final ArraySet<String> mWhitelistedApps;

    public PowerWhitelistBackend(Context context) {
        this(context, IDeviceIdleController.Stub.asInterface(ServiceManager.getService(DEVICE_IDLE_SERVICE)));
    }

    @VisibleForTesting
    PowerWhitelistBackend(Context context, IDeviceIdleController iDeviceIdleController) {
        this.mWhitelistedApps = new ArraySet<>();
        this.mSysWhitelistedApps = new ArraySet<>();
        this.mSysWhitelistedAppsExceptIdle = new ArraySet<>();
        this.mAppContext = context.getApplicationContext();
        this.mDeviceIdleService = iDeviceIdleController;
        refreshList();
    }

    public int getWhitelistSize() {
        return this.mWhitelistedApps.size();
    }

    public boolean isSysWhitelisted(String str) {
        return this.mSysWhitelistedApps.contains(str);
    }

    public boolean isWhitelisted(String str) {
        return this.mWhitelistedApps.contains(str) || isDefaultActiveApp(str);
    }

    public boolean isDefaultActiveApp(String str) {
        boolean zHasSystemFeature = this.mAppContext.getPackageManager().hasSystemFeature("android.hardware.telephony");
        ComponentName defaultSmsApplication = SmsApplication.getDefaultSmsApplication(this.mAppContext, true);
        if (zHasSystemFeature && defaultSmsApplication != null && TextUtils.equals(str, defaultSmsApplication.getPackageName())) {
            return true;
        }
        return (zHasSystemFeature && TextUtils.equals(str, DefaultDialerManager.getDefaultDialerApplication(this.mAppContext))) || ((DevicePolicyManager) this.mAppContext.getSystemService(DevicePolicyManager.class)).packageHasActiveAdmins(str);
    }

    public boolean isWhitelisted(String[] strArr) {
        if (ArrayUtils.isEmpty(strArr)) {
            return false;
        }
        for (String str : strArr) {
            if (isWhitelisted(str)) {
                return true;
            }
        }
        return false;
    }

    public boolean isSysWhitelistedExceptIdle(String str) {
        return this.mSysWhitelistedAppsExceptIdle.contains(str);
    }

    public boolean isSysWhitelistedExceptIdle(String[] strArr) {
        if (ArrayUtils.isEmpty(strArr)) {
            return false;
        }
        for (String str : strArr) {
            if (isSysWhitelistedExceptIdle(str)) {
                return true;
            }
        }
        return false;
    }

    public void addApp(String str) {
        try {
            this.mDeviceIdleService.addPowerSaveWhitelistApp(str);
            this.mWhitelistedApps.add(str);
        } catch (RemoteException e) {
            Log.w(TAG, "Unable to reach IDeviceIdleController", e);
        }
    }

    public void removeApp(String str) {
        try {
            this.mDeviceIdleService.removePowerSaveWhitelistApp(str);
            this.mWhitelistedApps.remove(str);
        } catch (RemoteException e) {
            Log.w(TAG, "Unable to reach IDeviceIdleController", e);
        }
    }

    @VisibleForTesting
    public void refreshList() {
        this.mSysWhitelistedApps.clear();
        this.mSysWhitelistedAppsExceptIdle.clear();
        this.mWhitelistedApps.clear();
        IDeviceIdleController iDeviceIdleController = this.mDeviceIdleService;
        if (iDeviceIdleController == null) {
            return;
        }
        try {
            for (String str : iDeviceIdleController.getFullPowerWhitelist()) {
                this.mWhitelistedApps.add(str);
            }
            for (String str2 : this.mDeviceIdleService.getSystemPowerWhitelist()) {
                this.mSysWhitelistedApps.add(str2);
            }
            for (String str3 : this.mDeviceIdleService.getSystemPowerWhitelistExceptIdle()) {
                this.mSysWhitelistedAppsExceptIdle.add(str3);
            }
        } catch (RemoteException e) {
            Log.w(TAG, "Unable to reach IDeviceIdleController", e);
        }
    }

    public static PowerWhitelistBackend getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new PowerWhitelistBackend(context);
        }
        return sInstance;
    }
}
