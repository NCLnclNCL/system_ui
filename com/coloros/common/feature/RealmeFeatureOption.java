package com.coloros.common.feature;

import android.content.Context;
import android.os.SystemProperties;

/* JADX INFO: loaded from: classes2.dex */
public class RealmeFeatureOption {
    private static final String ALEXA_SUPPORT_FEATURE = "realme.customize.function.support.alexa";
    private static final String BRAND_REALME = "realme";
    private static final String DOUBLE_EAR_FEATURE = "realme.multimedia.dualheadphone";
    private static final String PROP_DEVICE_BRAND = "ro.product.brand.sub";
    private static final String REMOVE_SWIPEUP_FEATURE = "realme.gesture.removeswipeup";
    private static final String SHOULD_SHOW_VOOC_LOGO = "realme.support.show.vooc.logo";
    private static final String SUPPORT_DECIMAL_FEATURE = "realme.support.display.charge.decimal";
    private static boolean sIsAlexaSupport = false;
    private static boolean sIsDeviceBrandRealme = false;
    private static boolean sIsDoubleEarFeature = false;
    private static boolean sIsRemoveGestureUp = false;
    private static boolean sIsShowVoocLogo = false;
    private static boolean sIsSupportDartDecimal = false;

    public static void loadFeatureOption(Context context) {
        sIsDeviceBrandRealme = "realme".equalsIgnoreCase(SystemProperties.get(PROP_DEVICE_BRAND, ""));
        sIsDoubleEarFeature = context.getPackageManager().hasSystemFeature(DOUBLE_EAR_FEATURE);
        sIsSupportDartDecimal = context.getPackageManager().hasSystemFeature(SUPPORT_DECIMAL_FEATURE);
        sIsShowVoocLogo = context.getPackageManager().hasSystemFeature(SHOULD_SHOW_VOOC_LOGO);
        sIsRemoveGestureUp = context.getPackageManager().hasSystemFeature(REMOVE_SWIPEUP_FEATURE);
        sIsAlexaSupport = context.getPackageManager().hasSystemFeature(ALEXA_SUPPORT_FEATURE);
    }

    public static boolean isRealme() {
        return sIsDeviceBrandRealme;
    }

    public static boolean isDoubleEarFeature() {
        return sIsDoubleEarFeature;
    }

    public static boolean isSupportDartDecimal() {
        return sIsSupportDartDecimal;
    }

    public static boolean isGestureUpRemoved() {
        return sIsRemoveGestureUp;
    }

    public static boolean isShowVoocLogo() {
        return sIsShowVoocLogo;
    }

    public static boolean isAlexaSupport() {
        return sIsDeviceBrandRealme && sIsAlexaSupport;
    }
}
