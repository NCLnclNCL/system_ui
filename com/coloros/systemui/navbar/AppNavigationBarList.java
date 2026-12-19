package com.coloros.systemui.navbar;

import android.content.Context;
import com.android.systemui.R;
import com.coloros.common.feature.FeatureOption;
import com.coloros.systemui.provider.ProviderUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class AppNavigationBarList {
    private static final String TAG = "AppNavigationBarList";
    private static List<String> sDefaultAppNavBarBlackList = new ArrayList();
    private static List<String> sDefaultAppNavBarWhiteList = new ArrayList();
    private static List<String> sAppShowHideNavIconList = new ArrayList();
    private static List<String> sDefaultAppShowHideNavIconList = new ArrayList();

    public static void init(Context context) {
        sDefaultAppNavBarBlackList.addAll(Arrays.asList(context.getResources().getStringArray(R.array.black_list)));
        sDefaultAppNavBarWhiteList.addAll(Arrays.asList(context.getResources().getStringArray(R.array.white_list)));
        sDefaultAppShowHideNavIconList.addAll(Arrays.asList(context.getResources().getStringArray(FeatureOption.isOppoVersionExp() ? R.array.show_hide_nav_icon_list_exp : R.array.show_hide_nav_icon_list)));
    }

    public static void setAppShowHideNavIconList(List<String> list) {
        sAppShowHideNavIconList = list;
    }

    public static List<String> getAppShowHideNavIconList(Context context) {
        List<String> list = sAppShowHideNavIconList;
        if (list == null || list.isEmpty()) {
            sAppShowHideNavIconList = ProviderUtil.getListFromLocalRomupdateFile(context, ProviderUtil.SHOW_NAVIGATIONBAR_HIDE_NAV_ICON_KEY);
        }
        return sAppShowHideNavIconList;
    }

    public static List<String> getDefaultAppShowHideNavIconList() {
        return sDefaultAppShowHideNavIconList;
    }
}
