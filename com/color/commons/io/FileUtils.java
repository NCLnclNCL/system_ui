package com.color.commons.io;

import java.text.DecimalFormat;

/* JADX INFO: loaded from: classes2.dex */
public class FileUtils {
    public static final float ONE_GB = 1.0737418E9f;
    public static final float ONE_KB = 1024.0f;
    public static final float ONE_MB = 1048576.0f;
    public static final String SIZE_FORMAT_STR = "#0.00";
    public static final DecimalFormat SIZE_FORMAT = new DecimalFormat(SIZE_FORMAT_STR);

    public static String formatSize(long j) {
        float f = j;
        float f2 = f / 1.0737418E9f;
        if (f2 > 1.0f) {
            return format(SIZE_FORMAT.format(f2) + " GB", " GB");
        }
        float f3 = f / 1048576.0f;
        if (f3 > 1.0f) {
            return format(SIZE_FORMAT.format(f3) + " MB", " MB");
        }
        float f4 = f / 1024.0f;
        if (f4 > 1.0f) {
            return format(SIZE_FORMAT.format(f4) + " KB", " KB");
        }
        StringBuilder sb = new StringBuilder();
        sb.append(j == 0 ? "0.00" : String.valueOf(j));
        sb.append(" B");
        return format(sb.toString(), " B");
    }

    private static String format(String str, String str2) {
        if (str.contains(".")) {
            return str;
        }
        return str.substring(0, str.indexOf(str2)) + ".00" + str2;
    }
}
