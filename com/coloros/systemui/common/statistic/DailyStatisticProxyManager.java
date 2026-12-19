package com.coloros.systemui.common.statistic;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.ArraySet;
import androidx.annotation.NonNull;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.aod.aodclock.util.AodDailyStatisticProxy;
import com.coloros.systemui.navbar.proxy.NavBarDailyStatisticProxy;
import java.util.Calendar;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

/* JADX INFO: loaded from: classes2.dex */
public class DailyStatisticProxyManager {
    private static final String SP_KEY_LAST_TIME = "last_time";
    private static final String SP_NAME = "DAILY_STATISTIC_RECORD";
    private static volatile DailyStatisticProxyManager sInstance;
    private final Set<AbsDailyStatisticProxy> mProxies = new ArraySet();
    private final Supplier<Long> mCurrentTime = new Supplier() { // from class: com.coloros.systemui.common.statistic.-$$Lambda$b09sxnvVpZ_rSkkP5CtYlkKJVTM
        @Override // java.util.function.Supplier
        public final Object get() {
            return Long.valueOf(System.currentTimeMillis());
        }
    };
    private DailyStatisticReceiver mReceiver = new DailyStatisticReceiver() { // from class: com.coloros.systemui.common.statistic.DailyStatisticProxyManager.1
        @Override // com.coloros.systemui.common.receiver.AbstractReceiver
        protected void onReceive(Context context, Intent intent) {
            DailyStatisticProxyManager.this.checkDateForStatistic(context);
        }
    };

    private DailyStatisticProxyManager() {
        if (AodFeatureOptions.isSupportAod()) {
            addProxy(new AodDailyStatisticProxy());
        }
        addProxy(new NavBarDailyStatisticProxy());
    }

    public static DailyStatisticProxyManager getInstance() {
        if (sInstance == null) {
            synchronized (DailyStatisticProxyManager.class) {
                if (sInstance == null) {
                    sInstance = new DailyStatisticProxyManager();
                }
            }
        }
        return sInstance;
    }

    public void init(Context context) {
        this.mReceiver.register(context);
        checkDateForStatistic(context);
    }

    private void addProxy(@NonNull AbsDailyStatisticProxy absDailyStatisticProxy) {
        this.mProxies.add(absDailyStatisticProxy);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkDateForStatistic(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(SP_NAME, 0);
        long j = sharedPreferences.getLong(SP_KEY_LAST_TIME, 0L);
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(j);
        int i = calendar.get(1);
        int i2 = calendar.get(6);
        long jLongValue = this.mCurrentTime.get().longValue();
        Calendar calendar2 = Calendar.getInstance();
        calendar2.setTimeInMillis(jLongValue);
        int i3 = calendar2.get(1);
        int i4 = calendar2.get(6);
        sharedPreferences.edit().putLong(SP_KEY_LAST_TIME, jLongValue).apply();
        if (i3 > i || (i3 == i && i4 > i2)) {
            onStatistic(context);
        }
    }

    private void onStatistic(final Context context) {
        this.mProxies.forEach(new Consumer() { // from class: com.coloros.systemui.common.statistic.-$$Lambda$DailyStatisticProxyManager$fBqE987afZQaRz-TfAV3RsGSUmk
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((AbsDailyStatisticProxy) obj).onStatistic(context);
            }
        });
    }
}
