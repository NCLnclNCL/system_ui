package com.coloros.backup.sdk.v2.common.plugin;

import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes2.dex */
public class BRPluginConfig implements Parcelable {
    public static final String BACKUP_FOLDER = "backupFolder";
    public static final Parcelable.Creator<BRPluginConfig> CREATOR = new Parcelable.Creator<BRPluginConfig>() { // from class: com.coloros.backup.sdk.v2.common.plugin.BRPluginConfig.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BRPluginConfig createFromParcel(Parcel parcel) {
            BRPluginConfig bRPluginConfig = new BRPluginConfig();
            bRPluginConfig.mKey = parcel.readString();
            bRPluginConfig.mBundle = parcel.readBundle();
            return bRPluginConfig;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BRPluginConfig[] newArray(int i) {
            return new BRPluginConfig[i];
        }
    };
    public static final String DATA_PATTERN = "dataPattern";
    public static final int DATA_PATTERN_NORMAL = 0;
    public static final int DATA_PATTERN_NO_FILE = 2;
    public static final int DATA_PATTERN_SUPPORT_ONE_BY_ONE = 1;
    public static final String DEXS = "dexs";
    public static final String DEX_PATHS = "dexPaths";
    public static final String OPT_DIR = "loadTmpFolder";
    public static final String PLUGIN_CLASS = "pluginClass";
    public static final String PREFER_LOCAL_CLASS = "preferLocalClass";
    public static final String TARGET_PACKAGE = "targetPackage";
    public static final String UNIQUE_ID = "uniqueID";
    public static final String USE_PARENT_CLASS = "useParentClass";
    public static final String VERSION = "version";
    private Bundle mBundle;
    private String mKey;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    private BRPluginConfig() {
    }

    public BRPluginConfig(Bundle bundle) {
        this.mBundle = bundle;
        this.mKey = new String(getUniqueID() + "_" + getVersion());
    }

    public void putValue(String str, String str2) {
        this.mBundle.putString(str, str2);
        if (UNIQUE_ID.equals(str) || VERSION.equals(str)) {
            this.mKey = new String(getUniqueID() + "_" + getVersion());
        }
    }

    public void putValue(String str, String[] strArr) {
        this.mBundle.putStringArray(str, strArr);
    }

    public String[] getDexPath() {
        return this.mBundle.getStringArray(DEX_PATHS);
    }

    public String[] getDexs() {
        return this.mBundle.getStringArray(DEXS);
    }

    public String getOptimizedDirectory() {
        return this.mBundle.getString(OPT_DIR);
    }

    public String getBackupFolder() {
        return this.mBundle.getString(BACKUP_FOLDER);
    }

    public String[] getPluginClass() {
        return this.mBundle.getStringArray(PLUGIN_CLASS);
    }

    public String[] getTargetPackage() {
        return this.mBundle.getStringArray(TARGET_PACKAGE);
    }

    public String getUniqueID() {
        return this.mBundle.getString(UNIQUE_ID);
    }

    public int getVersion() {
        return (int) this.mBundle.getDouble(VERSION);
    }

    public int getDataPattern() {
        return this.mBundle.getInt(DATA_PATTERN, 0);
    }

    public String getKey() {
        return this.mKey;
    }

    public boolean isUseParentClass() {
        return this.mBundle.getBoolean(USE_PARENT_CLASS, false);
    }

    public boolean isPreferLocalClass() {
        return this.mBundle.getBoolean(PREFER_LOCAL_CLASS, false);
    }

    public Bundle getBundle() {
        return this.mBundle;
    }

    public Intent getIntent() {
        Intent intent = new Intent();
        intent.setComponent(new ComponentName("com.coloros.backup.sdk", "com.coloros.backup.sdk.demo.ClockBRPluginService"));
        return intent;
    }

    public String toString() {
        return "BRPluginConfig:" + this.mKey;
    }

    public int hashCode() {
        return getKey().hashCode();
    }

    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj instanceof BRPluginConfig) {
            return getKey().equals(((BRPluginConfig) obj).getKey());
        }
        return false;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(this.mKey);
        parcel.writeBundle(this.mBundle);
    }
}
