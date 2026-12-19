package com.coloros.systemui.keyguard.pluginer;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Typeface;
import android.provider.Settings;
import android.text.TextUtils;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.base.IKeyguardCtrl;
import com.android.keyguard.base.KeyguardUpdateMonitorCallback;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.io.File;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardPluginManager {
    private static final String TAG = "KeyguardPluginManager";
    private static final String THIRD_KEYGUARD_RES_PATH = "data/theme/";
    private static final String THIRD_KEYGUARD_RES_PATH_FILE = "lock";
    private final Context mContext;
    private ForeignPackage mForeignPackage = null;
    private Class mKeyguardCtrlClass = null;
    private long mKeyguardResLastModifiedTime = 0;
    private final PackageManager mPackageManager;
    private KeyguardUpdateMonitorCallback mPlugInCallback;

    public KeyguardPluginManager(Context context) {
        this.mContext = context;
        this.mPackageManager = this.mContext.getPackageManager();
    }

    public boolean isKeyguardCompatible(String str) {
        if (TextUtils.isEmpty(str)) {
            return false;
        }
        for (ResolveInfo resolveInfo : this.mPackageManager.queryIntentServicesAsUser(new Intent(KeyguardUtils.DOUBLE_LAYER_KEYGUARD_ACTION), 0, KeyguardUpdateMonitor.getCurrentUser())) {
            if (resolveInfo != null && resolveInfo.serviceInfo != null) {
                String str2 = resolveInfo.serviceInfo.packageName;
                KgdLogUtil.normal(TAG, "isKeyguardCompatible tempPkg = " + str2);
                if (!TextUtils.isEmpty(str2) && !str2.equals("com.android.systemui") && str.toLowerCase().equals(str2.toLowerCase())) {
                    KgdLogUtil.normal(TAG, "isKeyguardCompatible current keyguard:" + str + " is compatible to new keyguard architecture");
                    return true;
                }
            }
        }
        return false;
    }

    public IKeyguardCtrl loadKeyguard(KeyguardEngineContainer keyguardEngineContainer) {
        boolean z;
        String str;
        String stringForUser = Settings.System.getStringForUser(this.mContext.getContentResolver(), "oppo_unlock_change_pkg", KeyguardUpdateMonitor.getCurrentUser());
        String stringForUser2 = Settings.System.getStringForUser(this.mContext.getContentResolver(), KeyguardUtils.OPPO_UNLOCK_CHANGE_CLASS, KeyguardUpdateMonitor.getCurrentUser());
        if (TextUtils.isEmpty(stringForUser) || TextUtils.isEmpty(stringForUser2)) {
            KgdLogUtil.normal(TAG, "loadKeyguard, read setting fail, pkg = " + stringForUser + ", cls = " + stringForUser2);
            return null;
        }
        if (!isKeyguardCompatible(stringForUser)) {
            KgdLogUtil.normal(TAG, "loadKeyguard, is not compatible, packageName = " + stringForUser);
            return null;
        }
        KgdLogUtil.normal(TAG, "loadKeyguard, pkg=" + stringForUser + ", cls=" + stringForUser2);
        ForeignPackage foreignPackage = this.mForeignPackage;
        if (foreignPackage == null) {
            z = true;
        } else if (!stringForUser.equals(foreignPackage.getPackagename()) || isKeyguardResModified()) {
            KgdLogUtil.normal(TAG, "loadKeyguard, update Foreign Package, foreignPkg=" + this.mForeignPackage.getPackagename());
            this.mForeignPackage.clear();
            this.mForeignPackage = null;
            this.mKeyguardCtrlClass = null;
            z = true;
        } else {
            z = false;
        }
        if (z && !initForeignPackage(stringForUser, stringForUser2)) {
            KgdLogUtil.wraning(TAG, "loadKeyguard, initForeignPackage fail, return null");
            return null;
        }
        try {
            IKeyguardCtrl iKeyguardCtrl = (IKeyguardCtrl) this.mKeyguardCtrlClass.getConstructor(Context.class).newInstance(this.mForeignPackage.getContext());
            keyguardEngineContainer.setViewFlag(iKeyguardCtrl.beInflated(this.mForeignPackage.getContext(), keyguardEngineContainer, 0));
            this.mPlugInCallback = iKeyguardCtrl.getKeyguardUpdateMonitorCallback();
            KeyguardUpdateMonitor.getInstance(this.mContext).lambda$registerCallback$4$KeyguardUpdateMonitor(this.mPlugInCallback);
            if (KeyguardUpdateMonitor.getCurrentUser() == 0) {
                str = "data/theme/lock";
            } else {
                str = THIRD_KEYGUARD_RES_PATH + KeyguardUpdateMonitor.getCurrentUser() + "/" + THIRD_KEYGUARD_RES_PATH_FILE;
            }
            this.mKeyguardResLastModifiedTime = new File(str).lastModified();
            KgdLogUtil.normal(TAG, "loadKeyguard, keyguard load finished, keyguard =" + iKeyguardCtrl);
            return iKeyguardCtrl;
        } catch (Exception e) {
            KgdLogUtil.wraning(TAG, "Exception = " + e.getMessage());
            return null;
        }
    }

    public void clearKeyguardPlugIn() {
        if (this.mPlugInCallback != null) {
            KeyguardUpdateMonitor.getInstance(this.mContext).lambda$removeCallback$3$KeyguardUpdateMonitor(this.mPlugInCallback);
            this.mPlugInCallback = null;
        }
    }

    private boolean initForeignPackage(String str, String str2) {
        if (TextUtils.isEmpty(str) || TextUtils.isEmpty(str2)) {
            KgdLogUtil.wraning(TAG, "initForeignPackage, packageName or className is null, return false");
            return false;
        }
        try {
            this.mForeignPackage = new ForeignPackage(this.mContext, str);
            boolean zInitForeignPackage = this.mForeignPackage.initForeignPackage();
            this.mKeyguardCtrlClass = this.mForeignPackage.getContext().getClassLoader().loadClass(str2);
            KgdLogUtil.normal(TAG, "initForeignPackage, mForeignPackage = " + this.mForeignPackage + ", mKeyguardCtrlClass = " + this.mKeyguardCtrlClass + ", ret = " + zInitForeignPackage);
            return zInitForeignPackage;
        } catch (Exception e) {
            KgdLogUtil.wraning(TAG, "Exception = " + e.getMessage());
            return false;
        }
    }

    public Typeface getTypefaceFromAsset(String str) {
        ForeignPackage foreignPackage = this.mForeignPackage;
        if (foreignPackage != null) {
            return foreignPackage.getTypefaceFromAsset(str);
        }
        KgdLogUtil.wraning(TAG, "error, getTypefaceFromAsset, mForeignPackage = null");
        return null;
    }

    public boolean maybeReloadNormalKeyguard(boolean z) {
        String stringForUser = Settings.System.getStringForUser(this.mContext.getContentResolver(), "oppo_unlock_change_pkg", KeyguardUpdateMonitor.getCurrentUser());
        if (TextUtils.isEmpty(stringForUser)) {
            KgdLogUtil.wraning(TAG, "maybeReloadNormalKeyguard, read setting fail, recoverToDefaultKeyguardSettings");
            KeyguardUtils.getKeyguardUtils(this.mContext).recoverToDefaultKeyguardSettings(this.mContext);
            return !z;
        }
        ForeignPackage foreignPackage = this.mForeignPackage;
        if (foreignPackage != null) {
            if (!stringForUser.equals(foreignPackage.getPackagename())) {
                KgdLogUtil.normal(TAG, "maybeReloadNormalKeyguard, UI-Engine change, from " + stringForUser + " to " + this.mForeignPackage.getPackagename());
                this.mForeignPackage.clear();
                this.mForeignPackage = null;
                return true;
            }
            if (isKeyguardResModified()) {
                KgdLogUtil.wraning(TAG, "maybeReloadNormalKeyguard, theme resources has modified : " + stringForUser);
                return true;
            }
            KgdLogUtil.normal(TAG, "maybeReloadNormalKeyguard, not change : " + stringForUser);
            return false;
        }
        if (stringForUser.equals("com.android.systemui") || stringForUser.equals(KeyguardUtils.DEFAULT_OPPO_UNLOCK_PKG_KEYGUARD)) {
            KgdLogUtil.normal(TAG, "maybeReloadNormalKeyguard, uses default LockScreen");
            return false;
        }
        KgdLogUtil.normal(TAG, "maybeReloadNormalKeyguard, packageName=" + stringForUser);
        return true;
    }

    private boolean isKeyguardResModified() {
        String str;
        if (KeyguardUpdateMonitor.getCurrentUser() == 0) {
            str = "data/theme/lock";
        } else {
            str = THIRD_KEYGUARD_RES_PATH + KeyguardUpdateMonitor.getCurrentUser() + "/" + THIRD_KEYGUARD_RES_PATH_FILE;
        }
        return new File(str).lastModified() != this.mKeyguardResLastModifiedTime;
    }
}
