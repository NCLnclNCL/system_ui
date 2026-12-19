package com.nearme.instant.router.f;

import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.nearme.instant.router.Instant;
import com.nearme.instant.router.g.d;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class a {
    private static a b = new a();
    private Instant.IStatisticsProvider a = null;
    private Instant.IStatisticsProvider c = new Instant.IStatisticsProvider() { // from class: com.nearme.instant.router.f.a.1
        @Override // com.nearme.instant.router.Instant.IStatisticsProvider
        public void onStat(Map<String, String> map) {
            StringBuilder sb = new StringBuilder();
            for (String str : map.keySet()) {
                sb.append(NavigationBarInflaterView.SIZE_MOD_START);
                sb.append(str);
                sb.append(":");
                sb.append(map.get(str));
                sb.append(NavigationBarInflaterView.SIZE_MOD_END);
            }
            d.d("router_stat", "fail to stat:" + sb.toString());
        }
    };

    private a() {
    }

    public static a a() {
        return b;
    }

    public void a(Instant.IStatisticsProvider iStatisticsProvider) {
        this.a = iStatisticsProvider;
    }

    public Instant.IStatisticsProvider b() {
        Instant.IStatisticsProvider iStatisticsProvider = this.a;
        return iStatisticsProvider != null ? iStatisticsProvider : this.c;
    }
}
