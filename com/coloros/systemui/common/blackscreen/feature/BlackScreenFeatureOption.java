package com.coloros.systemui.common.blackscreen.feature;

import android.content.Context;
import com.coloros.common.feature.FeatureOption;
import java.util.Arrays;

/* JADX INFO: loaded from: classes2.dex */
public class BlackScreenFeatureOption {
    private static final String KEY_BLACK_SCREEN_DISABLE = "oppo.systemui.disable.blackscreen";
    private static final String KEY_MULTIBITS_SUPPORT = "oppo.multibits.dimming.support";
    private static final String[] REGIONS_SUPPORT = {"IN", "ID"};
    private static boolean BLACK_SCREEN_DISABLE = false;
    private static boolean REGION_SUPPORT = false;
    private static boolean MULTIBITS_SUPPORT = false;

    public static void loadFeatureOption(Context context) {
        BLACK_SCREEN_DISABLE = context.getPackageManager().hasSystemFeature(KEY_BLACK_SCREEN_DISABLE);
        initIfRegionSupport();
        MULTIBITS_SUPPORT = context.getPackageManager().hasSystemFeature(KEY_MULTIBITS_SUPPORT);
    }

    public static boolean isBlackScreenDisable() {
        return BLACK_SCREEN_DISABLE;
    }

    public static boolean isRegionSupport() {
        return REGION_SUPPORT;
    }

    public static boolean isMultibitsSupport() {
        return MULTIBITS_SUPPORT;
    }

    private static void initIfRegionSupport() {
        REGION_SUPPORT = Arrays.asList(REGIONS_SUPPORT).contains(FeatureOption.getRegionMark());
    }
}
