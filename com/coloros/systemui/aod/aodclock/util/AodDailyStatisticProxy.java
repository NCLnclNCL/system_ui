package com.coloros.systemui.aod.aodclock.util;

import android.content.Context;
import com.coloros.systemui.common.statistic.AbsDailyStatisticProxy;

/* JADX INFO: loaded from: classes2.dex */
public class AodDailyStatisticProxy extends AbsDailyStatisticProxy {
    @Override // com.coloros.systemui.common.statistic.AbsDailyStatisticProxy
    public void onStatistic(Context context) {
        AodUploadStatistic.uploadAodStatic(context);
    }
}
