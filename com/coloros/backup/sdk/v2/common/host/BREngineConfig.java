package com.coloros.backup.sdk.v2.common.host;

import android.os.Bundle;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;

/* JADX INFO: loaded from: classes2.dex */
public class BREngineConfig {
    private static final String BACKUP_ROOT_PATH = "backup_root_path";
    public static final int BACKUP_TYPE = 0;
    private static final String BR_TYPE = "br_type";
    public static final String CACHE_APP_DATA_FOLDER = "cache_app_data_folder";
    private static final String LOG_LEVEL = "log_level";
    public static final String PAIRED_PHONE_ANDROID_VERSION = "paired_phone_android_version";
    public static final String PAIRED_PHONE_COLOROS_VERSION = "paired_phone_coloros_version";
    private static final String RESTORE_ROOT_PATH = "restore_root_path";
    public static final int RESTORE_TYPE = 1;
    private static final String SOURCE = "source";
    private Bundle mBundle;

    public BREngineConfig() {
        this.mBundle = new Bundle();
    }

    public BREngineConfig(Bundle bundle) {
        this.mBundle = bundle;
    }

    public void setBackupRootPath(String str) {
        this.mBundle.putString(BACKUP_ROOT_PATH, str);
    }

    public void setRestoreRootPath(String str) {
        this.mBundle.putString(RESTORE_ROOT_PATH, str);
    }

    public void setSource(String str) {
        this.mBundle.putString(SOURCE, str);
    }

    public void setBRType(int i) {
        this.mBundle.putInt("br_type", i);
    }

    public int getBRType() {
        return this.mBundle.getInt("br_type");
    }

    public String getBackupRootPath() {
        return this.mBundle.getString(BACKUP_ROOT_PATH);
    }

    public String getRestoreRootPath() {
        return this.mBundle.getString(RESTORE_ROOT_PATH);
    }

    public String getCacheAppDataFolder() {
        return this.mBundle.getString(CACHE_APP_DATA_FOLDER);
    }

    public String getSource() {
        return this.mBundle.getString(SOURCE);
    }

    public Bundle getBundle() {
        return this.mBundle;
    }

    public void setLogLevel(int i) {
        this.mBundle.putInt(LOG_LEVEL, i);
    }

    public int getLogLevel() {
        return this.mBundle.getInt(LOG_LEVEL, 5);
    }

    public static BREngineConfig parse(Bundle bundle) {
        return new BREngineConfig(bundle);
    }

    public void putValue(String str, String str2) {
        this.mBundle.putString(str, str2);
    }

    public void putValue(String str, String[] strArr) {
        this.mBundle.putStringArray(str, strArr);
    }

    public int getOldPhoneColorosVersion() {
        return this.mBundle.getInt(PAIRED_PHONE_COLOROS_VERSION);
    }

    public String getOldPhoneAndroidVersion() {
        return this.mBundle.getString(PAIRED_PHONE_ANDROID_VERSION);
    }

    public String toString() {
        return "BREngineConfig:[" + getBRType() + ", " + getBackupRootPath() + ", " + getRestoreRootPath() + ", " + getSource() + ", " + getLogLevel() + ",colorosVersion " + getOldPhoneColorosVersion() + ", androidVersion " + getOldPhoneAndroidVersion() + NavigationBarInflaterView.SIZE_MOD_END;
    }
}
