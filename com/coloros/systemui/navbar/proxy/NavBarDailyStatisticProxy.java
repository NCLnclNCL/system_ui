package com.coloros.systemui.navbar.proxy;

import android.content.Context;
import com.coloros.systemui.common.statistic.AbsDailyStatisticProxy;
import com.coloros.systemui.navbar.NavigationBarStatisticUtil;

/* JADX INFO: loaded from: classes2.dex */
public class NavBarDailyStatisticProxy extends AbsDailyStatisticProxy {
    @Override // com.coloros.systemui.common.statistic.AbsDailyStatisticProxy
    public void onStatistic(Context context) {
        NavigationBarStatisticUtil.collectNavSettingsState(context);
    }
}
