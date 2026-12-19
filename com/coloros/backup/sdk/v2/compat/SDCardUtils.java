package com.coloros.backup.sdk.v2.compat;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.StatFs;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.support.v4.media.session.PlaybackStateCompat;
import com.coloros.backup.sdk.utils.MyLogger;
import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;

/* JADX INFO: loaded from: classes2.dex */
public class SDCardUtils {
    public static final String BACKUP_RESTORE_PREF = "backup_restore_pref";
    private static final String MEDIA_BACKUP_SETTING = "media_backup_files";
    public static final int MINIMUM_SIZE = 300;
    public static final String SELECTOR_SETTING = "selector";
    public static final int STORAGE_PHONE = 0;
    public static final int STORAGE_SDCARD = 1;
    public static final String STORAGE_SETTING = "storage";
    private static String sInternalSdDirectory;

    public static int getStorageSetting(Context context) {
        return context.getSharedPreferences(BACKUP_RESTORE_PREF, 0).getInt(STORAGE_SETTING, 1);
    }

    public static void saveStorageSetting(Context context, int i) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(BACKUP_RESTORE_PREF, 0).edit();
        editorEdit.putInt(STORAGE_SETTING, i);
        editorEdit.commit();
    }

    public static int getSelectorSetting(Context context) {
        return context.getSharedPreferences(BACKUP_RESTORE_PREF, 0).getInt(SELECTOR_SETTING, 1);
    }

    public static void saveSelectorSetting(Context context, int i) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(BACKUP_RESTORE_PREF, 0).edit();
        editorEdit.putInt(SELECTOR_SETTING, i);
        editorEdit.commit();
    }

    public static boolean getMediaBackupSwitch(Context context) {
        return context.getSharedPreferences(BACKUP_RESTORE_PREF, 0).getBoolean(MEDIA_BACKUP_SETTING, false);
    }

    public static void saveMediaBackupPref(Context context, boolean z) {
        context.getSharedPreferences(BACKUP_RESTORE_PREF, 0).edit().putBoolean(MEDIA_BACKUP_SETTING, z).commit();
    }

    public static String getStoragePath(Context context) {
        String str;
        if (!hasSdcard(context)) {
            if (getInternalSdDirectory(context) != null) {
                str = getInternalSdDirectory(context).getPath() + File.separator + "Backup";
            } else {
                str = null;
            }
        } else if (getStorageSetting(context) == 0) {
            str = getInternalSdDirectory(context).getPath() + File.separator + "Backup";
        } else {
            String path = getExternalSdDirectory(context).getPath();
            if (getAvailableSize(path) <= 300) {
                str = getInternalSdDirectory(context).getPath() + File.separator + "Backup";
            } else {
                str = path + File.separator + "Backup";
            }
        }
        if (str == null) {
            return null;
        }
        boolean zCreateNewFile = false;
        File file = new File(str.substring(0, str.lastIndexOf(File.separator) + 1));
        if ((!file.exists() || !file.isDirectory()) && !file.mkdir()) {
            MyLogger.logE("B&R", "parentFile.mkdir() error!");
            return null;
        }
        File file2 = new File(str);
        if (file2.exists() && file2.isDirectory()) {
            File file3 = new File(str + File.separator + ".BackupRestoretemp");
            try {
                if (file3.exists()) {
                    zCreateNewFile = file3.delete();
                } else {
                    try {
                        zCreateNewFile = file3.createNewFile();
                    } catch (IOException e) {
                        MyLogger.logE("B&R", "getStoragePath: " + e.getMessage());
                    }
                    file3.delete();
                }
                if (zCreateNewFile) {
                    return str;
                }
                MyLogger.logE("B&R", "return null, reason is createNewFile false.");
                return null;
            } catch (Throwable th) {
                file3.delete();
                throw th;
            }
        }
        if (file2.mkdir()) {
            return str;
        }
        return null;
    }

    private static boolean delAllFile(String str) {
        File file;
        File file2 = new File(str);
        if (!file2.exists() || !file2.isDirectory()) {
            return false;
        }
        String[] list = file2.list();
        boolean z = false;
        for (int i = 0; i < list.length; i++) {
            if (str.endsWith(File.separator)) {
                file = new File(str + list[i]);
            } else {
                file = new File(str + File.separator + list[i]);
            }
            if (file.isFile()) {
                file.delete();
            }
            if (file.isDirectory()) {
                delAllFile(str + "/" + list[i]);
                new File(str + "/" + list[i]).delete();
                z = true;
            }
        }
        return z;
    }

    public static void delFolder(String str) {
        if (str != null) {
            delAllFile(str);
            new File(str.toString()).delete();
        }
    }

    public static boolean hasSdcard(Context context) {
        String path;
        StorageManager storageManager = (StorageManager) context.getSystemService(STORAGE_SETTING);
        StorageVolume[] volumeList = storageManager.getVolumeList();
        if (volumeList == null) {
            return false;
        }
        for (StorageVolume storageVolume : volumeList) {
            if (storageVolume.isRemovable() && !storageVolume.isEmulated() && (path = storageVolume.getPath()) != null && "mounted".equals(storageManager.getVolumeState(path))) {
                return true;
            }
        }
        return false;
    }

    public static File getInternalSdDirectory(Context context) {
        StorageVolume[] volumeList;
        String path;
        String str = sInternalSdDirectory;
        if (str != null) {
            return new File(str);
        }
        StorageManager storageManager = (StorageManager) context.getSystemService(STORAGE_SETTING);
        if (storageManager == null || (volumeList = storageManager.getVolumeList()) == null) {
            return null;
        }
        int i = 0;
        while (true) {
            if (i >= volumeList.length) {
                path = null;
                break;
            }
            if (!volumeList[i].isRemovable()) {
                path = volumeList[i].getPath();
                break;
            }
            i++;
        }
        if (path == null) {
            return null;
        }
        sInternalSdDirectory = path;
        return new File(path);
    }

    /* JADX WARN: Code duplicated, block: B:18:0x0034  */
    /* JADX WARN: Code duplicated, block: B:20:0x003a A[RETURN] */
    public static File getExternalSdDirectory(Context context) {
        StorageVolume[] volumeList;
        String path;
        StorageManager storageManager = (StorageManager) context.getSystemService(STORAGE_SETTING);
        if (storageManager == null || (volumeList = storageManager.getVolumeList()) == null) {
            return null;
        }
        for (int i = 0; i < volumeList.length; i++) {
            if (volumeList[i].isRemovable()) {
                path = volumeList[i].getPath();
                if (!path.matches("/mnt/usbotg")) {
                    if (path != null) {
                        return new File(path);
                    }
                    return null;
                }
            }
        }
        path = null;
        if (path != null) {
            return new File(path);
        }
        return null;
    }

    public static String getPersonalDataBackupPath(Context context) {
        String storagePath = getStoragePath(context);
        if (storagePath == null) {
            return null;
        }
        return storagePath + File.separator + LocalTransport.ModulePath.FOLDER_DATA;
    }

    public static String getAppsBackupPath(Context context) {
        String storagePath = getStoragePath(context);
        if (storagePath == null) {
            return null;
        }
        return storagePath + File.separator + LocalTransport.ModulePath.FOLDER_APP;
    }

    public static boolean isSdCardAvailable(Context context) {
        return getStoragePath(context) != null;
    }

    public static long getAvailableSize(String str) {
        long availableBlocks;
        try {
            StatFs statFs = new StatFs(str);
            availableBlocks = (((long) statFs.getAvailableBlocks()) * ((long) statFs.getBlockSize())) / PlaybackStateCompat.ACTION_SET_CAPTIONING_ENABLED;
        } catch (IllegalArgumentException e) {
            MyLogger.logV("B&R", "getAvailableSize err " + e.getMessage());
            availableBlocks = 0;
        }
        MyLogger.logV("B&R", "file remain size = " + availableBlocks);
        return availableBlocks;
    }

    public static long getFileSize(File file) throws Exception {
        long length;
        File[] fileArrListFiles = file.listFiles();
        long j = 0;
        for (int i = 0; i < fileArrListFiles.length; i++) {
            if (fileArrListFiles[i].isDirectory()) {
                length = getFileSize(fileArrListFiles[i]);
            } else {
                length = fileArrListFiles[i].length();
            }
            j += length;
        }
        return j;
    }

    public static String formetFileSize(long j) {
        DecimalFormat decimalFormat = new DecimalFormat("#.00");
        if (j < PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID) {
            return decimalFormat.format(j) + "B";
        }
        if (j < PlaybackStateCompat.ACTION_SET_CAPTIONING_ENABLED) {
            return decimalFormat.format(j / 1024.0d) + "K";
        }
        if (j < 1073741824) {
            return decimalFormat.format(j / 1048576.0d) + "M";
        }
        return decimalFormat.format(j / 1.073741824E9d) + "G";
    }
}
