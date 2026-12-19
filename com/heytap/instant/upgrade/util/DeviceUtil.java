package com.heytap.instant.upgrade.util;

import android.content.Context;
import android.os.Build;
import android.text.TextUtils;

/* JADX INFO: loaded from: classes.dex */
public class DeviceUtil {
    private static final String BRAND_O = PropUtil.getBrandO();
    private static final String BRAND_P = PropUtil.getBrandP();
    private static final String BRAND_R = PropUtil.getBrandR();
    private static SubBrandInfo sSubBrandInfo = new SubBrandInfo();
    private static volatile String BRAND = null;

    private static class SubBrandInfo {
        private boolean hadGetSubBrand;
        private String subBrand;

        private SubBrandInfo() {
            this.hadGetSubBrand = false;
            this.subBrand = "";
        }
    }

    private static String getBuildBrand() {
        return Build.BRAND;
    }

    public static String getPhoneBrand(Context context) {
        String buildBrand;
        if (!TextUtils.isEmpty(BRAND)) {
            return BRAND;
        }
        if (isBrandP(context)) {
            buildBrand = BRAND_P;
        } else if (isBrandR()) {
            buildBrand = BRAND_R;
        } else {
            buildBrand = isBrandO() ? BRAND_O : getBuildBrand();
        }
        BRAND = buildBrand;
        return BRAND;
    }

    public static String getPhoneName() {
        return Build.MODEL;
    }

    private static String getSubBrand() {
        try {
            Class<?> cls = Class.forName("android.os.SystemProperties");
            sSubBrandInfo.subBrand = (String) cls.getMethod("get", String.class, String.class).invoke(cls, "ro.product.brand.sub", "");
            sSubBrandInfo.hadGetSubBrand = true;
        } catch (Exception e) {
            sSubBrandInfo.subBrand = "";
            sSubBrandInfo.hadGetSubBrand = false;
            e.printStackTrace();
        }
        return sSubBrandInfo.subBrand;
    }

    public static boolean isBrandO() {
        String buildBrand = getBuildBrand();
        return !TextUtils.isEmpty(buildBrand) && buildBrand.equalsIgnoreCase(BRAND_O);
    }

    public static boolean isBrandP(Context context) {
        String buildBrand = getBuildBrand();
        if (!TextUtils.isEmpty(buildBrand) && buildBrand.equalsIgnoreCase(BRAND_P)) {
            return true;
        }
        try {
            return Build.VERSION.SDK_INT >= 24 && context.getPackageManager().hasSystemFeature(PropUtil.getSystemFeatureP());
        } catch (Throwable th) {
            th.printStackTrace();
            return false;
        }
    }

    public static boolean isBrandR() {
        String subBrand = sSubBrandInfo.hadGetSubBrand ? sSubBrandInfo.subBrand : getSubBrand();
        return (!TextUtils.isEmpty(subBrand) && subBrand.equalsIgnoreCase(BRAND_R)) || (!TextUtils.isEmpty(getBuildBrand()) && getBuildBrand().equalsIgnoreCase(BRAND_R));
    }
}
