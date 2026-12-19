package com.heytap.instant.upgrade.util;

/* JADX INFO: loaded from: classes.dex */
public class PropUtil {
    private static byte[] byteO = {111, 112, 112, 111};
    private static byte[] byteR = {114, 101, 97, 108, 109, 101};
    private static byte[] byteP = {111, 110, 101, 112, 108, 117, 115};
    private static byte[] byteOS = {67, 111, 108, 111, 114, 79, 83};
    private static byte[] byteOs = {99, 111, 108, 111, 114, 79, 115};
    private static byte[] byte_color = {99, 111, 108, 111, 114};

    public static String getBrandO() {
        return new String(byteO);
    }

    public static String getBrandP() {
        return new String(byteP);
    }

    public static String getBrandR() {
        return new String(byteR);
    }

    public static String getColorProp() {
        return new String(byte_color);
    }

    public static String getOSProp() {
        return new String(byteOS);
    }

    public static String getOsProp() {
        return new String(byteOs);
    }

    public static String getRegionProp() {
        return "persist.sys." + new String(byteO) + ".region";
    }

    public static String getRomProp() {
        return "ro.build.version." + new String(byteO) + ".rom";
    }

    public static String getSystemFeatureO() {
        return new String(byteO) + ".version.exp";
    }

    public static String getSystemFeatureP() {
        return "com." + new String(byteP) + ".mobilephone";
    }
}
