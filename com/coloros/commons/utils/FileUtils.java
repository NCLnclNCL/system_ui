package com.coloros.commons.utils;

import java.io.File;

/* JADX INFO: loaded from: classes2.dex */
public class FileUtils {
    @Deprecated
    public static void deleteFileOrFolder(File file) {
        deleteFileOrFolderSilent(file);
    }

    public static void deleteFileOrFolderSilent(File file) {
        File[] fileArrListFiles;
        try {
            if (file.exists()) {
                if (file.isDirectory() && (fileArrListFiles = file.listFiles()) != null) {
                    for (File file2 : fileArrListFiles) {
                        deleteFileOrFolderSilent(file2);
                    }
                }
                deleteFile(file);
            }
        } catch (Exception e) {
            System.out.println("deleteFileOrFolder Exception: " + e);
        }
    }

    public static boolean isEmptyFolder(File file) {
        if (file != null && file.exists()) {
            if (file.isFile()) {
                return false;
            }
            File[] fileArrListFiles = file.listFiles();
            if (fileArrListFiles != null) {
                for (File file2 : fileArrListFiles) {
                    if (!isEmptyFolder(file2)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public static boolean deleteFile(File file) {
        if (file == null) {
            return false;
        }
        File file2 = new File(file.getParent() + File.separator + System.currentTimeMillis());
        file.renameTo(file2);
        return file2.delete();
    }

    public static boolean mkdirs(File file) {
        if (file == null) {
            return false;
        }
        if (!file.exists()) {
            return file.mkdirs();
        }
        if (file.isDirectory()) {
            return true;
        }
        if (file.isFile()) {
            if (file.renameTo(new File(file.getAbsolutePath() + file.lastModified()))) {
                return file.mkdirs();
            }
            System.out.println("Rename File: " + file + " failed!");
        }
        return false;
    }

    public static long getTotalSize(File file) {
        long length;
        long j = 0;
        if (file == null || !file.exists()) {
            return 0L;
        }
        if (file.isFile()) {
            return file.length();
        }
        if (!file.isDirectory()) {
            return 0L;
        }
        for (File file2 : file.listFiles()) {
            if (file2.isDirectory()) {
                length = getTotalSize(file2);
            } else {
                if (file2.isFile()) {
                    length = file2.length();
                }
            }
            j += length;
        }
        return j;
    }
}
